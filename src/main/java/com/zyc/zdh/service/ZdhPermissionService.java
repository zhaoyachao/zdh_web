package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.PermissionDimensionValueInfo;
import com.zyc.zdh.entity.UserAndGroupPermissionDimensionValueInfo;
import com.zyc.notscan.BaseMapper;

import java.util.List;
import java.util.Map;

public interface ZdhPermissionService {

    public Map<String, Map<String,String>> get_dim_value_attr_by_user_account(String product_code, String user_account, String user_group, String dim_code) throws Exception;

    public List<PermissionDimensionValueInfo> get_dim_value_list(String product_code, String dim_code) throws Exception;

    public List<PermissionDimensionValueInfo> get_dim_value_list_by_user(String product_code,String user_account, String user_group, String dim_code) throws Exception;

    public List<PermissionDimensionValueInfo> get_dim_product(String product_code,String user_account, String user_group) throws Exception;

    public List<PermissionDimensionValueInfo> get_dim_group(String product_code,String user_account, String user_group) throws Exception;

    public List<String> dim_value2code(List<PermissionDimensionValueInfo> permissionDimensionValueInfos) throws Exception;

    public String get_user_group_by_user(String product_code, String user_account) throws Exception;

    /**
     * 根据账号和用户组获取绑定维度信息
     * @param user_account
     * @param user_group
     * @return
     * @throws Exception
     */
    public UserAndGroupPermissionDimensionValueInfo get_dim_permission(String product_code, String user_account, String user_group) throws Exception;

    public String getProductCodeByWechatChannel(String wechat_channel);

    /* ==================== 以下为基于UserContext的数据权限校验方法(供service层使用) ==================== */

    /**
     * 获取用户绑定的产品信息与【归属组】信息(支持缓存查询)
     * @param ctx 用户上下文
     * @return dim_groups: 归属组集合, product_codes: 产品集合
     */
    public Map<String, List<String>> dynamicPermissionByProductAndGroup(UserContext ctx) throws Exception;

    /**
     * 通过指定产品和用户组校验是否有对应(增,删,改,查)权限
     * @param ctx 用户上下文
     * @param product_code 产品code
     * @param dim_group 维度-归属组
     * @param actions 权限动作
     */
    public void checkAttrPermissionByProductAndDimGroup(UserContext ctx, String product_code, String dim_group, String[] actions) throws Exception;

    /**
     * 通过主键查询信息,并验证是否有产品和用户组对应(增,删,改,查)权限
     * @param ctx 用户上下文
     * @param baseMapper 数据mapper
     * @param table 表名
     * @param ids 主键集合
     * @param actions 权限动作
     */
    public void checkAttrPermissionByIds(UserContext ctx, BaseMapper baseMapper, String table, String[] ids, String[] actions) throws Exception;

    /**
     * 对查询结果列表生成动态权限(产品线/归属组/微信服务号)
     * @param ctx 用户上下文
     * @param list 查询结果
     */
    public void dynamicAuth(UserContext ctx, List list) throws Exception;
}
