package com.zyc.zdh.pushx;

import com.zyc.zdh.pushx.entity.PushxBaseResponse;
import com.zyc.zdh.pushx.entity.PushxSendResponse;

import java.util.List;
import java.util.Map;

public interface PushxService {

    public PushxSendResponse send(List<String> pushServers, String template_id, String account, String account_type, Map<String, Object> param);

    public PushxBaseResponse retrySend(String template_id, String acc, List<String> push_servers, Long start_time, Long end_time, String error_code, String third_code, Long request_id, Long message_id);
}
