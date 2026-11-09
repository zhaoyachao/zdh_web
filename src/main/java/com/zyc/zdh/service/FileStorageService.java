package com.zyc.zdh.service;

import com.zyc.zdh.entity.FileStorageInfo;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.InputStream;

/**
 * 文件存储服务接口
 * 通过file_token访问文件，兼容本地存储和对象存储
 */
public interface FileStorageService {

    /** 存储类型:本地存储 */
    String STORAGE_TYPE_LOCAL = "local";
    /** 存储类型:MinIO对象存储 */
    String STORAGE_TYPE_MINIO = "minio";
    /** 默认上传目录 */
    String DIRECTORY_DEFAULT = "common";
    /** 默认单文件上传大小限制(单位MB) */
    String DEFAULT_SIZE_LIMIT_MB = "200";

    String getStorageType();

    /**
     * 上传文件，返回包含file_token的存储信息
     * @param file 文件
     * @param file_token 文件令牌，用于访问文件
     * @param directory 子目录（如 sms_signature, bpm 等）
     * @return 文件存储信息（含file_token和访问URL）
     */
    FileStorageInfo upload(MultipartFile file, String file_token, String directory, String biz_id, String biz_type);

    /**
     * 通过token获取文件存储信息
     * @param fileToken 文件令牌
     * @return 文件存储信息
     */
    FileStorageInfo getByToken(String fileToken);

    /**
     * 通过token删除文件（逻辑删除+物理删除）
     * @param fileToken 文件令牌
     */
    void deleteByToken(String fileToken);

    /**
     * 通过token获取文件实际物理路径或对象存储路径
     * @param fileToken 文件令牌
     * @return 文件物理路径（本地）或对象存储key
     */
    String getFilePath(String fileToken);

    /**
     * 通过token下载文件，返回文件字节数组
     * @param fileToken 文件令牌
     * @return 文件字节数组，文件不存在返回null
     */
    byte[] download(String fileToken);

    /**
     * 通过token下载文件并生成本地文件
     * @param fileToken 文件令牌
     * @param localFilePath 本地目标文件完整路径(含文件名)
     * @return 生成的本地文件File对象，文件不存在返回null
     */
    File downloadToLocal(String fileToken, String localFilePath);

    /**
     * 通过token获取文件输入流(流式下载,避免大文件全量读入内存)
     * @param fileToken 文件令牌
     * @return 文件输入流，文件不存在返回null,调用方负责关闭流
     */
    InputStream downloadStream(String fileToken);
}
