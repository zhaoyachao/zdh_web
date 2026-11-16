package com.zyc.zdh.entity;

import javax.persistence.Id;
import javax.persistence.Table;
import java.sql.Timestamp;

/**
 * 知识库文件信息实体
 * 文件本体存于通用文件存储(file_storage_info), 本表记录文件与知识库的绑定关系及同步状态
 */
@Table(name = "knowledge_file_info")
public class KnowledgeFileInfo {

    @Id
    private String id;

    /**
     * 所属知识库id(knowledge_base_info.id)
     */
    private String kb_id;

    /**
     * 文件名
     */
    private String file_name;

    /**
     * 通用文件存储令牌(file_storage_info.file_token)
     */
    private String file_token;

    /**
     * 文件大小(字节)
     */
    private Long file_size;

    /**
     * 文件MIME类型
     */
    private String content_type;

    /**
     * 同步到知识库状态(0:未同步, 1:已同步, 2:同步失败)
     */
    private String sync_status;

    /**
     * 最近一次同步结果信息(失败原因等)
     */
    private String sync_msg;

    /**
     * 归属用户
     */
    private String owner;

    /**
     * 是否删除(0:否, 1:是)
     */
    private String is_delete;

    private Timestamp create_time;

    private Timestamp update_time;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getKb_id() {
        return kb_id;
    }

    public void setKb_id(String kb_id) {
        this.kb_id = kb_id;
    }

    public String getFile_name() {
        return file_name;
    }

    public void setFile_name(String file_name) {
        this.file_name = file_name;
    }

    public String getFile_token() {
        return file_token;
    }

    public void setFile_token(String file_token) {
        this.file_token = file_token;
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

    public String getSync_status() {
        return sync_status;
    }

    public void setSync_status(String sync_status) {
        this.sync_status = sync_status;
    }

    public String getSync_msg() {
        return sync_msg;
    }

    public void setSync_msg(String sync_msg) {
        this.sync_msg = sync_msg;
    }

    public String getOwner() {
        return owner;
    }

    public void setOwner(String owner) {
        this.owner = owner;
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
}
