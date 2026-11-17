package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.entity.WechatTagInfo;

import java.util.List;

/**
 * 微信标签信息表业务服务
 * 负责数据权限校验、标签查询/新增/更新/删除、微信端标签云同步(创建/更新/删除)
 * 用户账号及相关信息通过UserContext传入
 */
public interface WechatTagService {

    /**
     * 微信标签信息表列表(含产品数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param context 关键字
     * @param product_code 产品
     * @return
     */
    List<WechatTagInfo> selectByParams(UserContext ctx, String context, String product_code) throws Exception;

    /**
     * 微信标签信息表分页列表(含产品数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param context 关键字
     * @param product_code 产品code
     * @param wechat_channel 微信服务号
     * @param limit 分页大小
     * @param offset 分页下标
     * @return
     */
    PageResult<List<WechatTagInfo>> selectByParamsByPage(UserContext ctx, String context, String product_code, String wechat_channel, int limit, int offset) throws Exception;

    /**
     * 微信标签信息表明细(含产品权限校验)
     * @param ctx 用户上下文
     * @param id 主键ID
     * @return
     */
    WechatTagInfo selectById(UserContext ctx, String id) throws Exception;

    /**
     * 微信标签信息表更新(含新旧数据产品权限校验)
     * @param ctx 用户上下文
     * @param wechatTagInfo 更新信息
     * @return
     */
    WechatTagInfo update(UserContext ctx, WechatTagInfo wechatTagInfo) throws Exception;

    /**
     * 微信标签信息表新增(含产品权限校验)
     * @param ctx 用户上下文
     * @param wechatTagInfo 新增信息
     * @return
     */
    WechatTagInfo add(UserContext ctx, WechatTagInfo wechatTagInfo) throws Exception;

    /**
     * 微信标签信息表删除(含产品和归属组删除权限校验, 逻辑删除)
     * @param ctx 用户上下文
     * @param ids id数组
     * @return
     */
    void delete(UserContext ctx, String[] ids) throws Exception;

    /**
     * 微信端-标签编辑,新增/编辑(调用pushx同步)
     * @param ctx 用户上下文
     * @param id 主键ID
     * @return
     */
    ReturnInfo cloudEdit(UserContext ctx, String id) throws Exception;

    /**
     * 微信端-标签删除(调用pushx同步)
     * @param ctx 用户上下文
     * @param id 主键ID
     * @return
     */
    ReturnInfo cloudDelete(UserContext ctx, String id) throws Exception;
}
