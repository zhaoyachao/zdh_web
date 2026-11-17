package com.zyc.zdh.controller;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.service.AuthorService;
import com.zyc.zdh.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.ArrayList;
import java.util.List;

/**
 * 联系开发者服务
 * 负责会话信息构建与请求转发, 邮件发送业务逻辑下沉至AuthorService
 */
@Controller
public class AuthorController extends BaseController{

    @Autowired
    private AuthorService authorService;

    /**
     * 邮件页面
     * @return
     */
    @RequestMapping(value = "/mail_compose", method = RequestMethod.GET)
    public String mail_compose() {
        return "admin/mail_compose";
    }

    /**
     * 发送邮件
     * @param context 邮件内容
     * @param receiver 收件人
     * @param subject 主题
     * @return
     */
    @SentinelResource(value = "send_email", blockHandler = "handleReturn")
    @RequestMapping(value = "/send_email", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<String> send_email(String context,String receiver,String subject) {
        try{
            authorService.sendEmail(context, receiver, subject);

            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "发送成功", "请检查邮箱是否收到发送成功通知,如果5分钟内没由收到邮件,则可能发送邮件失败,请尝试再次发信");
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "发送失败", e);
        }
    }

    /**
     * 下载地址
     * @return
     */
    @RequestMapping(value = "/zdh_download_index", method = RequestMethod.GET)
    public String zdh_dowan() {
        return "other/zdh_download_index";
    }
}
