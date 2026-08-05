package com.zyc.zdh.entity;

import javax.persistence.Id;
import javax.persistence.Table;
import java.sql.Timestamp;
import java.util.List;

@Table(name = "push_channel_pool_info")
public class PushChannelPoolInfo {
    @Id
    private String id;

    /**
     * 池code
     */
    private String pool_code;

    /**
     * 池名称
     */
    private String pool_name;

    /**
     * 拥有者
     */
    private String owner;

    /**
     * 创建时间
     */
    private Timestamp create_time;

    /**
     * 更新时间
     */
    private Timestamp update_time;

    /**
     * 是否删除,0:未删除,1:删除
     */
    private String is_delete;

    /**
     * 产品code
     */
    private String product_code;

    /**
     * 用户组
     */
    private String dim_group;

    /**
     * 池配置
     */
    private String pool_config;

    /**
     * @return id
     */
    public String getId() {
        return id;
    }

    /**
     * @param id
     */
    public void setId(String id) {
        this.id = id;
    }

    /**
     * 获取池code
     *
     * @return pool_code - 池code
     */
    public String getPool_code() {
        return pool_code;
    }

    /**
     * 设置池code
     *
     * @param pool_code 池code
     */
    public void setPool_code(String pool_code) {
        this.pool_code = pool_code;
    }

    /**
     * 获取池名称
     *
     * @return pool_name - 池名称
     */
    public String getPool_name() {
        return pool_name;
    }

    /**
     * 设置池名称
     *
     * @param pool_name 池名称
     */
    public void setPool_name(String pool_name) {
        this.pool_name = pool_name;
    }

    /**
     * 获取拥有者
     *
     * @return owner - 拥有者
     */
    public String getOwner() {
        return owner;
    }

    /**
     * 设置拥有者
     *
     * @param owner 拥有者
     */
    public void setOwner(String owner) {
        this.owner = owner;
    }

    /**
     * 获取创建时间
     *
     * @return create_time - 创建时间
     */
    public Timestamp getCreate_time() {
        return create_time;
    }

    /**
     * 设置创建时间
     *
     * @param create_time 创建时间
     */
    public void setCreate_time(Timestamp create_time) {
        this.create_time = create_time;
    }

    /**
     * 获取更新时间
     *
     * @return update_time - 更新时间
     */
    public Timestamp getUpdate_time() {
        return update_time;
    }

    /**
     * 设置更新时间
     *
     * @param update_time 更新时间
     */
    public void setUpdate_time(Timestamp update_time) {
        this.update_time = update_time;
    }

    /**
     * 获取是否删除,0:未删除,1:删除
     *
     * @return is_delete - 是否删除,0:未删除,1:删除
     */
    public String getIs_delete() {
        return is_delete;
    }

    /**
     * 设置是否删除,0:未删除,1:删除
     *
     * @param is_delete 是否删除,0:未删除,1:删除
     */
    public void setIs_delete(String is_delete) {
        this.is_delete = is_delete;
    }

    /**
     * 获取产品code
     *
     * @return product_code - 产品code
     */
    public String getProduct_code() {
        return product_code;
    }

    /**
     * 设置产品code
     *
     * @param product_code 产品code
     */
    public void setProduct_code(String product_code) {
        this.product_code = product_code;
    }

    /**
     * 获取用户组
     *
     * @return dim_group - 用户组
     */
    public String getDim_group() {
        return dim_group;
    }

    /**
     * 设置用户组
     *
     * @param dim_group 用户组
     */
    public void setDim_group(String dim_group) {
        this.dim_group = dim_group;
    }

    /**
     * 获取池配置
     *
     * @return pool_config - 池配置
     */
    public String getPool_config() {
        return pool_config;
    }

    /**
     * 设置池配置
     *
     * @param pool_config 池配置
     */
    public void setPool_config(String pool_config) {
        this.pool_config = pool_config;
    }


    public static class PoolConfig{
        private List<String> sms_config;
        private List<String> voice_config;
        private List<String> email_config;
        private List<String> app_config;
        private List<String> miniprogramwechat_config;
        private List<String> miniprogrambaidu_config;
        private List<String> miniprogramdouyin_config;
        private List<String> wechatofficialaccount_config;
        private List<String> feishurobot_config;
        private List<String> feishu_config;
        private List<String> webhook_config;
        private String params;

        public List<String> getSms_config() {
            return sms_config;
        }

        public void setSms_config(List<String> sms_config) {
            this.sms_config = sms_config;
        }

        public List<String> getVoice_config() {
            return voice_config;
        }

        public void setVoice_config(List<String> voice_config) {
            this.voice_config = voice_config;
        }

        public List<String> getEmail_config() {
            return email_config;
        }

        public void setEmail_config(List<String> email_config) {
            this.email_config = email_config;
        }

        public List<String> getApp_config() {
            return app_config;
        }

        public void setApp_config(List<String> app_config) {
            this.app_config = app_config;
        }

        public List<String> getMiniprogramwechat_config() {
            return miniprogramwechat_config;
        }

        public void setMiniprogramwechat_config(List<String> miniprogramwechat_config) {
            this.miniprogramwechat_config = miniprogramwechat_config;
        }

        public List<String> getMiniprogrambaidu_config() {
            return miniprogrambaidu_config;
        }

        public void setMiniprogrambaidu_config(List<String> miniprogrambaidu_config) {
            this.miniprogrambaidu_config = miniprogrambaidu_config;
        }

        public List<String> getMiniprogramdouyin_config() {
            return miniprogramdouyin_config;
        }

        public void setMiniprogramdouyin_config(List<String> miniprogramdouyin_config) {
            this.miniprogramdouyin_config = miniprogramdouyin_config;
        }

        public List<String> getWechatofficialaccount_config() {
            return wechatofficialaccount_config;
        }

        public void setWechatofficialaccount_config(List<String> wechatofficialaccount_config) {
            this.wechatofficialaccount_config = wechatofficialaccount_config;
        }

        public List<String> getFeishurobot_config() {
            return feishurobot_config;
        }

        public void setFeishurobot_config(List<String> feishurobot_config) {
            this.feishurobot_config = feishurobot_config;
        }

        public List<String> getFeishu_config() {
            return feishu_config;
        }

        public void setFeishu_config(List<String> feishu_config) {
            this.feishu_config = feishu_config;
        }

        public List<String> getWebhook_config() {
            return webhook_config;
        }

        public void setWebhook_config(List<String> webhook_config) {
            this.webhook_config = webhook_config;
        }

        public String getParams() {
            return params;
        }

        public void setParams(String params) {
            this.params = params;
        }
    }


}