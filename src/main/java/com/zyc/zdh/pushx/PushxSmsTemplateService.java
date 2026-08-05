package com.zyc.zdh.pushx;

import com.zyc.zdh.pushx.entity.SmsTemplateResponse;

/**
 * 短信模版通道商服务接口(联麓)
 */
public interface PushxSmsTemplateService {

    /**
     * 创建模版(提交报备)
     * @param channel 通道标识
     * @param templateName 模版名称
     * @param templateContent 模版内容
     * @param meterials 报备材料JSON
     * @return 通道商响应
     */
    SmsTemplateResponse createTemplate(String channel, String signatureCode, String templateName, String templateContent,
                                       String meterials);

    /**
     * 删除模版
     * @param channel 通道标识
     * @param templateCode 模版编码(通道商返回的签名标识)
     * @return 通道商响应
     */
    SmsTemplateResponse deleteTemplate(String channel, String templateCode);
}
