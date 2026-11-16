package com.zyc.zdh.pushx;

import com.zyc.zdh.pushx.entity.PushxBaseResponse;

public interface PushxKnowledgeService {

    /**
     * 上传文件到知识库(pushx中台通过file_url回源下载文件并同步到RAG知识库)
     * @param kbName 知识库名称
     * @param fileName 文件名
     * @param fileUrl 文件访问URL
     * @param fileToken 文件令牌
     */
    PushxBaseResponse uploadKnowledgeFile(String kbName, String fileName, String fileUrl, String fileToken);

    /**
     * 从知识库删除文件
     * @param kbName 知识库名称
     * @param fileName 文件名
     */
    PushxBaseResponse deleteKnowledgeFile(String kbName, String fileName);
}
