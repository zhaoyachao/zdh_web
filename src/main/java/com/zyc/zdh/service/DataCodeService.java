package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.DataCodeInfo;
import com.zyc.zdh.entity.PageResult;

import java.util.List;

/**
 * data节点配置业务服务
 * 负责数据权限校验、code唯一性校验与data节点配置增删改查
 * 用户账号及相关信息通过UserContext传入
 */
public interface DataCodeService {

    /**
     * 查询data节点配置列表(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param context 关键字
     * @param product_code 产品code
     * @param dim_group 归属组
     * @return
     */
    List<DataCodeInfo> selectByParams(UserContext ctx, String context, String product_code, String dim_group) throws Exception;

    /**
     * 分页查询data节点配置列表(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param context 关键字
     * @param product_code 产品code
     * @param dim_group 归属组code
     * @param limit 分页大小
     * @param offset 分页下标
     * @return
     */
    PageResult<List<DataCodeInfo>> selectByParamsByPage(UserContext ctx, String context, String product_code,
                                                        String dim_group, int limit, int offset) throws Exception;

    /**
     * 根据id查询data节点配置明细(含数据权限校验)
     * @param ctx 用户上下文
     * @param id 主键ID
     * @return
     */
    DataCodeInfo selectById(UserContext ctx, String id) throws Exception;

    /**
     * 更新data节点配置(含code唯一性校验与数据权限校验)
     * code不唯一时返回null
     * @param ctx 用户上下文
     * @param dataCodeInfo data节点配置
     * @return 更新后的data节点配置, code不唯一时返回null
     */
    DataCodeInfo update(UserContext ctx, DataCodeInfo dataCodeInfo) throws Exception;

    /**
     * 新增data节点配置(含code唯一性校验与数据权限校验)
     * code不唯一时返回null
     * @param ctx 用户上下文
     * @param dataCodeInfo data节点配置
     * @return 新增后的data节点配置, code不唯一时返回null
     */
    DataCodeInfo add(UserContext ctx, DataCodeInfo dataCodeInfo) throws Exception;

    /**
     * 批量删除data节点配置(含数据权限校验, 逻辑删除)
     * @param ctx 用户上下文
     * @param ids id数组
     */
    void delete(UserContext ctx, String[] ids) throws Exception;
}
