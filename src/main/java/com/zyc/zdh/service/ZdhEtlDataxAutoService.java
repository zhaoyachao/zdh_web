package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.EtlTaskDataxAutoInfo;
import com.zyc.zdh.entity.PageResult;

import java.util.List;

/**
 * datax ETL任务业务服务
 * 负责数据权限校验与datax ETL任务增删改查、分页查询
 * 用户账号及相关信息通过UserContext传入
 */
public interface ZdhEtlDataxAutoService {

    /**
     * 根据id查询datax ETL任务明细(含数据权限校验)
     * @param ctx 用户上下文
     * @param id 主键ID
     * @return
     */
    EtlTaskDataxAutoInfo selectById(UserContext ctx, String id) throws Exception;

    /**
     * 根据条件模糊分页查询datax ETL任务信息(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param etl_context 关键字
     * @param file_name 数据源关键字
     * @param product_code 产品编码
     * @param dim_group 维度组
     * @param limit 分页大小
     * @param offset 偏移量
     * @return
     */
    PageResult<List<EtlTaskDataxAutoInfo>> selectByParamsByPage(UserContext ctx, String etl_context, String file_name,
                                                                String product_code, String dim_group,
                                                                int limit, int offset) throws Exception;

    /**
     * 查询全部datax ETL任务信息(含数据权限过滤)
     * @param ctx 用户上下文
     * @return
     */
    List<EtlTaskDataxAutoInfo> selectAll(UserContext ctx) throws Exception;

    /**
     * 批量删除datax ETL任务(含数据权限校验, 逻辑删除)
     * @param ctx 用户上下文
     * @param ids id数组
     * @return
     */
    int deleteTasks(UserContext ctx, String[] ids) throws Exception;

    /**
     * 新增datax ETL任务(含数据权限校验)
     * @param ctx 用户上下文
     * @param etlTaskDataxAutoInfo 任务信息
     * @return
     */
    int addTask(UserContext ctx, EtlTaskDataxAutoInfo etlTaskDataxAutoInfo) throws Exception;

    /**
     * 更新datax ETL任务(含数据权限校验)
     * @param ctx 用户上下文
     * @param etlTaskDataxAutoInfo 任务信息
     * @return
     */
    int updateTask(UserContext ctx, EtlTaskDataxAutoInfo etlTaskDataxAutoInfo) throws Exception;
}
