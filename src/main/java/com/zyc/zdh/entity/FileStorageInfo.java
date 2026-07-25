package com.zyc.zdh.entity;

import javax.persistence.Id;
import javax.persistence.Table;
import java.sql.Timestamp;

/**
 * 文件存储信息实体
 * 通过file_token访问文件，兼容本地存储和对象存储
 */
@Table(name = "file_storage_info")
public class FileStorageInfo {

    @Id
    private String id;

    /**
     * 文件令牌,用于生成访问URL的唯一标识
     */
    private String file_token;

    /**
     * 原始文件名
     */
    private String original_name;

    /**
     * 存储文件名
     */
    private String file_name;

    /**
     * 文件存储路径(本地路径或对象存储key)
     * 本地存储示例: /data/zdh/files/sms_signature/2026/07/20/xxx.jpg
     * 对象存储示例: sms_signature/2026/07/20/xxx.jpg
     */
    private String file_path;

    /**
     * 存储类型(local:本地, minio:MinIO, s3:S3, oss:阿里OSS)
     */
    private String storage_type;

    /**
     * 文件大小(字节)
     */
    private Long file_size;

    /**
     * 文件MIME类型
     */
    private String content_type;

    /**
     * 业务目录(如 sms_signature, bpm, common等)
     */
    private String directory;

    /**
     * 文件访问URL(通过token访问: /files/{file_token})
     */
    private String url;

    /**
     * 关联业务ID(可选,关联具体业务记录)
     */
    private String biz_id;

    /**
     * 关联业务类型(可选,标识业务模块)
     */
    private String biz_type;

    /**
     * 是否删除(0:否, 1:是)
     */
    private String is_delete;

    /**
     * 创建时间
     */
    private Timestamp create_time;

    /**
     * 更新时间
     */
    private Timestamp update_time;

    /**
     * 备注
     */
    private String remark;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getFile_token() {
        return file_token;
    }

    public void setFile_token(String file_token) {
        this.file_token = file_token;
    }

    public String getOriginal_name() {
        return original_name;
    }

    public void setOriginal_name(String original_name) {
        this.original_name = original_name;
    }

    public String getFile_name() {
        return file_name;
    }

    public void setFile_name(String file_name) {
        this.file_name = file_name;
    }

    public String getFile_path() {
        return file_path;
    }

    public void setFile_path(String file_path) {
        this.file_path = file_path;
    }

    public String getStorage_type() {
        return storage_type;
    }

    public void setStorage_type(String storage_type) {
        this.storage_type = storage_type;
    }

    public Long getFile_size() {
        return file_size;
    }

    public void setFile_size(Long file_size) {
        this.file_size = file_size;
    }

    public String getContent_type() {
        return content_type;
    }

    public void setContent_type(String content_type) {
        this.content_type = content_type;
    }

    public String getDirectory() {
        return directory;
    }

    public void setDirectory(String directory) {
        this.directory = directory;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getBiz_id() {
        return biz_id;
    }

    public void setBiz_id(String biz_id) {
        this.biz_id = biz_id;
    }

    public String getBiz_type() {
        return biz_type;
    }

    public void setBiz_type(String biz_type) {
        this.biz_type = biz_type;
    }

    public String getIs_delete() {
        return is_delete;
    }

    public void setIs_delete(String is_delete) {
        this.is_delete = is_delete;
    }

    public Timestamp getCreate_time() {
        return create_time;
    }

    public void setCreate_time(Timestamp create_time) {
        this.create_time = create_time;
    }

    public Timestamp getUpdate_time() {
        return update_time;
    }

    public void setUpdate_time(Timestamp update_time) {
        this.update_time = update_time;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
