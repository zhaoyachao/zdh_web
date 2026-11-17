package com.zyc.zdh.service;

/**
 * 联系开发者业务服务
 * 负责用户反馈邮件发送(异步通知开发者并回执用户)
 */
public interface AuthorService {

    /**
     * 发送反馈邮件
     * 异步执行: 通知开发者本人, 并向用户回执已收到反馈
     * @param context 邮件内容
     * @param receiver 收件人
     * @param subject 主题
     */
    void sendEmail(String context, String receiver, String subject) throws Exception;
}
