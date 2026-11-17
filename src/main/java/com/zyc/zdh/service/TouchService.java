package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.TouchConfigInfo;

import java.util.List;

/**
 * 智能营销-过滤规则(触达配置)业务服务
 * 负责数据权限校验、触达配置增删改查
 * 用户账号及相关信息通过UserContext传入
 */
public interface TouchService {

    /**
     * 触达配置列表(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param touch_context 关键字
     * @param product_code 产品code
     * @param dim_group 维度-归属组
     * @param limit 分页大小
     * @param offset 偏移量
     * @return
     */
    PageResult<List<TouchConfigInfo>> touchList(UserContext ctx, String touch_context, String product_code, String dim_group, int limit, int offset) throws Exception;

    /**
     * 触达明细(含产品+归属组权限校验)
     * @param ctx 用户上下文
     * @param id 主键ID
     * @return
     */
    TouchConfigInfo touchDetail(UserContext ctx, String id) throws Exception;

    /**
     * 触达配置更新(含数据权限校验)
     * @param ctx 用户上下文
     * @param touchConfigInfo 触达配置信息
     * @return
     */
    TouchConfigInfo touchUpdate(UserContext ctx, TouchConfigInfo touchConfigInfo) throws Exception;

    /**
     * 触达配置新增(含数据权限校验)
     * @param ctx 用户上下文
     * @param touchConfigInfo 触达配置信息
     */
    void touchAdd(UserContext ctx, TouchConfigInfo touchConfigInfo) throws Exception;

    /**
     * 触达配置删除(含数据权限校验, 逻辑删除)
     * @param ctx 用户上下文
     * @param ids id数组
     */
    void touchDelete(UserContext ctx, String[] ids) throws Exception;

    /**
     * 触达配置明细: 根据触达任务类型查询当前账号的配置
     * @param ctx 用户上下文
     * @param touch_task 触达任务类型,email,sms
     * @return
     */
    List<TouchConfigInfo> touchListByTask(UserContext ctx, String touch_task) throws Exception;
}
