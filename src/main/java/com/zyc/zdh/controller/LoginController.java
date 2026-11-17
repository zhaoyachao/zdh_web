package com.zyc.zdh.controller;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.entity.User;
import com.zyc.zdh.service.LoginService;
import com.zyc.zdh.util.LogUtil;
import io.swagger.v3.oas.annotations.Operation;
import org.apache.commons.lang3.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.subject.Subject;
import org.apache.shiro.web.util.WebUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * 登录服务
 * 负责页面跳转与请求转发, 注册/登录/验证码/错误信息/用户信息等业务逻辑下沉至LoginService
 */
@Controller
public class LoginController extends BaseController{

    public static ApplicationContext context = null;

    @Autowired
    private LoginService loginService;

    /**
     * 系统根页面
     * @return
     */
    @RequestMapping("/")
    public String getLogin() {
        return "redirect:index";
    }

    /**
     * 注册页面
     * @return
     */
    @RequestMapping(value = "/register", method = RequestMethod.GET)
    public String register() {
        return "register";
    }

    /**
     * 注册
     * @param user
     * @return
     */
    @SentinelResource(value = "register", blockHandler = "handleReturn")
    @Operation(summary = "register", description = "user register")
    @RequestMapping(value = "/register", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<Object> register2(User user) {
        try {

            checkProductCode(user.getProduct_code());
            return loginService.register(user);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "注册失败", e);
        }
    }

    /**
     * 登录页面
     * @param model
     * @param request
     * @param response
     * @return
     */
    @RequestMapping(value = "login", method = RequestMethod.GET)
    public String login1(Model model, HttpServletRequest request, HttpServletResponse response) {
        model.addAttribute("msg", "登陆");
        Subject subject = SecurityUtils.getSubject();
        if (subject.isAuthenticated()) {
            LogUtil.info(this.getClass(), "用户已登录,跳转到首页");
            //WebUtils.issueRedirect(request, response, "/index");
            //SecurityUtils.getSecurityManager().logout(subject);
            return "redirect:index";
        }
        return "login";
    }

    /**
     * 登录
     * 2022-06-18 因登录时提示不友好,删除ResponseBody注解,并在session中存储错误信息
     * @param model
     * @param request
     * @param response
     * @return
     */
    @RequestMapping(value = "login", method = RequestMethod.POST, produces = "text/html;charset=UTF-8")
    //@ResponseBody
    public String login(Model model, HttpServletRequest request, HttpServletResponse response) {
        try {
            loginService.login(request);
            return "index";
            //return ReturnInfo.createInfo(RETURN_CODE.SUCCESS.getCode(),"登陆成功","index.html");
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            ((HttpServletRequest) request).getSession().setAttribute("error", e.getMessage());
            // 移动端登录失败,重定向回移动登录页(错误信息由get_error_msg接口返回展示)
            if (!StringUtils.isEmpty(WebUtils.getCleanParam(request, "mobile_login"))) {
                return "redirect:/api/app_login";
            }
            return "login";
            //return ReturnInfo.createInfo(RETURN_CODE.FAIL.getCode(),e.getMessage(),"login.html");
        }
    }

    /**
     * 获取错误信息
     * @param request
     * @param response
     * @param captcha
     * @return
     */
    @SentinelResource(value = "get_error_msg", blockHandler = "handleReturn")
    @RequestMapping(value = "/get_error_msg", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<String> get_error_msg(HttpServletRequest request, HttpServletResponse response, String captcha) {
        try {
            return loginService.getErrorMsg(request);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), e.getMessage(), "login.html");
        }
    }

    /**
     * 校验验证码
     * @param request
     * @param response
     * @param captcha 验证码
     * @return
     */
    @SentinelResource(value = "check_captcha", blockHandler = "handleReturn")
    @RequestMapping(value = "/check_captcha", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<String> check_captcha(HttpServletRequest request, HttpServletResponse response, String captcha) {
        try {
            loginService.checkCaptcha(request, captcha);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "登陆成功", "index.html");
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), e.getMessage(), "login.html");
        }
    }

    /**
     * 首页
     * @return
     */
    @RequestMapping(value = "index", method = RequestMethod.GET, produces = "text/html;charset=UTF-8")
    public String getIndex() {
        Subject subject = SecurityUtils.getSubject();
        if (subject.isAuthenticated()) {
            //WebUtils.issueRedirect(request, response, "/index");
            //SecurityUtils.getSecurityManager().logout(subject);
            return "index";
        }
        return "redirect:login";
    }

    /**
     * 下线系统
     * @return
     */
    @RequestMapping(value = "shutdown", method = RequestMethod.GET)
    public String shutdown() {
        ConfigurableApplicationContext ctx = (ConfigurableApplicationContext) context;
        ctx.close();
        System.exit(0);
        return "user";
    }


    /**
     * 个人信息页面
     * @return
     */
    @RequestMapping(value = "user", method = RequestMethod.GET)
    public String updateUser() {

        return "user";
    }

    /**
     * 个人信息更新
     * @param user
     * @return
     */
    @SentinelResource(value = "user", blockHandler = "handleReturn")
    @RequestMapping(value = "user", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<Object> updateUser2(User user) {
        try {
            return loginService.updateUser(user);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }


    /**
     * 获取用户信息
     * @return
     */
    @SentinelResource(value = "getUserInfo", blockHandler = "handleReturn")
    @RequestMapping(value = "getUserInfo", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<User> getUserInfo() {

        User user = loginService.getUserInfo();

        return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "获取用户信息", user);

    }

    /**
     * 找回密码
     * @param username
     * @return
     */
    @SentinelResource(value = "retrieve_password", blockHandler = "handleReturn")
    @RequestMapping(value = "retrieve_password", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo retrieve_password(String username) {
        try{
            return loginService.retrievePassword(username);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "找回密码异常", e);
        }

    }

    /**
     * 获取账号名
     * @param username 关键字
     * @return
     */
    @SentinelResource(value = "user_names", blockHandler = "handleReturn")
    @RequestMapping(value = "user_names", method = RequestMethod.GET, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public  ReturnInfo<List<Map<String, Object>>> user_names(String username) {

        try{
            return loginService.userNames(userContext(), username);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }

    }


    /**
     * 退出
     * @param req
     * @param resp
     * @return
     * @throws ServletException
     * @throws IOException
     */
    @RequestMapping("logout")
    public String logout(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        loginService.logout(req);
        //WebUtils.issueRedirect(req, resp, "/login");
        // 移动端退出(带mobile_login标识),重定向回移动登录页
        if (!StringUtils.isEmpty(WebUtils.getCleanParam(req, "mobile_login"))) {
            return "redirect:/api/app_login";
        }
        return "redirect:login";
    }

    /**
     * 验证码
     * @param request
     * @param response
     * @throws IOException
     */
    @RequestMapping(value = "/captcha", method = RequestMethod.GET)
    public void captcha(HttpServletRequest request,
                        HttpServletResponse response) throws IOException {
        loginService.captcha(request, response);
    }

}
