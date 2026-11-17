package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.EtlTaskBatchInfo;

import java.util.List;

/**
 * 批量任务业务服务
 * 负责数据权限校验、批量任务增删改查与批量生成单源ETL任务
 * 用户账号及相关信息通过UserContext传入
 */
public interface ZdhEtlBatchService {

    /**
     * 根据id查询批量任务明细(含数据权限校验)
     * @param ctx 用户上下文
     * @param id 主键ID
     * @return
     */
    EtlTaskBatchInfo selectById(UserContext ctx, String id) throws Exception;

    /**
     * 根据条件模糊查询批量任务信息(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param etl_context 关键字
     * @param product_code 产品编码
     * @param dim_group 维度组
     * @return
     */
    List<EtlTaskBatchInfo> selectByParams(UserContext ctx, String etl_context,
                                          String product_code, String dim_group) throws Exception;

    /**
     * 批量删除批量任务信息(含数据权限校验, 逻辑删除)
     * @param ctx 用户上下文
     * @param ids id数组
     * @return
     */
    int deleteTasks(UserContext ctx, String[] ids) throws Exception;

    /**
     * 新增批量任务(含数据权限校验)
     * 含更新日志写入
     * @param ctx 用户上下文
     * @param etlTaskBatchInfo 批量任务信息
     * @return
     */
    int addTask(UserContext ctx, EtlTaskBatchInfo etlTaskBatchInfo) throws Exception;

    /**
     * 更新批量任务(含数据权限校验)
     * 含更新日志写入
     * @param ctx 用户上下文
     * @param etlTaskBatchInfo 批量任务信息
     * @return
     */
    int updateTask(UserContext ctx, EtlTaskBatchInfo etlTaskBatchInfo) throws Exception;

    /**
     * 批量生成单源ETL任务(含数据权限校验)
     * 拉取输入JDBC数据源下满足条件的表, 逐表生成单源ETL任务
     * @param ctx 用户上下文
     * @param etlTaskBatchInfo 批量任务信息
     * @return 满足条件并已生成任务的表名集合
     */
    List<String> createTasks(UserContext ctx, EtlTaskBatchInfo etlTaskBatchInfo) throws Exception;
}
