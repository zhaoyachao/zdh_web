package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.EtlTaskFlinkInfo;
import com.zyc.zdh.entity.PageResult;

import java.util.List;

/**
 * FLINK采集任务业务服务
 * 负责数据权限校验、任务新增/更新(含更新日志)、逻辑删除与查询
 * 用户账号及相关信息通过UserContext传入
 */
public interface ZdhFlinkService {

    /**
     * 根据条件模糊查询flink任务(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param sql_context 任务说明关键字
     * @param id 任务id
     * @param product_code 产品编码
     * @param dim_group 维度组
     * @return
     */
    List<EtlTaskFlinkInfo> listByParams(UserContext ctx, String sql_context, String id,
                                        String product_code, String dim_group) throws Exception;

    /**
     * 根据条件模糊分页查询flink任务(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param sql_context 任务说明关键字
     * @param id 任务id
     * @param product_code 产品编码
     * @param dim_group 维度组
     * @param limit 分页大小
     * @param offset 偏移量
     * @return
     */
    PageResult<List<EtlTaskFlinkInfo>> listByParamsByPage(UserContext ctx, String sql_context, String id,
                                                          String product_code, String dim_group,
                                                          Integer limit, Integer offset) throws Exception;

    /**
     * 批量删除flink任务(含数据权限校验, 逻辑删除)
     * @param ctx 用户上下文
     * @param ids id数组
     * @return
     */
    int delete(UserContext ctx, String[] ids) throws Exception;

    /**
     * 新增flink任务(含数据权限校验), 含更新日志写入
     * @param ctx 用户上下文
     * @param etlTaskFlinkInfo 任务信息
     * @return
     */
    int add(UserContext ctx, EtlTaskFlinkInfo etlTaskFlinkInfo) throws Exception;

    /**
     * 更新flink任务(含数据权限校验), 含更新日志写入
     * @param ctx 用户上下文
     * @param etlTaskFlinkInfo 任务信息
     * @return
     */
    int update(UserContext ctx, EtlTaskFlinkInfo etlTaskFlinkInfo) throws Exception;
}
