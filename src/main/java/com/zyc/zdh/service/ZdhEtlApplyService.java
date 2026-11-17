package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.EtlApplyTaskInfo;
import com.zyc.zdh.entity.EtlTaskInfo;
import com.zyc.zdh.entity.PageResult;

import java.util.List;

/**
 * 申请源ETL任务业务服务
 * 负责数据权限校验、申请源任务增删改查(含外部上传路径补全与更新日志)与分页查询
 * 用户账号及相关信息通过UserContext传入
 */
public interface ZdhEtlApplyService {

    /**
     * 根据id查询申请源任务明细(含数据权限校验)
     * @param ctx 用户上下文
     * @param id 数据发布ID
     * @return
     */
    EtlApplyTaskInfo selectById(UserContext ctx, String id) throws Exception;

    /**
     * 根据条件模糊查询申请源ETL任务信息(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param etl_context 关键字
     * @param file_name 数据源关键字
     * @param product_code 产品编码
     * @param dim_group 维度组
     * @return
     */
    List<EtlTaskInfo> selectByParams(UserContext ctx, String etl_context, String file_name,
                                     String product_code, String dim_group) throws Exception;

    /**
     * 根据条件模糊分页查询申请源ETL任务信息(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param etl_context 关键字
     * @param file_name 数据源关键字
     * @param product_code 产品编码
     * @param dim_group 维度组
     * @param limit 分页大小
     * @param offset 偏移量
     * @return
     */
    PageResult<List<EtlTaskInfo>> selectByParamsByPage(UserContext ctx, String etl_context, String file_name,
                                                       String product_code, String dim_group,
                                                       Integer limit, Integer offset) throws Exception;

    /**
     * 批量删除申请源ETL任务(含数据权限校验, 逻辑删除)
     * @param ctx 用户上下文
     * @param ids id数组
     * @return
     */
    int deleteTasks(UserContext ctx, String[] ids) throws Exception;

    /**
     * 新增申请源ETL任务(含数据权限校验)
     * 含更新日志写入
     * @param ctx 用户上下文
     * @param etlApplyTaskInfo 任务信息
     * @return
     */
    int addTask(UserContext ctx, EtlApplyTaskInfo etlApplyTaskInfo) throws Exception;

    /**
     * 更新申请源ETL任务(含数据权限校验)
     * 输入数据源类型是外部上传时补充文件服务器路径, 含更新日志写入
     * @param ctx 用户上下文
     * @param etlApplyTaskInfo 任务信息
     * @return
     */
    int updateTask(UserContext ctx, EtlApplyTaskInfo etlApplyTaskInfo) throws Exception;
}
