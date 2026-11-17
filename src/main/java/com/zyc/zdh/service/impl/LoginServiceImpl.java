package com.zyc.zdh.service.impl;

import com.google.common.collect.Lists;
import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.PermissionMapper;
import com.zyc.zdh.dao.primary.ProductTagMapper;
import com.zyc.zdh.entity.PermissionUserInfo;
import com.zyc.zdh.entity.ProductTagInfo;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.entity.User;
import com.zyc.zdh.entity.UserAndGroupPermissionDimensionValueInfo;
import com.zyc.zdh.service.AccountService;
import com.zyc.zdh.service.JemailService;
import com.zyc.zdh.service.LoginService;
import com.zyc.zdh.service.ZdhPermissionService;
import com.zyc.zdh.shiro.MyAuthenticationToken;
import com.zyc.zdh.shiro.MyRealm;
import com.zyc.zdh.util.ConfigUtil;
import com.zyc.zdh.util.Const;
import com.zyc.zdh.util.Encrypt;
import com.zyc.zdh.util.JsonUtil;
import org.apache.commons.lang3.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.authc.AuthenticationInfo;
import org.apache.shiro.cache.Cache;
import org.apache.shiro.subject.PrincipalCollection;
import org.apache.shiro.subject.SimplePrincipalCollection;
import org.apache.shiro.subject.Subject;
import org.apache.shiro.web.util.WebUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;

import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.regex.Pattern;

/**
 * 登录注册业务服务实现
 */
@Service
public class LoginServiceImpl implements LoginService {

    /** 数据权限过滤:无权限时用于占位过滤的值(不存在的维度值,保证查询结果为空) */
    private static final String PERM_FILTER_NONE = "-1";

    @Autowired
    private AccountService accountService;
    @Autowired
    private MyRealm myRealm;
    @Autowired
    private JemailService jemailService;
    @Autowired
    private PermissionMapper permissionMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;
    @Autowired
    private ProductTagMapper productTagMapper;

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public ReturnInfo<Object> register(User user) throws Exception {
        Map<String, Object> json = JsonUtil.createEmptyMap();

        //检查产品是否存在
        ProductTagInfo productTagInfo = new ProductTagInfo();
        productTagInfo.setProduct_code(user.getProduct_code());
        productTagInfo.setIs_delete(Const.NOT_DELETE);

        ProductTagInfo productTagInfo1 = productTagMapper.selectOne(productTagInfo);

        if(productTagInfo1 == null){
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "无法识别的企业标识,如果是新企业注册,请联系开发者增加企业标识", null);
        }
        //自定义加密 算法和shiro 的算法保持一致
        //user.setPassword(new SimpleHash("md5", new String(user.getPassword()), null, 2).toString());
        user.setPassword(Encrypt.AESencrypt(user.getPassword()));

        //判断是否是字母和数字
        String regex = "^([a-zA-Z0-9])*$";
        if(!user.getUserName().matches(regex)){
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "用户名必须只包含字母或者数字", null);
        }

        //判断是否存在用户
        List<User> users = accountService.findByUserName(user);

        if (users.size() > 0) {
            json.put("error", "账户已存在");
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "账户已存在", null);
        }

        //增加特别信息校验
        String pattern_str = "(;|\\*|expr \\s*|delete \\s*)";
        Pattern pattern = Pattern.compile(pattern_str, Pattern.CASE_INSENSITIVE);
        if (pattern.matcher(user.getUserName()).find() || pattern.matcher(user.getPassword()).find()) {
            //此处可做校验判断,是否加入ip黑名单
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "账户包含不合法字符,请修改后提交", null);
        }
        user.setEnable(Const.TRUR);

        PermissionUserInfo pui = new PermissionUserInfo();
        pui.setUser_account(user.getUserName());
        pui.setUser_name(user.getUserName());
        String product_code = user.getProduct_code();
        pui.setProduct_code(product_code);
        List<PermissionUserInfo> puis = permissionMapper.select(pui);
        if(puis != null && puis.size() > 0){
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "存在重复账号", null);
        }
        pui.setEnable(Const.FALSE);

        if(ConfigUtil.getValue(ConfigUtil.ZDP_AUTO_ENABLE_PRODUCT,"").equalsIgnoreCase(product_code)){
            pui.setEnable(Const.TRUR);
        }

        //管理员用户自动启用
        if(Lists.newArrayList(productTagInfo1.getProduct_admin().split(",")).contains(user.getUserName())){
            pui.setEnable(Const.TRUR);
        }

        if(!StringUtils.isEmpty(user.getEmail())){
            pui.setEmail(user.getEmail());
        }

        pui.setCreate_time(new Timestamp(System.currentTimeMillis()));
        pui.setUpdate_time(new Timestamp(System.currentTimeMillis()));

        String roles = ConfigUtil.getValue(ConfigUtil.ZDP_INIT_ROLES,"role_base");
        pui.setRoles(roles);

        pui.setTag_group_code("");
        int result = accountService.insert(user);
        permissionMapper.insertSelective(pui);
        if (result > 0) {
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "注册成功", null);
        } else {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "注册失败", null);
        }
    }

    @Override
    public void login(HttpServletRequest request) {
        Subject subject = SecurityUtils.getSubject();
        String captcha = WebUtils.getCleanParam(request, "captcha");
        String username = WebUtils.getCleanParam(request, "username");
        String password = WebUtils.getCleanParam(request, "password");
        String product_code = WebUtils.getCleanParam(request, "product_code");
        boolean rememberMe = WebUtils.isTrue(request, "rememberMe");
        String session_captcha = (String) ((HttpServletRequest) request).getSession().getAttribute(MyAuthenticationToken.captcha_key);
        MyAuthenticationToken token = new MyAuthenticationToken(username, password, rememberMe, "", captcha, "", session_captcha, product_code);
        subject.login(token);
    }

    @Override
    public ReturnInfo<String> getErrorMsg(HttpServletRequest request) {
        if (((HttpServletRequest) request).getSession().getAttribute("error") != null) {
            String msg = ((HttpServletRequest) request).getSession().getAttribute("error").toString();
            ((HttpServletRequest) request).getSession().removeAttribute("error");
            if (!StringUtils.isEmpty(msg)) {
                return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), msg, "login.html");
            }
        }
        return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "", "login.html");
    }

    @Override
    public void checkCaptcha(HttpServletRequest request, String captcha) throws Exception {
        String session_captcha = (String) ((HttpServletRequest) request).getSession().getAttribute(MyAuthenticationToken.captcha_key);

        if (!session_captcha.equalsIgnoreCase(captcha)) {
            throw new Exception("验证码错误");
        }
    }

    @Override
    public void logout(HttpServletRequest request) {
        Subject subject = SecurityUtils.getSubject();
        User user = (User) SecurityUtils.getSubject().getPrincipal();
        Cache<Object, AuthenticationInfo> cache = myRealm.getAuthenticationCache();
        if (cache != null && user != null) {
            cache.remove(user.getUserName());
        }

        subject.logout();
        System.out.println("logout");
    }

    @Override
    public ReturnInfo<Object> updateUser(User user) throws Exception {
        Map<String, Object> json = JsonUtil.createEmptyMap();
        User user_old = (User) SecurityUtils.getSubject().getPrincipal();
        if (user.getPassword().equals("")) {
            user.setPassword(user_old.getPassword());
        }else{
            user.setPassword(Encrypt.AESencrypt(user.getPassword()));
        }

        user.setId(user_old.getId());
        if (!user_old.getUserName().equals(user.getUserName())) {
            List<User> users = accountService.findByUserName(user);
            if (users.size() > 0) {
                json.put("status", "已经存在相同用户名");
                return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "已经存在相同用户名", null);
            }
        }
//            User user_old2 = accountService.selectByPrimaryKey(user.getId());
//            if (StringUtils.isEmpty(user.getSignature())) {
//                user.setSignature(user_old2.getSignature());
//            }

        accountService.updateUser(user);

        Subject subject = SecurityUtils.getSubject();

        Cache<Object, AuthenticationInfo> cache = myRealm.getAuthenticationCache();
        if (cache != null) {
            cache.remove(user.getUserName());
        }


        PrincipalCollection principalCollection = subject.getPrincipals();
        String realmName = principalCollection.getRealmNames().iterator().next();
        PrincipalCollection newPrincipalCollection =
                new SimplePrincipalCollection(user, realmName);
        subject.runAs(newPrincipalCollection);
        return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", null);
    }

    @Override
    public User getUserInfo() {
        User user = (User) SecurityUtils.getSubject().getPrincipal();
        user.setPassword("");
        return user;
    }

    @Override
    public ReturnInfo retrievePassword(String username) throws Exception {
        User user = new User();
        user.setUserName(username);
        List<User> users = accountService.findByUserName(user);

        if (users.size() != 1) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "请检查用户名是否正确", null);
        } else {
            System.out.println("username:" + username);
            jemailService.sendEmail(new String[]{users.get(0).getEmail()}, "找回密码", "你好,你正在使用大数据采集平台zdh,您的密码是:"
                    + Encrypt.AESdecrypt(users.get(0).getPassword()));
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "密码已发送到注册邮箱,如果你已忘记注册邮箱,请联系管理员解决", null);
        }
    }

    @Override
    public ReturnInfo<List<Map<String, Object>>> userNames(UserContext ctx, String username) throws Exception {

        PermissionUserInfo accountInfo = new PermissionUserInfo();
        Example example = new Example(accountInfo.getClass());
        Example.Criteria criteria = example.createCriteria();
        if (!StringUtils.isEmpty(username)) {
            criteria.andLike("user_account", "%" + username + "%");
        }

        dynamicPermissionByProduct(ctx, criteria);

        List<PermissionUserInfo> permissionUserInfos = permissionMapper.selectByExample(example);
        List<Map<String, Object>> user_names = new ArrayList<>();
        for (PermissionUserInfo acc : permissionUserInfos) {
            Map<String, Object> js = JsonUtil.createEmptyMap();
            js.put("id", acc.getUser_account());
            js.put("name", acc.getUser_account());
            user_names.add(js);
        }
        return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", user_names);
    }

    @Override
    public void captcha(HttpServletRequest request,
                        HttpServletResponse response) throws IOException {

        response.setHeader("Pragma", "No-cache");
        response.setHeader("Cache-Control", "no-cache");
        response.setDateHeader("Expires", 0);
        response.setContentType("image/jpeg");
        BufferedImage image = new BufferedImage
                (IMG_WIDTH, IMG_HEIGTH, BufferedImage.TYPE_INT_RGB);
        Graphics g = image.getGraphics();
        Random random = new Random();
        g.setColor(getRandColor(200, 250));
        g.fillRect(1, 1, IMG_WIDTH - 1, IMG_HEIGTH - 1);
        g.setColor(new Color(102, 102, 102));
        g.drawRect(0, 0, IMG_WIDTH - 1, IMG_HEIGTH - 1);
        g.setColor(getRandColor(160, 200));
        for (int i = 0; i < 30; i++) {
            int x = random.nextInt(IMG_WIDTH - 1);
            int y = random.nextInt(IMG_HEIGTH - 1);
            int xl = random.nextInt(6) + 1;
            int yl = random.nextInt(12) + 1;
            g.drawLine(x, y, x + xl, y + yl);
        }
        g.setColor(getRandColor(160, 200));
        for (int i = 0; i < 30; i++) {
            int x = random.nextInt(IMG_WIDTH - 1);
            int y = random.nextInt(IMG_HEIGTH - 1);
            int xl = random.nextInt(12) + 1;
            int yl = random.nextInt(6) + 1;
            g.drawLine(x, y, x - xl, y - yl);
        }
        g.setFont(mFont);
        String sRand = "";
        for (int i = 0; i < 4; i++) {
            String tmp = getRandomChar();
            //去除有歧义的字母数字
            if(Arrays.asList(new String[]{"0", "1", "i", "I", "l", "L", "o", "O"}).contains(tmp)) {
                tmp = "A";
            }

            sRand += tmp;
            g.setColor(new Color(20 + random.nextInt(110)
                    , 20 + random.nextInt(110)
                    , 20 + random.nextInt(110)));
            g.drawString(tmp, 15 * i + 10, 15);
        }
        HttpSession session = request.getSession(true);
        session.setAttribute(MyAuthenticationToken.captcha_key, sRand);
//			System.out.println("写入session"+sRand);
        g.dispose();
        ImageIO.write(image, "JPEG", response.getOutputStream());
    }

    /**
     * 通过归属产品控制数据权限
     * @param ctx 用户上下文
     * @param criteria 查询条件
     * @throws Exception
     */
    private void dynamicPermissionByProduct(UserContext ctx, Example.Criteria criteria) throws Exception {

        //根据账号,查询归属产品
        UserAndGroupPermissionDimensionValueInfo dim_permission = zdhPermissionService.get_dim_permission(ctx.getProductCode(), ctx.getOwner(), ctx.getUserGroup());

        List<String> dim_products = dim_permission.getDim_products();
        if(dim_products != null && dim_products.size() == 0){
            dim_products.add(PERM_FILTER_NONE);
        }
        criteria.andIn("product_code", dim_products);
    }

    private String getRandomChar() {
        int rand = (int) Math.round(Math.random() * 2);
        long itmp = 0;
        char ctmp = '\u0000';
        switch (rand) {
            case 1:
                itmp = Math.round(Math.random() * 25 + 65);
                ctmp = (char) itmp;
                return String.valueOf(ctmp);
            case 2:
                itmp = Math.round(Math.random() * 25 + 97);
                ctmp = (char) itmp;
                return String.valueOf(ctmp);
            default:
                itmp = Math.round(Math.random() * 9);
                return itmp + "";
        }
    }

    private final Font mFont =
            new Font("Arial Black", Font.PLAIN, 16);
    private final int IMG_WIDTH = 100;
    private final int IMG_HEIGTH = 18;

    private Color getRandColor(int fc, int bc) {
        Random random = new Random();
        if (fc > 255) {
            fc = 255;
        }
        if (bc > 255) {
            bc = 255;
        }
        int r = fc + random.nextInt(bc - fc);
        int g = fc + random.nextInt(bc - fc);
        int b = fc + random.nextInt(bc - fc);
        return new Color(r, g, b);
    }

}
