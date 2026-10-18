package com.zyc.zdh.pushx.entity;

/**
 * 短信签名报备请求实体(联麓)
 */
public class SmsSignatureRequest extends PushxBaseRequest{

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

    /**
     * 公司名称
     */
    private String company;

    /**
     * 法人姓名
     */
    private String legal_person;

    /**
     * 信用代码
     */
    private String credit_code;

    /**
     * 经办人姓名
     */
    private String credit_username;

    /**
     * 经办人身份证号码
     */
    private String id_card;

    /**
     * 经办人手机号
     */
    private String phone;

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

    public String getCompany() {
        return company;
    }

    public void setCompany(String company) {
        this.company = company;
    }

    public String getLegal_person() {
        return legal_person;
    }

    public void setLegal_person(String legal_person) {
        this.legal_person = legal_person;
    }

    public String getCredit_code() {
        return credit_code;
    }

    public void setCredit_code(String credit_code) {
        this.credit_code = credit_code;
    }

    public String getCredit_username() {
        return credit_username;
    }

    public void setCredit_username(String credit_username) {
        this.credit_username = credit_username;
    }

    public String getId_card() {
        return id_card;
    }

    public void setId_card(String id_card) {
        this.id_card = id_card;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
}
