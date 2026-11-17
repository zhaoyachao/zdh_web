package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.FilterInfo;

import java.util.List;

/**
 * 智能营销-过滤规则业务服务
 * 负责数据权限校验、过滤规则查询/新增/更新/删除及过滤值Redis操作
 * 用户账号及相关信息通过UserContext传入
 */
public interface FilterService {

    /**
     * 根据条件模糊查询过滤规则列表(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param filter_name 关键字
     * @param product_code 产品code
     * @param dim_group 维度-归属组
     * @return
     */
    List<FilterInfo> selectByParams(UserContext ctx, String filter_name, String product_code, String dim_group) throws Exception;

    /**
     * 根据主键查询过滤规则明细(含数据权限校验)
     * @param ctx 用户上下文
     * @param id 主键ID
     * @return
     */
    FilterInfo selectById(UserContext ctx, String id) throws Exception;

    /**
     * 更新过滤规则(含数据权限校验)
     * @param ctx 用户上下文
     * @param filterInfo 过滤规则信息
     * @return 更新后的过滤规则信息
     */
    FilterInfo update(UserContext ctx, FilterInfo filterInfo) throws Exception;

    /**
     * 新增过滤规则(含数据权限校验)
     * @param ctx 用户上下文
     * @param filterInfo 过滤规则信息
     * @return
     */
    int add(UserContext ctx, FilterInfo filterInfo) throws Exception;

    /**
     * 批量删除过滤规则(含数据权限校验, 逻辑删除)
     * @param ctx 用户上下文
     * @param ids id数组
     * @return
     */
    int delete(UserContext ctx, String[] ids) throws Exception;

    /**
     * 过滤值新增/删除(Redis操作, 含数据权限校验)
     * @param ctx 用户上下文
     * @param id 过滤规则ID
     * @param filter_value 过滤值
     * @param filter_operate 操作,del:出过滤 ,add: 入过滤
     */
    void addValue(UserContext ctx, String id, String filter_value, String filter_operate) throws Exception;
}
