package com.zyc.zdh.service;

import com.zyc.zdh.entity.ApprovalAuditorInfo;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.ProcessFlowInfo;

import java.util.List;

/**
 * 审批流服务接口
 */
public interface ProcessFlowService {

    /**
     * 审批列表(按审批人查询)
     */
    List<ProcessFlowInfo> listByAuditor(String status, String userName, String context);

    /**
     * 审批列表分页(按审批人查询)
     */
    PageResult<List<ProcessFlowInfo>> listByAuditorByPage(String status, String userName, String context, int limit, int offset);

    /**
     * 我的发起流程列表
     */
    List<ProcessFlowInfo> listByOwner(String userName, String context);

    /**
     * 我的发起流程列表分页
     */
    PageResult<List<ProcessFlowInfo>> listByOwnerByPage(String userName, String context, int limit, int offset);

    /**
     * 查询流程节点的操作按钮配置
     */
    ApprovalAuditorInfo getActionButtons(String id);

    /**
     * 审批操作
     */
    ProcessFlowInfo approveProcess(String id, String status, String action, String actionCode, String comment);

    /**
     * 审批操作
     */
    ProcessFlowInfo approveProcessByFlowIdAndEvent(String flowId, String eventCode, String status, String comment);

    /**
     * 撤销申请
     */
    void revokeProcess(String flowId, String status);

    /**
     * 审批明细
     */
    List<ProcessFlowInfo> getProcessDetail(String flowId, String userName);

    /**
     * 内部创建审批流
     */
    String createProcess(String userName, String userGroup, String productCode, String eventCode,
                       String context, String eventId, String params) throws Exception;

    /**
     * 内部创建审批流(根据审批流code)
     */
    void createProcessByFlowCode(String userName, String userGroup, String productCode, String flowCode,
                       String context, String eventId, String params) throws Exception;

    /**
     * 外部系统创建审批流
     */
    String createProcessExternal(String userAccount, String group, String eventCode,
                                 String context, String eventId, String productCode, String params) throws Exception;

    /**
     * 外部系统创建审批流(根据审批流code)
     */
    String createProcessExternalByFlowCode(String userAccount, String group, String flowCode,
                                 String context, String eventId, String productCode, String params) throws Exception;

    /**
     * 指定审批人创建审批流
     */
    String createProcessByAuditor(String userAccount, String auditor, String eventCode,
                                  String context, String eventId, String productCode);

    /**
     * 更新流程代理人
     */
    ProcessFlowInfo updateAgentUser(String id, String agentUser);

    /**
     * 根据ID查询单条审批记录
     */
    ProcessFlowInfo getProcessFlowById(String id);
}
