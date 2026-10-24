package com.zyc.zdh.api.auth;

import com.zyc.zdh.api.ApiAuth;
import com.zyc.zdh.entity.FileStorageInfo;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.service.FileStorageFactory;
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

/**
 * api 下载文件服务
 *
 * @author zyc-admin
 * @date 2026年8月2日
 * @Description: cloud.api包下的服务 不需要通过shiro验证拦截，需要自定义的token验证
 */
@Controller("fileApi")
@RequestMapping("auth/api")
public class FileApi extends ApiAuth {

    @Autowired
    private FileStorageFactory fileStorageFactory;

    /**
     * 通用文件上传接口
     * @param file 文件
     * @param file_token 文件令牌，用于后续下载
     * @param directory 子目录（可选，如 sms_signature, bpm 等）
     * @return 包含file_token和访问URL的信息
     */
    @RequestMapping(value = "/file/upload", method = RequestMethod.POST)
    @ResponseBody
    public ReturnInfo upload(@RequestParam("file") MultipartFile file, @RequestParam(value = "file_token", required = false, defaultValue = "") String file_token,
                             @RequestParam(value = "directory", required = false, defaultValue = "common") String directory) {
        try {
            FileStorageInfo info = fileStorageFactory.getByType(ConfigUtil.getValue("file.storage.type", "local")).upload(file, file_token, directory);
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

    @RequestMapping("/file/s/{token}")
    @ResponseBody
    public ResponseEntity<?> shortDownload(@PathVariable("token") String token)  {
        try{
            FileStorageInfo info =  fileStorageFactory.getByType(ConfigUtil.getValue("file.storage.type", "local")).getByToken(token);
            if (info == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("文件不存在");
            }

            byte[] fileBytes =  fileStorageFactory.getByType(info.getStorage_type()).download(token);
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
        }catch (Exception e){
            LogUtil.error(this.getClass(), "文件读取失败: " + e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("文件读取失败");
        }
    }

}
