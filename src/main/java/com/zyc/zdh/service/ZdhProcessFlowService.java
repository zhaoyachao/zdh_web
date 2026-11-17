package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.ProcessFlowInfo;

import java.util.List;
import java.util.Map;

/**
 * 审批流补充服务
 * 负责审批列表、我的发起流程、审批明细的用户上下文透传, 以及审批事件详情组装
 * 用户账号及相关信息通过UserContext传入
 */
public interface ZdhProcessFlowService {

    /**
     * 审批列表(按审批人查询, 审批人取自UserContext)
     * @param ctx 用户上下文
     * @param status 流程状态
     * @param context 关键字
     * @return
     */
    List<ProcessFlowInfo> listByAuditor(UserContext ctx, String status, String context) throws Exception;

    /**
     * 审批列表分页(按审批人查询, 审批人取自UserContext)
     * @param ctx 用户上下文
     * @param status 流程状态
     * @param context 关键字
     * @param limit 分页大小
     * @param offset 偏移量
     * @return
     */
    PageResult<List<ProcessFlowInfo>> listByAuditorByPage(UserContext ctx, String status, String context, int limit, int offset) throws Exception;

    /**
     * 我的发起流程列表(发起人取自UserContext)
     * 根据流程表process_flow_info 按用户+flow_id去重
     * @param ctx 用户上下文
     * @param context 关键字
     * @return
     */
    List<ProcessFlowInfo> listByOwner(UserContext ctx, String context) throws Exception;

    /**
     * 我的发起流程列表分页(发起人取自UserContext)
     * @param ctx 用户上下文
     * @param context 关键字
     * @param limit 分页大小
     * @param offset 偏移量
     * @return
     */
    PageResult<List<ProcessFlowInfo>> listByOwnerByPage(UserContext ctx, String context, int limit, int offset) throws Exception;

    /**
     * 审批明细(当前用户取自UserContext)
     * @param ctx 用户上下文
     * @param flow_id 审批流程ID
     * @return
     */
    List<ProcessFlowInfo> getProcessDetail(UserContext ctx, String flow_id) throws Exception;

    /**
     * 根据事件类型和事件ID查询事件详情
     * @param event_code 事件编码
     * @param event_id 事件ID
     * @return
     */
    Map<String, Object> getEventDetail(String event_code, String event_id) throws Exception;
}
