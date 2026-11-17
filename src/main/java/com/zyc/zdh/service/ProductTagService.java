package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.ProductTagInfo;

import java.util.List;

/**
 * 产品标识业务服务
 * 负责产品数据权限校验、产品新增(含资源/角色/维度/审批流初始化)、更新、删除及产品菜单维度同步
 * 用户账号及相关信息通过UserContext传入
 */
public interface ProductTagService {

    /**
     * 查询所有平台可用产品列表(一般用在申请产品权限, 无数据权限控制)
     * @param tag_context 关键字
     * @return
     */
    List<ProductTagInfo> selectAll(String tag_context) throws Exception;

    /**
     * 查询当前用户为产品管理员的产品列表
     * @param ctx 用户上下文
     * @param tag_context 关键字
     * @return
     */
    List<ProductTagInfo> selectByOwner(UserContext ctx, String tag_context) throws Exception;

    /**
     * 根据id查询产品明细(含产品管理员权限校验)
     * @param ctx 用户上下文
     * @param id 主键ID
     * @return
     */
    ProductTagInfo selectById(UserContext ctx, String id) throws Exception;

    /**
     * 更新产品(含产品管理员权限校验)
     * @param ctx 用户上下文
     * @param productTagInfo 产品信息
     * @return
     */
    int updateProduct(UserContext ctx, ProductTagInfo productTagInfo) throws Exception;

    /**
     * 新增产品(含资源/角色/维度/审批流等初始化同步)
     * @param ctx 用户上下文
     * @param productTagInfo 产品信息
     * @return 产品code已存在时返回提示信息, 否则返回null
     */
    String addProduct(UserContext ctx, ProductTagInfo productTagInfo) throws Exception;

    /**
     * 批量删除产品(含产品管理员权限校验, 逻辑删除)
     * @param ctx 用户上下文
     * @param ids id数组
     * @return
     */
    int deleteProducts(UserContext ctx, String[] ids) throws Exception;

    /**
     * 同步产品菜单及维度信息(含产品管理员权限校验)
     * @param ctx 用户上下文
     * @param id 目标产品id
     * @return 目标产品或源产品不存在时返回提示信息, 否则返回null
     */
    String asyncProduct(UserContext ctx, String id) throws Exception;
}
