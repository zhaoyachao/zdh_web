package com.zyc.zdh.service.impl;

import com.zyc.zdh.service.AuthorService;
import com.zyc.zdh.service.BaseService;
import com.zyc.zdh.service.JemailService;
import com.zyc.zdh.util.ConfigUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 联系开发者业务服务实现
 */
@Service
public class AuthorServiceImpl extends BaseService implements AuthorService {

    @Autowired
    private JemailService jemailService;

    @Override
    public void sendEmail(String context, String receiver, String subject) throws Exception {
        if (StringUtils.isEmpty(context)) {
            throw new Exception("内容不可为空");
        }
        new Thread(new Runnable() {
            @Override
            public void run() {
                String to = ConfigUtil.getValue(ConfigUtil.SPRING_MAIL_USERNAME);
                jemailService.sendHtmlEmail(new String[]{to}, subject + ":" + receiver, context);
                if (!StringUtils.isEmpty(receiver)) {
                    jemailService.sendEmail(new String[]{receiver}, "ZDH", "系统已将信息通知作者,作者会尽快查看并回复");
                }
            }
        }).start();
    }
}
