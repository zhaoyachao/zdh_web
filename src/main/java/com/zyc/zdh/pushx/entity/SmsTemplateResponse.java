package com.zyc.zdh.pushx.entity;

/**
 * 短信签名通道商响应(联麓)
 */
public class SmsTemplateResponse extends PushxBaseResponse {

    /**
     * 签名编码(通道商返回的签名标识,创建成功后返回)
     */
    private TemplateResponse data;

    @Override
    public TemplateResponse getData() {
        return data;
    }

    public void setData(TemplateResponse data) {
        this.data = data;
    }

    public static class TemplateResponse {

        /**
         * 模版ID（创建签名时返回）
         */
        private String template_id;

        /**
         * 返回信息
         */
        private String message;

        /**
         * 时间戳
         */
        private Long timestamp;

        /**
         * 状态码，"00"表示成功
         */
        private String status;

        public String getTemplate_id() {
            return template_id;
        }

        public void setTemplate_id(String template_id) {
            this.template_id = template_id;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }

        public Long getTimestamp() {
            return timestamp;
        }

        public void setTimestamp(Long timestamp) {
            this.timestamp = timestamp;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }
    }
}
