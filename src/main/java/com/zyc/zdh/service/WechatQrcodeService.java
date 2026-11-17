package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.entity.WechatQrcodeInfo;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 微信二维码信息表业务服务
 * 负责数据权限校验、二维码查询/新增/更新/删除、自定义二维码上传及微信端二维码生成与规则发布
 * 用户账号及相关信息通过UserContext传入
 */
public interface WechatQrcodeService {

    /**
     * 微信二维码信息表列表(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param context 关键字
     * @param product_code 产品
     * @return
     */
    List<WechatQrcodeInfo> list(UserContext ctx, String context, String product_code) throws Exception;

    /**
     * 微信二维码信息表分页列表(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param context 关键字
     * @param product_code 产品code
     * @param limit 分页大小
     * @param offset 分页下标
     * @return
     */
    PageResult<List<WechatQrcodeInfo>> listByPage(UserContext ctx, String context, String product_code,
                                                  int limit, int offset) throws Exception;

    /**
     * 自定义二维码添加(上传自定义图片base64, 含数据权限校验)
     * @param ctx 用户上下文
     * @param id 二维码id
     * @param jar_files 图片文件
     * @return
     */
    ReturnInfo<WechatQrcodeInfo> customAdd(UserContext ctx, String id, MultipartFile jar_files) throws Exception;

    /**
     * 微信二维码信息表明细(含数据权限校验)
     * @param ctx 用户上下文
     * @param id 主键ID
     * @return
     */
    WechatQrcodeInfo detail(UserContext ctx, String id) throws Exception;

    /**
     * 微信二维码信息表更新(含数据权限校验)
     * @param ctx 用户上下文
     * @param wechatQrcodeInfo 二维码信息
     * @return
     */
    WechatQrcodeInfo update(UserContext ctx, WechatQrcodeInfo wechatQrcodeInfo) throws Exception;

    /**
     * 微信二维码信息表新增(含数据权限校验)
     * @param ctx 用户上下文
     * @param wechatQrcodeInfo 二维码信息
     * @return
     */
    WechatQrcodeInfo add(UserContext ctx, WechatQrcodeInfo wechatQrcodeInfo) throws Exception;

    /**
     * 微信二维码信息表删除(含数据权限校验, 逻辑删除)
     * @param ctx 用户上下文
     * @param ids id数组
     */
    void delete(UserContext ctx, String[] ids) throws Exception;

    /**
     * 微信端-生成二维码(调用pushx生成并回填ticket/url/二维码图片)
     * @param ctx 用户上下文
     * @param id 二维码id
     */
    void cloudEdit(UserContext ctx, String id) throws Exception;

    /**
     * 微信端-更新二维码规则(调用pushx创建规则, 规则已发布时抛出异常)
     * @param ctx 用户上下文
     * @param id 二维码id
     */
    void cloudAppEdit(UserContext ctx, String id) throws Exception;

    /**
     * 微信端-二维码规则发布(调用pushx发布规则, 失败时抛出异常)
     * @param ctx 用户上下文
     * @param id 二维码id
     */
    void cloudAppPublish(UserContext ctx, String id) throws Exception;
}
