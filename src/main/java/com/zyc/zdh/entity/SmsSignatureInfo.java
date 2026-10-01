package com.zyc.zdh.entity;

import com.fasterxml.jackson.core.type.TypeReference;
import com.zyc.zdh.util.JsonUtil;
import org.apache.commons.lang3.StringUtils;

import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Transient;
import java.sql.Timestamp;
import java.util.HashMap;
import java.util.Map;

/**
 * 短信签名信息实体
 */
@Table(name = "sms_signature_info")
public class SmsSignatureInfo extends BaseProductAndDimGroupAuthInfo {

    @Id
    private String id;

    /**
     * 签名名称
     */
    private String signature_name;

    /**
     * 签名编码
     */
    private String signature_code;

    /**
     * 签名来源(0:企事业单位全称, 1:工信部备案网站, 2:APP, 3:公众号/小程序, 4:电商平台, 5:商标注册证)
     */
    private String signature_source;

    /**
     * 签名用途(0:自用, 1:他用)
     */
    private String signature_purpose;

    /**
     * 关联通道code,多个逗号分隔
     */
    private String channel_codes;

    /**
     * 报备状态(0:待报备, 1:报备中, 2:报备通过, 3:报备失败)
     */
    private String report_status;

    /**
     * 报备渠道商
     */
    private String report_channel_server;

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


    /**
     * 报备返回信息（存储通道报备明细JSON: {"通道代码":{"msg":"报备信息","sign_code":"签名code","status":"pending|reporting|pass|reject"}}）
     */
    private String report_msg;

    /**
     * 通道报备明细（非数据库字段，由report_msg的JSON惰性转换而来）
     */
    @Transient
    private Map<String, ReportDetail> report_msg_map;

    /**
     * 通道报备明细内部类，对应report_msg中每个通道的value结构
     */
    public static class ReportDetail {

        /**
         * 报备返回信息
         */
        private String msg;

        /**
         * 签名code
         */
        private String sign_code;

        /**
         * 报备状态(success:报备成功, auditing:报备中, pass:通过, reject:驳回)
         */
        private String status;

        public String getMsg() {
            return msg;
        }

        public void setMsg(String msg) {
            this.msg = msg;
        }

        public String getSign_code() {
            return sign_code;
        }

        public void setSign_code(String sign_code) {
            this.sign_code = sign_code;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }
    }

    /**
     * 报备时间
     */
    private Timestamp report_time;

    /**
     * 签名状态(0:编辑, 1:启用, 2:禁用)
     */
    private String status;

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
     * 用户组
     */
    private String dim_group;

    /**
     * 报备材料配置,json结构
     * 包含: 营业执照、授权委托书、签名归属证明等材料的配置
     * 格式: [{"material_type":"business_license","material_name":"营业执照","required":true,"file_url":""},...]
     */
    private String materials_config;

    /**
     * 备注
     */
    private String remark;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getSignature_name() {
        return signature_name;
    }

    public void setSignature_name(String signature_name) {
        this.signature_name = signature_name;
    }

    public String getSignature_code() {
        return signature_code;
    }

    public void setSignature_code(String signature_code) {
        this.signature_code = signature_code;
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

    public String getChannel_codes() {
        return channel_codes;
    }

    public void setChannel_codes(String channel_codes) {
        this.channel_codes = channel_codes;
    }

    public String getReport_status() {
        return report_status;
    }

    public void setReport_status(String report_status) {
        this.report_status = report_status;
    }

    public String getReport_channel_server() {
        return report_channel_server;
    }

    public void setReport_channel_server(String report_channel_server) {
        this.report_channel_server = report_channel_server;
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

    public String getReport_msg() {
        return report_msg;
    }

    public void setReport_msg(String report_msg) {
        this.report_msg = report_msg;
    }

    public Map<String, ReportDetail> getReport_msg_map() {
        if (report_msg_map == null && !StringUtils.isEmpty(report_msg)) {
            try {
                report_msg_map = JsonUtil.toJavaObj(report_msg, new TypeReference<Map<String, ReportDetail>>() {
                });
            } catch (Exception e) {
                report_msg_map = null;
            }
        }
        if (report_msg_map == null) {
            report_msg_map = new HashMap<>();
        }
        return report_msg_map;
    }

    public void setReport_msg_map(Map<String, ReportDetail> report_msg_map) {
        this.report_msg_map = report_msg_map;
    }

    public Timestamp getReport_time() {
        return report_time;
    }

    public void setReport_time(Timestamp report_time) {
        this.report_time = report_time;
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

    @Override
    public String getDim_group() {
        return dim_group;
    }

    @Override
    public void setDim_group(String dim_group) {
        this.dim_group = dim_group;
    }

    public String getMaterials_config() {
        return materials_config;
    }

    public void setMaterials_config(String materials_config) {
        this.materials_config = materials_config;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
