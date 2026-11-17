package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.PermissionDimensionValueInfo;
import com.zyc.zdh.entity.PermissionDimensionValueNodeInfo;

import java.util.List;

/**
 * 维度值信息业务服务
 * 负责维度值信息的数据权限校验与增删改查
 * 用户账号及相关信息通过UserContext传入
 */
public interface PermissionDimensionValueService {

    /**
     * 查询维度值树形节点列表(含数据权限校验)
     * @param ctx 用户上下文
     * @param product_code 产品代码
     * @param dim_code 维度code
     * @return
     */
    List<PermissionDimensionValueNodeInfo> nodeList(UserContext ctx, String product_code, String dim_code) throws Exception;

    /**
     * 查询维度值信息列表(含数据权限校验)
     * @param ctx 用户上下文
     * @param product_code 产品代码
     * @param dim_code 维度code
     * @return
     */
    List<PermissionDimensionValueInfo> list(UserContext ctx, String product_code, String dim_code) throws Exception;

    /**
     * 根据维度值code查询维度值明细(含数据权限校验)
     * @param ctx 用户上下文
     * @param product_code 产品code
     * @param dim_code 维度code
     * @param dim_value_code 维度值code
     * @return
     */
    PermissionDimensionValueInfo detailByCode(UserContext ctx, String product_code, String dim_code, String dim_value_code) throws Exception;

    /**
     * 根据主键查询维度值明细(含数据权限校验)
     * @param ctx 用户上下文
     * @param id 主键ID
     * @return
     */
    PermissionDimensionValueInfo detail(UserContext ctx, String id) throws Exception;

    /**
     * 更新维度值信息(含数据权限校验)
     * @param ctx 用户上下文
     * @param permissionDimensionValueInfo 维度值信息
     * @return
     */
    PermissionDimensionValueInfo update(UserContext ctx, PermissionDimensionValueInfo permissionDimensionValueInfo) throws Exception;

    /**
     * 更新维度值父节点(含数据权限校验)
     * @param ctx 用户上下文
     * @param permissionDimensionValueInfo 维度值信息
     * @return
     */
    PermissionDimensionValueInfo updateParent(UserContext ctx, PermissionDimensionValueInfo permissionDimensionValueInfo) throws Exception;

    /**
     * 新增维度值信息(含数据权限校验)
     * @param ctx 用户上下文
     * @param permissionDimensionValueInfo 维度值信息
     * @return
     */
    PermissionDimensionValueInfo add(UserContext ctx, PermissionDimensionValueInfo permissionDimensionValueInfo) throws Exception;

    /**
     * 删除维度值信息(含数据权限校验, 逻辑删除)
     * @param ctx 用户上下文
     * @param id 主键ID
     */
    void delete(UserContext ctx, String id) throws Exception;
}
