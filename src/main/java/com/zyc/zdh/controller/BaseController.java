package com.zyc.zdh.controller;

import com.zyc.zdh.config.DateConverter;
import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.ProductTagMapper;
import com.zyc.zdh.entity.ProductTagInfo;
import com.zyc.zdh.entity.User;
import com.zyc.zdh.util.Const;
import com.zyc.zdh.util.LogUtil;
import com.zyc.zdh.util.SpringContext;
import org.apache.commons.lang3.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.InitBinder;
import tk.mybatis.mapper.entity.Example;

import java.beans.PropertyEditorSupport;
import java.sql.Timestamp;

public class BaseController {

    @InitBinder
    public void initBinder(WebDataBinder binder) {
        binder.registerCustomEditor(Timestamp.class, new PropertyEditorSupport() {
            @Override
            public void setAsText(String text) throws IllegalArgumentException {
                setValue(new DateConverter().convert(text));
            }
        });

    }


    public User getUser() {
        User user = (User) SecurityUtils.getSubject().getPrincipal();
        return user;
    }

    public String getOwner() throws Exception {
        User user = (User) SecurityUtils.getSubject().getPrincipal();
        if(user == null){
            throw new Exception("获取用户失败,请检查用户是否登录");
        }
        return user.getUserName();
    }

    public String getProductCode() throws Exception {
        User user = (User) SecurityUtils.getSubject().getPrincipal();
        if(user == null){
            throw new Exception("获取产品失败,请尝试重新登录");
        }
        return user.getProduct_code();
    }

    public String getUserGroup() throws Exception {
        User user = (User) SecurityUtils.getSubject().getPrincipal();
        if(user == null){
            throw new Exception("获取用户组失败,请尝试重新登录");
        }
        return user.getUser_group();
    }

    /**
     * 返回 %conditon% 格式
     * @param condition
     * @return
     */
    public String getLikeCondition(String condition){
        return "%"+condition+"%";
    }

    /**
     * 检查产品code是否为空,为空直接抛出异常
     * @param product_code
     * @return
     * @throws Exception
     */
    public boolean checkProductCode(String product_code) throws Exception {
        if(StringUtils.isEmpty(product_code)){
            throw  new Exception("产品code参数不可为空");
        }
        return true;
    }

    /**
     * 检查参数是否为空,为空直接抛出异常
     * @param param
     * @param name
     * @return
     * @throws Exception
     */
    public boolean checkParam(String param, String name) throws Exception {
        if(StringUtils.isEmpty(param)){
            throw  new Exception(name+"参数不可为空");
        }
        return true;
    }

    /**
     * 用户操作产品权限(仅产品管理员)
     * 权限模块-都是用此控制
     * @param product_code
     * @param owner
     * @return
     */
    public boolean checkPermission(String product_code, String owner){
        try{

            if(StringUtils.isEmpty(product_code) || StringUtils.isEmpty(owner)){
                throw new Exception("产品code或者用户账号为空");
            }

            Example example=new Example(ProductTagInfo.class);
            Example.Criteria criteria=example.createCriteria();
            criteria.andEqualTo("is_delete", Const.NOT_DELETE);
            criteria.andCondition("find_in_set('"+owner+"', product_admin)");
            criteria.andEqualTo("product_code", product_code);
            ProductTagMapper productTagMapper = (ProductTagMapper) SpringContext.getBean("productTagMapper");
            int count = productTagMapper.selectCountByExample(example);

            if(count != 1){
                return false;
            }
            return true;
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
        }

        return false;
    }

    public Exception getBaseException(){

        return getBaseException(null);
    }

    public Exception getBaseException(Exception e){
        return e;
    }

    /**
     * 构建当前登录用户上下文(用户账号及相关信息, 用于service层数据权限校验)
     */
    protected UserContext userContext() throws Exception {
        User user = getUser();
        boolean isAdmin = user != null && user.getRoles() != null && user.getRoles().contains(Const.SUPER_ADMIN_ROLE);
        return new UserContext(getOwner(), getProductCode(), getUserGroup(), isAdmin);
    }

//    public void debugInfo(Object obj) {
//        Field[] fields = obj.getClass().getDeclaredFields();
//        for (int i = 0, len = fields.length; i < len; i++) {
//            // 对于每个属性，获取属性名
//            String varName = fields[i].getName();
//            try {
//                // 获取原来的访问控制权限
//                boolean accessFlag = fields[i].isAccessible();
//                // 修改访问控制权限
//                fields[i].setAccessible(true);
//                // 获取在对象f中属性fields[i]对应的对象中的变量
//                Object o;
//                try {
//                    o = fields[i].get(obj);
//                    System.err.println("传入的对象中包含一个如下的变量：" + varName + " = " + o);
//                } catch (IllegalAccessException e) {
//                    // TODO Auto-generated catch block
//                     LogUtil.error(this.getClass(), e);
//                }
//                // 恢复访问控制权限
//                fields[i].setAccessible(accessFlag);
//            } catch (IllegalArgumentException e) {
//                 LogUtil.error(this.getClass(), e);
//            }
//        }
//    }

}
