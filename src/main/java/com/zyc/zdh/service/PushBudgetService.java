package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.PushBudgetInfo;

import java.util.List;

/**
 * 推送预算业务服务（数据存储于Redis，非数据库表）
 * Redis key: push_budget:{product_code}:{push_server}
 * 负责数据权限校验、预算列表/明细查询与新增/更新/删除
 * 用户账号及相关信息通过UserContext传入
 */
public interface PushBudgetService {

    /**
     * 推送预算分页列表(Redis scan + 内存过滤分页, 含动态权限)
     * @param ctx 用户上下文
     * @param context 关键字
     * @param product_code 产品code
     * @param limit 分页大小
     * @param offset 分页下标
     * @return
     */
    PageResult<List<PushBudgetInfo>> listByPage(UserContext ctx, String context, String product_code,
                                                int limit, int offset) throws Exception;

    /**
     * 推送预算明细(含数据权限校验), 预算配置不存在时返回null
     * @param ctx 用户上下文
     * @param product_code 产品code
     * @param channel_code 渠道code
     * @param push_server 推送服务
     * @return
     */
    PushBudgetInfo detail(UserContext ctx, String product_code, String channel_code, String push_server) throws Exception;

    /**
     * 推送预算新增(含数据权限校验与预算配置存在性校验)
     * @param ctx 用户上下文
     * @param pushBudgetInfo 预算信息
     * @return 校验失败时返回错误信息, 成功返回null
     */
    String add(UserContext ctx, PushBudgetInfo pushBudgetInfo) throws Exception;

    /**
     * 推送预算更新(含数据权限校验)
     * @param ctx 用户上下文
     * @param pushBudgetInfo 预算信息
     * @return 校验失败时返回错误信息, 成功返回null
     */
    String update(UserContext ctx, PushBudgetInfo pushBudgetInfo) throws Exception;

    /**
     * 推送预算删除(含数据权限校验)
     * ids格式: product_code|push_server，多个以英文逗号分隔
     * @param ctx 用户上下文
     * @param ids id字符串
     * @return
     */
    void delete(UserContext ctx, String ids) throws Exception;
}
