package com.zyc.zdh.entity;

import javax.persistence.Id;
import javax.persistence.Table;
import java.sql.Timestamp;

@Table(name = "wechat_op_task")
public class WechatOpTask extends BaseWechatChannelAuthInfo {
    /**
     * 主键ID
     */
    @Id
    private String id;

    /**
     * 任务名称
     */
    private String task_name;

    /**
     * 产品code
     */
    private String product_code;

    /**
     * 服务号
     */
    private String wechat_channel;

    /**
     * 信令筛选条件（JSON数组格式，如: [{"signal_code":"gender","op":"eq","value":"男"}]）
     */
    private String user_attributes;

    /**
     * 用户标签筛选条件（JSON数组格式，如: [{"tag":"VIP","op":"in","value":"金牌会员"}]）
     */
    private String user_tags;

    /**
     * 推送模板ID
     */
    private String template_id;

    /**
     * 模版参数(JSON)
     */
    private String template_params;

    /**
     * Cron表达式
     */
    private String cron_expression;

    /**
     * 下次执行时间
     */
    private Timestamp next_exec_time;

    /**
     * 任务状态: 0-待执行, 1-执行中, 2-已暂停, 3-已完成
     */
    private String status;

    /**
     * Owner/负责人
     */
    private String owner;

    /**
     * 任务说明
     */
    private String task_desc;

    /**
     * 删除标志:0-未删除,1-已删除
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

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTask_name() { return task_name; }
    public void setTask_name(String task_name) { this.task_name = task_name; }

    public String getProduct_code() { return product_code; }
    public void setProduct_code(String product_code) { this.product_code = product_code; }

    @Override
    public String getWechat_channel() { return wechat_channel; }
    @Override
    public void setWechat_channel(String wechat_channel) { this.wechat_channel = wechat_channel; }

    public String getUser_attributes() { return user_attributes; }
    public void setUser_attributes(String user_attributes) { this.user_attributes = user_attributes; }

    public String getUser_tags() { return user_tags; }
    public void setUser_tags(String user_tags) { this.user_tags = user_tags; }

    public String getTemplate_id() { return template_id; }
    public void setTemplate_id(String template_id) { this.template_id = template_id; }

    public String getTemplate_params() { return template_params; }
    public void setTemplate_params(String template_params) { this.template_params = template_params; }

    public String getCron_expression() { return cron_expression; }
    public void setCron_expression(String cron_expression) { this.cron_expression = cron_expression; }

    public Timestamp getNext_exec_time() { return next_exec_time; }
    public void setNext_exec_time(Timestamp next_exec_time) { this.next_exec_time = next_exec_time; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getOwner() { return owner; }
    public void setOwner(String owner) { this.owner = owner; }

    public String getTask_desc() { return task_desc; }
    public void setTask_desc(String task_desc) { this.task_desc = task_desc; }

    public String getIs_delete() { return is_delete; }
    public void setIs_delete(String is_delete) { this.is_delete = is_delete; }

    public Timestamp getCreate_time() { return create_time; }
    public void setCreate_time(Timestamp create_time) { this.create_time = create_time; }

    public Timestamp getUpdate_time() { return update_time; }
    public void setUpdate_time(Timestamp update_time) { this.update_time = update_time; }
}
