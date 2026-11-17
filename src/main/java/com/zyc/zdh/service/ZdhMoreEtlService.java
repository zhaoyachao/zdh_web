package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.EtlMoreTaskInfo;
import com.zyc.zdh.entity.PageResult;

import java.util.List;

/**
 * 多源ETL任务业务服务
 * 负责数据权限校验、任务新增/更新、逻辑删除与查询
 * 用户账号及相关信息通过UserContext传入
 */
public interface ZdhMoreEtlService {

    /**
     * 根据指定任务id查询多源任务(含产品与归属组权限校验)
     * @param ctx 用户上下文
     * @param id 任务id
     * @return
     */
    EtlMoreTaskInfo detail(UserContext ctx, String id) throws Exception;

    /**
     * 根据条件模糊查询多源ETL任务信息(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param etl_context 任务说明关键字
     * @param file_name 输出文件名/表名关键字
     * @param product_code 产品编码
     * @param dim_group 维度组
     * @return
     */
    List<EtlMoreTaskInfo> listByParams(UserContext ctx, String etl_context, String file_name,
                                       String product_code, String dim_group) throws Exception;

    /**
     * 根据条件模糊分页查询多源ETL任务信息(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param etl_context 任务说明关键字
     * @param file_name 输出文件名/表名关键字
     * @param product_code 产品编码
     * @param dim_group 维度组
     * @param limit 分页大小
     * @param offset 偏移量
     * @return
     */
    PageResult<List<EtlMoreTaskInfo>> listByParamsByPage(UserContext ctx, String etl_context, String file_name,
                                                         String product_code, String dim_group,
                                                         Integer limit, Integer offset) throws Exception;

    /**
     * 新增多源ETL任务(含数据权限校验)
     * @param ctx 用户上下文
     * @param etlMoreTaskInfo 任务信息
     * @return
     */
    int add(UserContext ctx, EtlMoreTaskInfo etlMoreTaskInfo) throws Exception;

    /**
     * 批量删除多源ETL任务(含数据权限校验, 逻辑删除)
     * @param ctx 用户上下文
     * @param ids id数组
     * @return
     */
    int delete(UserContext ctx, String[] ids) throws Exception;

    /**
     * 更新多源ETL任务(含数据权限校验)
     * @param ctx 用户上下文
     * @param etlMoreTaskInfo 任务信息
     * @return
     */
    int update(UserContext ctx, EtlMoreTaskInfo etlMoreTaskInfo) throws Exception;
}
