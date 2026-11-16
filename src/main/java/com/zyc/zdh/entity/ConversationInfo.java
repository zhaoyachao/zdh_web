package com.zyc.zdh.entity;

import javax.persistence.Id;
import javax.persistence.Table;
import java.sql.Timestamp;

/**
 * 云控制台对话信息实体
 * 一条对话(会话)对应左侧边栏的一项历史记录
 */
@Table(name = "cloud_conversation_info")
public class ConversationInfo {

    @Id
    private String id;

    /**
     * 对话标题(取首条用户问题前缀)
     */
    private String title;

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

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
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
