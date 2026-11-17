package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.entity.WechatMenuInfo;

import java.util.List;

/**
 * 微信菜单信息表业务服务
 * 负责数据权限校验、微信菜单查询/新增/更新/删除及菜单节点维护、菜单同步上传
 * 用户账号及相关信息通过UserContext传入
 */
public interface WechatMenuService {

    /**
     * 微信菜单信息表列表(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param context 关键字
     * @param product_code 产品
     * @return
     */
    List<WechatMenuInfo> list(UserContext ctx, String context, String product_code) throws Exception;

    /**
     * 微信菜单信息表分页列表(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param context 关键字
     * @param product_code 产品code
     * @param limit 分页大小
     * @param offset 分页下标
     * @return
     */
    PageResult<List<WechatMenuInfo>> listByPage(UserContext ctx, String context, String product_code,
                                                int limit, int offset) throws Exception;

    /**
     * 微信菜单信息表明细(含数据权限校验)
     * @param ctx 用户上下文
     * @param id 主键ID
     * @return
     */
    WechatMenuInfo detail(UserContext ctx, String id) throws Exception;

    /**
     * 微信菜单信息表更新(含数据权限校验)
     * @param ctx 用户上下文
     * @param wechatMenuInfo 菜单信息
     * @return 更新后的菜单信息
     */
    WechatMenuInfo update(UserContext ctx, WechatMenuInfo wechatMenuInfo) throws Exception;

    /**
     * 微信菜单信息表新增(含数据权限校验与重复校验)
     * @param ctx 用户上下文
     * @param wechatMenuInfo 菜单信息
     * @return
     */
    ReturnInfo<WechatMenuInfo> add(UserContext ctx, WechatMenuInfo wechatMenuInfo) throws Exception;

    /**
     * 微信菜单信息表删除(含数据权限校验)
     * 删除微信自定义菜单,会同时删除所有的个性化菜单
     * @param ctx 用户上下文
     * @param ids id数组
     * @return
     */
    ReturnInfo delete(UserContext ctx, String[] ids) throws Exception;

    /**
     * 微信菜单信息表新增节点(含数据权限校验)
     * @param ctx 用户上下文
     * @param buttionTree 菜单节点
     * @return 更新后的菜单信息
     */
    WechatMenuInfo addNode(UserContext ctx, WechatMenuInfo.ButtionTree buttionTree) throws Exception;

    /**
     * 微信菜单信息表更新节点(含数据权限校验)
     * @param ctx 用户上下文
     * @param buttionTree 菜单节点
     * @param node_id 节点id
     * @return 更新后的菜单信息
     */
    WechatMenuInfo updateNode(UserContext ctx, WechatMenuInfo.ButtionTree buttionTree, String node_id) throws Exception;

    /**
     * 微信菜单信息表删除节点(含数据权限校验)
     * @param ctx 用户上下文
     * @param id 菜单id
     * @param node_id 节点id
     * @return 更新后的菜单信息
     */
    WechatMenuInfo delNode(UserContext ctx, String id, String node_id) throws Exception;

    /**
     * 微信菜单信息表同步上传(调用pushx生成菜单, 成功后更新状态)
     * @param ctx 用户上下文
     * @param id 菜单id
     * @return
     */
    ReturnInfo upload(UserContext ctx, String id) throws Exception;
}
