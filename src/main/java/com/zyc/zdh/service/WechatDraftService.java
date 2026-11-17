package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.WechatDraftInfo;

import java.util.List;

/**
 * 微信草稿表业务服务
 * 负责数据权限校验、微信草稿列表查询、草稿新增/更新/删除(含微信草稿接口调用)
 * 用户账号及相关信息通过UserContext传入
 */
public interface WechatDraftService {

    /**
     * 微信草稿表列表(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param context 关键字
     * @param product_code 产品code
     * @return
     */
    List<WechatDraftInfo> selectByParams(UserContext ctx, String context, String product_code) throws Exception;

    /**
     * 微信草稿表分页列表(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param context 关键字
     * @param product_code 产品code
     * @param limit 分页大小
     * @param offset 分页下标
     * @return
     */
    PageResult<List<WechatDraftInfo>> selectByParamsByPage(UserContext ctx, String context, String product_code, int limit, int offset) throws Exception;

    /**
     * 微信草稿表明细(含数据权限校验)
     * @param ctx 用户上下文
     * @param id 主键ID
     * @return
     */
    WechatDraftInfo selectById(UserContext ctx, String id) throws Exception;

    /**
     * 微信草稿表更新(含数据权限校验, 更新后调用pushx上传草稿)
     * @param ctx 用户上下文
     * @param wechatDraftInfo 草稿信息
     * @return
     */
    WechatDraftInfo update(UserContext ctx, WechatDraftInfo wechatDraftInfo) throws Exception;

    /**
     * 微信草稿表新增(含数据权限校验, 调用pushx上传草稿成功后入库)
     * @param ctx 用户上下文
     * @param wechatDraftInfo 草稿信息
     * @return
     */
    WechatDraftInfo add(UserContext ctx, WechatDraftInfo wechatDraftInfo) throws Exception;

    /**
     * 微信草稿表删除(含数据权限校验, 逻辑删除后逐条调用pushx删除微信草稿)
     * @param ctx 用户上下文
     * @param ids id数组
     * @return
     */
    void delete(UserContext ctx, String[] ids) throws Exception;
}
