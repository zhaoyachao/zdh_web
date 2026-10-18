package com.zyc.zdh.pushx.entity;

/**
 * 推送基础请求实体
 * 做签名验证使用
 */
public class PushxBaseRequest {
    private String source;

    private String sign;

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getSign() {
        return sign;
    }

    public void setSign(String sign) {
        this.sign = sign;
    }
}
