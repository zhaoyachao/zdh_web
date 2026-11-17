package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.entity.User;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * 登录注册业务服务
 * 负责用户注册、登录认证、验证码生成与校验、登录错误信息存取、用户信息查询与更新、密码找回、退出登录
 * 会话(Shiro Subject/HttpSession)相关交互通过request/response参数在service内处理
 * 数据权限校验通过UserContext传入
 */
public interface LoginService {

    /**
     * 注册
     * 校验企业标识、用户名合法性、重复账号, 补全权限用户信息并入库
     * @param user 注册用户信息
     * @return
     */
    ReturnInfo<Object> register(User user) throws Exception;

    /**
     * 登录认证
     * 从请求中获取登录参数并构建Shiro认证token执行登录, 失败时抛出异常
     * @param request 请求回话
     */
    void login(HttpServletRequest request);

    /**
     * 获取并清除session中存储的登录错误信息
     * @param request 请求回话
     * @return
     */
    ReturnInfo<String> getErrorMsg(HttpServletRequest request);

    /**
     * 校验验证码与session中存储的验证码是否一致, 不一致抛出异常
     * @param request 请求回话
     * @param captcha 验证码
     */
    void checkCaptcha(HttpServletRequest request, String captcha) throws Exception;

    /**
     * 退出登录
     * 清除认证缓存并执行Shiro注销
     * @param request 请求回话
     */
    void logout(HttpServletRequest request);

    /**
     * 个人信息更新
     * 密码加密存储、重名校验、更新后刷新认证缓存与Shiro主体信息
     * @param user 用户信息
     * @return
     */
    ReturnInfo<Object> updateUser(User user) throws Exception;

    /**
     * 获取当前登录用户信息, 返回前清空密码
     * @return
     */
    User getUserInfo();

    /**
     * 找回密码
     * 根据用户名查询用户并将密码发送到注册邮箱
     * @param username 用户名
     * @return
     */
    ReturnInfo retrievePassword(String username) throws Exception;

    /**
     * 根据关键字模糊查询账号名列表(含产品数据权限过滤)
     * @param ctx 用户上下文
     * @param username 关键字
     * @return
     */
    ReturnInfo<List<Map<String, Object>>> userNames(UserContext ctx, String username) throws Exception;

    /**
     * 生成验证码图片并写入响应输出流, 同时将验证码存入session
     * @param request 请求回话
     * @param response 响应回话
     */
    void captcha(HttpServletRequest request, HttpServletResponse response) throws IOException;
}
