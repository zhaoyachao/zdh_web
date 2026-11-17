package com.zyc.zdh.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.BpmDefinitionMapper;
import com.zyc.zdh.dao.primary.BpmNodeConfigMapper;
import com.zyc.zdh.dao.primary.ProcessFlowMapper;
import com.zyc.zdh.entity.BpmDefinitionInfo;
import com.zyc.zdh.entity.BpmNodeConfigInfo;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.ProcessFlowInfo;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.entity.UserAndGroupPermissionDimensionValueInfo;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.service.BpmCompiler;
import com.zyc.zdh.service.BpmRuntimeService;
import com.zyc.zdh.service.ZdhBpmService;
import com.zyc.zdh.service.ZdhPermissionService;
import com.zyc.zdh.util.Const;
import com.zyc.zdh.util.JsonUtil;
import com.zyc.zdh.util.LogUtil;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.session.RowBounds;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * BPMN 流程设计业务服务实现
 */
@Service
public class ZdhBpmServiceImpl implements ZdhBpmService {

    /** 数据权限过滤:无权限时用于占位过滤的值(不存在的维度值,保证查询结果为空) */
    private static final String PERM_FILTER_NONE = "-1";

    @Autowired
    private BpmDefinitionMapper bpmDefinitionMapper;

    @Autowired
    private BpmNodeConfigMapper bpmNodeConfigMapper;

    @Autowired
    private ProcessFlowMapper processFlowMapper;

    @Autowired
    private BpmCompiler bpmCompiler;

    @Autowired
    private BpmRuntimeService bpmRuntimeService;

    @Autowired
    private ZdhPermissionService zdhPermissionService;

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public ReturnInfo<String> saveMobileForm(UserContext ctx, String id, String mobile_form_config) throws Exception {
        if (StringUtils.isEmpty(id)) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "参数id不能为空", null);
        }
        BpmDefinitionInfo info = bpmDefinitionMapper.selectByPrimaryKey(id);
        if (info == null) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "流程定义不存在", null);
        }
        checkAttrPermissionByProduct(ctx, info.getProduct_code(), Const.ATTR_ACTIONS_EDIT);
        BpmDefinitionInfo update = new BpmDefinitionInfo();
        update.setId(id);
        update.setMobile_form_config(mobile_form_config);
        bpmDefinitionMapper.updateByPrimaryKeySelective(update);
        return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "保存成功", null);
    }

    @Override
    public List<BpmDefinitionInfo> listDefinitions(UserContext ctx, String name, String code, String category) throws Exception {
        Example example = new Example(BpmDefinitionInfo.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);

        dynamicPermissionByProduct(ctx, criteria);

        if (!StringUtils.isEmpty(name)) {
            criteria.andLike("name", "%" + name + "%");
        }
        if (!StringUtils.isEmpty(code)) {
            criteria.andEqualTo("code", code);
        }
        if (!StringUtils.isEmpty(category)) {
            criteria.andEqualTo("category", category);
        }

        example.setOrderByClause("update_time desc");

        List<BpmDefinitionInfo> list = bpmDefinitionMapper.selectByExample(example);
        zdhPermissionService.dynamicAuth(ctx, list);

        return list;
    }

    @Override
    public PageResult<List<BpmDefinitionInfo>> listDefinitionsByPage(UserContext ctx, String product_code, String name,
                                                                     String code, String category, String show_expired,
                                                                     Integer limit, Integer offset) throws Exception {
        Example example = new Example(BpmDefinitionInfo.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);

        dynamicPermissionByProduct(ctx, criteria);


        if (!StringUtils.isEmpty(product_code)) {
            criteria.andEqualTo("product_code", product_code);
        }
        // 默认不显示已过期(3)的版本,勾选显示过期时显示3
        if (!"1".equals(show_expired)) {
            criteria.andNotIn("deploy_status", Arrays.asList("3"));
        }

        if (!StringUtils.isEmpty(name)) {
            criteria.andLike("name", "%" + name + "%");
        }
        if (!StringUtils.isEmpty(code)) {
            criteria.andEqualTo("code", code);
        }
        if (!StringUtils.isEmpty(category)) {
            criteria.andEqualTo("category", category);
        }

        example.setOrderByClause("update_time desc");

        int limitVal = (limit != null && limit > 0) ? limit : 10;
        int offsetVal = (offset != null && offset >= 0) ? offset : 0;
        RowBounds rowBounds = new RowBounds(offsetVal, limitVal);

        List<BpmDefinitionInfo> list = bpmDefinitionMapper.selectByExampleAndRowBounds(example, rowBounds);
        zdhPermissionService.dynamicAuth(ctx, list);

        long total = bpmDefinitionMapper.selectCountByExample(example);

        PageResult<List<BpmDefinitionInfo>> pageResult = new PageResult<>();
        pageResult.setRows(list);
        pageResult.setTotal((int) total);

        return pageResult;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public ReturnInfo<String> saveDefinition(UserContext ctx, BpmDefinitionInfo bpmInfo) throws Exception {
        checkAttrPermissionByProduct(ctx, bpmInfo.getProduct_code(), Const.ATTR_ACTIONS_EDIT);

        Timestamp now = new Timestamp(System.currentTimeMillis());

        if (!StringUtils.isEmpty(bpmInfo.getId())) {
            BpmDefinitionInfo existing = bpmDefinitionMapper.selectByPrimaryKey(bpmInfo.getId());
            if (existing == null) {
                return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "流程定义不存在", null);
            }

            if ("1".equals(existing.getDeploy_status())) {
                // 已部署的流程: 不覆盖,新建一条草稿版本(同code,version取同code最大版本号+1)
                bpmInfo.setId(String.valueOf(SnowflakeIdWorker.getInstance().nextId()));
                bpmInfo.setOwner(existing.getOwner());
                bpmInfo.setIs_delete(Const.NOT_DELETE);
                bpmInfo.setDeploy_status("0");
                // 查询同code下最大版本号,避免重复
                Example verExample = new Example(BpmDefinitionInfo.class);
                verExample.createCriteria().andEqualTo("code", existing.getCode()).andEqualTo("is_delete", Const.NOT_DELETE);
                List<BpmDefinitionInfo> sameCodeList = bpmDefinitionMapper.selectByExample(verExample);
                int maxVersion = 0;
                for (BpmDefinitionInfo item : sameCodeList) {
                    if (item.getVersion() != null && item.getVersion() > maxVersion) {
                        maxVersion = item.getVersion();
                    }
                }
                bpmInfo.setVersion(maxVersion + 1);
                bpmInfo.setCreate_time(now);
                bpmInfo.setUpdate_time(now);
                // 继承code,确保版本链
                if (StringUtils.isEmpty(bpmInfo.getCode())) {
                    bpmInfo.setCode(existing.getCode());
                }
                // 继承参数配置(前端未传时从旧版本继承)
                if (StringUtils.isEmpty(bpmInfo.getParams_config())) {
                    bpmInfo.setParams_config(existing.getParams_config());
                }
                bpmDefinitionMapper.insertSelective(bpmInfo);

                // 复制旧版本的节点配置到新版本
                String newDefinitionId = bpmInfo.getId();
                Example configExample = new Example(BpmNodeConfigInfo.class);
                configExample.createCriteria()
                        .andEqualTo("definition_id", existing.getId())
                        .andEqualTo("is_delete", Const.NOT_DELETE);
                List<BpmNodeConfigInfo> oldConfigs = bpmNodeConfigMapper.selectByExample(configExample);
                for (BpmNodeConfigInfo oldConfig : oldConfigs) {
                    BpmNodeConfigInfo newConfig = new BpmNodeConfigInfo();
                    newConfig.setId(String.valueOf(SnowflakeIdWorker.getInstance().nextId()));
                    newConfig.setDefinition_id(newDefinitionId);
                    newConfig.setNode_id(oldConfig.getNode_id());
                    newConfig.setNode_type(oldConfig.getNode_type());
                    newConfig.setNode_name(oldConfig.getNode_name());
                    newConfig.setAuditor_id(oldConfig.getAuditor_id());
                    newConfig.setAudit_type(oldConfig.getAudit_type());
                    newConfig.setSkip_account(oldConfig.getSkip_account());
                    newConfig.setTimeout_minutes(oldConfig.getTimeout_minutes());
                    newConfig.setAction_buttons(oldConfig.getAction_buttons());
                    newConfig.setCustom_event_code(oldConfig.getCustom_event_code());
                    newConfig.setEvent_code(oldConfig.getEvent_code());
                    newConfig.setCallback_url(oldConfig.getCallback_url());
                    newConfig.setCondition_expr(oldConfig.getCondition_expr());
                    newConfig.setIs_delete(Const.NOT_DELETE);
                    newConfig.setCreate_time(now);
                    newConfig.setUpdate_time(now);
                    bpmNodeConfigMapper.insertSelective(newConfig);
                }
            } else {
                // 草稿/禁用状态: 直接更新,不新增版本号
                bpmInfo.setUpdate_time(now);
                bpmInfo.setCreate_time(existing.getCreate_time());
                bpmInfo.setOwner(existing.getOwner());
                bpmInfo.setIs_delete(Const.NOT_DELETE);
                bpmInfo.setVersion(existing.getVersion());
                bpmDefinitionMapper.updateByPrimaryKeySelective(bpmInfo);
            }
        } else {
            // 新增前校验code是否重复
            if (!StringUtils.isEmpty(bpmInfo.getCode())) {
                Example codeExample = new Example(BpmDefinitionInfo.class);
                codeExample.createCriteria().andEqualTo("code", bpmInfo.getCode()).andEqualTo("is_delete", Const.NOT_DELETE);
                int count = bpmDefinitionMapper.selectCountByExample(codeExample);
                if (count > 0) {
                    return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "流程编码[" + bpmInfo.getCode() + "]已存在，请更换", null);
                }
            }
            bpmInfo.setId(String.valueOf(SnowflakeIdWorker.getInstance().nextId()));
            bpmInfo.setOwner(ctx.getOwner());
            bpmInfo.setIs_delete(Const.NOT_DELETE);
            bpmInfo.setDeploy_status("0");
            bpmInfo.setVersion(1);
            bpmInfo.setCreate_time(now);
            bpmInfo.setUpdate_time(now);
            bpmDefinitionMapper.insertSelective(bpmInfo);
        }

        return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "保存成功", bpmInfo.getId());
    }

    @Override
    public BpmDefinitionInfo detail(UserContext ctx, String id) throws Exception {
        BpmDefinitionInfo info = bpmDefinitionMapper.selectByPrimaryKey(id);
        if (info == null) {
            return null;
        }
        checkAttrPermissionByProduct(ctx, info.getProduct_code(), Const.ATTR_ACTIONS_SELECT);
        return info;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public ReturnInfo<String> deploy(UserContext ctx, String id) throws Exception {
        BpmDefinitionInfo info = bpmDefinitionMapper.selectByPrimaryKey(id);
        if (info == null) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "流程定义不存在", null);
        }

        checkAttrPermissionByProduct(ctx, info.getProduct_code(), Const.ATTR_ACTIONS_EDIT);

        // 将当前已部署的同code流程改为已过期(被新版本替代)
        Example example = new Example(BpmDefinitionInfo.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("code", info.getCode());
        criteria.andEqualTo("deploy_status", "1");
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        List<BpmDefinitionInfo> deployedList = bpmDefinitionMapper.selectByExample(example);
        for (BpmDefinitionInfo deployed : deployedList) {
            deployed.setDeploy_status("3");
            deployed.setUpdate_time(new Timestamp(System.currentTimeMillis()));
            bpmDefinitionMapper.updateByPrimaryKeySelective(deployed);
        }

        // 将当前流程改为已部署
        info.setDeploy_status("1");
        info.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        bpmDefinitionMapper.updateByPrimaryKeySelective(info);

        // 编译BPMN为审批流配置(approval_event_info + approval_auditor_info)
        try {
            bpmCompiler.compile(info);
        } catch (Exception compileEx) {
            LogUtil.error(this.getClass(), "BPMN编译失败: " + compileEx.getMessage(), compileEx);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "部署成功但编译失败: " + compileEx.getMessage(), null);
        }

        return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "部署成功", null);
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public ReturnInfo<String> disable(UserContext ctx, String id) throws Exception {
        BpmDefinitionInfo info = bpmDefinitionMapper.selectByPrimaryKey(id);
        if (info == null) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "流程定义不存在", null);
        }
        if (!"1".equals(info.getDeploy_status())) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "只有使用中的流程才能停用", null);
        }
        info.setDeploy_status("2");
        info.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        bpmDefinitionMapper.updateByPrimaryKeySelective(info);
        return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "停用成功", null);
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public ReturnInfo<String> enable(UserContext ctx, String id) throws Exception {
        BpmDefinitionInfo info = bpmDefinitionMapper.selectByPrimaryKey(id);
        if (info == null) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "流程定义不存在", null);
        }
        if (!"2".equals(info.getDeploy_status()) && !"3".equals(info.getDeploy_status())) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "只有已停用或已过期的流程才能启用", null);
        }
        // 将同code的使用中版本设为已过期(被新版本替代)
        Example example = new Example(BpmDefinitionInfo.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("code", info.getCode());
        criteria.andEqualTo("deploy_status", "1");
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        List<BpmDefinitionInfo> deployedList = bpmDefinitionMapper.selectByExample(example);
        for (BpmDefinitionInfo deployed : deployedList) {
            deployed.setDeploy_status("3");
            deployed.setUpdate_time(new Timestamp(System.currentTimeMillis()));
            bpmDefinitionMapper.updateByPrimaryKeySelective(deployed);
        }
        info.setDeploy_status("1");
        info.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        bpmDefinitionMapper.updateByPrimaryKeySelective(info);
        return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "启用成功", null);
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public ReturnInfo<String> deleteDefinition(UserContext ctx, String id) throws Exception {
        BpmDefinitionInfo info = bpmDefinitionMapper.selectByPrimaryKey(id);
        if (info == null) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "流程定义不存在", null);
        }

        checkAttrPermissionByProduct(ctx, info.getProduct_code(), Const.ATTR_ACTIONS_EDIT);

        info.setIs_delete(Const.DELETE);
        info.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        bpmDefinitionMapper.updateByPrimaryKeySelective(info);

        return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
    }

    @Override
    public List<BpmNodeConfigInfo> listNodeConfigs(String definition_id) throws Exception {
        Example example = new Example(BpmNodeConfigInfo.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("definition_id", definition_id);
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        return bpmNodeConfigMapper.selectByExample(example);
    }

    @Override
    public BpmNodeConfigInfo nodeConfigDetail(String definition_id, String node_id) throws Exception {
        Example example = new Example(BpmNodeConfigInfo.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("definition_id", definition_id);
        criteria.andEqualTo("node_id", node_id);
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        List<BpmNodeConfigInfo> list = bpmNodeConfigMapper.selectByExample(example);
        return (list != null && !list.isEmpty()) ? list.get(0) : null;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public ReturnInfo<String> saveNodeConfig(UserContext ctx, BpmNodeConfigInfo nodeConfig) throws Exception {
        // SequenceFlow连线不存node_config_info,条件表达式写在BPMN XML中
        if ("bpmn:SequenceFlow".equals(nodeConfig.getNode_type())) {
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "连线条件已存储在流程图中,无需单独保存", null);
        }

        Timestamp now = new Timestamp(System.currentTimeMillis());

        // 查找是否已有同 definition_id + node_id 的配置
        Example example = new Example(BpmNodeConfigInfo.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("definition_id", nodeConfig.getDefinition_id());
        criteria.andEqualTo("node_id", nodeConfig.getNode_id());
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        List<BpmNodeConfigInfo> existList = bpmNodeConfigMapper.selectByExample(example);

        if (existList != null && !existList.isEmpty()) {
            // 更新
            BpmNodeConfigInfo exist = existList.get(0);
            nodeConfig.setId(exist.getId());
            nodeConfig.setCreate_time(exist.getCreate_time());
            nodeConfig.setUpdate_time(now);
            nodeConfig.setIs_delete(Const.NOT_DELETE);
            bpmNodeConfigMapper.updateByPrimaryKeySelective(nodeConfig);
        } else {
            // 新增
            nodeConfig.setId(String.valueOf(SnowflakeIdWorker.getInstance().nextId()));
            nodeConfig.setIs_delete(Const.NOT_DELETE);
            nodeConfig.setCreate_time(now);
            nodeConfig.setUpdate_time(now);
            bpmNodeConfigMapper.insertSelective(nodeConfig);
        }

        return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "保存成功", nodeConfig.getId());
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public ReturnInfo<String> batchSaveNodeConfigs(UserContext ctx, String definition_id, String node_configs) throws Exception {
        if (StringUtils.isEmpty(definition_id) || StringUtils.isEmpty(node_configs)) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "参数不能为空", null);
        }

        ObjectMapper mapper = new ObjectMapper();
        List<BpmNodeConfigInfo> configs = mapper.readValue(node_configs,
                mapper.getTypeFactory().constructCollectionType(ArrayList.class, BpmNodeConfigInfo.class));

        Timestamp now = new Timestamp(System.currentTimeMillis());
        for (BpmNodeConfigInfo config : configs) {
            // SequenceFlow连线条件表达式存在BPMN XML中,不存node_config_info
            if ("bpmn:SequenceFlow".equals(config.getNode_type())) {
                continue;
            }
            config.setDefinition_id(definition_id);
            config.setUpdate_time(now);
            config.setIs_delete(Const.NOT_DELETE);

            // 查找是否已有
            Example example = new Example(BpmNodeConfigInfo.class);
            Example.Criteria criteria = example.createCriteria();
            criteria.andEqualTo("definition_id", definition_id);
            criteria.andEqualTo("node_id", config.getNode_id());
            List<BpmNodeConfigInfo> existList = bpmNodeConfigMapper.selectByExample(example);

            if (existList != null && !existList.isEmpty()) {
                config.setId(existList.get(0).getId());
                config.setCreate_time(existList.get(0).getCreate_time());
                bpmNodeConfigMapper.updateByPrimaryKeySelective(config);
            } else {
                config.setId(String.valueOf(SnowflakeIdWorker.getInstance().nextId()));
                config.setCreate_time(now);
                bpmNodeConfigMapper.insertSelective(config);
            }
        }

        return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "批量保存成功", null);
    }

    @Override
    public ReturnInfo<String> processTestCreate(UserContext ctx, String event_code, String product_code,
                                                String context, String event_id, String params) throws Exception {
        BpmDefinitionInfo bpmDef = bpmRuntimeService.findDeployedDefinition(event_code, product_code);
        if (bpmDef == null) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "未找到已部署的审批流定义, event_code=" + event_code + ", product_code=" + product_code, null);
        }
        Map<String, Object> processVariables = null;
        if (!StringUtils.isEmpty(params)) {
            processVariables = JsonUtil.toJavaMap(params);
        }
        String flowId = bpmRuntimeService.createProcessFromBpmn(bpmDef, ctx.getOwner(), context, event_id, processVariables);
        return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "审批流创建成功", flowId);
    }

    @Override
    public ReturnInfo<Map<String, Object>> processProgressData(String flow_id) throws Exception {
        if (StringUtils.isEmpty(flow_id)) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "flow_id不能为空", null);
        }

        // 1. 查询该flow_id下所有审批节点
        ProcessFlowInfo query = new ProcessFlowInfo();
        query.setFlow_id(flow_id);
        List<ProcessFlowInfo> flowNodes = processFlowMapper.select(query);
        if (flowNodes == null || flowNodes.isEmpty()) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "未找到流程记录, flow_id=" + flow_id, null);
        }

        // 2. 查找对应的BPMN流程定义(优先用definition_id精确查找,兼容历史数据降级查找)
        BpmDefinitionInfo bpmDef = null;
        String definitionIdStr = flowNodes.get(0).getDefinition_id();
        if (!StringUtils.isEmpty(definitionIdStr)) {
            bpmDef = bpmDefinitionMapper.selectByPrimaryKey(definitionIdStr);
        }
        if (bpmDef == null) {
            // 降级: 按event_code+product_code查找,优先使用中,其次已过期
            throw new Exception("无法找到审批流");
        }
        String xmlContent = "";
        String definitionId = "";
        if (bpmDef != null) {
            xmlContent = bpmDef.getXml_content();
            definitionId = bpmDef.getId();
        }

        // 3. 构建节点状态映射(BPMN node_id → status)
        Map<String, Map<String, String>> nodeStatusMap = new LinkedHashMap<>();
        for (ProcessFlowInfo pfi : flowNodes) {
            // 通过approval_auditor_id关联bpm_node_config_info获取BPMN节点ID
            String bpmNodeId = null;
            if (!StringUtils.isEmpty(pfi.getApproval_auditor_id())) {
                BpmNodeConfigInfo nodeConfig = bpmNodeConfigMapper.selectByPrimaryKey(pfi.getApproval_auditor_id());
                if (nodeConfig != null) {
                    bpmNodeId = nodeConfig.getNode_id();
                }
            }
            if (StringUtils.isEmpty(bpmNodeId)) continue;
            Map<String, String> statusInfo = new HashMap<>();
            statusInfo.put("status", pfi.getStatus());
            statusInfo.put("auditor_id", pfi.getAuditor_id());
            statusInfo.put("level", pfi.getLevel());
            statusInfo.put("is_end", pfi.getIs_end());
            statusInfo.put("is_show", pfi.getIs_show());
            statusInfo.put("node_name", bpmNodeId);
            statusInfo.put("agent_user", pfi.getAgent_user() != null ? pfi.getAgent_user() : "");
            statusInfo.put("comment", pfi.getComment() != null ? pfi.getComment() : "");
            nodeStatusMap.put(bpmNodeId, statusInfo);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("xml_content", xmlContent);
        result.put("definition_id", definitionId);
        result.put("flow_id", flow_id);
        result.put("node_status", nodeStatusMap);
        result.put("context", flowNodes.get(0).getContext());
        result.put("owner", flowNodes.get(0).getOwner());
        result.put("create_time", flowNodes.get(0).getCreate_time() != null ? flowNodes.get(0).getCreate_time().getTime() : null);

        return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", result);
    }

    /**
     * 通过归属产品控制数据权限(product_code in 用户可见产品集合)
     */
    private void dynamicPermissionByProduct(UserContext ctx, Example.Criteria criteria) throws Exception {
        //根据账号,查询归属产品
        UserAndGroupPermissionDimensionValueInfo dim_permission = zdhPermissionService.get_dim_permission(
                ctx.getProductCode(), ctx.getOwner(), ctx.getUserGroup());

        List<String> dim_products = dim_permission.getDim_products();
        if(dim_products != null && dim_products.size() == 0){
            dim_products.add(PERM_FILTER_NONE);
        }
        criteria.andIn("product_code", dim_products);
    }

    /**
     * 通过指定产品校验是否有对应(增,删,改,查)权限
     */
    private void checkAttrPermissionByProduct(UserContext ctx, String product_code, String[] actions) throws Exception {
        if(StringUtils.isEmpty(product_code)){
            throw new Exception("产品code为空");
        }
        Map<String, List<String>> dims = zdhPermissionService.dynamicPermissionByProductAndGroup(ctx);
        if(!dims.get("product_codes").contains(product_code)){
            throw new Exception("无产品权限,产品code: "+product_code);
        }

        //检查是否有维度对应自定义权限(增,删,改,审批等)
        Map<String, Map<String, String>> dim_product_attrs = zdhPermissionService.get_dim_value_attr_by_user_account(
                ctx.getProductCode(), ctx.getOwner(), ctx.getUserGroup(), Const.PERMISSION_DIM_PRODUCT_CODE);
        for (String action: actions){
            if(action.equalsIgnoreCase(Const.ATTR_ACTION_SELECT)){
                continue;
            }
            if(!dim_product_attrs.containsKey(product_code)){
                throw new Exception("无归属产品权限,归属产品code: "+product_code);
            }
            if(!dim_product_attrs.get(product_code).containsKey(action) || !dim_product_attrs.get(product_code).get(action).equalsIgnoreCase("true")){
                throw new Exception("归属产品code: "+product_code+", 无"+action+"权限");
            }
        }
    }
}
