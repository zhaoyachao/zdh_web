package com.zyc.zdh.controller;

import com.zyc.zdh.entity.FileStorageInfo;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.service.FileStorageFactory;
import com.zyc.zdh.service.FileStorageService;
import com.zyc.zdh.util.ConfigUtil;
import com.zyc.zdh.util.Const;
import com.zyc.zdh.util.LogUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.util.FileCopyUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/file")
public class FileUploadController extends BaseController {

    @Autowired
    private FileStorageFactory fileStorageFactory;

    /**
     * 通用文件上传接口
     * @param file 文件
     * @param file_token 文件令牌，用于后续下载
     * @param directory 子目录（可选，如 sms_signature, bpm 等）
     * @return 包含file_token和访问URL的信息
     */
    @RequestMapping(value = "/upload", method = RequestMethod.POST)
    @ResponseBody
    public ReturnInfo upload(@RequestParam("file") MultipartFile file, @RequestParam(value = "file_token", required = false, defaultValue = "") String file_token,
                             @RequestParam(value = "directory", required = false, defaultValue = "common") String directory,
                             @RequestParam(value = "biz_id", required = false, defaultValue = "") String biz_id,
                             @RequestParam(value = "biz_type", required = false, defaultValue = "") String biz_type) {
        try {
            // directory级别大小限制(单位MB),可通过file.upload.size.limit.{directory}配置,默认200MB
            String limitStr = ConfigUtil.getValue(ConfigUtil.FILE_UPLOAD_SIZE_LIMIT_PREFIX + directory, FileStorageService.DEFAULT_SIZE_LIMIT_MB);
            if (!StringUtils.isNumeric(limitStr)) {
                limitStr = FileStorageService.DEFAULT_SIZE_LIMIT_MB;
            }
            if (file.getSize() > Long.parseLong(limitStr) * 1024 * 1024) {
                return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "文件大小超过限制:" + limitStr + "MB", null);
            }

            FileStorageService fileStorageService = fileStorageFactory.getByType(ConfigUtil.getValue(ConfigUtil.FILE_STORAGE_TYPE, FileStorageService.STORAGE_TYPE_LOCAL));

            FileStorageInfo info = fileStorageService.upload(file, file_token, directory, biz_id, biz_type);
            Map<String, String> result = new HashMap<>();
            result.put("fileToken", info.getFile_token());
            result.put("url", info.getUrl());
            result.put("originalName", info.getOriginal_name());
            result.put("fileSize", String.valueOf(info.getFile_size()));
            result.put("contentType", info.getContent_type());
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "",result);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), "文件上传失败: " + e.getMessage(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "文件上传失败: " , e.getMessage());
        }
    }

    /**
     * 通过token下载/访问文件（短路径，兼容前端 <img src="/files/{token}">）
     */
    @RequestMapping(value = {"/s/{token}", "/download/{token}"}, method = RequestMethod.GET)
    public void download(@PathVariable("token") String token, HttpServletResponse response) throws IOException {
        try {
            FileStorageService fileStorageService = fileStorageFactory.getByType(ConfigUtil.getValue(ConfigUtil.FILE_STORAGE_TYPE, FileStorageService.STORAGE_TYPE_LOCAL));
            FileStorageInfo info = fileStorageService.getByToken(token);
            if (info == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "文件不存在");
                return;
            }

            setFileResponseHeaders(response, info);

            // 流式透传,避免大文件全量读入内存
            try (InputStream in = fileStorageService.downloadStream(token)) {
                if (in == null) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND, "文件不存在");
                    return;
                }
                FileCopyUtils.copy(in, response.getOutputStream());
            }
        } catch (Exception e) {
            LogUtil.error(this.getClass(), "文件读取失败: " + e.getMessage(), e);
            if (!response.isCommitted()) {
                response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "文件读取失败");
            }
        }
    }

    /**
     * 设置文件响应头(内容类型与下载方式)
     */
    private void setFileResponseHeaders(HttpServletResponse response, FileStorageInfo info) throws UnsupportedEncodingException {
        String contentType = StringUtils.isNotBlank(info.getContent_type())
                ? info.getContent_type() : MediaType.APPLICATION_OCTET_STREAM_VALUE;
        response.setContentType(contentType);
        boolean inline = contentType.startsWith("image/") || contentType.equals("application/pdf")
                || contentType.startsWith("text/");
        String encoded = URLEncoder.encode(info.getOriginal_name(), Const.UTF_8);
        response.setHeader("Content-Disposition",
                (inline ? "inline" : "attachment") + "; filename=\"" + encoded + "\"");
    }

    /**
     * 通过token删除文件
     * @param fileToken 文件令牌
     * @return 操作结果
     */
    @RequestMapping(value = "/delete", method = RequestMethod.POST)
    @ResponseBody
    public ReturnInfo delete(@RequestParam("fileToken") String fileToken) {
        try {
            fileStorageFactory.getByType(ConfigUtil.getValue(ConfigUtil.FILE_STORAGE_TYPE, FileStorageService.STORAGE_TYPE_LOCAL)).deleteByToken(fileToken);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), "文件删除失败: " + e.getMessage(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "文件删除失败: " , e.getMessage());
        }
    }

    /**
     * 通过token获取文件信息(不含文件内容)
     * @param fileToken 文件令牌
     * @return 文件元信息
     */
    @RequestMapping(value = "/info", method = RequestMethod.GET)
    @ResponseBody
    public ReturnInfo info(@RequestParam("fileToken") String fileToken) {
        try {
            FileStorageInfo info = fileStorageFactory.getByType(ConfigUtil.getValue(ConfigUtil.FILE_STORAGE_TYPE, FileStorageService.STORAGE_TYPE_LOCAL)).getByToken(fileToken);
            if (info == null) {
                return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "文件不存在", null);
            }
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "",info);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), "查询文件信息失败: " + e.getMessage(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败: " , e.getMessage());
        }
    }
}
