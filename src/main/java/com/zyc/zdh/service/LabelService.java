package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.LabelInfo;

import java.util.List;

/**
 * 智能营销-标签业务服务
 * 负责数据权限校验、标签查询/新增/更新/删除/启停及在线标签值推送
 * 用户账号及相关信息通过UserContext传入
 */
public interface LabelService {

    /**
     * 根据条件模糊查询标签列表(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param label_context 关键字
     * @param label_use_type 标签使用场景
     * @param product_code 产品code
     * @return
     */
    List<LabelInfo> selectByParams(UserContext ctx, String label_context, String label_use_type, String product_code) throws Exception;

    /**
     * 根据主键查询标签明细(含数据权限校验)
     * @param ctx 用户上下文
     * @param id 主键ID
     * @return
     */
    LabelInfo selectById(UserContext ctx, String id) throws Exception;

    /**
     * 根据标签code查询标签明细(含数据权限校验)
     * @param ctx 用户上下文
     * @param label_code 标签code
     * @param label_use_type 标签使用场景
     * @return
     */
    LabelInfo selectByCode(UserContext ctx, String label_code, String label_use_type) throws Exception;

    /**
     * 更新标签(含参数json组装与数据权限校验)
     * @param ctx 用户上下文
     * @param labelInfo 标签信息
     * @param param_code 参数code
     * @param param_context 参数说明
     * @param param_type 参数类型
     * @param param_operate 参数操作符
     * @param param_value 参数可选值
     * @param param_enum_key 参数枚举key
     * @param param_return_type 参数返回类型
     * @return 更新后的标签信息
     */
    LabelInfo update(UserContext ctx, LabelInfo labelInfo, String[] param_code, String[] param_context, String[] param_type, String[] param_operate, String[] param_value, String[] param_enum_key, String[] param_return_type) throws Exception;

    /**
     * 新增标签(含参数json组装与数据权限校验)
     * @param ctx 用户上下文
     * @param labelInfo 标签信息
     * @param param_code 参数code
     * @param param_context 参数说明
     * @param param_type 参数类型
     * @param param_operate 参数操作符
     * @param param_value 参数可选值
     * @param param_enum_key 参数枚举key
     * @param param_return_type 参数返回类型
     * @return
     */
    int add(UserContext ctx, LabelInfo labelInfo, String[] param_code, String[] param_context, String[] param_type, String[] param_operate, String[] param_value, String[] param_enum_key, String[] param_return_type) throws Exception;

    /**
     * 批量删除标签(含数据权限校验, 逻辑删除)
     * @param ctx 用户上下文
     * @param ids id数组
     * @return
     */
    int delete(UserContext ctx, String[] ids) throws Exception;

    /**
     * 标签启用/禁用
     * @param ctx 用户上下文
     * @param id 标签ID
     * @return
     */
    int enable(UserContext ctx, String id) throws Exception;

    /**
     * 在线标签值新增(推送至变量服务)
     * @param ctx 用户上下文
     * @param labelInfo 标签信息
     * @param param_code 参数code
     * @param param_context 参数说明
     * @param param_type 参数类型
     * @param param_value 参数可选值
     * @param uid 账号
     */
    void onlineAddValue(UserContext ctx, LabelInfo labelInfo, String[] param_code, String[] param_context, String[] param_type, String[] param_value, String uid) throws Exception;
}
