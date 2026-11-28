package com.zyc.zdh.pushx.entity;

import java.util.ArrayList;
import java.util.List;

/**
 * 重试请求
 * 至少提供一个筛选条件, 默认重推失败(status=4)的记录
 */
public class RetryRequest {

    private String timestamp;
    private String sign;
    /**
     * 来源
     * 一般指平台名称
     */
    private String source;

    /**
     * 推送服务类型, 可多个, 如sms,email,app
     */
    private List<String> push_servers = new ArrayList<>();

    /**
     * 推送模版id
     */
    private String template_id;

    /**
     * 推送账号
     */
    private String acc;

    /**
     * 发送时间范围-开始, 毫秒时间戳(按request_time过滤)
     */
    private Long start_time;

    /**
     * 发送时间范围-结束, 毫秒时间戳(按request_time过滤)
     */
    private Long end_time;

    /**
     * 任务状态: 1:新建,2:发送中,3:调用成功,4:调用失败
     * 默认4(调用失败)
     */
    private String status;

    /**
     * 业务失败码
     */
    private String error_code;

    /**
     * 第三方失败码
     */
    private String third_code;

    /**
     * 请求id, 当前服务生成的一次会话id
     */
    private Long request_id;

    /**
     * 消息id, 当前服务生成的唯一一条消息id
     */
    private Long message_id;

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public String getSign() {
        return sign;
    }

    public void setSign(String sign) {
        this.sign = sign;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public List<String> getPush_servers() {
        return push_servers;
    }

    public void setPush_servers(List<String> push_servers) {
        this.push_servers = push_servers;
    }

    public String getTemplate_id() {
        return template_id;
    }

    public void setTemplate_id(String template_id) {
        this.template_id = template_id;
    }

    public String getAcc() {
        return acc;
    }

    public void setAcc(String acc) {
        this.acc = acc;
    }

    public Long getStart_time() {
        return start_time;
    }

    public void setStart_time(Long start_time) {
        this.start_time = start_time;
    }

    public Long getEnd_time() {
        return end_time;
    }

    public void setEnd_time(Long end_time) {
        this.end_time = end_time;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getError_code() {
        return error_code;
    }

    public void setError_code(String error_code) {
        this.error_code = error_code;
    }

    public String getThird_code() {
        return third_code;
    }

    public void setThird_code(String third_code) {
        this.third_code = third_code;
    }

    public Long getRequest_id() {
        return request_id;
    }

    public void setRequest_id(Long request_id) {
        this.request_id = request_id;
    }

    public Long getMessage_id() {
        return message_id;
    }

    public void setMessage_id(Long message_id) {
        this.message_id = message_id;
    }
}
