package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;

import java.util.Collection;

/**
 * 智能营销-客户管理业务服务
 * 负责数据权限校验与客户画像(标签/变量)明细查询
 * 用户账号及相关信息通过UserContext传入
 */
public interface CustomerManageService {

    /**
     * 查询客户画像明细(含数据权限校验)
     * 根据产品与uid从redis读取变量信息, 关联标签信息生成展示数据
     * @param ctx 用户上下文
     * @param product_code 产品code
     * @param uid 用户id
     * @return
     */
    Collection<Object> selectVariableDetail(UserContext ctx, String product_code, String uid) throws Exception;
}
