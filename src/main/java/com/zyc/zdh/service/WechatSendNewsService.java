package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.WechatSendNewsInfo;

import java.util.List;

/**
 * 微信草稿发布明细业务服务
 * 负责数据权限校验、草稿发布明细查询/新增/更新/删除、评论同步
 * 用户账号及相关信息通过UserContext传入
 */
public interface WechatSendNewsService {

    /**
     * 微信草稿发布明细列表(含服务号数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param context 关键字
     * @param wechat_channel 产品
     * @return
     */
    List<WechatSendNewsInfo> selectByParams(UserContext ctx, String context, String wechat_channel) throws Exception;

    /**
     * 微信草稿发布明细分页列表(含服务号数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param context 关键字
     * @param wechat_channel 产品code
     * @param limit 分页大小
     * @param offset 分页下标
     * @return
     */
    PageResult<List<WechatSendNewsInfo>> selectByParamsByPage(UserContext ctx, String context, String wechat_channel, int limit, int offset) throws Exception;

    /**
     * 微信草稿发布明细明细(含产品权限校验)
     * @param ctx 用户上下文
     * @param id 主键ID
     * @return
     */
    WechatSendNewsInfo selectById(UserContext ctx, String id) throws Exception;

    /**
     * 微信草稿发布明细更新(含新旧数据产品权限校验)
     * @param ctx 用户上下文
     * @param wechatSendNewsInfo 更新信息
     * @return
     */
    WechatSendNewsInfo update(UserContext ctx, WechatSendNewsInfo wechatSendNewsInfo) throws Exception;

    /**
     * 微信草稿发布明细新增(含产品权限校验)
     * @param ctx 用户上下文
     * @param wechatSendNewsInfo 新增信息
     * @return
     */
    WechatSendNewsInfo add(UserContext ctx, WechatSendNewsInfo wechatSendNewsInfo) throws Exception;

    /**
     * 微信草稿发布明细删除(按服务号逐个校验产品删除权限, 逻辑删除)
     * @param ctx 用户上下文
     * @param ids id数组
     * @return
     */
    void delete(UserContext ctx, String[] ids) throws Exception;

    /**
     * 同步评论信息(含产品编辑权限校验)
     * @param ctx 用户上下文
     * @param id 主键ID
     * @return
     */
    WechatSendNewsInfo refreshComment(UserContext ctx, String id) throws Exception;
}
