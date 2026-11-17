package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.WechatUserTagInfo;

import java.util.List;

/**
 * 微信用户标签明细业务服务
 * 负责数据权限校验、用户标签查询/新增(打标签)/删除(取消标签)
 * 用户账号及相关信息通过UserContext传入
 */
public interface WechatUserTagService {

    /**
     * 微信用户标签明细列表(含服务号数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param context 关键字
     * @param wechat_channel 微信服务号
     * @return
     */
    List<WechatUserTagInfo> selectByParams(UserContext ctx, String context, String wechat_channel) throws Exception;

    /**
     * 微信用户标签明细分页列表(含服务号数据权限过滤与动态权限, 并替换tag枚举名称)
     * @param ctx 用户上下文
     * @param context 关键字
     * @param wechat_channel 微信服务号
     * @param limit 分页大小
     * @param offset 分页下标
     * @return
     */
    PageResult<List<WechatUserTagInfo>> selectByParamsByPage(UserContext ctx, String context, String wechat_channel, int limit, int offset) throws Exception;

    /**
     * 微信用户标签明细明细(含产品权限校验)
     * @param ctx 用户上下文
     * @param id 主键ID
     * @return
     */
    WechatUserTagInfo selectById(UserContext ctx, String id) throws Exception;

    /**
     * 微信用户标签明细新增(调用pushx批量打标签, 含产品权限校验)
     * @param ctx 用户上下文
     * @param wechatUserTagInfo 新增信息
     * @return
     */
    WechatUserTagInfo add(UserContext ctx, WechatUserTagInfo wechatUserTagInfo) throws Exception;

    /**
     * 微信用户标签明细删除(调用pushx批量取消标签, 按服务号逐个校验产品删除权限, 逻辑删除)
     * @param ctx 用户上下文
     * @param ids id数组
     * @return
     */
    void delete(UserContext ctx, String[] ids) throws Exception;
}
