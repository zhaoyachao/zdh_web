package com.zyc.zdh.entity;

/**
 * 推送预算配置（数据存储于Redis，非数据库表）
 * Redis key: push_budget:{product_code}:{push_server}
 */
public class PushBudgetInfo extends BaseProductAuthInfo {

    private String channel_code;
    /**
     * 推送服务(与push_channel的channel_type一致): sms,voice,email,apppush,wechat...
     */
    private String push_server;

    /**
     * 预算条数
     */
    private Integer budget_count;

    /**
     * 创建人
     */
    private String owner;

    /**
     * 更新时间
     */
    private String update_time;

    public String getChannel_code() {
        return channel_code;
    }

    public void setChannel_code(String channel_code) {
        this.channel_code = channel_code;
    }

    public String getPush_server() {
        return push_server;
    }

    public void setPush_server(String push_server) {
        this.push_server = push_server;
    }

    public Integer getBudget_count() {
        return budget_count;
    }

    public void setBudget_count(Integer budget_count) {
        this.budget_count = budget_count;
    }

    public String getOwner() {
        return owner;
    }

    public void setOwner(String owner) {
        this.owner = owner;
    }

    public String getUpdate_time() {
        return update_time;
    }

    public void setUpdate_time(String update_time) {
        this.update_time = update_time;
    }

    @Override
    public String toString() {
        return "PushBudgetInfo{" +
                "product_code='" + getProduct_code() + '\'' +
                ", push_server='" + push_server + '\'' +
                ", budget_count=" + budget_count +
                ", owner='" + owner + '\'' +
                ", update_time='" + update_time + '\'' +
                '}';
    }
}
