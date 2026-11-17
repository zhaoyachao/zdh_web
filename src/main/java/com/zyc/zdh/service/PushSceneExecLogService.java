package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.PushSceneExecLog;

import java.util.List;

/**
 * 场景推送配置表业务服务
 * 负责数据权限校验、执行日志列表/明细查询、新增/更新/删除
 * 用户账号及相关信息通过UserContext传入
 */
public interface PushSceneExecLogService {

    /**
     * 场景推送配置表列表(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param context 关键字
     * @param product_code 产品code
     * @return
     */
    List<PushSceneExecLog> selectByParams(UserContext ctx, String context, String product_code) throws Exception;

    /**
     * 场景推送配置表分页列表(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param context 关键字
     * @param product_code 产品code
     * @param limit 分页大小
     * @param offset 分页下标
     * @return
     */
    PageResult<List<PushSceneExecLog>> selectByParamsByPage(UserContext ctx, String context, String product_code, int limit, int offset) throws Exception;

    /**
     * 场景推送配置表明细(含数据权限校验)
     * @param ctx 用户上下文
     * @param id 主键ID
     * @return
     */
    PushSceneExecLog selectById(UserContext ctx, String id) throws Exception;

    /**
     * 场景推送配置表更新(含数据权限校验)
     * @param ctx 用户上下文
     * @param pushSceneExecLog 配置信息
     * @return
     */
    PushSceneExecLog update(UserContext ctx, PushSceneExecLog pushSceneExecLog) throws Exception;

    /**
     * 场景推送配置表新增(含数据权限校验)
     * @param ctx 用户上下文
     * @param pushSceneExecLog 配置信息
     * @return
     */
    PushSceneExecLog add(UserContext ctx, PushSceneExecLog pushSceneExecLog) throws Exception;

    /**
     * 场景推送配置表删除(含数据权限校验, 逻辑删除)
     * @param ctx 用户上下文
     * @param ids id数组
     */
    void delete(UserContext ctx, String[] ids) throws Exception;
}
