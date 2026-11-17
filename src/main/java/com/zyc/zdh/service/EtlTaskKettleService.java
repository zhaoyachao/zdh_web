package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.EtlTaskKettleInfo;
import com.zyc.zdh.entity.PageResult;

import java.util.HashMap;
import java.util.List;

/**
 * kettle任务业务服务
 * 负责数据权限校验、kettle任务查询/新增/更新/删除、kettle仓库job/trans列表查询
 * 用户账号及相关信息通过UserContext传入
 */
public interface EtlTaskKettleService {

    /**
     * 根据条件查询kettle任务(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param context 关键字
     * @param product_code 产品code
     * @param dim_group 归属组code
     * @return
     */
    List<EtlTaskKettleInfo> selectByParams(UserContext ctx, String context, String product_code, String dim_group) throws Exception;

    /**
     * 根据条件分页查询kettle任务(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param context 关键字
     * @param product_code 产品code
     * @param dim_group 归属组code
     * @param limit 分页大小
     * @param offset 分页下标
     * @return
     */
    PageResult<List<EtlTaskKettleInfo>> selectByParamsByPage(UserContext ctx, String context, String product_code,
                                                             String dim_group, int limit, int offset) throws Exception;

    /**
     * kettle任务明细(含数据权限校验)
     * @param ctx 用户上下文
     * @param id 主键ID
     * @return
     */
    EtlTaskKettleInfo selectById(UserContext ctx, String id) throws Exception;

    /**
     * kettle任务更新(含新旧数据数据权限校验)
     * @param ctx 用户上下文
     * @param etlTaskKettleInfo kettle任务信息
     * @return
     */
    EtlTaskKettleInfo update(UserContext ctx, EtlTaskKettleInfo etlTaskKettleInfo) throws Exception;

    /**
     * kettle任务新增(含数据权限校验)
     * @param ctx 用户上下文
     * @param etlTaskKettleInfo kettle任务信息
     * @return
     */
    EtlTaskKettleInfo add(UserContext ctx, EtlTaskKettleInfo etlTaskKettleInfo) throws Exception;

    /**
     * kettle任务删除(含数据权限校验, 逻辑删除)
     * @param ctx 用户上下文
     * @param ids id数组
     * @return
     */
    int delete(UserContext ctx, String[] ids) throws Exception;

    /**
     * kettle仓库job/trans列表查询(通过数据源连接kettle仓库)
     * @param search 关键字过滤
     * @param data_sources_choose_input 数据源ID
     * @param repository_name 存储库名
     * @param kettle_job_type 任务类型, job/trans
     * @return
     */
    List<HashMap<Object, Object>> listJobNames(String search, String data_sources_choose_input,
                                               String repository_name, String kettle_job_type) throws Exception;
}
