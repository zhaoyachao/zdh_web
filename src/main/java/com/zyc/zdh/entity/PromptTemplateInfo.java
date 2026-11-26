package com.zyc.zdh.entity;

import com.zyc.zdh.util.Const;

import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import java.sql.Timestamp;

/**
 * Prompt提示词模板信息
 */
@Table
public class PromptTemplateInfo extends BaseProductAuthInfo{

    /**
     * 主键ID
     */
    @Id
    @Column
    private String id;

    /**
     * 提示词编码,唯一
     */
    @Column
    private String prompt_code;

    /**
     * 提示词名称
     */
    private String prompt_name;

    /**
     * 提示词内容
     */
    private String content;

    /**
     * 系统提示词约束,拼接在提示词内容之后的约束条件(输出格式/边界/安全等)
     */
    private String system_constraint;

    /**
     * 场景:intent_route意图路由,slot_extract槽位提取,sub_prompt子提示词,common通用
     */
    private String scene;

    /**
     * 状态,1:启用,0:停用
     */
    private String status;

    /**
     * 版本号
     */
    private Integer version;

    /**
     * 更新说明
     */
    private String update_context;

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
     * 是否删除,0:否,1:删除
     */
    private String is_delete= Const.NOT_DELETE;

    /**
     * 归属产品
     */
    private String product_code;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getPrompt_code() {
        return prompt_code;
    }

    public void setPrompt_code(String prompt_code) {
        this.prompt_code = prompt_code;
    }

    public String getPrompt_name() {
        return prompt_name;
    }

    public void setPrompt_name(String prompt_name) {
        this.prompt_name = prompt_name;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getSystem_constraint() {
        return system_constraint;
    }

    public void setSystem_constraint(String system_constraint) {
        this.system_constraint = system_constraint;
    }

    public String getScene() {
        return scene;
    }

    public void setScene(String scene) {
        this.scene = scene;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }

    public String getUpdate_context() {
        return update_context;
    }

    public void setUpdate_context(String update_context) {
        this.update_context = update_context;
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

    @Override
    public String getProduct_code() {
        return product_code;
    }

    @Override
    public void setProduct_code(String product_code) {
        this.product_code = product_code;
    }
}
