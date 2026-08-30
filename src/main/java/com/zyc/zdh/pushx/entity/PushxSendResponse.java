package com.zyc.zdh.pushx.entity;

public class PushxSendResponse {
    private Integer code;
    private String msg;
    private PushxData data;
    private Object third_party_code;
    private String third_party_message;

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public PushxData getData() {
        return data;
    }

    public void setData(PushxData data) {
        this.data = data;
    }

    public boolean isSuccess(){
        return this.code == 0;
    }

    public Object getThird_party_code() {
        return third_party_code;
    }

    public void setThird_party_code(Object third_party_code) {
        this.third_party_code = third_party_code;
    }

    public String getThird_party_message() {
        return third_party_message;
    }

    public void setThird_party_message(String third_party_message) {
        this.third_party_message = third_party_message;
    }

    public static class PushxData{
        /**
         * 当前平台生成的唯一请求id
         * request_id理论上应该带给下游通道商,用于数据流程唯一标识
         */
        private Long request_id;

        /**
         * 状态码
         * 0成功,其他失败
         */
        private Integer code=0;

        private String msg="ok";

        private Object data;

        public Long getRequest_id() {
            return request_id;
        }

        public void setRequest_id(Long request_id) {
            this.request_id = request_id;
        }

        public Integer getCode() {
            return code;
        }

        public void setCode(Integer code) {
            this.code = code;
        }

        public String getMsg() {
            return msg;
        }

        public void setMsg(String msg) {
            this.msg = msg;
        }

        public Object getData() {
            return data;
        }

        public void setData(Object data) {
            this.data = data;
        }
    }
}
