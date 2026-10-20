package com.zyc.zdh.entity;

import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import java.sql.Timestamp;

/**
 * BPMN 流程定义实体
 */
@Table
public class BpmDefinitionInfo extends BaseProductAuthInfo {

    @Id
    @Column
    private String id;

    /**
     * 流程名称
     */
    private String name;

    /**
     * 流程编码
     */
    private String code;

    /**
     * 流程分类(approval:审批流程, data:数据流程, business:业务流程)
     */
    private String category;

    /**
     * 流程描述
     */
    private String description;

    /**
     * BPMN XML 内容
     */
    private String xml_content;

    /**
     * SVG 内容
     */
    private String svg_content;

    /**
     * 版本号
     */
    private Integer version;

    /**
     * 部署状态(0:草稿, 1:已部署, 2:已禁用)
     */
    private String deploy_status;

    /**
     * 拥有者
     */
    private String owner;

    /**
     * 是否删除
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
     * 产品code
     */
    private String product_code;

    /**
     * 审批事件编码(兼容现有审批流,部署时写入 approval_event_info.event_code)
     */
    private String event_code;

    /**
     * 回调接口(兼容现有审批流,部署时写入 approval_event_info.call_back)
     */
    private String callback_url;

    /**
     * 跳过审批的账号,多个逗号分隔(兼容现有审批流,部署时写入 approval_event_info.skip_account)
     */
    private String skip_account;

    /**
     * 审批流对应用户组,多个逗号分隔
     */
    private String user_group_codes;

    /**
     * 流程参数配置(JSON格式,定义上游传递的参数)
     * 格式: [{"name":"amount","type":"number","label":"金额","required":true,"default_value":"0","remark":"审批金额"}]
     */
    private String params_config;

    /**
     * 移动端表单配置,json数组
     * 格式: [{"name":"order_no","cn_name":"订单编号","type":"text|textarea|number|date|select","required":true,"options":"A,B,C"}]
     */
    private String mobile_form_config;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getXml_content() {
        return xml_content;
    }

    public void setXml_content(String xml_content) {
        this.xml_content = xml_content;
    }

    public String getSvg_content() {
        return svg_content;
    }

    public void setSvg_content(String svg_content) {
        this.svg_content = svg_content;
    }

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }

    public String getDeploy_status() {
        return deploy_status;
    }

    public void setDeploy_status(String deploy_status) {
        this.deploy_status = deploy_status;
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

    @Override
    public String getProduct_code() {
        return product_code;
    }

    @Override
    public void setProduct_code(String product_code) {
        this.product_code = product_code;
    }

    public String getEvent_code() {
        return event_code;
    }

    public void setEvent_code(String event_code) {
        this.event_code = event_code;
    }

    public String getCallback_url() {
        return callback_url;
    }

    public void setCallback_url(String callback_url) {
        this.callback_url = callback_url;
    }

    public String getSkip_account() {
        return skip_account;
    }

    public void setSkip_account(String skip_account) {
        this.skip_account = skip_account;
    }

    public String getUser_group_codes() {
        return user_group_codes;
    }

    public void setUser_group_codes(String user_group_codes) {
        this.user_group_codes = user_group_codes;
    }

    public String getParams_config() {
        return params_config;
    }

    public void setParams_config(String params_config) {
        this.params_config = params_config;
    }

    public String getMobile_form_config() {
        return mobile_form_config;
    }

    public void setMobile_form_config(String mobile_form_config) {
        this.mobile_form_config = mobile_form_config;
    }
}
