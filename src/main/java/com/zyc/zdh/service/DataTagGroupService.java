package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.DataTagGroupInfo;

import java.util.List;

/**
 * 数据标识组业务服务
 * 负责数据权限校验、数据标识组查询/新增/更新/删除
 * 2024-12-31 v5.6.0+版本废弃
 * 用户账号及相关信息通过UserContext传入
 */
@Deprecated
public interface DataTagGroupService {

    /**
     * 根据条件查询数据标识组(含动态权限生成)
     * @param ctx 用户上下文
     * @param tag_context 关键字
     * @param product_code 产品code
     * @return
     */
    List<DataTagGroupInfo> selectByParams(UserContext ctx, String tag_context, String product_code) throws Exception;

    /**
     * 数据标识组明细
     * @param id 主键ID
     * @return
     */
    DataTagGroupInfo selectById(String id) throws Exception;

    /**
     * 数据标识组更新(含数据权限校验)
     * @param ctx 用户上下文
     * @param dataTagGroupInfo 数据标识组信息
     * @return
     */
    int update(UserContext ctx, DataTagGroupInfo dataTagGroupInfo) throws Exception;

    /**
     * 数据标识组新增(含数据权限校验)
     * @param ctx 用户上下文
     * @param dataTagGroupInfo 数据标识组信息
     * @return
     */
    int add(UserContext ctx, DataTagGroupInfo dataTagGroupInfo) throws Exception;

    /**
     * 数据标识组删除(含数据权限校验, 逻辑删除)
     * @param ctx 用户上下文
     * @param ids id数组
     * @return
     */
    int delete(UserContext ctx, String[] ids) throws Exception;
}
