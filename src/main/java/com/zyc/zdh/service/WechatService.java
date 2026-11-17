package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.entity.WechatInfo;

import java.util.List;

/**
 * 微信信息表业务服务
 * 负责数据权限校验、微信服务号列表/新增/更新/删除、粉丝数据同步、授权链接与回调链接生成
 * 用户账号及相关信息通过UserContext传入
 */
public interface WechatService {

    /**
     * 微信信息表列表(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param context 关键字
     * @param product_code 产品code
     * @return
     */
    List<WechatInfo> selectByParams(UserContext ctx, String context, String product_code) throws Exception;

    /**
     * 微信信息表分页列表(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param context 关键字
     * @param product_code 产品code
     * @param limit 分页大小
     * @param offset 分页下标
     * @return
     */
    PageResult<List<WechatInfo>> selectByParamsByPage(UserContext ctx, String context, String product_code, int limit, int offset) throws Exception;

    /**
     * 微信信息表明细(含数据权限校验)
     * @param ctx 用户上下文
     * @param id 主键ID
     * @return
     */
    WechatInfo selectById(UserContext ctx, String id) throws Exception;

    /**
     * 微信信息表更新(含数据权限校验与服务号重复校验)
     * @param ctx 用户上下文
     * @param wechatInfo 微信信息
     * @return
     */
    ReturnInfo update(UserContext ctx, WechatInfo wechatInfo) throws Exception;

    /**
     * 微信信息表新增(含数据权限校验与服务号重复校验)
     * @param ctx 用户上下文
     * @param wechatInfo 微信信息
     * @return
     */
    ReturnInfo add(UserContext ctx, WechatInfo wechatInfo) throws Exception;

    /**
     * 微信信息表删除(逻辑删除)
     * @param ctx 用户上下文
     * @param ids id数组
     * @return
     */
    void delete(UserContext ctx, String[] ids) throws Exception;

    /**
     * 同步微信粉丝数据(含数据权限校验)
     * @param ctx 用户上下文
     * @param id 主键ID
     * @return
     */
    ReturnInfo refresh(UserContext ctx, String id) throws Exception;

    /**
     * 生成服务号授权链接(含数据权限校验)
     * @param ctx 用户上下文
     * @param id 主键ID
     * @return
     */
    ReturnInfo genAuthUrl(UserContext ctx, String id) throws Exception;

    /**
     * 生成服务号回调链接(含数据权限校验)
     * @param ctx 用户上下文
     * @param id 主键ID
     * @return
     */
    ReturnInfo genCallbackUrl(UserContext ctx, String id) throws Exception;
}
