package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.ApprovalAuditorFlowInfo;
import com.zyc.zdh.entity.ApprovalAuditorInfo;
import com.zyc.zdh.entity.ApprovalConfigInfo;
import com.zyc.zdh.entity.ApprovalEventInfo;
import com.zyc.zdh.entity.PageResult;

import java.util.List;

/**
 * 审批流业务服务
 * 负责审批节点/审批人/审批流/审批事件的权限校验与增删改查
 * 用户账号及相关信息通过UserContext传入
 */
public interface ZdhApprovalService {

    /**
     * 查询审批节点配置列表(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param product_code 产品code
     * @param approval_context 关键字
     * @return
     */
    List<ApprovalConfigInfo> selectConfigList(UserContext ctx, String product_code, String approval_context) throws Exception;

    /**
     * 根据id查询审批节点明细(含产品权限校验)
     * @param ctx 用户上下文
     * @param id 主键ID
     * @return
     */
    ApprovalConfigInfo selectConfigById(UserContext ctx, String id) throws Exception;

    /**
     * 新增审批节点(含产品权限校验)
     * @param ctx 用户上下文
     * @param approvalConfigInfo 审批节点信息
     */
    void addConfig(UserContext ctx, ApprovalConfigInfo approvalConfigInfo) throws Exception;

    /**
     * 更新审批节点(含新旧数据产品权限校验)
     * @param ctx 用户上下文
     * @param approvalConfigInfo 审批节点信息
     */
    void updateConfig(UserContext ctx, ApprovalConfigInfo approvalConfigInfo) throws Exception;

    /**
     * 查询审批人列表
     * @param approval_context 关键字
     * @param auditor_id 审批人账号
     * @return
     */
    List<ApprovalAuditorInfo> selectAuditorList(String approval_context, String auditor_id) throws Exception;

    /**
     * 新增审批人(含产品权限校验)
     * @param ctx 用户上下文
     * @param approvalAuditorInfo 审批人信息
     */
    void addAuditor(UserContext ctx, ApprovalAuditorInfo approvalAuditorInfo) throws Exception;

    /**
     * 批量删除审批人(含数据权限校验)
     * @param ctx 用户上下文
     * @param ids id数组
     */
    void deleteAuditors(UserContext ctx, String[] ids) throws Exception;

    /**
     * 更新审批人(含新旧数据产品权限校验)
     * @param ctx 用户上下文
     * @param approvalAuditorInfo 审批人信息
     */
    void updateAuditor(UserContext ctx, ApprovalAuditorInfo approvalAuditorInfo) throws Exception;

    /**
     * 根据id查询审批人明细(含产品权限校验)
     * @param ctx 用户上下文
     * @param id 主键ID
     * @return
     */
    ApprovalAuditorInfo selectAuditorById(UserContext ctx, String id) throws Exception;

    /**
     * 分页查询审批流列表(含数据权限过滤)
     * @param ctx 用户上下文
     * @param flow_context 关键字
     * @param limit 分页大小
     * @param offset 分页下标
     * @param product_code 产品code
     * @return
     */
    PageResult<List<ApprovalAuditorFlowInfo>> selectAuditorFlowList(UserContext ctx, String flow_context, int limit, int offset, String product_code) throws Exception;

    /**
     * 新增审批流(含产品权限校验)
     * @param ctx 用户上下文
     * @param approvalAuditorFlowInfo 审批流信息
     */
    void addAuditorFlow(UserContext ctx, ApprovalAuditorFlowInfo approvalAuditorFlowInfo) throws Exception;

    /**
     * 批量删除审批流(含数据权限校验, 逻辑删除)
     * @param ctx 用户上下文
     * @param ids id数组
     */
    void deleteAuditorFlows(UserContext ctx, String[] ids) throws Exception;

    /**
     * 更新审批流(含新旧数据产品权限校验)
     * @param ctx 用户上下文
     * @param approvalAuditorFlowInfo 审批流信息
     */
    void updateAuditorFlow(UserContext ctx, ApprovalAuditorFlowInfo approvalAuditorFlowInfo) throws Exception;

    /**
     * 根据id查询审批流明细(含产品权限校验)
     * @param ctx 用户上下文
     * @param id 主键ID
     * @return
     */
    ApprovalAuditorFlowInfo selectAuditorFlowById(UserContext ctx, String id) throws Exception;

    /**
     * 新增审批事件(含产品权限校验)
     * @param ctx 用户上下文
     * @param approvalEventInfo 审批事件信息
     */
    void addEvent(UserContext ctx, ApprovalEventInfo approvalEventInfo) throws Exception;

    /**
     * 根据id查询审批事件明细(含产品权限校验)
     * @param ctx 用户上下文
     * @param id 主键ID
     * @return
     */
    ApprovalEventInfo selectEventById(UserContext ctx, String id) throws Exception;

    /**
     * 查询审批事件列表(按用户产品权限过滤, 含动态权限)
     * @param ctx 用户上下文
     * @param product_code 产品code
     * @param event_context 关键字
     * @return
     */
    List<ApprovalEventInfo> selectEventList(UserContext ctx, String product_code, String event_context) throws Exception;

    /**
     * 更新审批事件(含新旧数据产品权限校验)
     * @param ctx 用户上下文
     * @param approvalEventInfo 审批事件信息
     */
    void updateEvent(UserContext ctx, ApprovalEventInfo approvalEventInfo) throws Exception;
}
