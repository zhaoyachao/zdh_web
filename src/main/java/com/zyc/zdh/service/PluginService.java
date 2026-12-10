package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.PluginInfo;

import java.util.List;

/**
 * 智能营销-插件业务服务
 * 负责数据权限校验、插件查询/新增/更新/删除
 * 用户账号及相关信息通过UserContext传入
 */
public interface PluginService {

    /**
     * 根据条件模糊查询插件列表(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param plugin_name 关键字
     * @param product_code 产品code
     * @param dim_group 维度-归属组
     * @return
     */
    List<PluginInfo> selectByParams(UserContext ctx, String plugin_name, String product_code, String dim_group) throws Exception;

    /**
     * 根据主键查询插件明细(含数据权限校验)
     * @param ctx 用户上下文
     * @param id 主键ID
     * @return
     */
    PluginInfo selectById(UserContext ctx, String id) throws Exception;

    /**
     * 根据插件code查询插件明细(含数据权限校验)
     * @param ctx 用户上下文
     * @param plugin_code 插件code
     * @param product_code 产品code
     * @return
     */
    PluginInfo selectByCode(UserContext ctx, String plugin_code, String product_code) throws Exception;

    /**
     * 更新插件(含参数json组装与数据权限校验)
     * @param ctx 用户上下文
     * @param pluginInfo 插件信息
     * @param param_code 参数code
     * @param param_context 参数说明
     * @param param_type 参数类型
     * @param param_operate 参数操作符
     * @param param_value 参数可选值
     * @return 更新后的插件信息
     */
    PluginInfo update(UserContext ctx, PluginInfo pluginInfo, String[] param_code, String[] param_context, String[] param_type, String[] param_operate, String[] param_value) throws Exception;

    /**
     * 新增插件(含参数json组装与数据权限校验)
     * @param ctx 用户上下文
     * @param pluginInfo 插件信息
     * @param param_code 参数code
     * @param param_context 参数说明
     * @param param_type 参数类型
     * @param param_operate 参数操作符
     * @param param_value 参数可选值
     * @return 新增后的插件信息
     */
    PluginInfo add(UserContext ctx, PluginInfo pluginInfo, String[] param_code, String[] param_context, String[] param_type, String[] param_operate, String[] param_value) throws Exception;

    /**
     * 批量删除插件(含数据权限校验, 逻辑删除)
     * @param ctx 用户上下文
     * @param ids id数组
     * @return
     */
    int delete(UserContext ctx, String[] ids) throws Exception;
}
