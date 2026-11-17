package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.PushConfigInfo;

import java.util.List;

/**
 * push 通用配置业务服务
 * 负责数据权限校验、通用配置列表/明细查询与新增/更新/逻辑删除
 * 用户账号及相关信息通过UserContext传入
 */
public interface PushConfigService {

    /**
     * 按条件查询push 通用配置列表(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param context 关键字
     * @param product_code 产品
     * @return
     */
    List<PushConfigInfo> list(UserContext ctx, String context, String product_code) throws Exception;

    /**
     * 按条件分页查询push 通用配置列表(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param context 关键字
     * @param product_code 产品code
     * @param limit 分页大小
     * @param offset 分页下标
     * @return
     */
    PageResult<List<PushConfigInfo>> listByPage(UserContext ctx, String context, String product_code,
                                                int limit, int offset) throws Exception;

    /**
     * 查询push 通用配置明细(含数据权限校验)
     * @param ctx 用户上下文
     * @param id 主键ID
     * @return
     */
    PushConfigInfo detail(UserContext ctx, String id) throws Exception;

    /**
     * 更新push 通用配置(含数据权限校验)
     * @param ctx 用户上下文
     * @param pushConfigInfo 通用配置
     * @return
     */
    void update(UserContext ctx, PushConfigInfo pushConfigInfo) throws Exception;

    /**
     * 新增push 通用配置(含数据权限校验)
     * @param ctx 用户上下文
     * @param pushConfigInfo 通用配置
     * @return
     */
    void add(UserContext ctx, PushConfigInfo pushConfigInfo) throws Exception;

    /**
     * 批量逻辑删除push 通用配置(含数据权限校验)
     * @param ctx 用户上下文
     * @param ids id数组
     * @return
     */
    void delete(UserContext ctx, String[] ids) throws Exception;
}
