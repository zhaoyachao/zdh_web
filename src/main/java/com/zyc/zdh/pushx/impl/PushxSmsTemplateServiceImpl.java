package com.zyc.zdh.pushx.impl;

import com.zyc.zdh.pushx.PushxSmsTemplateService;
import com.zyc.zdh.pushx.entity.SmsTemplateRequest;
import com.zyc.zdh.pushx.entity.SmsTemplateResponse;
import com.zyc.zdh.util.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

/**
 * 短信签名通道商服务实现(联麓)
 */
@Service
public class PushxSmsTemplateServiceImpl implements PushxSmsTemplateService {

    private static final String SIGN_CREATE = "/api/v1/pushx/sms/{channel}/template/create";
    private static final String SIGN_DELETE = "/api/v1/pushx/sms/{channel}/template/delete";

    @Override
    public SmsTemplateResponse createTemplate(String channel, String signatureCode,String templateName, String templateContent,
                                           String meterials) {
        try {
            SmsTemplateRequest request = new SmsTemplateRequest();
            request.setSource(ConfigUtil.getValue(ConfigUtil.ZDH_PUSHX_SERVICE_SOURCE));
            request.setChannel(channel);

            request.setSignature_code(signatureCode);
            request.setTemplate_name(templateName);
            request.setTemplate_content(templateContent);
            request.setMaterials(meterials);

            String sign = SignUtil.generatSign(JsonUtil.toJavaMap(JsonUtil.formatJsonString(request)),
                    ConfigUtil.getValue(ConfigUtil.ZDH_PUSHX_SERVICE_KEY));
            request.setSign(sign);

            String json = JsonUtil.formatJsonString(request);
            String response = HttpUtil.builder().retryCount(1)
                    .postJSON(ConfigUtil.getValue(ConfigUtil.ZDH_PUSHX_BASE_URL) + SIGN_CREATE.replaceAll("\\{channel}", channel), json);

            LogUtil.info(this.getClass(), "pushx sms sign create response: {}", response);
            return JsonUtil.toJavaBean(response, SmsTemplateResponse.class);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), "创建签名异常", e);
        }
        return null;
    }

    @Override
    public SmsTemplateResponse deleteTemplate(String channel, String templateCode) {
        try {
            if (StringUtils.isEmpty(templateCode)) {
                throw new Exception("模版编码不能为空");
            }

            SmsTemplateRequest request = new SmsTemplateRequest();
            request.setSource(ConfigUtil.getValue(ConfigUtil.ZDH_PUSHX_SERVICE_SOURCE));
            request.setChannel(channel);
            request.setTemplate_code(templateCode);

            String sign = SignUtil.generatSign(JsonUtil.toJavaMap(JsonUtil.formatJsonString(request)),
                    ConfigUtil.getValue(ConfigUtil.ZDH_PUSHX_SERVICE_KEY));
            request.setSign(sign);

            String json = JsonUtil.formatJsonString(request);
            String response = HttpUtil.builder().retryCount(1)
                    .postJSON(ConfigUtil.getValue(ConfigUtil.ZDH_PUSHX_BASE_URL) + SIGN_DELETE.replaceAll("\\{channel}", channel), json);

            LogUtil.info(this.getClass(), "pushx sms sign delete response: {}", response);
            return JsonUtil.toJavaBean(response, SmsTemplateResponse.class);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), "删除签名异常", e);
        }
        return null;
    }
}
