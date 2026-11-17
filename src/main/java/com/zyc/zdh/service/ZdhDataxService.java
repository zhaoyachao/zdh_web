package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.EtlTaskDataxInfo;
import com.zyc.zdh.entity.PageResult;

import java.util.List;

/**
 * ETL-datax任务业务服务
 * 负责datax任务查询(含数据权限过滤与动态权限)、新增/更新(含更新日志)/删除
 * 用户账号及相关信息通过UserContext传入
 */
public interface ZdhDataxService {

    /**
     * 查询datax任务列表(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param datax_context 关键字
     * @param id 主键ID
     * @return 任务列表
     */
    List<EtlTaskDataxInfo> list(UserContext ctx, String datax_context, String id) throws Exception;

    /**
     * 分页查询datax任务列表(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param datax_context 关键字
     * @param id 主键ID
     * @param limit 分页大小
     * @param offset 偏移量
     * @return 分页结果
     */
    PageResult<List<EtlTaskDataxInfo>> listByPage(UserContext ctx, String datax_context, String id,
                                                  Integer limit, Integer offset) throws Exception;

    /**
     * 批量删除datax任务(逻辑删除,含权限校验)
     * @param ctx 用户上下文
     * @param ids id数组
     * @return 删除行数
     */
    int delete(UserContext ctx, String[] ids) throws Exception;

    /**
     * 新增datax任务(含权限校验,含更新日志写入)
     * @param ctx 用户上下文
     * @param etlTaskDataxInfo 任务信息
     */
    void add(UserContext ctx, EtlTaskDataxInfo etlTaskDataxInfo) throws Exception;

    /**
     * 更新datax任务(含新旧数据权限校验,含更新日志写入)
     * @param ctx 用户上下文
     * @param etlTaskDataxInfo 任务信息
     */
    void update(UserContext ctx, EtlTaskDataxInfo etlTaskDataxInfo) throws Exception;
}
