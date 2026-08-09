package com.zyc.zdh.entity;

import javax.persistence.Id;
import javax.persistence.Table;
import java.sql.Timestamp;

/**
 * 场景推送配置实体
 */
@Table(name = "push_scene_info")
public class PushSceneInfo extends BaseProductAuthInfo {

    @Id
    private String id;

    /**
     * 场景编码(唯一标识)
     */
    private String scene_code;

    /**
     * 场景名称
     */
    private String scene_name;

    /**
     * 场景类型(file_push=文件推送)
     */
    private String scene_type;

    /**
     * 场景描述
     */
    private String description;

    /**
     * 场景配置(JSON格式)
     * 文件推送场景包含: file_token, file_url, cron_expression, template_code, template_params 等
     */
    private String scene_config;

    /**
     * 场景状态(0=草稿,1=启用,2=停用)
     */
    private String status;

    /**
     * 拥有者
     */
    private String owner;

    /**
     * 创建时间
     */
    private Timestamp create_time;

    /**
     * 更新时间
     */
    private Timestamp update_time;

    /**
     * 下次执行时间
     */
    private Timestamp next_execute_time;

    /**
     * 是否删除,0:未删除,1:删除
     */
    private String is_delete;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getScene_code() {
        return scene_code;
    }

    public void setScene_code(String scene_code) {
        this.scene_code = scene_code;
    }

    public String getScene_name() {
        return scene_name;
    }

    public void setScene_name(String scene_name) {
        this.scene_name = scene_name;
    }

    public String getScene_type() {
        return scene_type;
    }

    public void setScene_type(String scene_type) {
        this.scene_type = scene_type;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getScene_config() {
        return scene_config;
    }

    public void setScene_config(String scene_config) {
        this.scene_config = scene_config;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getOwner() {
        return owner;
    }

    public void setOwner(String owner) {
        this.owner = owner;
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

    public String getIs_delete() {
        return is_delete;
    }

    public void setIs_delete(String is_delete) {
        this.is_delete = is_delete;
    }

    public Timestamp getNext_execute_time() {
        return next_execute_time;
    }

    public void setNext_execute_time(Timestamp next_execute_time) {
        this.next_execute_time = next_execute_time;
    }
}
