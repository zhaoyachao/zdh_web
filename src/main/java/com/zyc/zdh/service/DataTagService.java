package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.DataTagInfo;
import com.zyc.zdh.entity.PageResult;

import java.util.List;

/**
 * 数据标识业务服务
 * 负责数据权限校验、数据标识查询/新增/更新/删除
 * 2024-12-31 v5.6.0+版本废弃
 * 用户账号及相关信息通过UserContext传入
 */
@Deprecated
public interface DataTagService {

    /**
     * 根据条件分页查询数据标识(含动态权限生成)
     * @param ctx 用户上下文
     * @param tag_context 关键字
     * @param product_code 产品code
     * @param limit 分页大小
     * @param offset 分页下标
     * @return
     */
    PageResult<List<DataTagInfo>> selectByParamsByPage(UserContext ctx, String tag_context, String product_code,
                                                       int limit, int offset) throws Exception;

    /**
     * 根据产品代码获取数据标识
     * @param product_code 产品代码
     * @return
     */
    List<DataTagInfo> selectByProductCode(UserContext ctx, String product_code) throws Exception;

    /**
     * 数据标识明细
     * @param id 主键ID
     * @return
     */
    DataTagInfo selectById(UserContext ctx, String id) throws Exception;

    /**
     * 数据标识更新(含数据权限校验)
     * @param ctx 用户上下文
     * @param dataTagInfo 数据标识信息
     * @return
     */
    DataTagInfo update(UserContext ctx, DataTagInfo dataTagInfo) throws Exception;

    /**
     * 数据标识新增(含数据权限校验)
     * @param ctx 用户上下文
     * @param dataTagInfo 数据标识信息
     * @return
     */
    int add(UserContext ctx, DataTagInfo dataTagInfo) throws Exception;

    /**
     * 数据标识删除(含数据权限校验, 逻辑删除)
     * @param ctx 用户上下文
     * @param ids id数组
     * @return
     */
    int delete(UserContext ctx, String[] ids) throws Exception;
}
