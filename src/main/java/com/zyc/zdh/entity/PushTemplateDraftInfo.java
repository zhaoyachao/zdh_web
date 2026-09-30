package com.zyc.zdh.entity;

import com.zyc.zdh.util.JsonUtil;
import org.apache.commons.lang3.StringUtils;

import javax.persistence.*;
import java.sql.Timestamp;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 推送模板草稿表
 * 编辑已生效模板时，内容保存到草稿表，审批通过后再覆盖到正式表
 */
@Table(name = "push_template_draft_info")
public class PushTemplateDraftInfo extends BaseProductAndDimGroupAuthInfo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private String id;

    /**
     * 关联正式表的记录id
     */
    private String source_id;

    /**
     * 模板名称
     */
    private String template_name;

    /**
     * 模板Id
     */
    private String template_id;

    /**
     * 消息类型,1:营销,2:通知,3:验证码,4:告警,5:其他
     */
    private String push_msg_type;

    /**
     * 推送服务,sms,email
     */
    private String push_server;

    /**
     * 草稿状态,0:编辑,2:审批中,3:审批失败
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
     * 更新说明
     */
    private String update_context;

    /**
     * 是否删除,0:未删除,1:删除
     */
    private String is_delete;

    /**
     * 产品code
     */
    private String product_code;

    /**
     * 用户组
     */
    private String dim_group;

    /**
     * 推送配置,json结构
     */
    private String config;

    /**
     * 审批流id
     */
    private String flow_id;

    /**
     * 通道侧模版配置,map结构, key为通道code,value为通道侧模版id
     */
    private String template_config;

    private String token;

    @Transient
    private Map<String,Object> configMap;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getSource_id() {
        return source_id;
    }

    public void setSource_id(String source_id) {
        this.source_id = source_id;
    }

    public String getTemplate_name() {
        return template_name;
    }

    public void setTemplate_name(String template_name) {
        this.template_name = template_name;
    }

    public String getTemplate_id() {
        return template_id;
    }

    public void setTemplate_id(String template_id) {
        this.template_id = template_id;
    }

    public String getPush_msg_type() {
        return push_msg_type;
    }

    public void setPush_msg_type(String push_msg_type) {
        this.push_msg_type = push_msg_type;
    }

    public String getPush_server() {
        return push_server;
    }

    public void setPush_server(String push_server) {
        this.push_server = push_server;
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

    public String getUpdate_context() {
        return update_context;
    }

    public void setUpdate_context(String update_context) {
        this.update_context = update_context;
    }

    public String getIs_delete() {
        return is_delete;
    }

    public void setIs_delete(String is_delete) {
        this.is_delete = is_delete;
    }

    @Override
    public String getProduct_code() {
        return product_code;
    }

    @Override
    public void setProduct_code(String product_code) {
        this.product_code = product_code;
    }

    @Override
    public String getDim_group() {
        return dim_group;
    }

    @Override
    public void setDim_group(String dim_group) {
        this.dim_group = dim_group;
    }

    public String getConfig() {
        return config;
    }

    public void setConfig(String config) {
        this.config = config;
    }

    public String getFlow_id() {
        return flow_id;
    }

    public void setFlow_id(String flow_id) {
        this.flow_id = flow_id;
    }

    public String getTemplate_config() {
        return template_config;
    }

    public void setTemplate_config(String template_config) {
        this.template_config = template_config;
    }

    public Map<String, Object> getConfigMap(){
        if(StringUtils.isEmpty(config)){
            return new LinkedHashMap<String, Object>();
        }
        return JsonUtil.toJavaMap(config);
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }
}
