package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.PushChannelInfo;

import java.util.List;
import java.util.Map;

/**
 * push通道配置业务服务
 * 负责数据权限校验、通道列表/明细查询、新增/更新/逻辑删除、状态更新与渠道临时切换策略
 * 用户账号及相关信息通过UserContext传入
 */
public interface PushChannelService {

    /**
     * 按条件查询push通道配置列表(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param context 关键字
     * @param product_code 产品
     * @param dim_group 归属组
     * @param channel_type 通道类型
     * @return
     */
    List<PushChannelInfo> list(UserContext ctx, String context, String product_code,
                               String dim_group, String channel_type) throws Exception;

    /**
     * 按条件分页查询push通道配置列表(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param context 关键字
     * @param product_code 产品code
     * @param dim_group 归属组code
     * @param limit 分页大小
     * @param offset 分页下标
     * @return
     */
    PageResult<List<PushChannelInfo>> listByPage(UserContext ctx, String context, String product_code,
                                                 String dim_group, int limit, int offset) throws Exception;

    /**
     * 查询push通道配置明细(含数据权限校验)
     * @param ctx 用户上下文
     * @param id 主键ID
     * @return
     */
    PushChannelInfo detail(UserContext ctx, String id) throws Exception;

    /**
     * 更新push通道配置(含数据权限校验与通道编码唯一性校验)
     * @param ctx 用户上下文
     * @param pushChannelInfo 通道配置
     * @return 校验失败时返回错误信息, 成功返回null
     */
    String update(UserContext ctx, PushChannelInfo pushChannelInfo) throws Exception;

    /**
     * 新增push通道配置(含通道编码唯一性校验与数据权限校验)
     * @param ctx 用户上下文
     * @param pushChannelInfo 通道配置
     * @return 校验失败时返回错误信息, 成功返回null
     */
    String add(UserContext ctx, PushChannelInfo pushChannelInfo) throws Exception;

    /**
     * 批量逻辑删除push通道配置(含数据权限校验)
     * @param ctx 用户上下文
     * @param ids id数组
     * @return
     */
    void delete(UserContext ctx, String[] ids) throws Exception;

    /**
     * 更新push通道配置状态(含数据权限校验)
     * @param ctx 用户上下文
     * @param id 主键ID
     * @param status 状态
     * @return 更新后的通道配置
     */
    PushChannelInfo updateStatus(UserContext ctx, String id, String status) throws Exception;

    /**
     * 查询推送渠道策略(用于渠道临时切换, 查询redis转发策略)
     * @param ctx 用户上下文
     * @param id 主键ID
     * @return 转发策略信息
     */
    Map<String, String> executeDetail(UserContext ctx, String id) throws Exception;

    /**
     * 更新推送渠道策略(用于渠道临时切换, 写入redis转发策略)
     * @param ctx 用户上下文
     * @param id 主键ID
     * @param channel_code 目标渠道code
     * @return 校验失败时返回错误信息, 成功返回null
     */
    String executeUpdate(UserContext ctx, String id, String channel_code) throws Exception;
}
