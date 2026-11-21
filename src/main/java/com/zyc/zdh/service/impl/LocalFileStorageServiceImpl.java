package com.zyc.zdh.service.impl;

import com.zyc.zdh.dao.primary.FileStorageMapper;
import com.zyc.zdh.entity.FileStorageInfo;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.service.BaseService;
import com.zyc.zdh.service.FileStorageService;
import com.zyc.zdh.util.ConfigUtil;
import com.zyc.zdh.util.Const;
import com.zyc.zdh.util.LogUtil;
import com.zyc.zdh.util.MultipartFileUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.FileCopyUtils;
import org.springframework.web.multipart.MultipartFile;
import tk.mybatis.mapper.entity.Example;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
public class LocalFileStorageServiceImpl extends BaseService implements FileStorageService {

    private static final String DEFAULT_BASE_PATH = "/data/zdh/files";
    private static final String DEFAULT_URL_PREFIX = "/files";
    private static final String DEFAULT_DNS = "http://127.0.0.1:8081";

    @Autowired
    private FileStorageMapper fileStorageMapper;

    @Override
    public String getStorageType() {
        return STORAGE_TYPE_LOCAL;
    }

    @Override
    public FileStorageInfo upload(MultipartFile file, String file_token, String directory, String biz_id, String biz_type) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("上传文件不能为空");
        }

        String basePath = getBasePath();
        String urlPrefix = getUrlPrefix();

        // 按日期分目录: directory/2026/07/20/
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

        // 存储到磁盘
        File destDir = new File(basePath, subDir);
        if (!destDir.exists()) {
            destDir.mkdirs();
        }
        File destFile = new File(destDir, fileName);
        try {
            file.transferTo(destFile);
        } catch (IOException e) {
            LogUtil.error(this.getClass(), "文件上传失败: " + e.getMessage(), e);
            throw new RuntimeException("文件上传失败", e);
        }

        // 构建访问URL: /api/file/s/{file_token} (短路径，前端可直接用于img src等)
        String url = getDns()+"/api/file/s/" + fileToken;

        // 物理存储路径
        String filePath = subDir + "/" + fileName;

        // 保存文件记录到数据库
        Timestamp now = new Timestamp(System.currentTimeMillis());
        FileStorageInfo info = new FileStorageInfo();
        info.setId(SnowflakeIdWorker.getInstance().nextIdStr());
        info.setFile_token(fileToken);
        info.setOriginal_name(originalName);
        info.setFile_name(fileName);
        info.setFile_path(filePath);
        info.setStorage_type(STORAGE_TYPE_LOCAL);
        info.setFile_size(file.getSize());
        info.setContent_type(file.getContentType());
        info.setDirectory(StringUtils.isBlank(directory) ? DIRECTORY_DEFAULT : directory);
        info.setBiz_id(biz_id);
        info.setBiz_type(biz_type);
        info.setUrl(url);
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
                .andEqualTo("is_delete", Const.NOT_DELETE);
        List<FileStorageInfo> list = fileStorageMapper.selectByExample(example);
        return list.isEmpty() ? null : list.get(0);
    }

    @Override
    public void deleteByToken(String fileToken) {
        FileStorageInfo info = getByToken(fileToken);
        if (info == null) {
            return;
        }

        // 物理删除文件
        String basePath = getBasePath();
        File file = new File(basePath, info.getFile_path());
        if (file.exists()) {
            file.delete();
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
        String basePath = getBasePath();
        return basePath + "/" + info.getFile_path();
    }

    @Override
    public byte[] download(String fileToken) {
        FileStorageInfo info = getByToken(fileToken);
        if (info == null) {
            return null;
        }
        String fullPath = getBasePath() + "/" + info.getFile_path();
        File file = new File(fullPath);
        if (!file.exists()) {
            return null;
        }
        try {
            return java.nio.file.Files.readAllBytes(file.toPath());
        } catch (java.io.IOException e) {
            LogUtil.error(this.getClass(), "文件读取失败: " + e.getMessage(), e);
            throw new RuntimeException("文件读取失败", e);
        }
    }

    @Override
    public File downloadToLocal(String fileToken, String localFilePath) {
        // 统一走downloadStream流式拷贝(多机部署时本地磁盘不一定存在该文件),避免大文件全量读入内存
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
        File file = new File(getBasePath() + "/" + info.getFile_path());
        if (!file.exists()) {
            return null;
        }
        try {
            return java.nio.file.Files.newInputStream(file.toPath());
        } catch (IOException e) {
            LogUtil.error(this.getClass(), "文件流打开失败: " + e.getMessage(), e);
            throw new RuntimeException("文件流打开失败", e);
        }
    }

    private volatile String resolvedBasePath;

    private String getBasePath() {
        if (resolvedBasePath != null) {
            return resolvedBasePath;
        }
        String configPath = ConfigUtil.getValue(ConfigUtil.FILE_STORAGE_LOCAL_PATH, DEFAULT_BASE_PATH);
        File dir = new File(configPath);
        // 确保转换为绝对路径,避免Windows下相对路径解析到Tomcat临时目录
        resolvedBasePath = dir.getAbsolutePath().replace('\\', '/');
        return resolvedBasePath;
    }

    private String getUrlPrefix() {
        return ConfigUtil.getValue(ConfigUtil.FILE_STORAGE_LOCAL_URL_PREFIX, DEFAULT_URL_PREFIX);
    }

    private String getDns(){
        return ConfigUtil.getValue(ConfigUtil.FILE_STORAGE_DNS, DEFAULT_DNS);
    }
}
