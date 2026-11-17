package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.EtlTaskLogInfo;
import com.zyc.zdh.entity.PageResult;

import java.util.List;

/**
 * 日志采集任务业务服务
 * 负责数据权限校验与日志采集任务增删改查、分页查询
 * 用户账号及相关信息通过UserContext传入
 */
public interface ZdhEtlLogService {

    /**
     * 根据id查询日志采集任务明细(含数据权限校验)
     * @param ctx 用户上下文
     * @param id 主键ID
     * @return
     */
    EtlTaskLogInfo selectById(UserContext ctx, String id) throws Exception;

    /**
     * 根据条件模糊查询日志采集任务信息(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param log_context 关键字
     * @param product_code 产品编码
     * @param dim_group 维度组
     * @return
     */
    List<EtlTaskLogInfo> selectByParams(UserContext ctx, String log_context,
                                        String product_code, String dim_group) throws Exception;

    /**
     * 根据条件模糊分页查询日志采集任务信息(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param log_context 关键字
     * @param product_code 产品编码
     * @param dim_group 维度组
     * @param limit 分页大小
     * @param offset 偏移量
     * @return
     */
    PageResult<List<EtlTaskLogInfo>> selectByParamsByPage(UserContext ctx, String log_context,
                                                          String product_code, String dim_group,
                                                          Integer limit, Integer offset) throws Exception;

    /**
     * 批量删除日志采集任务(含数据权限校验, 逻辑删除)
     * @param ctx 用户上下文
     * @param ids id数组
     * @return
     */
    int deleteTasks(UserContext ctx, String[] ids) throws Exception;

    /**
     * 新增日志采集任务(含数据权限校验)
     * @param ctx 用户上下文
     * @param etlTaskLogInfo 任务信息
     * @return
     */
    int addTask(UserContext ctx, EtlTaskLogInfo etlTaskLogInfo) throws Exception;

    /**
     * 更新日志采集任务(含数据权限校验)
     * @param ctx 用户上下文
     * @param etlTaskLogInfo 任务信息
     * @return
     */
    int updateTask(UserContext ctx, EtlTaskLogInfo etlTaskLogInfo) throws Exception;
}
