package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.PushTaskLog;

import java.util.List;

/**
 * 推送任务基础表业务服务
 * 负责数据权限校验、任务列表/明细查询、新增/更新/删除
 * 用户账号及相关信息通过UserContext传入
 */
public interface PushTaskService {

    /**
     * 推送任务基础表列表(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param context 关键字
     * @param product_code 产品code
     * @param dim_group 归属组code
     * @return
     */
    List<PushTaskLog> selectByParams(UserContext ctx, String context, String product_code, String dim_group) throws Exception;

    /**
     * 推送任务基础表分页列表(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param context 关键字
     * @param product_code 产品code
     * @param dim_group 归属组code
     * @param limit 分页大小
     * @param offset 分页下标
     * @return
     */
    PageResult<List<PushTaskLog>> selectByParamsByPage(UserContext ctx, String context, String product_code, String dim_group, int limit, int offset) throws Exception;

    /**
     * 推送任务基础表明细(含数据权限校验)
     * @param ctx 用户上下文
     * @param id 主键ID
     * @return
     */
    PushTaskLog selectById(UserContext ctx, String id) throws Exception;

    /**
     * 推送任务基础表更新(含数据权限校验)
     * @param ctx 用户上下文
     * @param pushTaskLog 任务信息
     * @return
     */
    PushTaskLog update(UserContext ctx, PushTaskLog pushTaskLog) throws Exception;

    /**
     * 推送任务基础表新增(含数据权限校验)
     * @param ctx 用户上下文
     * @param pushTaskLog 任务信息
     * @return
     */
    PushTaskLog add(UserContext ctx, PushTaskLog pushTaskLog) throws Exception;

    /**
     * 推送任务基础表删除(含数据权限校验, 逻辑删除)
     * @param ctx 用户上下文
     * @param ids id数组
     */
    void delete(UserContext ctx, String[] ids) throws Exception;

    /**
     * 推送任务基础表重试策略配置(含数据权限校验)
     * @param ctx 用户上下文
     * @param template_id 模板ID
     * @param acc 账号
     * @param push_servers 推送服务器列表
     * @param start_time 开始时间
     * @param end_time 结束时间
     * @param error_code 错误码
     * @param third_code 第三方错误码
     * @param request_id 请求ID
     * @param message_id 消息ID
     */
    void retryStrategy(UserContext ctx, String template_id, String acc, List<String> push_servers, Long start_time, Long end_time, String error_code, String third_code, Long request_id, Long message_id) throws Exception;
}
