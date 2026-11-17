package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;

import java.util.Map;

/**
 * 智能营销-变量业务服务
 * 负责产品权限校验、变量值查询/更新/删除
 * 用户账号及相关信息通过UserContext传入
 */
public interface VariableService {

    /**
     * 查询变量值(含产品权限校验)
     * @param ctx 用户上下文
     * @param product_code 产品
     * @param uid 用户id
     * @param variable_code 变量code
     * @return
     */
    Map variableDetail(UserContext ctx, String product_code, String uid, String variable_code) throws Exception;

    /**
     * 变量更新(含产品权限校验)
     * @param ctx 用户上下文
     * @param product_code 产品
     * @param uid 用户id
     * @param variable_code 变量code
     * @param param json结构的字符串
     */
    void variableUpdate(UserContext ctx, String product_code, String uid, String variable_code, String param) throws Exception;

    /**
     * 变量删除(含产品权限校验)
     * @param ctx 用户上下文
     * @param product_code 产品
     * @param uid 用户id
     * @param variable_code 变量code
     */
    void variableDelete(UserContext ctx, String product_code, String uid, String variable_code) throws Exception;

    /**
     * 查询所有变量(含产品权限校验)
     * @param ctx 用户上下文
     * @param product_code 产品
     * @param uid 用户id
     * @return
     */
    Map<Object, Object> variableAll(UserContext ctx, String product_code, String uid) throws Exception;
}
