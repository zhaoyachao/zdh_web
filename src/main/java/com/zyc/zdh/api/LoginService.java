package com.zyc.zdh.api;

import com.zyc.zdh.entity.EtlEcharts;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.entity.User;
import com.zyc.zdh.shiro.MyAuthenticationToken;
import com.zyc.zdh.shiro.MyRealm;
import com.zyc.zdh.shiro.SessionDao;
import com.zyc.zdh.util.JsonUtil;
import com.zyc.zdh.util.LogUtil;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.authc.AuthenticationInfo;
import org.apache.shiro.cache.Cache;
import org.apache.shiro.session.Session;
import org.apache.shiro.subject.SimplePrincipalCollection;
import org.apache.shiro.subject.Subject;
import org.apache.shiro.subject.support.DefaultSubjectContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * api登录服务
 *
 * @author zyc-admin
 * @date 2018年2月5日
 * @Description: cloud.api包下的服务 不需要通过shiro验证拦截，需要自定义的token验证
 */
@Controller("loginService")
@RequestMapping("api")
public class LoginService {

    @Autowired
    private SessionDao sessionDao;
    @Autowired
    private MyRealm myRealm;


    /**
     * 移动端登录页面
     */
    @RequestMapping(value = "/app_login", method = RequestMethod.GET)
    public String app_login() {
        Subject currentUser = SecurityUtils.getSubject();
        // 严格校验：必须是本次会话登录成功
        if (currentUser.isAuthenticated()) {
            return "redirect:/api/app_index";
        }
        return "app/app_login";
    }

    /**
     * 移动端工作台首页(9宫格)
     */
    @RequestMapping("/app_index")
    public String app_index() {
        return "app/app_index";
    }

    /**
     * 移动端权限申请页面
     */
    @RequestMapping("/app_permission_apply")
    public String app_permission_apply() {
        return "app/app_permission_apply";
    }

    /**
     * 移动端消息通知页面
     */
    @RequestMapping("/app_notice")
    public String app_notice() {
        return "app/app_notice";
    }

    /**
     * 登录
     * @param user
     * @return
     */
    @RequestMapping(value = "/login", method = RequestMethod.POST)
    @ResponseBody
    public ReturnInfo login(User user) {


        //在自己登录的rest里面写，比如UserRest里面的login方法中，user为传递过来的参数
        Subject currentUser = SecurityUtils.getSubject();
        MyAuthenticationToken token = new MyAuthenticationToken(user.getUserName(), user.getPassword(), false, "", "", "", "", user.getProduct_code());
        // 开始进入shiro的认证流程
        currentUser.login(token);
        ReturnInfo resultInfo = new ReturnInfo();
        resultInfo.setCode("200");
        resultInfo.setMsg("完成认证");
        resultInfo.setResult(currentUser.getSession().getId());
        sessionDao.getRedisUtil().getRedisTemplate().expire(sessionDao.getCacheKey(currentUser.getSession().getId().toString()) , 7 * 24, TimeUnit.HOURS);

        return resultInfo;
    }

    @RequestMapping("info")
    @ResponseBody
    public ReturnInfo info() {

        //在自己登录的rest里面写，比如UserRest里面的login方法中，user为传递过来的参数
        Subject currentUser = SecurityUtils.getSubject();
        ReturnInfo resultInfo = new ReturnInfo();
        resultInfo.setCode("200");
        resultInfo.setMsg("完成认证");
        if (currentUser.isAuthenticated()) {
            resultInfo.setCode("404");
            resultInfo.setMsg("请先完成认证");
        }
        resultInfo.setResult(currentUser.getSession().getId());

        return resultInfo;
    }

    /**
     * 测试登录
     * @param token token
     * @return
     */
    @RequestMapping("test")
    @ResponseBody
    public ReturnInfo test(String token) {

        ReturnInfo resultInfo = new ReturnInfo();

        resultInfo.setCode("404");
        resultInfo.setMsg("请先完成认证");
        resultInfo.setResult("");
        if (valid(token)) {

            try{
                Session se=sessionDao.readSession(token);
                Object obj = se.getAttribute(DefaultSubjectContext.PRINCIPALS_SESSION_KEY);
                SimplePrincipalCollection coll = (SimplePrincipalCollection) obj;
                User user=(User) coll.getPrimaryPrincipal();

                if(user !=null) {
                    resultInfo.setCode("200");
                    resultInfo.setMsg("已完成认证");
                    resultInfo.setResult(token);
                }
            }catch (Exception e){
                LogUtil.error(this.getClass(), e);
            }

        }
        return resultInfo;
    }

    /**
     * 退出
     * @param token  token
     * @return
     */
    @RequestMapping("logout")
    @ResponseBody
    public ReturnInfo logout(String token) {

        ReturnInfo resultInfo = new ReturnInfo();
        if (valid(token)) {

            Session se=sessionDao.readSession(token);

            Object obj = se.getAttribute(DefaultSubjectContext.PRINCIPALS_SESSION_KEY);
            SimplePrincipalCollection coll = (SimplePrincipalCollection) obj;
            User user=(User) coll.getPrimaryPrincipal();

            if(user !=null){
                Cache<Object,AuthenticationInfo> cache=myRealm.getAuthenticationCache();
                if (cache!=null && user !=null){
                    cache.remove(user.getUserName());
                }
            }
            SecurityUtils.getSubject().logout();
            sessionDao.getActiveSessionsCache().remove(token);

            resultInfo.setCode("200");
            resultInfo.setMsg("退出成功");
            resultInfo.setResult(token);
        } else {
            resultInfo.setCode("404");
            resultInfo.setMsg("请先完成认证");
            resultInfo.setResult("");
        }
        return resultInfo;
    }

    /**
     * 已废弃
     * @param user
     * @return
     */
    @RequestMapping("report")
    @ResponseBody
    @Deprecated
    public String report(User user) {

       List<EtlEcharts> a= null;//taskLogsMapper.slectByOwner("1");

       return JsonUtil.formatJsonString(a);
    }

    /**
     * 验证token 是否有效
     * @param token
     * @return
     */
    private boolean valid(String token) {
        try {
            Session session = sessionDao.readSession(token);
        } catch (Exception e) {
            return false;
        }
        return true;
    }

}
