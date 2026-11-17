package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.WechatMediaInfo;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 微信素材表业务服务
 * 负责数据权限校验、微信素材列表查询、素材新增(含文件转base64与微信/企业微信素材上传)/更新/删除
 * 用户账号及相关信息通过UserContext传入
 */
public interface WechatMediaService {

    /**
     * 微信素材表列表(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param context 关键字
     * @param product_code 产品code
     * @param dim_group 归属组code
     * @return
     */
    List<WechatMediaInfo> selectByParams(UserContext ctx, String context, String product_code, String dim_group) throws Exception;

    /**
     * 微信素材表分页列表(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param context 关键字
     * @param product_code 产品code
     * @param dim_group 归属组code
     * @param limit 分页大小
     * @param offset 分页下标
     * @return
     */
    PageResult<List<WechatMediaInfo>> selectByParamsByPage(UserContext ctx, String context, String product_code, String dim_group, int limit, int offset) throws Exception;

    /**
     * 微信素材表明细(含数据权限校验)
     * @param ctx 用户上下文
     * @param id 主键ID
     * @return
     */
    WechatMediaInfo selectById(UserContext ctx, String id) throws Exception;

    /**
     * 微信素材表更新(含数据权限校验)
     * @param ctx 用户上下文
     * @param wechatMediaInfo 素材信息
     * @return
     */
    WechatMediaInfo update(UserContext ctx, WechatMediaInfo wechatMediaInfo) throws Exception;

    /**
     * 微信素材表新增(含数据权限校验, 文件转base64后按素材来源分流调用微信/企业微信素材上传接口)
     * @param ctx 用户上下文
     * @param wechatMediaInfo 素材信息
     * @param jar_files 上传文件
     * @return
     */
    WechatMediaInfo add(UserContext ctx, WechatMediaInfo wechatMediaInfo, MultipartFile jar_files) throws Exception;

    /**
     * 微信素材表删除(含数据权限校验, 永久素材按素材来源分流调用微信/企业微信删除接口, 逻辑删除)
     * @param ctx 用户上下文
     * @param ids id数组
     * @return
     */
    void delete(UserContext ctx, String[] ids) throws Exception;
}
