package com.zyc.zdh.pushx.impl;

import com.zyc.zdh.pushx.PushxKnowledgeService;
import com.zyc.zdh.pushx.entity.KnowledgeFileRequest;
import com.zyc.zdh.pushx.entity.PushxBaseResponse;
import com.zyc.zdh.util.*;
import org.springframework.stereotype.Service;

@Service
public class PushxKnowledgeServiceImpl implements PushxKnowledgeService {

    private static final String KNOWLEDGE_FILE_UPLOAD = "/api/v1/pushx/rag/file/upload";
    private static final String KNOWLEDGE_FILE_DELETE = "/api/v1/pushx/rag/file/delete";

    @Override
    public PushxBaseResponse uploadKnowledgeFile(String kbName, String fileName, String fileUrl, String fileToken) {
        return doRequest(KNOWLEDGE_FILE_UPLOAD, kbName, fileName, fileUrl, fileToken);
    }

    @Override
    public PushxBaseResponse deleteKnowledgeFile(String kbName, String fileName) {
        return doRequest(KNOWLEDGE_FILE_DELETE, kbName, fileName, null, null);
    }

    /**
     * 构建签名请求并调用pushx知识库接口
     */
    private PushxBaseResponse doRequest(String endpoint, String kbName, String fileName, String fileUrl, String fileToken) {
        try {
            KnowledgeFileRequest request = new KnowledgeFileRequest();
            request.setSource(ConfigUtil.getValue(ConfigUtil.ZDH_PUSHX_SERVICE_SOURCE));
            request.setCollection(kbName);
            request.setFile_name(fileName);
            request.setFile_url(fileUrl);
            request.setFile_token(fileToken);

            // 生成签名
            String sign = SignUtil.generatSign(JsonUtil.toJavaMap(JsonUtil.formatJsonString(request)), ConfigUtil.getValue(ConfigUtil.ZDH_PUSHX_SERVICE_KEY));
            request.setSign(sign);

            // 发送HTTP请求
            String json = JsonUtil.formatJsonString(request);
            String response = HttpUtil.builder().retryCount(0).connectionTimeout(5000).socketTimeout(60000)
                    .postJSON(ConfigUtil.getValue(ConfigUtil.ZDH_PUSHX_BASE_URL) + endpoint, json);

            LogUtil.info(this.getClass(), "pushx knowledge response: " + response);
            return JsonUtil.toJavaBean(response, PushxBaseResponse.class);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), "知识库接口调用异常, endpoint: " + endpoint, e);
        }
        return null;
    }
}
