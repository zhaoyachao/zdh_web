package com.zyc.zdh.pushx.entity;

/**
 * 短信模版报备请求实体(联麓)
 */
public class SmsTemplateRequest extends PushxBaseRequest{

    private String channel;

    private String sign;

    /**
     * 模版对应签名编码
     */
    private String signature_code;

    private String template_code;
    /**
     * 签名名称
     */
    private String template_name;

    /**
     * 模版内容
     */
    private String template_content;

    /**
     * 报备材料列表
     */
    private String materials;

    public String getChannel() {
        return channel;
    }

    public void setChannel(String channel) {
        this.channel = channel;
    }

    public String getSign() {
        return sign;
    }

    public void setSign(String sign) {
        this.sign = sign;
    }

    public String getSignature_code() {
        return signature_code;
    }

    public void setSignature_code(String signature_code) {
        this.signature_code = signature_code;
    }

    public String getTemplate_code() {
        return template_code;
    }

    public void setTemplate_code(String template_code) {
        this.template_code = template_code;
    }

    public String getTemplate_name() {
        return template_name;
    }

    public void setTemplate_name(String template_name) {
        this.template_name = template_name;
    }

    public String getTemplate_content() {
        return template_content;
    }

    public void setTemplate_content(String template_content) {
        this.template_content = template_content;
    }

    public String getMaterials() {
        return materials;
    }

    public void setMaterials(String materials) {
        this.materials = materials;
    }
}
