package com.zyc.zdh.service;

import com.zyc.zdh.dao.primary.BpmNodeConfigMapper;
import com.zyc.zdh.entity.BpmDefinitionInfo;
import com.zyc.zdh.entity.BpmNodeConfigInfo;
import com.zyc.zdh.util.Const;
import com.zyc.zdh.util.LogUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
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
import java.util.*;

/**
 * BPMN 编译器 - 部署时校验BPMN流程合法性
 * 运行时由 BpmRuntimeService 直接解析BPMN XML生成审批流,不再写入中间表
 */
@Service
public class BpmCompiler {

    @Autowired
    private BpmNodeConfigMapper bpmNodeConfigMapper;

    /**
     * 编译校验 BPMN 流程定义
     * 仅校验BPMN XML是否合法、是否包含审批节点,不再写入中间表
     * 运行时由 BpmRuntimeService 直接解析BPMN XML生成审批流
     *
     * @param definition 流程定义
     */
    @Transactional(propagation = Propagation.NESTED)
    public void compile(BpmDefinitionInfo definition) throws Exception {
        String xmlContent = definition.getXml_content();
        if (StringUtils.isEmpty(xmlContent)) {
            throw new Exception("BPMN XML内容为空");
        }

        // 1. 解析 BPMN XML, 校验合法性
        BpmnParseResult parseResult = parseBpmnXml(xmlContent);

        // 2. 拓扑排序, 校验是否有审批节点
        List<String> sortedNodeIds = topologicalSort(parseResult);

        if (sortedNodeIds.isEmpty()) {
            throw new Exception("BPMN流程中未找到审批节点(UserTask)");
        }

        // 3. 校验节点配置是否完整
        Map<String, BpmNodeConfigInfo> nodeConfigMap = loadNodeConfigs(definition.getId());
        int validNodes = 0;
        for (String nodeId : sortedNodeIds) {
            if (!isUserTask(parseResult.nodeTypes.get(nodeId))) continue;
            BpmNodeConfigInfo config = nodeConfigMap.get(nodeId);
            if (config == null) {
                LogUtil.warn(this.getClass(), "节点 {} 无业务配置, 部署后运行时可能异常", nodeId);
            } else {
                validNodes++;
            }
        }

        if (validNodes == 0) {
            throw new Exception("BPMN流程中没有任何审批节点配置了审批人,请先配置节点");
        }

        LogUtil.info(this.getClass(), "BPMN编译校验通过: definitionId={}, code={}, 有效审批节点{}个",
                definition.getId(), definition.getCode(), validNodes);
    }

    /**
     * 查找节点对应的条件表达式
     * 从该节点的入边逆推,如果入边的源是排他网关,则取该网关到本节点的条件表达式
     */
    private String findConditionForNode(BpmnParseResult parseResult, Map<String, BpmNodeConfigInfo> nodeConfigMap, String nodeId) {
        // 从 nodeConfig 中取连线配置的条件表达式(优先)
        // 遍历所有连线配置,找到 targetRef == nodeId 的连线
        for (BpmNodeConfigInfo config : nodeConfigMap.values()) {
            if ("bpmn:SequenceFlow".equals(config.getNode_type()) && !StringUtils.isEmpty(config.getCondition_expr())) {
                // 连线配置的 node_id 就是 BPMN 中的 flowId
                String flowTarget = parseResult.flowTargets.get(config.getNode_id());
                if (flowTarget != null && flowTarget.endsWith("->" + nodeId)) {
                    return config.getCondition_expr();
                }
            }
        }

        // 回退: 从 XML 解析的条件表达式中查找
        List<String> incoming = parseResult.incomingMap.getOrDefault(nodeId, Collections.emptyList());
        for (String sourceId : incoming) {
            String key = sourceId + "->" + nodeId;
            String cond = parseResult.flowConditions.get(key);
            if (!StringUtils.isEmpty(cond)) {
                return cond;
            }
        }
        return null;
    }

    // ==================== XML 解析 ====================

    static class BpmnParseResult {
        Map<String, List<String>> outgoingMap = new LinkedHashMap<>();
        Map<String, List<String>> incomingMap = new LinkedHashMap<>();
        List<String> allNodeIds = new ArrayList<>();
        Map<String, String> nodeTypes = new LinkedHashMap<>();
        /** 连线的条件表达式: key=sourceRef+"->"+targetRef, value=conditionExpr */
        Map<String, String> flowConditions = new LinkedHashMap<>();
        /** 连线ID到 sourceRef->targetRef 的映射 */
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
                String flowId = element.getAttribute("id");
                if (!StringUtils.isEmpty(sourceRef) && !StringUtils.isEmpty(targetRef)) {
                    result.outgoingMap.computeIfAbsent(sourceRef, k -> new ArrayList<>()).add(targetRef);
                    result.incomingMap.computeIfAbsent(targetRef, k -> new ArrayList<>()).add(sourceRef);
                    result.flowTargets.put(flowId, sourceRef + "->" + targetRef);
                }
                // 解析条件表达式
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

    // ==================== 拓扑排序 ====================

    /**
     * BFS 拓扑排序: 从 StartEvent 出发, 沿 SequenceFlow 到 EndEvent
     * 跳过 Gateway 节点(网关只是路由,不是审批环节)
     */
    private List<String> topologicalSort(BpmnParseResult parseResult) throws Exception {
        List<String> result = new ArrayList<>();
        Set<String> visited = new HashSet<>();
        Queue<String> queue = new LinkedList<>();

        if (StringUtils.isEmpty(parseResult.startEventId)) {
            throw new Exception("BPMN流程中未找到开始事件");
        }

        List<String> startOutgoing = parseResult.outgoingMap.getOrDefault(parseResult.startEventId, Collections.emptyList());
        for (String nextId : startOutgoing) {
            queue.add(nextId);
        }

        while (!queue.isEmpty()) {
            String nodeId = queue.poll();
            if (visited.contains(nodeId)) continue;
            visited.add(nodeId);

            String nodeType = parseResult.nodeTypes.get(nodeId);
            if (nodeType == null) continue;

            if ("endEvent".equals(nodeType)) continue;

            // Gateway: 跳过,直接把出边目标加入队列
            if (isGateway(nodeType)) {
                List<String> outgoing = parseResult.outgoingMap.getOrDefault(nodeId, Collections.emptyList());
                for (String nextId : outgoing) {
                    if (!visited.contains(nextId)) {
                        queue.add(nextId);
                    }
                }
                continue;
            }

            // 审批节点
            result.add(nodeId);

            List<String> outgoing = parseResult.outgoingMap.getOrDefault(nodeId, Collections.emptyList());
            for (String nextId : outgoing) {
                if (!visited.contains(nextId)) {
                    queue.add(nextId);
                }
            }
        }

        return result;
    }

    private boolean isGateway(String nodeType) {
        return "exclusiveGateway".equals(nodeType)
                || "parallelGateway".equals(nodeType)
                || "inclusiveGateway".equals(nodeType);
    }

    private boolean isUserTask(String nodeType) {
        return "userTask".equals(nodeType);
    }

    // ==================== 加载节点配置 ====================

    private Map<String, BpmNodeConfigInfo> loadNodeConfigs(String definitionId) {
        Map<String, BpmNodeConfigInfo> map = new LinkedHashMap<>();
        Example example = new Example(BpmNodeConfigInfo.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("definition_id", definitionId);
        criteria.andEqualTo("is_delete", "0");
        List<BpmNodeConfigInfo> configs = bpmNodeConfigMapper.selectByExample(example);
        if (configs != null) {
            for (BpmNodeConfigInfo config : configs) {
                map.put(config.getNode_id(), config);
            }
        }
        return map;
    }
}
