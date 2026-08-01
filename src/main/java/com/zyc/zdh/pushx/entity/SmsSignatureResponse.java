package com.zyc.zdh.pushx.entity;

/**
 * 短信签名通道商响应(联麓)
 */
public class SmsSignatureResponse extends PushxBaseResponse {

    /**
     * 签名编码(通道商返回的签名标识,创建成功后返回)
     */
    private SignatureResponse data;

    @Override
    public SignatureResponse getData() {
        return data;
    }

    public void setData(SignatureResponse data) {
        this.data = data;
    }

    public static class SignatureResponse {

        /**
         * 签名ID（创建签名时返回）
         */
        private String signature_code;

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

        public String getSignature_code() {
            return signature_code;
        }

        public void setSignature_code(String signature_code) {
            this.signature_code = signature_code;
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
