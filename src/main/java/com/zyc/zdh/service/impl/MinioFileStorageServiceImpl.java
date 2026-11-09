package com.zyc.zdh.service.impl;

import com.zyc.zdh.dao.primary.FileStorageMapper;
import com.zyc.zdh.entity.FileStorageInfo;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.service.FileStorageService;
import com.zyc.zdh.util.ConfigUtil;
import com.zyc.zdh.util.Const;
import com.zyc.zdh.util.LogUtil;
import com.zyc.zdh.util.MinioUtil;
import com.zyc.zdh.util.MultipartFileUtil;
import io.minio.MinioClient;
import io.minio.errors.ErrorResponseException;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.FileCopyUtils;
import org.springframework.web.multipart.MultipartFile;
import tk.mybatis.mapper.entity.Example;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

/**
 * MinIO文件存储服务实现
 * 通过file_token访问文件,复用MinioUtil工具
 * 对象key规则: {directory}/{yyyy/MM/dd}/{file_name}
 * 配置项:
 *   file.storage.type=minio (启用本实现,默认local)
 *   file.storage.minio.endpoint (如 http://127.0.0.1:9000)
 *   file.storage.minio.ak
 *   file.storage.minio.sk
 *   file.storage.minio.region (可选)
 *   file.storage.minio.bucket (默认zdh-files,不存在时自动创建)
 *   file.storage.dns (访问URL域名,与本地存储共用)
 */
@Service
public class MinioFileStorageServiceImpl implements FileStorageService {

    private static final String DEFAULT_ENDPOINT = "http://127.0.0.1:9000";
    private static final String DEFAULT_BUCKET = "zdh-files";

    @Autowired
    private FileStorageMapper fileStorageMapper;

    /**
     * MinIO客户端缓存(懒加载,复用连接)
     */
    private volatile MinioClient minioClient;

    @Override
    public String getStorageType() {
        return STORAGE_TYPE_MINIO;
    }

    @Override
    public FileStorageInfo upload(MultipartFile file, String file_token, String directory, String biz_id, String biz_type) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("上传文件不能为空");
        }

        // 按日期分目录: directory/2026/10/22/
        String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String subDir = StringUtils.isBlank(directory) ? datePath : directory + "/" + datePath;

        // 生成唯一文件名
        String originalName = MultipartFileUtil.getFileName(file);
        String ext = "";
        if (StringUtils.isNotBlank(originalName) && originalName.contains(".")) {
            ext = originalName.substring(originalName.lastIndexOf("."));
        }
        String fileName = UUID.randomUUID().toString().replace("-", "") + ext;

        // 生成file_token
        String fileToken = StringUtils.isEmpty(file_token)?UUID.randomUUID().toString().replace("-", ""):file_token;

        // 对象key
        String objectKey = subDir + "/" + fileName;

        // 上传到MinIO(bucket不存在时自动创建)
        try {
            InputStream inputStream = file.getInputStream();
            MinioUtil.putObject(getMinioClient(), getBucket(), getRegion(), file.getContentType(), objectKey, inputStream, null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), "文件上传MinIO失败: " + e.getMessage(), e);
            throw new RuntimeException("文件上传失败", e);
        }

        // 构建访问URL: {dns}/api/file/s/{file_token} (与本地存储一致,经token中转访问)
        String url = getDns() + "/api/file/s/" + fileToken;

        // 保存文件记录到数据库
        Timestamp now = new Timestamp(System.currentTimeMillis());
        FileStorageInfo info = new FileStorageInfo();
        info.setId(SnowflakeIdWorker.getInstance().nextIdStr());
        info.setFile_token(fileToken);
        info.setOriginal_name(originalName);
        info.setFile_name(fileName);
        info.setFile_path(objectKey);
        info.setStorage_type(STORAGE_TYPE_MINIO);
        info.setFile_size(file.getSize());
        info.setContent_type(file.getContentType());
        info.setDirectory(StringUtils.isBlank(directory) ? DIRECTORY_DEFAULT : directory);
        info.setUrl(url);
        info.setBiz_id(biz_id);
        info.setBiz_type(biz_type);
        info.setIs_delete(Const.NOT_DELETE);
        info.setCreate_time(now);
        info.setUpdate_time(now);

        fileStorageMapper.insertSelective(info);

        return info;
    }

    @Override
    public FileStorageInfo getByToken(String fileToken) {
        if (StringUtils.isBlank(fileToken)) {
            return null;
        }
        Example example = new Example(FileStorageInfo.class);
        example.createCriteria()
                .andEqualTo("file_token", fileToken)
                .andEqualTo("is_delete", "0");
        List<FileStorageInfo> list = fileStorageMapper.selectByExample(example);
        return list.isEmpty() ? null : list.get(0);
    }

    @Override
    public void deleteByToken(String fileToken) {
        FileStorageInfo info = getByToken(fileToken);
        if (info == null) {
            return;
        }

        // 删除MinIO对象
        try {
            MinioUtil.removeObject(getMinioClient(), getBucket(), getRegion(), info.getFile_path());
        } catch (Exception e) {
            LogUtil.error(this.getClass(), "删除MinIO对象失败: " + info.getFile_path() + ", " + e.getMessage(), e);
        }

        // 逻辑删除数据库记录
        info.setIs_delete(Const.DELETE);
        info.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        fileStorageMapper.updateByPrimaryKeySelective(info);
    }

    @Override
    public String getFilePath(String fileToken) {
        FileStorageInfo info = getByToken(fileToken);
        if (info == null) {
            return null;
        }
        return info.getFile_path();
    }

    @Override
    public byte[] download(String fileToken) {
        FileStorageInfo info = getByToken(fileToken);
        if (info == null) {
            return null;
        }
        try {
            InputStream inputStream = MinioUtil.getObject(getMinioClient(), getBucket(), getRegion(), info.getFile_path());
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            int len;
            while ((len = inputStream.read(buffer)) != -1) {
                bos.write(buffer, 0, len);
            }
            inputStream.close();
            return bos.toByteArray();
        } catch (ErrorResponseException e) {
            // 对象不存在
            LogUtil.error(this.getClass(), "MinIO对象不存在: " + info.getFile_path(), e);
            return null;
        } catch (Exception e) {
            LogUtil.error(this.getClass(), "文件下载失败: " + e.getMessage(), e);
            throw new RuntimeException("文件下载失败", e);
        }
    }

    @Override
    public File downloadToLocal(String fileToken, String localFilePath) {
        // 统一走downloadStream流式拷贝,避免大文件全量读入内存
        File localFile = new File(localFilePath);
        File parent = localFile.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        try (InputStream in = downloadStream(fileToken)) {
            if (in == null) {
                return null;
            }
            FileCopyUtils.copy(in, java.nio.file.Files.newOutputStream(localFile.toPath()));
            return localFile;
        } catch (IOException e) {
            LogUtil.error(this.getClass(), "生成本地文件失败: " + e.getMessage(), e);
            throw new RuntimeException("生成本地文件失败", e);
        }
    }

    @Override
    public InputStream downloadStream(String fileToken) {
        FileStorageInfo info = getByToken(fileToken);
        if (info == null) {
            return null;
        }
        try {
            return MinioUtil.getObject(getMinioClient(), getBucket(), getRegion(), info.getFile_path());
        } catch (ErrorResponseException e) {
            // 对象不存在
            LogUtil.error(this.getClass(), "MinIO对象不存在: " + info.getFile_path(), e);
            return null;
        } catch (Exception e) {
            LogUtil.error(this.getClass(), "文件流打开失败: " + e.getMessage(), e);
            throw new RuntimeException("文件流打开失败", e);
        }
    }

    private MinioClient getMinioClient() {
        if (minioClient != null) {
            return minioClient;
        }
        synchronized (this) {
            if (minioClient == null) {
                String endpoint = ConfigUtil.getValue(ConfigUtil.FILE_STORAGE_MINIO_ENDPOINT, DEFAULT_ENDPOINT);
                String ak = ConfigUtil.getValue(ConfigUtil.FILE_STORAGE_MINIO_AK, "");
                String sk = ConfigUtil.getValue(ConfigUtil.FILE_STORAGE_MINIO_SK, "");
                minioClient = MinioUtil.buildMinioClient(ak, sk, endpoint);
            }
            return minioClient;
        }
    }

    private String getBucket() {
        return ConfigUtil.getValue(ConfigUtil.FILE_STORAGE_MINIO_BUCKET, DEFAULT_BUCKET);
    }

    private String getRegion() {
        String region = ConfigUtil.getValue(ConfigUtil.FILE_STORAGE_MINIO_REGION, "");
        return StringUtils.isBlank(region) ? null : region;
    }

    private String getDns() {
        return ConfigUtil.getValue(ConfigUtil.FILE_STORAGE_DNS, "http://127.0.0.1:8081");
    }
}
