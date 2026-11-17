package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.WechatUserAttribute;

import java.util.List;

/**
 * 微信用户属性绑定表业务服务
 * 负责数据权限校验、用户属性绑定查询/新增/更新/删除
 * 用户账号及相关信息通过UserContext传入
 */
public interface WechatUserAttributeService {

    /**
     * 微信用户属性绑定表列表(含服务号数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param context 关键字
     * @param product_code 产品
     * @param dim_group 归属组
     * @return
     */
    List<WechatUserAttribute> selectByParams(UserContext ctx, String context, String product_code, String dim_group) throws Exception;

    /**
     * 微信用户属性绑定表分页列表(含服务号数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param context 关键字
     * @param openid openid
     * @param wechat_channel 微信渠道
     * @param limit 分页大小
     * @param offset 分页下标
     * @return
     */
    PageResult<List<WechatUserAttribute>> selectByParamsByPage(UserContext ctx, String context, String openid, String wechat_channel, int limit, int offset) throws Exception;

    /**
     * 微信用户属性绑定表明细(含产品权限校验)
     * @param ctx 用户上下文
     * @param id 主键ID
     * @return
     */
    WechatUserAttribute selectById(UserContext ctx, String id) throws Exception;

    /**
     * 微信用户属性绑定表更新(含新旧数据产品权限校验)
     * @param ctx 用户上下文
     * @param wechatUserAttribute 更新信息
     * @return
     */
    WechatUserAttribute update(UserContext ctx, WechatUserAttribute wechatUserAttribute) throws Exception;

    /**
     * 微信用户属性绑定表新增(含产品权限校验)
     * @param ctx 用户上下文
     * @param wechatUserAttribute 新增信息
     * @return
     */
    WechatUserAttribute add(UserContext ctx, WechatUserAttribute wechatUserAttribute) throws Exception;

    /**
     * 微信用户属性绑定表删除(按服务号逐个校验产品删除权限, 逻辑删除)
     * @param ctx 用户上下文
     * @param ids id数组
     * @return
     */
    void delete(UserContext ctx, String[] ids) throws Exception;
}
