package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.entity.SmsSignatureInfo;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 短信签名管理业务服务
 * 负责数据权限校验、签名列表/明细查询、签名新增/更新/删除、签名报备、状态更新、授权书下载
 * 用户账号及相关信息通过UserContext传入
 */
public interface SmsSignatureService {

    /**
     * 短信签名列表(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param context 关键字
     * @param product_code 产品code
     * @param dim_group 归属组code
     * @param report_status 报备状态
     * @return
     */
    List<SmsSignatureInfo> selectByParams(UserContext ctx, String context, String product_code, String dim_group, String report_status) throws Exception;

    /**
     * 短信签名分页列表(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param context 关键字
     * @param product_code 产品code
     * @param dim_group 归属组code
     * @param report_status 报备状态
     * @param limit 分页大小
     * @param offset 分页下标
     * @return
     */
    PageResult<List<SmsSignatureInfo>> selectByParamsByPage(UserContext ctx, String context, String product_code, String dim_group, String report_status, int limit, int offset) throws Exception;

    /**
     * 短信签名明细(含数据权限校验)
     * @param ctx 用户上下文
     * @param id 主键ID
     * @return
     */
    SmsSignatureInfo selectById(UserContext ctx, String id) throws Exception;

    /**
     * 短信签名新增(含数据权限校验)
     * @param ctx 用户上下文
     * @param smsSignatureInfo 签名信息
     * @return
     */
    SmsSignatureInfo add(UserContext ctx, SmsSignatureInfo smsSignatureInfo) throws Exception;

    /**
     * 短信签名更新(含数据权限校验)
     * @param ctx 用户上下文
     * @param smsSignatureInfo 签名信息
     * @return
     */
    SmsSignatureInfo update(UserContext ctx, SmsSignatureInfo smsSignatureInfo) throws Exception;

    /**
     * 短信签名删除(含数据权限校验, 逻辑删除)
     * @param ctx 用户上下文
     * @param ids id数组
     */
    void delete(UserContext ctx, String[] ids) throws Exception;

    /**
     * 短信签名报备(提交报备给通道商)(含数据权限校验)
     * @param ctx 用户上下文
     * @param id 签名id
     * @return
     */
    ReturnInfo report(UserContext ctx, String id) throws Exception;

    /**
     * 短信签名状态更新(含数据权限校验)
     * @param ctx 用户上下文
     * @param id 签名id
     * @param status 状态
     */
    void updateStatus(UserContext ctx, String id, String status) throws Exception;

    /**
     * 下载授权书模板
     * @param response 响应对象
     */
    void downloadAuthDocument(HttpServletResponse response);
}
