package com.zyc.zdh.pushx.impl;

import com.zyc.zdh.pushx.PushxService;
import com.zyc.zdh.pushx.entity.BasePushTask;
import com.zyc.zdh.pushx.entity.PushxSendResponse;
import com.zyc.zdh.util.*;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class PushxServiceImpl implements PushxService {

    private static final String SEND_URL = "/api/v1/pushx/message/send";
    @Override
    public PushxSendResponse send(List<String> pushServers, String template_id, String account, String account_type, Map<String, Object> param) {
        try{
            BasePushTask basePushTask = new BasePushTask();
            basePushTask.setPush_servers(pushServers);
            basePushTask.setSource(ConfigUtil.getValue(ConfigUtil.ZDH_PUSHX_SERVICE_SOURCE));
            basePushTask.setTemplate_id(template_id);
            basePushTask.setAcc(account);
            basePushTask.setAcc_type(account_type);
            basePushTask.setParam(param);
            basePushTask.setTimestamp(System.currentTimeMillis() / 1000 + "");

            String signKey = ConfigUtil.getValue(ConfigUtil.ZDH_PUSHX_SERVICE_KEY);
            String sign = MD5.getMD5(basePushTask.getTimestamp()+basePushTask.getSource()+signKey);
            basePushTask.setSign(sign);

            String request = JsonUtil.formatJsonString(basePushTask);
            String response = HttpUtil.builder().retryCount(1).postJSON(ConfigUtil.getValue(ConfigUtil.ZDH_PUSHX_BASE_URL) + SEND_URL, request);
            PushxSendResponse pushxSendResponse = JsonUtil.toJavaBean(response, PushxSendResponse.class);
            return pushxSendResponse;

        }catch (Exception e){
            LogUtil.error(this.getClass(), "推送异常: {}", e);
            PushxSendResponse pushxSendResponse = new PushxSendResponse();
            pushxSendResponse.setCode(-1);
            pushxSendResponse.setMsg("推送失败: "+e.getMessage());
            return pushxSendResponse;
        }
    }
}
