package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.PushParamInfo;

import java.util.List;

/**
 * 模版参数配置业务服务
 * 负责数据权限校验、参数编码唯一性校验、参数列表/明细查询与新增/更新/逻辑删除
 * 用户账号及相关信息通过UserContext传入
 */
public interface PushParamService {

    /**
     * 按条件查询模版参数配置列表(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param context 关键字
     * @param product_code 产品code
     * @return
     */
    List<PushParamInfo> list(UserContext ctx, String context, String product_code) throws Exception;

    /**
     * 按条件分页查询模版参数配置列表(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param context 关键字
     * @param product_code 产品code
     * @param limit 分页大小
     * @param offset 分页下标
     * @return
     */
    PageResult<List<PushParamInfo>> listByPage(UserContext ctx, String context, String product_code,
                                               int limit, int offset) throws Exception;

    /**
     * 查询模版参数配置明细(含数据权限校验)
     * @param ctx 用户上下文
     * @param id 主键ID
     * @return
     */
    PushParamInfo detail(UserContext ctx, String id) throws Exception;

    /**
     * 新增模版参数配置(含数据权限校验与参数编码唯一性校验)
     * @param ctx 用户上下文
     * @param pushParamInfo 参数配置
     * @return 校验失败时返回错误信息, 成功返回null
     */
    String add(UserContext ctx, PushParamInfo pushParamInfo) throws Exception;

    /**
     * 更新模版参数配置(含数据权限校验与参数编码唯一性校验, 排除自身)
     * @param ctx 用户上下文
     * @param pushParamInfo 参数配置
     * @return 校验失败时返回错误信息, 成功返回null
     */
    String update(UserContext ctx, PushParamInfo pushParamInfo) throws Exception;

    /**
     * 批量逻辑删除模版参数配置(含数据权限校验)
     * @param ctx 用户上下文
     * @param ids id数组
     * @return
     */
    void delete(UserContext ctx, String[] ids) throws Exception;
}
