package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.PermissionDimensionInfo;
import com.zyc.zdh.entity.PermissionUserGroupDimensionValueInfo;

import java.util.List;

/**
 * 用户组维度关系信息业务服务
 * 负责用户组维度关系的数据权限校验与绑定/解绑/扩展属性维护
 * 用户账号及相关信息通过UserContext传入
 */
public interface PermissionUserGroupDimensionValueService {

    /**
     * 查询用户组绑定的维度列表(含数据权限校验)
     * @param ctx 用户上下文
     * @param context 关键字
     * @param product_code 产品code
     * @param group_code 用户组
     * @return
     */
    List<PermissionDimensionInfo> dimensionList(UserContext ctx, String context, String product_code, String group_code) throws Exception;

    /**
     * 查询用户组维度关系信息列表(含数据权限校验)
     * @param ctx 用户上下文
     * @param context 关键字
     * @param product_code 产品code
     * @param group_code 用户组
     * @param dim_code 维度code
     * @return
     */
    List<PermissionUserGroupDimensionValueInfo> list(UserContext ctx, String context, String product_code, String group_code, String dim_code) throws Exception;

    /**
     * 用户组维度绑定关系更新(含数据权限校验)
     * @param ctx 用户上下文
     * @param product_code 产品code
     * @param dim_code 维度code
     * @param group_code 用户组
     * @param dim_value_codes 维度值code
     */
    void updateBinding(UserContext ctx, String product_code, String dim_code, String group_code, String[] dim_value_codes) throws Exception;

    /**
     * 用户组维度删除绑定(含数据权限校验)
     * @param ctx 用户上下文
     * @param ids 维度id
     * @param group_code 用户组
     */
    void deleteBinding(UserContext ctx, String[] ids, String group_code) throws Exception;

    /**
     * 查询用户组维度扩展属性(含数据权限校验)
     * @param ctx 用户上下文
     * @param dim_value_code 维度值code
     * @param product_code 产品code
     * @param group_code 组code
     * @param dim_code 维度code
     * @return 未找到时返回null
     */
    PermissionUserGroupDimensionValueInfo attr(UserContext ctx, String dim_value_code, String product_code, String group_code, String dim_code) throws Exception;

    /**
     * 用户组维度扩展属性更新(含数据权限校验)
     * @param ctx 用户上下文
     * @param product_code 产品code
     * @param dim_code 维度code
     * @param group_code 用户组
     * @param dim_value_code 维度值code
     * @param add 新增开关
     * @param edit 编辑开关
     * @param del 删除开关
     * @param approve 审批开关
     * @param auto_attr 自动属性
     * @return
     */
    PermissionUserGroupDimensionValueInfo attrUpdate(UserContext ctx, String product_code, String dim_code, String group_code, String dim_value_code,
                                                     String add, String edit, String del, String approve, String auto_attr) throws Exception;
}
