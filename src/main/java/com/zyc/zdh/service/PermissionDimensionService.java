package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.PermissionDimensionInfo;

import java.util.List;

/**
 * 维度信息业务服务
 * 负责维度信息的数据权限校验与增删改查
 * 用户账号及相关信息通过UserContext传入
 */
public interface PermissionDimensionService {

    /**
     * 根据产品code查询维度列表(含数据权限校验)
     * @param ctx 用户上下文
     * @param product_code 产品code
     * @return
     */
    List<PermissionDimensionInfo> listByProductCode(UserContext ctx, String product_code) throws Exception;

    /**
     * 分页查询维度信息列表(含数据权限校验)
     * @param ctx 用户上下文
     * @param context 关键字
     * @param product_code 产品code
     * @param limit 分页大小
     * @param offset 偏移量
     * @return
     */
    PageResult<List<PermissionDimensionInfo>> listByPage(UserContext ctx, String context, String product_code, int limit, int offset) throws Exception;

    /**
     * 查询维度信息明细(含数据权限校验)
     * @param ctx 用户上下文
     * @param id 主键ID
     * @return
     */
    PermissionDimensionInfo detail(UserContext ctx, String id) throws Exception;

    /**
     * 更新维度信息(含数据权限校验)
     * @param ctx 用户上下文
     * @param permissionDimensionInfo 维度信息
     * @return
     */
    PermissionDimensionInfo update(UserContext ctx, PermissionDimensionInfo permissionDimensionInfo) throws Exception;

    /**
     * 新增维度信息(含数据权限校验)
     * @param ctx 用户上下文
     * @param permissionDimensionInfo 维度信息
     * @return
     */
    PermissionDimensionInfo add(UserContext ctx, PermissionDimensionInfo permissionDimensionInfo) throws Exception;

    /**
     * 批量删除维度信息(含数据权限校验, 逻辑删除)
     * @param ctx 用户上下文
     * @param ids id数组
     */
    void delete(UserContext ctx, String[] ids) throws Exception;
}
