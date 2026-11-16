package com.zyc.zdh.pushx.entity;

/**
 * 知识库文件上传请求实体
 */
public class KnowledgeFileRequest extends PushxBaseRequest {

    /**
     * 知识库名称
     */
    private String collection;

    /**
     * 文件名
     */
    private String file_name;

    /**
     * 文件访问URL(pushx中台从此地址回源下载文件内容)
     */
    private String file_url;

    /**
     * 文件令牌
     */
    private String file_token;

    public String getCollection() {
        return collection;
    }

    public void setCollection(String collection) {
        this.collection = collection;
    }

    public String getFile_name() {
        return file_name;
    }

    public void setFile_name(String file_name) {
        this.file_name = file_name;
    }

    public String getFile_url() {
        return file_url;
    }

    public void setFile_url(String file_url) {
        this.file_url = file_url;
    }

    public String getFile_token() {
        return file_token;
    }

    public void setFile_token(String file_token) {
        this.file_token = file_token;
    }
}
