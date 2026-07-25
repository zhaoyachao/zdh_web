package com.zyc.zdh.pushx.entity;

/**
 * 短信签名报备请求实体(联麓)
 */
public class SmsSignatureRequest {

    private String channel;

    private String sign;
    /**
     * 签名名称
     */
    private String signature_name;

    /**
     * 签名来源(0:企事业单位全称, 1:工信部备案网站, 2:APP, 3:公众号/小程序, 4:电商平台, 5:商标注册证)
     */
    private String signature_source;

    /**
     * 签名用途(0:自用, 1:他用)
     */
    private String signature_purpose;

    /**
     * 签名编码(删除时需要)
     */
    private String signature_code;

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

    public String getSignature_name() {
        return signature_name;
    }

    public void setSignature_name(String signature_name) {
        this.signature_name = signature_name;
    }

    public String getSignature_source() {
        return signature_source;
    }

    public void setSignature_source(String signature_source) {
        this.signature_source = signature_source;
    }

    public String getSignature_purpose() {
        return signature_purpose;
    }

    public void setSignature_purpose(String signature_purpose) {
        this.signature_purpose = signature_purpose;
    }

    public String getSignature_code() {
        return signature_code;
    }

    public void setSignature_code(String signature_code) {
        this.signature_code = signature_code;
    }

    public String getMaterials() {
        return materials;
    }

    public void setMaterials(String materials) {
        this.materials = materials;
    }
}
