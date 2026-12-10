package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.FunctionInfo;
import com.zyc.zdh.entity.PageResult;

import java.util.List;

/**
 * 函数信息业务服务
 * 负责数据权限校验、函数信息查询/新增/更新/删除及函数脚本执行
 * 用户账号及相关信息通过UserContext传入
 */
public interface FunctionService {

    /**
     * 根据条件模糊查询函数信息列表(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param context 关键字
     * @param product_code 产品code
     * @return
     */
    List<FunctionInfo> selectByParams(UserContext ctx, String context, String product_code) throws Exception;

    /**
     * 根据条件模糊分页查询函数信息列表(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param context 关键字
     * @param product_code 产品code
     * @param limit 分页大小
     * @param offset 分页下标
     * @return
     */
    PageResult<List<FunctionInfo>> selectByParamsByPage(UserContext ctx, String context, String product_code, int limit, int offset) throws Exception;

    /**
     * 根据主键查询函数明细(含数据权限校验)
     * @param ctx 用户上下文
     * @param id 主键ID
     * @return
     */
    FunctionInfo selectById(UserContext ctx, String id) throws Exception;

    /**
     * 更新函数信息(含参数json组装)
     * @param ctx 用户上下文
     * @param functionInfo 函数信息
     * @param param_code 参数code数组
     * @param param_context 参数说明数组
     * @param param_type 参数类型数组
     * @param param_value 参数值数组
     * @return 更新后的函数信息
     */
    FunctionInfo update(UserContext ctx, FunctionInfo functionInfo, String[] param_code, String[] param_context, String[] param_type, String[] param_value) throws Exception;

    /**
     * 新增函数信息(含参数json组装)
     * @param ctx 用户上下文
     * @param functionInfo 函数信息
     * @param param_code 参数code数组
     * @param param_context 参数说明数组
     * @param param_type 参数类型数组
     * @param param_value 参数值数组
     * @return 新增后的函数信息
     */
    FunctionInfo add(UserContext ctx, FunctionInfo functionInfo, String[] param_code, String[] param_context, String[] param_type, String[] param_value) throws Exception;

    /**
     * 批量删除函数信息(含数据权限校验, 逻辑删除)
     * @param ctx 用户上下文
     * @param ids id数组
     * @return
     */
    int delete(UserContext ctx, String[] ids) throws Exception;

    /**
     * 根据函数名查询函数明细(含数据权限校验)
     * @param ctx 用户上下文
     * @param function_name 函数名
     * @param product_code 产品code
     * @return
     */
    FunctionInfo selectByCode(UserContext ctx, String function_name, String product_code) throws Exception;

    /**
     * 函数测试执行(支持三方jar加载与脚本执行)
     * @param ctx 用户上下文
     * @param id 函数ID
     * @param param_value 参数值数组
     * @return 执行结果
     */
    Object execute(UserContext ctx, String id, String[] param_value) throws Exception;
}
