package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.CrowdRuleInfo;

import java.util.List;

/**
 * 智能营销-客群规则业务服务
 * 废弃
 * 负责数据权限校验与客群规则增删改查
 * 用户账号及相关信息通过UserContext传入
 */
public interface CrowdRuleService {

    /**
     * 查询客群规则列表(含动态权限, 废弃)
     * @param ctx 用户上下文
     * @param rule_context 关键字
     * @param product_code 产品code
     * @return
     */
    List<CrowdRuleInfo> selectByParams(UserContext ctx, String rule_context, String product_code) throws Exception;

    /**
     * 更新客群规则
     * @param ctx 用户上下文
     * @param crowdRuleInfo 客群规则信息
     * @return 更新后的客群规则信息
     */
    CrowdRuleInfo update(UserContext ctx, CrowdRuleInfo crowdRuleInfo) throws Exception;

    /**
     * 新增客群规则
     * @param ctx 用户上下文
     * @param crowdRuleInfo 客群规则信息
     */
    void add(UserContext ctx, CrowdRuleInfo crowdRuleInfo) throws Exception;

    /**
     * 批量删除客群规则(含数据权限校验, 逻辑删除)
     * @param ctx 用户上下文
     * @param ids id数组
     */
    void delete(UserContext ctx, String[] ids) throws Exception;
}
