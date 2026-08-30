package com.zyc.zdh.pushx;

import com.zyc.zdh.pushx.entity.PushxSendResponse;

import java.util.List;
import java.util.Map;

public interface PushxService {

    public PushxSendResponse send(List<String> pushServers, String template_id, String account, String account_type, Map<String, Object> param);

}
