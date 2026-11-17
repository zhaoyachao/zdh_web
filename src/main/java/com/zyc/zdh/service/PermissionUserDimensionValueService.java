package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.PermissionDimensionInfo;
import com.zyc.zdh.entity.PermissionUserDimensionValueInfo;

import java.util.List;

/**
 * 用户维度关系信息业务服务
 * 负责用户维度关系的数据权限校验与绑定/解绑/扩展属性维护
 * 用户账号及相关信息通过UserContext传入
 */
public interface PermissionUserDimensionValueService {

    /**
     * 查询用户绑定的维度列表(含数据权限校验)
     * @param ctx 用户上下文
     * @param context 关键字
     * @param product_code 产品code
     * @param user_account 账号
     * @return
     */
    List<PermissionDimensionInfo> dimensionList(UserContext ctx, String context, String product_code, String user_account) throws Exception;

    /**
     * 查询用户维度关系信息列表(含数据权限校验)
     * @param ctx 用户上下文
     * @param context 关键字
     * @param product_code 产品code
     * @param user_account 账号
     * @param dim_code 维度code
     * @return
     */
    List<PermissionUserDimensionValueInfo> list(UserContext ctx, String context, String product_code, String user_account, String dim_code) throws Exception;

    /**
     * 查询用户维度关系信息明细(含数据权限校验)
     * @param ctx 用户上下文
     * @param id 主键ID
     * @return
     */
    PermissionUserDimensionValueInfo detail(UserContext ctx, String id) throws Exception;

    /**
     * 用户维度删除绑定(含数据权限校验)
     * @param ctx 用户上下文
     * @param ids 维度id
     * @param user_account 账号
     */
    void deleteBinding(UserContext ctx, String[] ids, String user_account) throws Exception;

    /**
     * 用户维度绑定关系更新(含数据权限校验)
     * @param ctx 用户上下文
     * @param product_code 产品code
     * @param dim_code 维度code
     * @param user_account 账号
     * @param dim_value_codes 维度值code
     */
    void updateBinding(UserContext ctx, String product_code, String dim_code, String user_account, String[] dim_value_codes) throws Exception;

    /**
     * 查询用户维度扩展属性(含数据权限校验)
     * @param ctx 用户上下文
     * @param dim_value_code 维度值code
     * @param product_code 产品code
     * @param user_account 账号
     * @param dim_code 维度code
     * @return 未找到时返回null
     */
    PermissionUserDimensionValueInfo attr(UserContext ctx, String dim_value_code, String product_code, String user_account, String dim_code) throws Exception;

    /**
     * 用户维度扩展属性更新(含数据权限校验)
     * @param ctx 用户上下文
     * @param product_code 产品code
     * @param dim_code 维度code
     * @param user_account 账号
     * @param dim_value_code 维度值code
     * @param add 新增开关
     * @param edit 编辑开关
     * @param del 删除开关
     * @param approve 审批开关
     * @param auto_attr 自动属性
     * @return
     */
    PermissionUserDimensionValueInfo attrUpdate(UserContext ctx, String product_code, String dim_code, String user_account, String dim_value_code,
                                                String add, String edit, String del, String approve, String auto_attr) throws Exception;
}
