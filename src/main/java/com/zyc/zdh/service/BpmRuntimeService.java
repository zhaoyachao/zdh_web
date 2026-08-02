package com.zyc.zdh.service;

import com.zyc.zdh.entity.BpmDefinitionInfo;
import com.zyc.zdh.entity.BpmNodeConfigInfo;

import java.util.Map;

/**
 * BPMN 运行时服务 - 直接解析BPMN XML生成审批流记录
 * 不依赖 approval_event_info / approval_auditor_info / approval_config_info 中间表
 */
public interface BpmRuntimeService {

    /**
     * 根据event_code查找已部署的BPMN流程定义
     */
    public BpmDefinitionInfo findDeployedDefinition(String eventCode, String productCode);

    /**
     * 根据event_code查找已部署的BPMN流程定义
     */
    public BpmDefinitionInfo findDeployedDefinitionByFlowCode(String flowCode, String productCode);

    /**
     * 直接从BPMN流程定义创建审批流记录
     * 解析BPMN XML → 拓扑排序(含排他网关条件求值) → 加载节点配置 → 生成process_flow_info
     *
     * @param definition     已部署的流程定义
     * @param userAccount    申请人账号
     * @param context        流程描述
     * @param eventId        外部事件ID
     * @param processVariables 运行时变量(用于排他网关条件表达式求值,如 amount=1000)
     * @return flow_id
     */
    public String createProcessFromBpmn(BpmDefinitionInfo definition, String userAccount, String context, String eventId, Map<String, Object> processVariables) throws Exception ;

    /**
     * 根据process_flow_info中的approval_auditor_id获取节点操作按钮配置
     */
    public BpmNodeConfigInfo getNodeConfigByFlowId(String processFlowId);

    public Map<String, BpmNodeConfigInfo> loadNodeConfigs(String definitionId);

}
