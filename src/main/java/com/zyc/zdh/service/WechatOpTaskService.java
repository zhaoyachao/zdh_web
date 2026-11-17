package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.WechatOpTask;

import java.util.List;

/**
 * 运营任务管理业务服务
 * 负责数据权限校验、微信渠道过滤、运营任务查询/新增/更新/删除及cron下次执行时间计算
 * 用户账号及相关信息通过UserContext传入
 */
public interface WechatOpTaskService {

    /**
     * 运营任务分页列表(含微信渠道数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param context 关键字
     * @param product_code 产品code
     * @param status 任务状态
     * @param limit 分页大小
     * @param offset 分页下标
     * @return
     */
    PageResult<List<WechatOpTask>> listByPage(UserContext ctx, String context, String product_code, String status,
                                              int limit, int offset) throws Exception;

    /**
     * 运营任务明细(含数据权限校验)
     * @param ctx 用户上下文
     * @param id 主键ID
     * @return
     */
    WechatOpTask detail(UserContext ctx, String id) throws Exception;

    /**
     * 运营任务新增(自动计算下次执行时间, 含数据权限校验)
     * @param ctx 用户上下文
     * @param task 任务信息
     * @return
     */
    WechatOpTask add(UserContext ctx, WechatOpTask task) throws Exception;

    /**
     * 运营任务更新(重新计算下次执行时间, 含数据权限校验)
     * @param ctx 用户上下文
     * @param task 任务信息
     * @return
     */
    WechatOpTask update(UserContext ctx, WechatOpTask task) throws Exception;

    /**
     * 运营任务删除(含数据权限校验, 逻辑删除)
     * @param ctx 用户上下文
     * @param ids id数组
     */
    void delete(UserContext ctx, String[] ids) throws Exception;
}
