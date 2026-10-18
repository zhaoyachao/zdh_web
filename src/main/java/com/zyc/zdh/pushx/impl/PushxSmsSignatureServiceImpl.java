package com.zyc.zdh.pushx.impl;

import com.zyc.zdh.entity.SmsSignatureInfo;
import com.zyc.zdh.pushx.PushxSmsSignatureService;
import com.zyc.zdh.pushx.entity.SmsSignatureRequest;
import com.zyc.zdh.pushx.entity.SmsSignatureResponse;
import com.zyc.zdh.util.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

/**
 * 短信签名通道商服务实现(联麓)
 */
@Service
public class PushxSmsSignatureServiceImpl implements PushxSmsSignatureService {

    private static final String SIGN_CREATE = "/api/v1/pushx/sms/{channel}/sign/create";
    private static final String SIGN_DELETE = "/api/v1/pushx/sms/{channel}/sign/delete";

    @Override
    public SmsSignatureResponse createSign(String channel, String signatureName, String signatureSource,
                                           String signaturePurpose, String materialsConfig, SmsSignatureInfo info) {
        try {
            SmsSignatureRequest request = new SmsSignatureRequest();
            request.setSource(ConfigUtil.getValue(ConfigUtil.ZDH_PUSHX_SERVICE_SOURCE));
            request.setChannel(channel);

            request.setSignature_name(signatureName);
            request.setSignature_source(signatureSource);
            request.setSignature_purpose(signaturePurpose);
            request.setCompany(info.getCompany());
            request.setLegal_person(info.getLegal_person());
            request.setCredit_code(info.getCredit_code());
            request.setCredit_username(info.getCredit_username());
            request.setId_card(info.getId_card());
            request.setPhone(info.getPhone());

            // 解析材料配置JSON
            if (StringUtils.isNotEmpty(materialsConfig)) {
                request.setMaterials(materialsConfig);
            }

            String sign = SignUtil.generatSign(JsonUtil.toJavaMap(JsonUtil.formatJsonString(request)),
                    ConfigUtil.getValue(ConfigUtil.ZDH_PUSHX_SERVICE_KEY));
            request.setSign(sign);

            String json = JsonUtil.formatJsonString(request);
            String response = HttpUtil.builder().retryCount(1)
                    .postJSON(ConfigUtil.getValue(ConfigUtil.ZDH_PUSHX_BASE_URL) + SIGN_CREATE.replaceAll("\\{channel}", channel), json);

            LogUtil.info(this.getClass(), "pushx sms sign create response: {}", response);
            return JsonUtil.toJavaBean(response, SmsSignatureResponse.class);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), "创建签名异常", e);
        }
        return null;
    }

    @Override
    public SmsSignatureResponse deleteSign(String channel, String signatureCode) {
        try {
            if (StringUtils.isEmpty(signatureCode)) {
                throw new Exception("签名编码不能为空");
            }

            SmsSignatureRequest request = new SmsSignatureRequest();
            request.setSource(ConfigUtil.getValue(ConfigUtil.ZDH_PUSHX_SERVICE_SOURCE));
            request.setChannel(channel);
            request.setSignature_code(signatureCode);

            String sign = SignUtil.generatSign(JsonUtil.toJavaMap(JsonUtil.formatJsonString(request)),
                    ConfigUtil.getValue(ConfigUtil.ZDH_PUSHX_SERVICE_KEY));
            request.setSign(sign);

            String json = JsonUtil.formatJsonString(request);
            String response = HttpUtil.builder().retryCount(1)
                    .postJSON(ConfigUtil.getValue(ConfigUtil.ZDH_PUSHX_BASE_URL) + SIGN_DELETE.replaceAll("\\{channel}", channel), json);

            LogUtil.info(this.getClass(), "pushx sms sign delete response: {}", response);
            return JsonUtil.toJavaBean(response, SmsSignatureResponse.class);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), "删除签名异常", e);
        }
        return null;
    }
}
