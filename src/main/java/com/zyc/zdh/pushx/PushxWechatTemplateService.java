package com.zyc.zdh.pushx;

import com.zyc.zdh.pushx.entity.WechatTemplateResponse;


public interface PushxWechatTemplateService {
    public WechatTemplateResponse getWechatTemplate(String channel, String template_id, String template_type) throws Exception ;
    public WechatTemplateResponse getWechatMiniprogramTemplate(String channel, String template_id, String template_type) throws Exception;
    public WechatTemplateResponse getAlipayMiniprogramTemplate(String channel, String template_id, String template_type) throws Exception;
}
