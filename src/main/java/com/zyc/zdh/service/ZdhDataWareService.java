package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.ApplyAlarmInfo;
import com.zyc.zdh.entity.EnumInfo;
import com.zyc.zdh.entity.ReturnInfo;

import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;

/**
 * 新数据仓库业务服务
 * 负责已发布数据资产查询(含产品权限校验)、标签查询、数据抽样与导出(含组内申请权限校验)、
 * 申请人列表查询与下游邮件通知
 * 用户账号及相关信息通过UserContext传入
 */
public interface ZdhDataWareService {

    /**
     * 数据资产-查询已发布的数据列表(含产品查询权限校验)
     * @param ctx 用户上下文
     * @param product_code 产品code
     * @param issue_context 关键字
     * @param current_page 当前页
     * @param label_params 数据标签,多个逗号分割
     * @param page_size 分页大小
     * @return 分页数据与页码信息
     */
    Map<String, Object> listDataWare(UserContext ctx, String product_code, String issue_context,
                                     String current_page, String label_params, Integer page_size) throws Exception;

    /**
     * 获取数据仓库标签参数
     * @return 标签枚举列表
     */
    List<EnumInfo> listLabels() throws Exception;

    /**
     * 数据抽样(校验当前数据是否同一个组下的人申请,只支持JDBC类型)
     * @param ctx 用户上下文
     * @param context 上下文
     * @param id 数据仓库发布唯一ID
     * @return 抽样结果
     */
    ReturnInfo<Object> sample(UserContext ctx, String context, String id) throws Exception;

    /**
     * 导出数据为CSV(校验当前数据是否同一个组下的人申请,只支持JDBC类型)
     * 成功时数据直接写入响应流, 返回null
     * @param ctx 用户上下文
     * @param id 数据仓库发布唯一ID
     * @param response 响应对象
     * @return 失败时返回失败信息, 成功时返回null
     */
    ReturnInfo<Object> export(UserContext ctx, String id, HttpServletResponse response) throws Exception;

    /**
     * 获取当前数据的申请人列表(归属组名称转换)
     * @param issue_id 发布数据唯一ID
     * @return 申请人信息列表
     */
    List<ApplyAlarmInfo> apply(String issue_id) throws Exception;

    /**
     * 通知下游(给当前发布数据申请人发送邮件)
     * @param id 发布数据唯一ID
     * @param subject 主题
     * @param context 内容
     * @return 申请人信息列表
     */
    List<ApplyAlarmInfo> noticeDownstreamEmail(String id, String subject, String context) throws Exception;
}
