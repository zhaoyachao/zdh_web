package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.WechatRuleInfo;

import java.util.List;

/**
 * 微信回复规则表业务服务
 * 负责数据权限校验、回复规则查询/新增/更新/删除及状态更新
 * 用户账号及相关信息通过UserContext传入
 */
public interface WechatRuleService {

    /**
     * 微信回复规则表列表(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param context 关键字
     * @param product_code 产品
     * @return
     */
    List<WechatRuleInfo> list(UserContext ctx, String context, String product_code) throws Exception;

    /**
     * 微信回复规则表分页列表(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param context 关键字
     * @param product_code 产品code
     * @param limit 分页大小
     * @param offset 分页下标
     * @return
     */
    PageResult<List<WechatRuleInfo>> listByPage(UserContext ctx, String context, String product_code,
                                                int limit, int offset) throws Exception;

    /**
     * 微信回复规则表明细(含数据权限校验)
     * @param ctx 用户上下文
     * @param id 主键ID
     * @return
     */
    WechatRuleInfo detail(UserContext ctx, String id) throws Exception;

    /**
     * 微信回复规则表更新(重构规则配置JSON, 含数据权限校验)
     * @param ctx 用户上下文
     * @param wechatRuleInfo 规则信息
     * @param match_mode 匹配模式
     * @param msg_type 消息类型
     * @param content 内容
     * @param title 标题
     * @param description 描述
     * @param musicurl 音乐链接
     * @param hqmusicurl 高清音乐链接
     * @param thumbmediaid 缩略图素材id
     * @param picurl 图片链接
     * @param url 跳转链接
     * @return
     */
    WechatRuleInfo update(UserContext ctx, WechatRuleInfo wechatRuleInfo, String match_mode, String msg_type, String content, String title,
                          String description, String musicurl, String hqmusicurl, String thumbmediaid, String picurl, String url) throws Exception;

    /**
     * 微信回复规则表新增(构建规则配置JSON, 含数据权限校验)
     * @param ctx 用户上下文
     * @param wechatRuleInfo 规则信息
     * @param match_mode 匹配模式
     * @param msg_type 消息类型
     * @param content 内容
     * @param title 标题
     * @param description 描述
     * @param musicurl 音乐链接
     * @param hqmusicurl 高清音乐链接
     * @param thumbmediaid 缩略图素材id
     * @param picurl 图片链接
     * @param url 跳转链接
     * @return
     */
    WechatRuleInfo add(UserContext ctx, WechatRuleInfo wechatRuleInfo, String match_mode, String msg_type, String content, String title,
                       String description, String musicurl, String hqmusicurl, String thumbmediaid, String picurl, String url) throws Exception;

    /**
     * 微信回复规则表删除(含数据权限校验, 逻辑删除)
     * @param ctx 用户上下文
     * @param ids id数组
     */
    void delete(UserContext ctx, String[] ids) throws Exception;

    /**
     * 微信回复规则表状态更新(含数据权限校验)
     * @param ctx 用户上下文
     * @param id 主键ID
     * @param status 状态
     */
    void updateStatus(UserContext ctx, String id, String status) throws Exception;
}
