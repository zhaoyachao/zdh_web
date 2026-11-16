package com.zyc.zdh.entity;

import javax.persistence.Id;
import javax.persistence.Table;
import java.sql.Timestamp;

/**
 * 知识库信息实体
 */
@Table(name = "knowledge_base_info")
public class KnowledgeBaseInfo {

    @Id
    private String id;

    /**
     * 知识库名称
     */
    private String kb_name;

    /**
     * 知识库描述
     */
    private String description;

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

    public String getKb_name() {
        return kb_name;
    }

    public void setKb_name(String kb_name) {
        this.kb_name = kb_name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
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
