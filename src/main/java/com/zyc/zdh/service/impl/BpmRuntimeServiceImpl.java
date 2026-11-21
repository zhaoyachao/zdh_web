package com.zyc.zdh.service.impl;

import com.zyc.zdh.dao.primary.BpmDefinitionMapper;
import com.zyc.zdh.dao.primary.BpmNodeConfigMapper;
import com.zyc.zdh.dao.primary.ProcessFlowMapper;
import com.zyc.zdh.entity.BpmDefinitionInfo;
import com.zyc.zdh.entity.BpmNodeConfigInfo;
import com.zyc.zdh.entity.ProcessFlowInfo;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.service.BaseService;
import com.zyc.zdh.service.BpmRuntimeService;
import com.zyc.zdh.util.Const;
import com.zyc.zdh.util.JsonUtil;
import com.zyc.zdh.util.LogUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.expression.MapAccessor;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import tk.mybatis.mapper.entity.Example;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.sql.Timestamp;
import java.util.*;

/**
 * BPMN 运行时服务 - 直接解析BPMN XML生成审批流记录
 * 不依赖 approval_event_info / approval_auditor_info / approval_config_info 中间表
 */
@Service
public class BpmRuntimeServiceImpl extends BaseService implements BpmRuntimeService {
    @Autowired
    private BpmDefinitionMapper bpmDefinitionMapper;

    @Autowired
    private BpmNodeConfigMapper bpmNodeConfigMapper;

    @Autowired
    private ProcessFlowMapper processFlowMapper;

    /**
     * 根据event_code查找已部署的BPMN流程定义
     */
    public BpmDefinitionInfo findDeployedDefinition(String eventCode, String productCode) {
        Example example = new Example(BpmDefinitionInfo.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("event_code", eventCode);
        criteria.andEqualTo("deploy_status", "1");
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        if (!StringUtils.isEmpty(productCode)) {
            criteria.andEqualTo("product_code", productCode);
        }
        example.setOrderByClause("version desc");
        List<BpmDefinitionInfo> list = bpmDefinitionMapper.selectByExample(example);
        return (list != null && !list.isEmpty()) ? list.get(0) : null;
    }

    /**
     * 根据flow_code查找已部署的BPMN流程定义
     * @param flowCode
     * @param productCode
     * @return
     */
    @Override
    public BpmDefinitionInfo findDeployedDefinitionByFlowCode(String flowCode, String productCode) {
        Example example = new Example(BpmDefinitionInfo.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("code", flowCode);
        criteria.andEqualTo("deploy_status", "1");
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        if (!StringUtils.isEmpty(productCode)) {
            criteria.andEqualTo("product_code", productCode);
        }
        example.setOrderByClause("version desc");
        List<BpmDefinitionInfo> list = bpmDefinitionMapper.selectByExample(example);
        return (list != null && !list.isEmpty()) ? list.get(0) : null;
    }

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
    @Transactional(propagation = Propagation.NESTED)
    public String createProcessFromBpmn(BpmDefinitionInfo definition, String userAccount, String context, String eventId, Map<String, Object> processVariables) throws Exception {
        String xmlContent = definition.getXml_content();
        if (StringUtils.isEmpty(xmlContent)) {
            throw new Exception("BPMN XML内容为空, definitionId=" + definition.getId());
        }

        // 1. 解析BPMN XML
        BpmnParseResult parseResult = parseBpmnXml(xmlContent);

        // 2. 拓扑排序(含排他网关条件求值), 确定审批节点顺序
        List<String> sortedNodeIds = topologicalSort(parseResult, processVariables);
        if (sortedNodeIds.isEmpty()) {
            throw new Exception("BPMN流程中未找到审批节点(UserTask)");
        }

        // 3. 加载节点业务配置
        Map<String, BpmNodeConfigInfo> nodeConfigMap = loadNodeConfigs(definition.getId());

        // 4. 生成process_flow_info
        String flowId = String.valueOf(SnowflakeIdWorker.getInstance().nextId());
        String preId = "";
        String firstAuditors = "";

        int level = 1;
        boolean nextFlowShow = false;
        for (String nodeId : sortedNodeIds) {
            String nodeType = parseResult.nodeTypes.get(nodeId);
            if (!"userTask".equals(nodeType)) {
                continue;
            }

            BpmNodeConfigInfo config = nodeConfigMap.get(nodeId);
            if (config == null) {
                LogUtil.warn(this.getClass(), "节点 {} 无业务配置, 跳过", nodeId);
                continue;
            }

            String id = String.valueOf(SnowflakeIdWorker.getInstance().nextId());
            ProcessFlowInfo pfi = new ProcessFlowInfo();
            pfi.setId(id);
            pfi.setOwner(userAccount);
            pfi.setFlow_id(flowId);
            pfi.setEvent_code(definition.getEvent_code());
            pfi.setConfig_code(definition.getCode());
            pfi.setContext(context);
            pfi.setProduct_code(definition.getProduct_code());
            pfi.setEvent_id(eventId);
            pfi.setDefinition_id(definition.getId());
            // 持久化发起参数,供移动端详情页按表单配置渲染
            pfi.setParam(processVariables == null ? "" : JsonUtil.formatJsonString(processVariables));

            // 审批人: 从节点配置获取
            Set<String> auditorSet = new TreeSet<>();
            if (!StringUtils.isEmpty(config.getAuditor_id())) {
                auditorSet.addAll(Arrays.asList(config.getAuditor_id().split(",")));
            }
            pfi.setAuditor_id(StringUtils.join(auditorSet, ","));

            // 第1级可见, 其余隐藏(上一级通过后才显示)
            if (level == 1) {
                pfi.setIs_show(Const.SHOW);
                firstAuditors = pfi.getAuditor_id();
            } else {
                pfi.setIs_show(Const.NOT_SHOW);
            }

            if(nextFlowShow){
                pfi.setIs_show(Const.SHOW);
            }

            pfi.setLevel(String.valueOf(level));
            pfi.setPre_id(preId);
            pfi.setIs_end(Const.NOT_END);
            pfi.setStatus(Const.STATUS_INIT);

            if(!StringUtils.isEmpty(config.getSkip_account()) && auditorSet.contains(config.getSkip_account())){
                pfi.setStatus(Const.STATUS_SUCCESS);
                nextFlowShow = true;
            }else{
                nextFlowShow = false;
            }

            pfi.setOther_handle(Const.PROCESS_OTHER_STATUS_INIT);
            pfi.setAgent_user("");
            pfi.setCreate_time(new Timestamp(System.currentTimeMillis()));
            // 关联节点配置ID, 方便后续查询按钮配置等
            pfi.setApproval_auditor_id(config.getId());

            processFlowMapper.insertSelective(pfi);
            preId = id;
            level++;
        }

        // 标记最后一个节点为结束节点
        if (!StringUtils.isEmpty(preId)) {
            processFlowMapper.updateIsEnd(preId, Const.END);
        }

        return flowId;
    }

    /**
     * 根据process_flow_info中的approval_auditor_id获取节点操作按钮配置
     */
    public BpmNodeConfigInfo getNodeConfigByFlowId(String processFlowId) {
        ProcessFlowInfo pfi = processFlowMapper.selectByPrimaryKey(processFlowId);
        if (pfi == null || StringUtils.isEmpty(pfi.getApproval_auditor_id())) {
            return null;
        }
        return bpmNodeConfigMapper.selectByPrimaryKey(pfi.getApproval_auditor_id());
    }

    // ==================== BPMN XML 解析 ====================

    static class BpmnParseResult {
        Map<String, List<String>> outgoingMap = new LinkedHashMap<>();
        Map<String, List<String>> incomingMap = new LinkedHashMap<>();
        List<String> allNodeIds = new ArrayList<>();
        Map<String, String> nodeTypes = new LinkedHashMap<>();
        Map<String, String> flowConditions = new LinkedHashMap<>();
        Map<String, String> flowTargets = new LinkedHashMap<>();
        String startEventId;
        String endEventId;
    }

    private BpmnParseResult parseBpmnXml(String xml) throws Exception {
        BpmnParseResult result = new BpmnParseResult();

        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document doc = builder.parse(new ByteArrayInputStream(xml.getBytes(Const.UTF_8)));

        NodeList processList = doc.getElementsByTagNameNS("http://www.omg.org/spec/BPMN/20100524/MODEL", "process");
        if (processList.getLength() == 0) {
            throw new Exception("BPMN XML中未找到process元素");
        }
        Element process = (Element) processList.item(0);

        NodeList children = process.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            org.w3c.dom.Node node = children.item(i);
            if (node.getNodeType() != org.w3c.dom.Node.ELEMENT_NODE) continue;

            Element element = (Element) node;
            String localName = element.getLocalName();
            String nodeId = element.getAttribute("id");

            if (StringUtils.isEmpty(nodeId)) continue;

            if ("sequenceFlow".equals(localName)) {
                String sourceRef = element.getAttribute("sourceRef");
                String targetRef = element.getAttribute("targetRef");
                if (!StringUtils.isEmpty(sourceRef) && !StringUtils.isEmpty(targetRef)) {
                    result.outgoingMap.computeIfAbsent(sourceRef, k -> new ArrayList<>()).add(targetRef);
                    result.incomingMap.computeIfAbsent(targetRef, k -> new ArrayList<>()).add(sourceRef);
                }
                NodeList condNodes = element.getElementsByTagNameNS("http://www.omg.org/spec/BPMN/20100524/MODEL", "conditionExpression");
                if (condNodes != null && condNodes.getLength() > 0) {
                    String condText = condNodes.item(0).getTextContent();
                    if (!StringUtils.isEmpty(condText)) {
                        result.flowConditions.put(sourceRef + "->" + targetRef, condText.trim());
                    }
                }
            } else {
                if (!result.allNodeIds.contains(nodeId)) {
                    result.allNodeIds.add(nodeId);
                }
                result.nodeTypes.put(nodeId, localName);
                if ("startEvent".equals(localName)) {
                    result.startEventId = nodeId;
                } else if ("endEvent".equals(localName)) {
                    result.endEventId = nodeId;
                }
            }
        }
        return result;
    }

    /**
     * BFS 拓扑排序: 从StartEvent出发, 沿SequenceFlow到EndEvent
     * - 排他网关(exclusiveGateway): 根据条件表达式选择唯一分支
     * - 并行网关(parallelGateway)/包容网关(inclusiveGateway): 走所有分支
     */
    private List<String> topologicalSort(BpmnParseResult parseResult, Map<String, Object> variables) throws Exception {
        List<String> result = new ArrayList<>();
        Set<String> visited = new HashSet<>();
        Queue<String> queue = new LinkedList<>();

        if (StringUtils.isEmpty(parseResult.startEventId)) {
            throw new Exception("BPMN流程中未找到开始事件");
        }

        for (String nextId : parseResult.outgoingMap.getOrDefault(parseResult.startEventId, Collections.emptyList())) {
            queue.add(nextId);
        }

        while (!queue.isEmpty()) {
            String nodeId = queue.poll();
            if (visited.contains(nodeId)) continue;
            visited.add(nodeId);

            String nodeType = parseResult.nodeTypes.get(nodeId);
            if (nodeType == null) continue;
            if ("endEvent".equals(nodeType)) continue;

            if (isGateway(nodeType)) {
                List<String> outgoing = parseResult.outgoingMap.getOrDefault(nodeId, Collections.emptyList());

                if ("exclusiveGateway".equals(nodeType)) {
                    // 排他网关: 求值条件表达式, 只走匹配的分支
                    String matchedTarget = evaluateExclusiveGateway(nodeId, outgoing, parseResult, variables);
                    if (matchedTarget != null && !visited.contains(matchedTarget)) {
                        queue.add(matchedTarget);
                    }
                } else {
                    // 并行/包容网关: 走所有分支
                    for (String nextId : outgoing) {
                        if (!visited.contains(nextId)) queue.add(nextId);
                    }
                }
                continue;
            }

            result.add(nodeId);
            for (String nextId : parseResult.outgoingMap.getOrDefault(nodeId, Collections.emptyList())) {
                if (!visited.contains(nextId)) queue.add(nextId);
            }
        }
        return result;
    }

    /**
     * 评估排他网关的条件表达式, 返回匹配的目标节点ID
     * 条件表达式格式: ${amount > 1000} 或 #{amount > 1000}
     * 优先匹配条件为true的分支, 无条件分支作为默认分支
     */
    private String evaluateExclusiveGateway(String gatewayId, List<String> outgoingTargets,
                                            BpmnParseResult parseResult, Map<String, Object> variables) {
        if (variables == null) {
            variables = new HashMap<>();
        }

        ExpressionParser parser = new SpelExpressionParser();
        StandardEvaluationContext context = new StandardEvaluationContext();

        // 支持 #p1 格式的变量引用
        context.setVariables(variables);

        // 支持 p1 格式的属性引用: 将变量Map设为rootObject,通过MapAccessor访问
        // 使用nullSafeMap使得缺失的变量key也视为存在(值为null),避免SpEL抛出异常
        Map<String, Object> nullSafeMap = new HashMap<String, Object>(variables) {
            @Override
            public boolean containsKey(Object key) {
                return true;
            }
        };
        try {
            context.addPropertyAccessor(new MapAccessor());
            context.setRootObject(nullSafeMap);
        } catch (Exception e) {
            LogUtil.warn(this.getClass(), "设置MapAccessor失败: {}", e.getMessage());
        }

        String defaultTarget = null;

        for (String targetId : outgoingTargets) {
            String conditionKey = gatewayId + "->" + targetId;
            String conditionExpr = parseResult.flowConditions.get(conditionKey);

            if (StringUtils.isEmpty(conditionExpr)) {
                // 无条件表达式的出边作为默认分支(兜底)
                defaultTarget = targetId;
                continue;
            }

            try {
                // 清理表达式: 去掉 ${} 或 #{} 包裹
                String expr = conditionExpr.trim();
                if (expr.startsWith("${") && expr.endsWith("}")) {
                    expr = expr.substring(2, expr.length() - 1).trim();
                } else if (expr.startsWith("#{") && expr.endsWith("}")) {
                    expr = expr.substring(2, expr.length() - 1).trim();
                }

                Boolean evaluated = parser.parseExpression(expr).getValue(context, Boolean.class);
                if (Boolean.TRUE.equals(evaluated)) {
                    LogUtil.info(this.getClass(), "排他网关 {} 条件匹配: {} → 走分支 {}", gatewayId, conditionExpr, targetId);
                    return targetId;
                }
            } catch (Exception e) {
                LogUtil.warn(this.getClass(), "排他网关 {} 条件求值异常: {}, expr={}", gatewayId, e.getMessage(), conditionExpr);
            }
        }

        // 没有条件匹配,走默认分支
        if (defaultTarget != null) {
            LogUtil.info(this.getClass(), "排他网关 {} 无条件匹配, 走默认分支 {}", gatewayId, defaultTarget);
        }
        return defaultTarget;
    }

    /**
     * 查找排他网关的默认分支(无条件表达式的出边)
     */
    private String findDefaultBranch(String gatewayId, List<String> outgoingTargets, BpmnParseResult parseResult) {
        for (String targetId : outgoingTargets) {
            String conditionKey = gatewayId + "->" + targetId;
            if (!parseResult.flowConditions.containsKey(conditionKey)) {
                return targetId;
            }
        }
        // 全都有条件,返回第一条
        return outgoingTargets.isEmpty() ? null : outgoingTargets.get(0);
    }

    private boolean isGateway(String nodeType) {
        return "exclusiveGateway".equals(nodeType) || "parallelGateway".equals(nodeType) || "inclusiveGateway".equals(nodeType);
    }

    public Map<String, BpmNodeConfigInfo> loadNodeConfigs(String definitionId) {
        Map<String, BpmNodeConfigInfo> map = new LinkedHashMap<>();
        Example example = new Example(BpmNodeConfigInfo.class);
        example.createCriteria().andEqualTo("definition_id", definitionId).andEqualTo("is_delete", "0");
        List<BpmNodeConfigInfo> configs = bpmNodeConfigMapper.selectByExample(example);
        if (configs != null) {
            for (BpmNodeConfigInfo config : configs) {
                map.put(config.getNode_id(), config);
            }
        }
        return map;
    }
}
