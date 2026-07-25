package com.zyc.zdh.pushx.entity;

/**
 * 短信签名通道商响应(联麓)
 */
public class SmsSignatureResponse extends PushxBaseResponse {

    /**
     * 签名编码(通道商返回的签名标识,创建成功后返回)
     */
    private String signature_code;

    public String getSignature_code() {
        return signature_code;
    }

    public void setSignature_code(String signature_code) {
        this.signature_code = signature_code;
    }
}
