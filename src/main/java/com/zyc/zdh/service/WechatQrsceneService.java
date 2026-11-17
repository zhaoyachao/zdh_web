package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.WechatQrsceneInfo;

import java.util.List;

/**
 * 微信二维码场景信息表业务服务
 * 负责数据权限校验、二维码场景查询/新增/更新/删除
 * 用户账号及相关信息通过UserContext传入
 */
public interface WechatQrsceneService {

    /**
     * 微信二维码场景信息表列表(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param context 关键字
     * @param product_code 产品
     * @param dim_group 归属组
     * @return
     */
    List<WechatQrsceneInfo> list(UserContext ctx, String context, String product_code, String dim_group) throws Exception;

    /**
     * 微信二维码场景信息表分页列表(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param context 关键字
     * @param product_code 产品code
     * @param dim_group 归属组code
     * @param limit 分页大小
     * @param offset 分页下标
     * @return
     */
    PageResult<List<WechatQrsceneInfo>> listByPage(UserContext ctx, String context, String product_code, String dim_group,
                                                   int limit, int offset) throws Exception;

    /**
     * 微信二维码场景信息表明细(含数据权限校验)
     * @param ctx 用户上下文
     * @param id 主键ID
     * @return
     */
    WechatQrsceneInfo detail(UserContext ctx, String id) throws Exception;

    /**
     * 微信二维码场景信息表更新(含数据权限校验)
     * @param ctx 用户上下文
     * @param wechatQrsceneInfo 场景信息
     * @return
     */
    WechatQrsceneInfo update(UserContext ctx, WechatQrsceneInfo wechatQrsceneInfo) throws Exception;

    /**
     * 微信二维码场景信息表新增(含数据权限校验)
     * @param ctx 用户上下文
     * @param wechatQrsceneInfo 场景信息
     * @return
     */
    WechatQrsceneInfo add(UserContext ctx, WechatQrsceneInfo wechatQrsceneInfo) throws Exception;

    /**
     * 微信二维码场景信息表删除(含数据权限校验, 逻辑删除)
     * @param ctx 用户上下文
     * @param ids id数组
     */
    void delete(UserContext ctx, String[] ids) throws Exception;
}
