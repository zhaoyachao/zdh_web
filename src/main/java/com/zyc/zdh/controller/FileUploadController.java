package com.zyc.zdh.controller;

import com.zyc.zdh.annotation.White;
import com.zyc.zdh.entity.FileStorageInfo;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.service.FileStorageFactory;
import com.zyc.zdh.service.FileStorageService;
import com.zyc.zdh.util.ConfigUtil;
import com.zyc.zdh.util.LogUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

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
    @White
    public ReturnInfo upload(@RequestParam("file") MultipartFile file, @RequestParam(value = "file_token", required = false, defaultValue = "") String file_token,
                             @RequestParam(value = "directory", required = false, defaultValue = "common") String directory) {
        try {

            FileStorageService fileStorageService = fileStorageFactory.getByType(ConfigUtil.getValue("file.storage.type", "local"));

            FileStorageInfo info = fileStorageService.upload(file, file_token, directory);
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
    @RequestMapping(value = "/s/{token}", method = RequestMethod.GET)
    @White
    public ResponseEntity<?> shortDownload(@PathVariable("token") String token) {
        return download(token);
    }

    /**
     * 通过token下载/访问文件
     * 浏览器中可直接使用 <img src="/file/download/{token}"> 或 <a href="/file/download/{token}">
     */
    @RequestMapping(value = "/download/{token}", method = RequestMethod.GET)
    @White
    public ResponseEntity<?> download(@PathVariable("token") String token) {
        try {
            FileStorageService fileStorageService = fileStorageFactory.getByType(ConfigUtil.getValue("file.storage.type", "local"));
            FileStorageInfo info = fileStorageService.getByToken(token);
            if (info == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("文件不存在");
            }

            byte[] fileBytes = fileStorageService.download(token);
            if (fileBytes == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("文件不存在");
            }

            String contentType = StringUtils.isNotBlank(info.getContent_type())
                    ? info.getContent_type() : MediaType.APPLICATION_OCTET_STREAM_VALUE;

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType(contentType));

            if (contentType.startsWith("image/") || contentType.equals("application/pdf")
                    || contentType.startsWith("text/")) {
                headers.setContentDispositionFormData("inline",
                        URLEncoder.encode(info.getOriginal_name(), "UTF-8"));
            } else {
                headers.setContentDispositionFormData("attachment",
                        URLEncoder.encode(info.getOriginal_name(), "UTF-8"));
            }

            return new ResponseEntity<>(fileBytes, headers, HttpStatus.OK);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), "文件读取失败: " + e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("文件读取失败");
        }
    }

    /**
     * 通过token删除文件
     * @param fileToken 文件令牌
     * @return 操作结果
     */
    @RequestMapping(value = "/delete", method = RequestMethod.POST)
    @ResponseBody
    @White
    public ReturnInfo delete(@RequestParam("fileToken") String fileToken) {
        try {
            fileStorageFactory.getByType(ConfigUtil.getValue("file.storage.type", "local")).deleteByToken(fileToken);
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
    @White
    public ReturnInfo info(@RequestParam("fileToken") String fileToken) {
        try {
            FileStorageInfo info = fileStorageFactory.getByType(ConfigUtil.getValue("file.storage.type", "local")).getByToken(fileToken);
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
