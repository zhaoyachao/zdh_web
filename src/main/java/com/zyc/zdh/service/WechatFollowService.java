package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.WechatSubscriptionInfo;

import java.util.List;

/**
 * 微信关注状态表业务服务
 * 负责数据权限校验、微信关注状态列表查询、关注状态新增/更新(含微信备注同步)/删除
 * 用户账号及相关信息通过UserContext传入
 */
public interface WechatFollowService {

    /**
     * 微信关注状态表列表(含服务号渠道过滤与动态权限)
     * @param ctx 用户上下文
     * @param context 关键字
     * @param wechat_channel 服务号
     * @return
     */
    List<WechatSubscriptionInfo> selectByParams(UserContext ctx, String context, String wechat_channel) throws Exception;

    /**
     * 微信关注状态表分页列表(含服务号渠道过滤与动态权限)
     * @param ctx 用户上下文
     * @param context 关键字
     * @param wechat_channel 服务号
     * @param limit 分页大小
     * @param offset 分页下标
     * @return
     */
    PageResult<List<WechatSubscriptionInfo>> selectByParamsByPage(UserContext ctx, String context, String wechat_channel, int limit, int offset) throws Exception;

    /**
     * 微信关注状态表明细(含数据权限校验)
     * @param ctx 用户上下文
     * @param id 主键ID
     * @return
     */
    WechatSubscriptionInfo selectById(UserContext ctx, String id) throws Exception;

    /**
     * 微信关注状态表更新(含数据权限校验, 修改备注时同步微信)
     * @param ctx 用户上下文
     * @param wechatSubscriptionInfo 关注状态信息
     * @return
     */
    WechatSubscriptionInfo update(UserContext ctx, WechatSubscriptionInfo wechatSubscriptionInfo) throws Exception;

    /**
     * 微信关注状态表新增(含数据权限校验)
     * @param ctx 用户上下文
     * @param wechatSubscriptionInfo 关注状态信息
     * @return
     */
    WechatSubscriptionInfo add(UserContext ctx, WechatSubscriptionInfo wechatSubscriptionInfo) throws Exception;

    /**
     * 微信关注状态表删除(含数据权限校验, 逻辑删除)
     * @param ctx 用户上下文
     * @param ids id数组
     * @return
     */
    void delete(UserContext ctx, String[] ids) throws Exception;
}
