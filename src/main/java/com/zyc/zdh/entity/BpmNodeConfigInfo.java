package com.zyc.zdh.entity;

import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import java.sql.Timestamp;

/**
 * BPMN 节点业务配置实体
 */
@Table
public class BpmNodeConfigInfo {

    @Id
    @Column
    private String id;

    /**
     * 关联流程定义ID
     */
    private String definition_id;

    /**
     * BPMN节点ID(如 UserTask_1)
     */
    private String node_id;

    /**
     * 节点类型(bpmn:UserTask, bpmn:ServiceTask, bpmn:ExclusiveGateway 等)
     */
    private String node_type;

    /**
     * 节点名称
     */
    private String node_name;

    /**
     * 审批人/审批组ID,多个逗号分隔
     */
    private String auditor_id;

    /**
     * 审批类型(0:单人审批, 1:多人审批)
     */
    private String audit_type;

    /**
     * 操作按钮配置,逗号分隔(approve,reject,custom)
     */
    private String action_buttons;

    /**
     * 自定义事件标识
     */
    private String custom_event_code;

    /**
     * 审批事件编码(关联 approval_event_info.event_code)
     */
    private String event_code;

    /**
     * 回调接口
     */
    private String callback_url;

    /**
     * 跳过审批的账号,多个逗号分隔
     */
    private String skip_account;

    /**
     * 超时时间(分钟)
     */
    private Integer timeout_minutes;

    /**
     * 扩展配置(JSON格式,用于存储额外业务属性)
     */
    private String ext_config;

    /**
     * 条件表达式(排他网关出边)
     */
    private String condition_expr;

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

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getDefinition_id() {
        return definition_id;
    }

    public void setDefinition_id(String definition_id) {
        this.definition_id = definition_id;
    }

    public String getNode_id() {
        return node_id;
    }

    public void setNode_id(String node_id) {
        this.node_id = node_id;
    }

    public String getNode_type() {
        return node_type;
    }

    public void setNode_type(String node_type) {
        this.node_type = node_type;
    }

    public String getNode_name() {
        return node_name;
    }

    public void setNode_name(String node_name) {
        this.node_name = node_name;
    }

    public String getAuditor_id() {
        return auditor_id;
    }

    public void setAuditor_id(String auditor_id) {
        this.auditor_id = auditor_id;
    }

    public String getAudit_type() {
        return audit_type;
    }

    public void setAudit_type(String audit_type) {
        this.audit_type = audit_type;
    }

    public String getAction_buttons() {
        return action_buttons;
    }

    public void setAction_buttons(String action_buttons) {
        this.action_buttons = action_buttons;
    }

    public String getCustom_event_code() {
        return custom_event_code;
    }

    public void setCustom_event_code(String custom_event_code) {
        this.custom_event_code = custom_event_code;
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

    public Integer getTimeout_minutes() {
        return timeout_minutes;
    }

    public void setTimeout_minutes(Integer timeout_minutes) {
        this.timeout_minutes = timeout_minutes;
    }

    public String getExt_config() {
        return ext_config;
    }

    public void setExt_config(String ext_config) {
        this.ext_config = ext_config;
    }

    public String getCondition_expr() {
        return condition_expr;
    }

    public void setCondition_expr(String condition_expr) {
        this.condition_expr = condition_expr;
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
