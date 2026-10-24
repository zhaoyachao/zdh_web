package com.zyc.zdh.entity;

import javax.persistence.Id;
import javax.persistence.Table;
import java.sql.Timestamp;
import java.util.Date;

@Table(name = "push_scene_exec_log")
public class PushSceneExecLog extends BaseProductAuthInfo{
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
     * 场景状态(0=创建任务,1=执行中,2=执行完成,3=执行失败,4=暂停)
     */
    private String status;

    /**
     * 拥有者
     */
    private String owner;

    /**
     * 产品code
     */
    private String product_code;

    /**
     * 是否删除(0:否,1:是)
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
     * 执行时间
     */
    private Date execute_time;

    /**
     * 场景配置JSON(文件推送包含file_token,cron_expression,template_code,template_params等)
     */
    private String scene_config;

    /**
     * @return id
     */
    public String getId() {
        return id;
    }

    /**
     * @param id
     */
    public void setId(String id) {
        this.id = id;
    }

    /**
     * 获取场景编码(唯一标识)
     *
     * @return scene_code - 场景编码(唯一标识)
     */
    public String getScene_code() {
        return scene_code;
    }

    /**
     * 设置场景编码(唯一标识)
     *
     * @param scene_code 场景编码(唯一标识)
     */
    public void setScene_code(String scene_code) {
        this.scene_code = scene_code;
    }

    /**
     * 获取场景名称
     *
     * @return scene_name - 场景名称
     */
    public String getScene_name() {
        return scene_name;
    }

    /**
     * 设置场景名称
     *
     * @param scene_name 场景名称
     */
    public void setScene_name(String scene_name) {
        this.scene_name = scene_name;
    }

    /**
     * 获取场景类型(file_push=文件推送)
     *
     * @return scene_type - 场景类型(file_push=文件推送)
     */
    public String getScene_type() {
        return scene_type;
    }

    /**
     * 设置场景类型(file_push=文件推送)
     *
     * @param scene_type 场景类型(file_push=文件推送)
     */
    public void setScene_type(String scene_type) {
        this.scene_type = scene_type;
    }

    /**
     * 获取场景描述
     *
     * @return description - 场景描述
     */
    public String getDescription() {
        return description;
    }

    /**
     * 设置场景描述
     *
     * @param description 场景描述
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * 获取场景状态(0=创建任务,1=执行中,2=执行完成,3=执行失败,4=暂停)
     *
     * @return status - 场景状态(0=创建任务,1=执行中,2=执行完成,3=执行失败,4=暂停)
     */
    public String getStatus() {
        return status;
    }

    /**
     * 设置场景状态(0=创建任务,1=执行中,2=执行完成,3=执行失败,4=暂停)
     *
     * @param status 场景状态(0=创建任务,1=执行中,2=执行完成,3=执行失败,4=暂停)
     */
    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * 获取拥有者
     *
     * @return owner - 拥有者
     */
    public String getOwner() {
        return owner;
    }

    /**
     * 设置拥有者
     *
     * @param owner 拥有者
     */
    public void setOwner(String owner) {
        this.owner = owner;
    }

    /**
     * 获取产品code
     *
     * @return product_code - 产品code
     */
    public String getProduct_code() {
        return product_code;
    }

    /**
     * 设置产品code
     *
     * @param product_code 产品code
     */
    public void setProduct_code(String product_code) {
        this.product_code = product_code;
    }

    /**
     * 获取是否删除(0:否,1:是)
     *
     * @return is_delete - 是否删除(0:否,1:是)
     */
    public String getIs_delete() {
        return is_delete;
    }

    /**
     * 设置是否删除(0:否,1:是)
     *
     * @param is_delete 是否删除(0:否,1:是)
     */
    public void setIs_delete(String is_delete) {
        this.is_delete = is_delete;
    }

    /**
     * 获取创建时间
     *
     * @return create_time - 创建时间
     */
    public Timestamp getCreate_time() {
        return create_time;
    }

    /**
     * 设置创建时间
     *
     * @param create_time 创建时间
     */
    public void setCreate_time(Timestamp create_time) {
        this.create_time = create_time;
    }

    /**
     * 获取更新时间
     *
     * @return update_time - 更新时间
     */
    public Timestamp getUpdate_time() {
        return update_time;
    }

    /**
     * 设置更新时间
     *
     * @param update_time 更新时间
     */
    public void setUpdate_time(Timestamp update_time) {
        this.update_time = update_time;
    }

    /**
     * 获取执行时间
     *
     * @return execute_time - 执行时间
     */
    public Date getExecute_time() {
        return execute_time;
    }

    /**
     * 设置执行时间
     *
     * @param execute_time 执行时间
     */
    public void setExecute_time(Date execute_time) {
        this.execute_time = execute_time;
    }

    /**
     * 获取场景配置JSON(文件推送包含file_token,cron_expression,template_code,template_params等)
     *
     * @return scene_config - 场景配置JSON(文件推送包含file_token,cron_expression,template_code,template_params等)
     */
    public String getScene_config() {
        return scene_config;
    }

    /**
     * 设置场景配置JSON(文件推送包含file_token,cron_expression,template_code,template_params等)
     *
     * @param scene_config 场景配置JSON(文件推送包含file_token,cron_expression,template_code,template_params等)
     */
    public void setScene_config(String scene_config) {
        this.scene_config = scene_config;
    }
}