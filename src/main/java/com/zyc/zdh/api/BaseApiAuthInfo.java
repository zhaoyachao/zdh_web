package com.zyc.zdh.api;

/**
 * api模式鉴权信息
 */
public class BaseApiAuthInfo {

    private String token;
    /**
     * 产品编码
     */
    private String product_code;
    /**
     * ak
     */
    private String ak;
    /**
     * sign = md5(product_code+ak+sk(管理员发送)+request_time)
     */
    private String sign;
    /**
     * 请求时间戳 秒级时间戳
     */
    private String request_time;

    public String getToken(){
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getProduct_code() {
        return product_code;
    }

    public void setProduct_code(String product_code) {
        this.product_code = product_code;
    }

    public String getAk() {
        return ak;
    }

    public void setAk(String ak) {
        this.ak = ak;
    }

    public String getSign() {
        return sign;
    }

    public void setSign(String sign) {
        this.sign = sign;
    }

    public String getRequest_time() {
        return request_time;
    }

    public void setRequest_time(String request_time) {
        this.request_time = request_time;
    }
}
