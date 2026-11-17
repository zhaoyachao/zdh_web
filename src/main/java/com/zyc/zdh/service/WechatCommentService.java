package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.entity.WechatCommentInfo;

import java.util.List;

/**
 * 微信评论业务服务
 * 负责数据权限校验、微信评论分页查询、评论回复新增/删除、评论删除
 * 用户账号及相关信息通过UserContext传入
 */
public interface WechatCommentService {

    /**
     * 分页查询微信评论列表(含服务号渠道过滤与动态权限)
     * @param ctx 用户上下文
     * @param context 关键字
     * @param wechat_channel 服务号
     * @param article_id 文章id
     * @param limit 分页大小
     * @param offset 分页下标
     * @return
     */
    PageResult<List<WechatCommentInfo>> selectByParamsByPage(UserContext ctx, String context, String wechat_channel,
                                                             String article_id, int limit, int offset) throws Exception;

    /**
     * 添加微信评论回复(含数据权限校验)
     * @param ctx 用户上下文
     * @param id 父评论id
     * @param content 回复内容
     * @return
     */
    ReturnInfo replyAdd(UserContext ctx, String id, String content) throws Exception;

    /**
     * 删除微信评论回复(含数据权限校验)
     * @param ctx 用户上下文
     * @param id 父评论id
     * @return
     */
    ReturnInfo replyDelete(UserContext ctx, String id) throws Exception;

    /**
     * 删除微信评论(含数据权限校验)
     * @param ctx 用户上下文
     * @param ids id数组
     * @return
     */
    ReturnInfo delete(UserContext ctx, String[] ids) throws Exception;
}
