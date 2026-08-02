package com.zyc.zdh.api;

import com.zyc.zdh.entity.FileStorageInfo;
import com.zyc.zdh.service.FileStorageService;
import com.zyc.zdh.util.LogUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.net.URLEncoder;

/**
 * api 下载文件服务
 *
 * @author zyc-admin
 * @date 2026年8月2日
 * @Description: cloud.api包下的服务 不需要通过shiro验证拦截，需要自定义的token验证
 */
@Controller("fileApi")
@RequestMapping("api")
public class FileApi {

    @Autowired
    private FileStorageService fileStorageService;


    @RequestMapping("file/s/{token}")
    @ResponseBody
    public ResponseEntity<?> shortDownload(@PathVariable("token") String token)  {
        try{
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
        }catch (Exception e){
            LogUtil.error(this.getClass(), "文件读取失败: " + e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("文件读取失败");
        }
    }

}
