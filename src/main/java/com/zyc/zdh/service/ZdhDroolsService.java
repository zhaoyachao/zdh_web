package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.EtlDroolsTaskInfo;

import java.util.List;

/**
 * drools任务业务服务
 * 负责数据权限校验与drools任务增删改查
 * 用户账号及相关信息通过UserContext传入
 */
public interface ZdhDroolsService {

    /**
     * 根据id查询drools任务(含数据权限校验)
     * @param ctx 用户上下文
     * @param id 主键ID
     * @return
     */
    EtlDroolsTaskInfo selectById(UserContext ctx, String id) throws Exception;

    /**
     * 根据条件模糊查询drools任务(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param etl_context 关键字
     * @param file_name 输出数据源关键字
     * @param product_code 产品编码
     * @param dim_group 维度组
     * @return
     */
    List<EtlDroolsTaskInfo> selectByParams(UserContext ctx, String etl_context, String file_name,
                                           String product_code, String dim_group) throws Exception;

    /**
     * 新增drools任务(含数据权限校验)
     * @param ctx 用户上下文
     * @param etlDroolsTaskInfo 任务信息
     * @return
     */
    int addTask(UserContext ctx, EtlDroolsTaskInfo etlDroolsTaskInfo) throws Exception;

    /**
     * 批量删除drools任务(含数据权限校验)
     * @param ctx 用户上下文
     * @param ids id数组
     */
    void deleteTasks(UserContext ctx, String[] ids) throws Exception;

    /**
     * 更新drools任务(含数据权限校验)
     * @param ctx 用户上下文
     * @param etlDroolsTaskInfo 任务信息
     * @return
     */
    int updateTask(UserContext ctx, EtlDroolsTaskInfo etlDroolsTaskInfo) throws Exception;
}
