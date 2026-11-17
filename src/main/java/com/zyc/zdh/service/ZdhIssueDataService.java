package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.ApplyInfo;
import com.zyc.zdh.entity.ApplyIssueInfo;
import com.zyc.zdh.entity.IssueDataInfo;
import com.zyc.zdh.entity.ReturnInfo;

import java.util.List;

/**
 * 数据仓库发布/申请业务服务
 * 负责数据权限校验、发布数据管理、审批流创建与跳过审批、申请与审批、下游变动邮件通知
 * 用户账号及相关信息通过UserContext传入
 */
public interface ZdhIssueDataService {

    /**
     * 根据id获取发布数据明细(含产品权限校验)
     * @param ctx 用户上下文
     * @param id 发布数据ID
     * @return
     */
    IssueDataInfo dataWareHouseDetail(UserContext ctx, String id) throws Exception;

    /**
     * 数据集市-查询列表(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param issue_context 关键字
     * @param product_code 产品编码
     * @return
     */
    List<IssueDataInfo> dataWareHouseList2(UserContext ctx, String issue_context, String product_code) throws Exception;

    /**
     * 数据发布-查询列表(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param issue_context 关键字
     * @param product_code 产品编码
     * @return
     */
    List<IssueDataInfo> dataWareHouseList3(UserContext ctx, String issue_context, String product_code) throws Exception;

    /**
     * 发布数据删除(含数据权限校验)
     * @param ctx 用户上下文
     * @param id 主键ID
     * @return
     */
    void dataWareHouseDel(UserContext ctx, String id) throws Exception;

    /**
     * 发布数据新增(含数据权限校验), 根据资源配置创建审批流, 跳过审批时直接发布
     * @param ctx 用户上下文
     * @param issueDataInfo 发布数据
     * @return 成功提示信息(新增成功,且跳过审批/新增成功,等待审批)
     */
    String issueDataAdd(UserContext ctx, IssueDataInfo issueDataInfo) throws Exception;

    /**
     * 发布数据更新(含数据权限校验), 数据源变动时发送下游通知邮件
     * @param ctx 用户上下文
     * @param issueDataInfo 发布数据
     * @return
     */
    void issueDataUpdate(UserContext ctx, IssueDataInfo issueDataInfo) throws Exception;

    /**
     * 发布数据批量删除(含数据权限校验)
     * @param ctx 用户上下文
     * @param ids id数组
     * @return
     */
    void issueDataDelete(UserContext ctx, String[] ids) throws Exception;

    /**
     * 申请数据(含参数校验与数据权限校验), 判断重复申请, 根据资源配置创建审批流, 跳过审批时直接通过
     * @param ctx 用户上下文
     * @param product_code 产品编码
     * @param dim_group 申请组
     * @param issue_id 发布数据id
     * @return 申请结果信息
     */
    ReturnInfo dataApplyAdd(UserContext ctx, String product_code, String dim_group, String issue_id) throws Exception;

    /**
     * 数据申请列表(含数据权限过滤)
     * @param ctx 用户上下文
     * @param product_code 产品编码
     * @param apply_context 关键字
     * @return
     */
    List<ApplyInfo> dataApplyList(UserContext ctx, String product_code, String apply_context) throws Exception;

    /**
     * 数据申请明细列表(含数据权限过滤)
     * @param ctx 用户上下文
     * @param apply_context 关键字
     * @param product_code 产品编码
     * @param dim_group 维度组
     * @return
     */
    List<ApplyIssueInfo> dataApplyList2(UserContext ctx, String apply_context, String product_code, String dim_group) throws Exception;

    /**
     * 根据主键查询数据申请信息
     * @param ctx 用户上下文
     * @param id 申请任务主键ID
     * @return
     */
    ApplyIssueInfo dataApplyList3(UserContext ctx, String id) throws Exception;

    /**
     * 取消申请(撤销)
     * @param ctx 用户上下文
     * @param id 申请任务ID
     * @return
     */
    void dataApplyCancel(UserContext ctx, String id) throws Exception;

    /**
     * 审批列表(按审批人查询)
     * @param ctx 用户上下文
     * @param apply_context 关键字
     * @return
     */
    List<ApplyInfo> dataApproveList(UserContext ctx, String apply_context) throws Exception;

    /**
     * 数据审批, 更新申请状态并发送审批通知
     * @param ctx 用户上下文
     * @param id 申请任务ID
     * @param status 审批状态
     * @return
     */
    void dataApprove(UserContext ctx, String id, String status) throws Exception;
}
