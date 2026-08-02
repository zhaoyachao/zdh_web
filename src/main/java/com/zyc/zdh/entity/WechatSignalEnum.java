package com.zyc.zdh.entity;

import javax.persistence.Id;
import javax.persistence.Table;
import java.sql.Timestamp;

@Table(name = "wechat_signal_enum")
public class WechatSignalEnum extends BaseWechatChannelAuthInfo{
    /**
     * 主键ID
     */
    @Id
    private String id;

    /**
     * 产品code
     */
    private String product_code;

    /**
     * 服务号
     */
    private String wechat_channel;

    /**
     * 信令code
     */
    private String signal_code;

    /**
     * 信令名称
     */
    private String signal_name;

    /**
     * 负责人/Owner
     */
    private String owner;

    /**
     * 信令说明
     */
    private String signal_desc;

    /**
     * 删除标志:0-未删除,1-已删除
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

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getProduct_code() {
        return product_code;
    }

    public void setProduct_code(String product_code) {
        this.product_code = product_code;
    }

    @Override
    public String getWechat_channel() {
        return wechat_channel;
    }

    @Override
    public void setWechat_channel(String wechat_channel) {
        this.wechat_channel = wechat_channel;
    }

    public String getSignal_code() {
        return signal_code;
    }

    public void setSignal_code(String signal_code) {
        this.signal_code = signal_code;
    }

    public String getSignal_name() {
        return signal_name;
    }

    public void setSignal_name(String signal_name) {
        this.signal_name = signal_name;
    }

    public String getOwner() {
        return owner;
    }

    public void setOwner(String owner) {
        this.owner = owner;
    }

    public String getSignal_desc() {
        return signal_desc;
    }

    public void setSignal_desc(String signal_desc) {
        this.signal_desc = signal_desc;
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
}
