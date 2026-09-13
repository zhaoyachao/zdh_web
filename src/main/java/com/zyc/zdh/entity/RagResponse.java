package com.zyc.zdh.entity;

public class RagResponse {
    private Integer code;
    private String msg;
    private RagData data;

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

    public RagData getData() {
        return data;
    }

    public void setData(RagData data) {
        this.data = data;
    }

    public static class RagData{
        private String query;
        private String answer;

        public String getQuery() {
            return query;
        }
        public void setQuery(String query) {
            this.query = query;
        }

        public String getAnswer() {
            return answer;
        }
        public void setAnswer(String answer) {
            this.answer = answer;
        }
    }
}
