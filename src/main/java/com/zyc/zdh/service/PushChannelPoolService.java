package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.PushChannelPoolInfo;

import java.util.List;

/**
 * push通道池配置业务服务
 * 负责数据权限校验、通道池列表/明细查询与新增/更新/逻辑删除
 * 用户账号及相关信息通过UserContext传入
 */
public interface PushChannelPoolService {

    /**
     * 按条件查询push通道池配置列表(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param context 关键字
     * @param product_code 产品
     * @param dim_group 归属组
     * @return
     */
    List<PushChannelPoolInfo> list(UserContext ctx, String context, String product_code, String dim_group) throws Exception;

    /**
     * 按条件分页查询push通道池配置列表(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param context 关键字
     * @param product_code 产品code
     * @param dim_group 归属组code
     * @param limit 分页大小
     * @param offset 分页下标
     * @return
     */
    PageResult<List<PushChannelPoolInfo>> listByPage(UserContext ctx, String context, String product_code,
                                                     String dim_group, int limit, int offset) throws Exception;

    /**
     * 查询push通道池配置明细(含数据权限校验)
     * @param ctx 用户上下文
     * @param id 主键ID
     * @return
     */
    PushChannelPoolInfo detail(UserContext ctx, String id) throws Exception;

    /**
     * 更新push通道池配置(含数据权限校验)
     * @param ctx 用户上下文
     * @param pushChannelPoolInfo 通道池配置
     * @return
     */
    void update(UserContext ctx, PushChannelPoolInfo pushChannelPoolInfo) throws Exception;

    /**
     * 新增push通道池配置(含数据权限校验)
     * @param ctx 用户上下文
     * @param pushChannelPoolInfo 通道池配置
     * @return
     */
    void add(UserContext ctx, PushChannelPoolInfo pushChannelPoolInfo) throws Exception;

    /**
     * 批量逻辑删除push通道池配置(含数据权限校验)
     * @param ctx 用户上下文
     * @param ids id数组
     * @return
     */
    void delete(UserContext ctx, String[] ids) throws Exception;
}
