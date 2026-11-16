package com.zyc.zdh.entity;

import javax.persistence.Id;
import javax.persistence.Table;
import java.sql.Timestamp;

/**
 * 云控制台对话消息实体
 * 一条对话下的单条消息(用户提问或助手回答)
 */
@Table(name = "cloud_conversation_message")
public class ConversationMessageInfo {

    @Id
    private String id;

    /**
     * 所属对话id(cloud_conversation_info.id)
     */
    private String conv_id;

    /**
     * 消息角色(user:用户提问, assistant:助手回答)
     */
    private String role;

    /**
     * 消息内容(文本)
     */
    private String content;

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

    public String getConv_id() {
        return conv_id;
    }

    public void setConv_id(String conv_id) {
        this.conv_id = conv_id;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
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
