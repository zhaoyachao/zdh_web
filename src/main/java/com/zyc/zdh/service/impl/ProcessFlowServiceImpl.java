package com.zyc.zdh.service.impl;

import com.google.common.collect.Sets;
import com.zyc.zdh.controller.PermissionController;
import com.zyc.zdh.controller.zdhpush.PushTemplateController;
import com.zyc.zdh.dao.primary.*;
import com.zyc.zdh.entity.*;
import com.zyc.zdh.job.EmailJob;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.service.BpmRuntimeService;
import com.zyc.zdh.service.ProcessFlowService;
import com.zyc.zdh.util.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 审批流服务实现
 */
@Service
public class ProcessFlowServiceImpl implements ProcessFlowService {

    @Autowired
    private ProcessFlowMapper processFlowMapper;
    @Autowired
    private IssueDataMapper issueDataMapper;
    @Autowired
    private ApplyMapper applyMapper;
    @Autowired
    private ApprovalAuditorMapper approvalAuditorMapper;
    @Autowired
    private PermissionApplyMapper permissionApplyMapper;
    @Autowired
    private PermissionMapper permissionMapper;
    @Autowired
    private ProductTagMapper productTagMapper;
    @Autowired
    private BpmRuntimeService bpmRuntimeService;
    @Autowired
    private PushTemplateController pushTemplateController;
    @Autowired
    private PermissionController permissionController;

    @Override
    public List<ProcessFlowInfo> listByAuditor(String status, String userName, String context) {
        if (!StringUtils.isEmpty(context)) {
            context = getLikeCondition(context);
        }
        return processFlowMapper.selectByAuditorId(Const.SHOW, userName, context, status);
    }

    @Override
    public PageResult<List<ProcessFlowInfo>> listByAuditorByPage(String status,String userName, String context, int limit, int offset) {
        List<ProcessFlowInfo> pfis = listByAuditor(status, userName, context);
        return ListPageUtil.pageWithInfo(pfis, offset, limit);
    }

    @Override
    public List<ProcessFlowInfo> listByOwner(String userName, String context) {
        if (!StringUtils.isEmpty(context)) {
            context = getLikeCondition(context);
        }
        return processFlowMapper.selectByOwner(userName, context);
    }

    @Override
    public PageResult<List<ProcessFlowInfo>> listByOwnerByPage(String userName, String context, int limit, int offset) {
        List<ProcessFlowInfo> pfis = listByOwner(userName, context);
        return ListPageUtil.pageWithInfo(pfis, offset, limit);
    }

    @Override
    public ApprovalAuditorInfo getActionButtons(String id) {
        ProcessFlowInfo pfi = processFlowMapper.selectByPrimaryKey(id);
        if (pfi == null) {
            return null;
        }

        // BPMN流程: approval_auditor_id存储的是bpm_node_config_info的ID
        BpmNodeConfigInfo nodeConfig = bpmRuntimeService.getNodeConfigByFlowId(id);
        if (nodeConfig != null) {
            // 将节点配置转换为ApprovalAuditorInfo格式返回,保持前端兼容
            ApprovalAuditorInfo auditor = new ApprovalAuditorInfo();
            auditor.setId(nodeConfig.getId());
            auditor.setCode(pfi.getConfig_code());
            auditor.setLevel(pfi.getLevel());
            auditor.setAuditor_id(nodeConfig.getAuditor_id());
            auditor.setAuditor_context(nodeConfig.getNode_name());
            auditor.setAction_buttons(nodeConfig.getAction_buttons());
            auditor.setCustom_event_code(nodeConfig.getCustom_event_code());
            auditor.setProduct_code(pfi.getProduct_code());
            return auditor;
        }

        // 旧路径: 从approval_auditor_info查询
        if (!StringUtils.isEmpty(pfi.getApproval_auditor_id())) {
            return approvalAuditorMapper.selectByPrimaryKey(pfi.getApproval_auditor_id());
        }
        return null;
    }

    /**
     * 审批处理
     *
     * @param id
     * @param status 状态 0:未审批,1:审批完成,2:不通过,3:撤销,4:人工再次确认
     * @param action
     * @param actionCode
     * @param comment
     * @return
     */
    @Override
    public ProcessFlowInfo approveProcess(String id, String status, String action, String actionCode, String comment) {
        ProcessFlowInfo pfi_old = processFlowMapper.selectByPrimaryKey(id);

        if (!StringUtils.isEmpty(action) && action.equals("custom")) {
            // 如果触发自定义事件,则单独处理事件, 同时更新状态为, 等待人工再次处理
            actionHandler(pfi_old, action, actionCode);
            processFlowMapper.updateStatus(id, Const.STATUS_DOUBLE_CHECK);
            return null;
        }

        processFlowMapper.updateStatus(id, status);
        // 保存审批意见
        if (!StringUtils.isEmpty(comment)) {
            processFlowMapper.updateComment(id, comment);
        }
        pfi_old = processFlowMapper.selectByPrimaryKey(id);
        if (status.equalsIgnoreCase(Const.STATUS_SUCCESS)) {
            // 设置下游流程可展示
            processFlowMapper.updateIsShow(id, Const.SHOW);
        }
        if (status.equalsIgnoreCase(Const.STATUS_FAIL)) {
            // 审批不通过,设置流程结束
            apply(pfi_old);
        }
        // 最后一个审批,表示审批流程结束
        if (pfi_old.getIs_end().equalsIgnoreCase(Const.END)) {
            apply(pfi_old);
        }

        //此处根据definition_id获取 是否有回调处理
        callback(pfi_old, status, comment);

        // 获取下游流程审批人-发送邮件通知
        ProcessFlowInfo flowInfo = new ProcessFlowInfo();
        flowInfo.setPre_id(id);
        List<ProcessFlowInfo> pfis = processFlowMapper.select(flowInfo);
        if (pfis != null && pfis.size() > 0) {
            String url = ConfigUtil.getValue(Const.ZDH_SYSTEM_DNS, "http://127.0.0.1:8081/").toString();
            for (ProcessFlowInfo f : pfis) {
                String context = f.getContext();
                if (!StringUtils.isEmpty(f.getAuditor_id())) {
                    String[] auditors = f.getAuditor_id().split(",");
                    for (String auditor : auditors) {
                        EmailJob.send_notice(auditor, "审批通知", "你有一条审批待处理, 流程名: 【" + context + "】 请登录平台审批, " + url, EmailJob.MSG_TYPE_NOTICE);
                    }
                }
                EmailJob.send_notice(f.getOwner(), "流程进度", "你的流程【" + context + "】 已到下一环节, 审批人: " + f.getAuditor_id(), EmailJob.MSG_TYPE_NOTICE);
            }
        }

        return pfi_old;
    }


    @Override
    public ProcessFlowInfo approveProcessByFlowIdAndEvent(String flowId, String eventCode, String status, String comment) {

        //根据flowId 可以获取所有流程信息, 遍历所有流程信息 匹配eventCode
        List<ProcessFlowInfo> processFlowInfos = processFlowMapper.selectByFlowId2(flowId);

        if(processFlowInfos == null || processFlowInfos.size() == 0){
            return null;
        }

        //processFlowInfos 过滤状态0和4, 并按id 为key, 整个对象为value 放入map
        Map<String, ProcessFlowInfo> flowMap = processFlowInfos.stream()
                .filter(processFlowInfo -> processFlowInfo.getStatus().equals(Const.STATUS_INIT) || processFlowInfo.getStatus().equals(Const.STATUS_DOUBLE_CHECK))
                .collect(Collectors.toMap(ProcessFlowInfo::getApproval_auditor_id, processFlowInfo -> processFlowInfo));

        if(flowMap == null || flowMap.size() == 0){
            LogUtil.error(ProcessFlowServiceImpl.class, "没有可处理的流程,审批流ID: {}", flowId);
            return null;
        }

        String defId = processFlowInfos.get(0).getDefinition_id();

        Map<String, BpmNodeConfigInfo> stringBpmNodeConfigInfoMap = bpmRuntimeService.loadNodeConfigs(defId);

        //遍历节点，匹配eventCode
        for (BpmNodeConfigInfo bpmNodeConfigInfo : stringBpmNodeConfigInfoMap.values()) {
            if(bpmNodeConfigInfo.getEvent_code().equals(eventCode) && flowMap.containsKey(bpmNodeConfigInfo.getId())){
                String id = flowMap.get(bpmNodeConfigInfo.getId()).getId();
                return approveProcess(id, status, "", "", comment);
            }
        }

        return null;
    }

    /**
     * 获取审批配置中call_back地址,调用call_back
     * @param pfi
     * @param status
     * @param comment
     */
    private void callback(ProcessFlowInfo pfi, String status, String comment){
        try{
            Map<String, BpmNodeConfigInfo> stringBpmNodeConfigInfoMap = bpmRuntimeService.loadNodeConfigs(pfi.getDefinition_id());
            if(stringBpmNodeConfigInfoMap != null && stringBpmNodeConfigInfoMap.size() > 0 && stringBpmNodeConfigInfoMap.get(pfi.getApproval_auditor_id()) != null){
                BpmNodeConfigInfo bpmNodeConfigInfo = stringBpmNodeConfigInfoMap.get(pfi.getApproval_auditor_id());
                if(!StringUtils.isEmpty(bpmNodeConfigInfo.getCallback_url())){
                    Map<String, Object> params = new HashMap<>();
                    params.put("id", pfi.getId());
                    params.put("flow_id", pfi.getFlow_id());
                    params.put("flow_context", pfi.getContext());
                    params.put("flow_status", status);
                    params.put("flow_comment", comment);
                    params.put("event_id", pfi.getEvent_id());
                    params.put("other_handler", pfi.getOther_handle());
                    HttpUtil.builder().postJSON(bpmNodeConfigInfo.getCallback_url(), JsonUtil.formatJsonString(params));
                }
            }
        }catch (Exception e){
            LogUtil.error(this.getClass(),"process flow {}, context {}", e, pfi.getId(), pfi.getContext());
        }
    }

    @Override
    public void revokeProcess(String flowId, String status) {
        ProcessFlowInfo processFlowInfo = new ProcessFlowInfo();
        processFlowInfo.setFlow_id(flowId);
        List<ProcessFlowInfo> pfis = processFlowMapper.select(processFlowInfo);
        if (pfis == null || pfis.isEmpty()) {
            return;
        }
        ProcessFlowInfo pfi1 = pfis.get(0);
        pfi1.setStatus("3");
        apply(pfi1);
        processFlowMapper.updateStatus2(flowId, status);
    }

    @Override
    public List<ProcessFlowInfo> getProcessDetail(String flowId, String userName) {
        return processFlowMapper.selectByFlowId(flowId, userName);
    }

    @Override
    public String createProcess(String userName, String userGroup, String productCode, String eventCode,
                              String context, String eventId, String params) throws Exception {
        Map<String, Object> processVariables = null;
        if (!StringUtils.isEmpty(params)) {
            processVariables = JsonUtil.toJavaMap(params);
        }
        // 优先走BPMN路径
        BpmDefinitionInfo bpmDef = bpmRuntimeService.findDeployedDefinition(eventCode, productCode);
        if (bpmDef != null) {
            String flowId = bpmRuntimeService.createProcessFromBpmn(bpmDef, userName, context, eventId, processVariables);
            sendFirstLevelNotice(flowId, context);
            return flowId;
        }

        // 回退到旧路径: 从中间表查询审批流配置
        List<ApprovalAuditorInfo> approvalAuditorInfos = approvalAuditorMapper.selectByEvent(eventCode, userGroup, productCode);

        if (approvalAuditorInfos == null || approvalAuditorInfos.size() == 0) {
            LogUtil.error(this.getClass(), "无法获取事件审批流,事件code:{},组:{},产品code:{}", eventCode, userGroup, productCode);
            throw new Exception("无法获取事件审批流,事件code: " + eventCode);
        }

        return createProcessLegacy(userName, productCode, eventCode, context, eventId, approvalAuditorInfos);
    }

    @Override
    public void createProcessByFlowCode(String userName, String userGroup, String productCode, String flowCode,
                              String context, String eventId, String params) throws Exception {
        Map<String, Object> processVariables = null;
        if (!StringUtils.isEmpty(params)) {
            processVariables = JsonUtil.toJavaMap(params);
        }
        // 优先走BPMN路径
        BpmDefinitionInfo bpmDef = bpmRuntimeService.findDeployedDefinitionByFlowCode(flowCode, productCode);
        if (bpmDef != null) {
            String flowId = bpmRuntimeService.createProcessFromBpmn(bpmDef, userName, context, eventId, processVariables);
            sendFirstLevelNotice(flowId, context);
            return;
        }

        LogUtil.error(this.getClass(), "无法获取事件审批流,审批流code:{},组:{},产品code:{}", flowCode, userGroup, productCode);
        throw new Exception("无法获取事件审批流,审批流code: " + flowCode);
    }

    @Override
    public String createProcessExternal(String userAccount, String group, String eventCode,
                                        String context, String eventId, String productCode, String params) throws Exception {
        Map<String, Object> processVariables = null;
        if (!StringUtils.isEmpty(params)) {
            processVariables = JsonUtil.toJavaMap(params);
        }
        // 优先走BPMN路径
        BpmDefinitionInfo bpmDef = bpmRuntimeService.findDeployedDefinition(eventCode, productCode);
        if (bpmDef != null) {
            String flowId = bpmRuntimeService.createProcessFromBpmn(bpmDef, userAccount, context, eventId, processVariables);
            sendFirstLevelNotice(flowId, context);
            return flowId;
        }

        // 回退到旧路径
        List<ApprovalAuditorInfo> approvalAuditorInfos = approvalAuditorMapper.selectByEvent(eventCode, group, productCode);

        if (approvalAuditorInfos == null || approvalAuditorInfos.size() == 0) {
            throw new Exception("无法找到对应事件");
        }

        return createProcessLegacy(userAccount, productCode, eventCode, context, eventId, approvalAuditorInfos);
    }

    @Override
    public String createProcessExternalByFlowCode(String userAccount, String group, String flowCode,
                                        String context, String eventId, String productCode, String params) throws Exception {
        Map<String, Object> processVariables = null;
        if (!StringUtils.isEmpty(params)) {
            processVariables = JsonUtil.toJavaMap(params);
        }
        // 优先走BPMN路径
        BpmDefinitionInfo bpmDef = bpmRuntimeService.findDeployedDefinitionByFlowCode(flowCode, productCode);
        if (bpmDef != null) {
            String flowId = bpmRuntimeService.createProcessFromBpmn(bpmDef, userAccount, context, eventId, processVariables);
            sendFirstLevelNotice(flowId, context);
            return flowId;
        }

        LogUtil.error(this.getClass(), "无法获取事件审批流,审批流code:{},组:{},产品code:{}", flowCode, group, productCode);
        throw new Exception("无法获取事件审批流,审批流code: " + flowCode);
    }
    @Override
    public String createProcessByAuditor(String userAccount, String auditor, String eventCode,
                                         String context, String eventId, String productCode) {
        // 生成唯一标识,用于串联审批节点
        String uid = SnowflakeIdWorker.getInstance().nextId() + "";
        String pre_id = "";
        String auditors = "";

        // 遍历层级生成上下游关系
        for (int i = 1; i < 2; i++) {
            ProcessFlowInfo pfi = new ProcessFlowInfo();
            String id = SnowflakeIdWorker.getInstance().nextId() + "";
            pfi.setApproval_auditor_id(""); // 指定用户审批,不需要节点提前配置,使用默认审批和打回
            pfi.setId(id);
            pfi.setOwner(userAccount);
            pfi.setFlow_id(uid);
            pfi.setEvent_code(eventCode);
            pfi.setProduct_code(productCode);
            Set<String> sb = new TreeSet<>();
            if (!StringUtils.isEmpty(auditor)) {
                sb.addAll(Arrays.asList(auditor.split(",")));
            }

            // 增加默认审批人
            String defaultUsers = getDefaultAuditor(productCode);
            if (!StringUtils.isEmpty(defaultUsers)) {
                sb.addAll(Arrays.asList(defaultUsers.split(",")));
            }
            // 强制增加一个内部账号
            sb.add("admin");
            // 多个审批人,逗号分割
            pfi.setAuditor_id(org.apache.commons.lang3.StringUtils.join(sb, ","));
            if (i == 1) {
                pfi.setIs_show(Const.SHOW);
                auditors = pfi.getAuditor_id();
            } else {
                pfi.setIs_show(Const.NOT_SHOW);
            }
            pfi.setLevel(i + "");
            pfi.setConfig_code("");
            pfi.setCreate_time(new Timestamp(System.currentTimeMillis()));
            pfi.setPre_id(pre_id);
            pfi.setContext(context);
            pfi.setIs_end(Const.NOT_END);
            pfi.setStatus(Const.STATUS_INIT);
            pfi.setEvent_id(eventId);
            pfi.setOther_handle(Const.PROCESS_OTHER_STATUS_INIT);
            pfi.setAgent_user("");
            processFlowMapper.insertSelective(pfi);
            pre_id = id;
        }
        processFlowMapper.updateIsEnd(pre_id, Const.END);
        String url = ConfigUtil.getValue(Const.ZDH_SYSTEM_DNS, "http://127.0.0.1:8081/").toString();
        if (!StringUtils.isEmpty(auditors)) {
            for (String audit : auditors.split(",")) {
                EmailJob.send_notice(audit, "审批通知", "你有一条审批待处理, 流程名: 【" + context + "】 请登录平台审批, " + url, EmailJob.MSG_TYPE_NOTICE);
            }
        }
        EmailJob.send_notice(userAccount, "流程进度", "你的流程【" + context + "】 已到下一环节, 审批人: " + auditors, EmailJob.MSG_TYPE_NOTICE);
        return uid;
    }

    @Override
    public ProcessFlowInfo updateAgentUser(String id, String agentUser) {
        ProcessFlowInfo pfi = processFlowMapper.selectByPrimaryKey(id);
        processFlowMapper.updateAgentUser(id, agentUser);
        return pfi;
    }

    @Override
    public ProcessFlowInfo getProcessFlowById(String id) {
        return processFlowMapper.selectByPrimaryKey(id);
    }

    // ========== 内部方法 ==========

    /**
     * 自定义事件处理
     */
    private void actionHandler(ProcessFlowInfo pfi, String action, String actionCode) {
        LogUtil.info(this.getClass(), "审批流自定义事件触发(仅打印日志,暂未实现具体逻辑), action: {}, action_code: {}, 审批流: {}", action, actionCode, JsonUtil.formatJsonString(pfi));
    }

    /**
     * 数据审批触发事件
     */
    private void apply(ProcessFlowInfo pfi) {
        if (pfi.getEvent_code().equalsIgnoreCase(EventCode.DATA_PUB.getCode())) {
            IssueDataInfo idi = issueDataMapper.selectByPrimaryKey(pfi.getEvent_id());
            idi.setStatus(Const.STATUS_NOT_PUB);
            if (pfi.getStatus().equalsIgnoreCase(Const.STATUS_SUCCESS)) {
                idi.setStatus(Const.STATUS_PUB);
            }
            issueDataMapper.updateByPrimaryKeySelective(idi);
        }
        if (pfi.getEvent_code().equalsIgnoreCase(EventCode.DATA_APPLY.getCode())) {
            ApplyInfo ai = applyMapper.selectByPrimaryKey(pfi.getEvent_id());
            ai.setStatus(Const.STATUS_NOT_PUB);
            if (pfi.getStatus().equalsIgnoreCase(Const.STATUS_SUCCESS)) {
                ai.setStatus(Const.STATUS_PUB);
            }
            applyMapper.updateByPrimaryKeySelective(ai);
        }
        if (pfi.getEvent_code().equalsIgnoreCase(EventCode.PERMISSION_APPLY.getCode())) {
            PermissionApplyInfo pai = permissionApplyMapper.selectByPrimaryKey(pfi.getEvent_id());
            pai.setStatus(Const.PERMISSION_APPLY_FAIL);
            if (pfi.getStatus().equalsIgnoreCase(Const.STATUS_SUCCESS)) {
                pai.setStatus(Const.PERMISSION_APPLY_SUCCESS);
                permission_apply_event(pai);
            }
            permissionApplyMapper.updateByPrimaryKeySelective(pai);
        }
        if (pfi.getEvent_code().equalsIgnoreCase(EventCode.PUSH_TEMPLATE_APPROVE.getCode())) {
            pushTemplateController.push_template_approve_callback(pfi);
        }

        // 回调机制
        callback(pfi, pfi.getStatus(), "");
    }

    /**
     * 权限申请事件,审批通过后添加权限
     */
    private void permission_apply_event(PermissionApplyInfo pai) {
        PermissionUserInfo permissionUserInfo = new PermissionUserInfo();
        permissionUserInfo.setProduct_code(pai.getProduct_code());
        permissionUserInfo.setUser_account(pai.getOwner());
        PermissionUserInfo permissionUserInfo1 = permissionMapper.selectOne(permissionUserInfo);
        if (pai.getApply_type().equalsIgnoreCase("role")) {
            String roles = pai.getApply_code();
            if (!StringUtils.isEmpty(permissionUserInfo1.getRoles())) {
                roles = permissionUserInfo1.getRoles() + "," + pai.getApply_code();
            }
            roles = StringUtils.join(Sets.newHashSet(roles.split(",")).toArray(new String[]{}), ",");
            permissionUserInfo1.setRoles(roles);
        } else if (pai.getApply_type().equalsIgnoreCase("data_group")) {
            String data_group = pai.getApply_code();
            permissionUserInfo1.setTag_group_code(data_group);
        } else if (pai.getApply_type().equalsIgnoreCase("user_group")) {
            String user_group = pai.getApply_code();
            permissionUserInfo1.setTag_group_code(user_group);
        } else if (pai.getApply_type().equalsIgnoreCase("product_admin")) {
            ProductTagInfo productTagInfo = new ProductTagInfo();
            productTagInfo.setProduct_code(pai.getProduct_code());
            productTagInfo.setIs_delete(Const.NOT_DELETE);
            productTagInfo = productTagMapper.selectOne(productTagInfo);
            if (StringUtils.isEmpty(productTagInfo.getProduct_admin())) {
                productTagInfo.setProduct_admin(pai.getOwner());
            } else {
                String admin = productTagInfo.getProduct_admin() + "," + pai.getOwner();
                admin = StringUtils.join(Sets.newHashSet(admin.split(",")).toArray(new String[]{}), ",");
                productTagInfo.setProduct_admin(admin);
            }
            productTagInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
            productTagMapper.updateByPrimaryKeySelective(productTagInfo);
        }
        permissionMapper.updateByPrimaryKeySelective(permissionUserInfo1);
    }

    /**
     * 根据审批规则动态获取审批人
     */
    private List<String> getAuditorByRule(String userName, String productCode, ApprovalAuditorInfo approvalAuditorInfo) {
        String auditorRule = approvalAuditorInfo.getAuditor_rule();
        if (!StringUtils.isEmpty(auditorRule)) {
            if (auditorRule.equalsIgnoreCase(Const.AUDITOR_RULE_LEADER)) {
                ReturnInfo<List<String>> result = permissionController.user_team_list_by_user(productCode, userName);
                if (result.getResult() != null) {
                    return result.getResult();
                }
            }
        }
        return new ArrayList<>();
    }

    /**
     * 获取默认审批人
     */
    private String getDefaultAuditor(String productCode) {
        return ConfigUtil.getParamUtil().getValue(productCode, Const.ZDH_FLOW_DEFAULT_USER, "").toString();
    }

    /**
     * 发送第一级审批人通知
     */
    private void sendFirstLevelNotice(String flowId, String context) {
        try {
            String url = ConfigUtil.getValue(Const.ZDH_SYSTEM_DNS, "http://127.0.0.1:8081/").toString();
            ProcessFlowInfo query = new ProcessFlowInfo();
            query.setFlow_id(flowId);
            query.setIs_show("1");
            List<ProcessFlowInfo> firstLevel = processFlowMapper.select(query);
            int level = 0;
            ProcessFlowInfo firstPfi = null;
            if (firstLevel != null && !firstLevel.isEmpty()) {
                for(ProcessFlowInfo processFlowInfo : firstLevel) {
                    if(Integer.valueOf(processFlowInfo.getLevel())>level){
                        firstPfi = processFlowInfo;
                        level = Integer.valueOf(processFlowInfo.getLevel());
                    }
                }

                String auditors = firstPfi.getAuditor_id();
                if (!StringUtils.isEmpty(auditors)) {
                    for (String auditor : auditors.split(",")) {
                        EmailJob.send_notice(auditor, "审批通知", "你有一条审批待处理, 流程名: 【" + context + "】 请登录平台审批, " + url, EmailJob.MSG_TYPE_NOTICE);
                    }
                }
            }
        } catch (Exception e) {
            LogUtil.error(this.getClass(), "发送审批通知失败", e);
        }
    }

    /**
     * 旧路径创建审批流(从中间表查询配置)
     */
    private String createProcessLegacy(String userAccount, String productCode, String eventCode,
                                       String context, String eventId,
                                       List<ApprovalAuditorInfo> approvalAuditorInfos) {
        List<ProcessFlowInfo> pfis = new ArrayList<>();
        String flow_id = SnowflakeIdWorker.getInstance().nextId() + "";
        String pre_id = "";
        String auditors = "";

        for (int i = 1; i < 10; i++) {
            ProcessFlowInfo pfi = new ProcessFlowInfo();
            String id = SnowflakeIdWorker.getInstance().nextId() + "";
            pfi.setId(id);
            pfi.setOwner(userAccount);
            pfi.setFlow_id(flow_id);
            pfi.setEvent_code(eventCode);
            Set<String> sb = new TreeSet<>();
            for (ApprovalAuditorInfo aai : approvalAuditorInfos) {
                if (aai.getLevel().equalsIgnoreCase(i + "")) {
                    pfi.setApproval_auditor_id(aai.getId());
                    pfi.setConfig_code(aai.getCode());
                    List<String> auditorAccounts = getAuditorByRule(userAccount, productCode, aai);
                    sb.addAll(auditorAccounts);
                    if (!StringUtils.isEmpty(aai.getAuditor_id())) {
                        sb.add(aai.getAuditor_id());
                    }
                }
            }
            if (StringUtils.isEmpty(pfi.getConfig_code())) {
                continue;
            }

            String defaultUsers = getDefaultAuditor(productCode);
            if (!StringUtils.isEmpty(defaultUsers)) {
                sb.addAll(Arrays.asList(defaultUsers.split(",")));
            }
            sb.add("admin");
            pfi.setAuditor_id(org.apache.commons.lang3.StringUtils.join(sb, ","));
            if (i == 1) {
                pfi.setIs_show(Const.SHOW);
                auditors = pfi.getAuditor_id();
            } else {
                pfi.setIs_show(Const.NOT_SHOW);
            }
            pfi.setLevel(i + "");
            pfi.setCreate_time(new Timestamp(System.currentTimeMillis()));
            pfi.setPre_id(pre_id);
            pfi.setContext(context);
            pfi.setIs_end(Const.NOT_END);
            pfi.setStatus(Const.STATUS_INIT);
            pfi.setEvent_id(eventId);
            pfi.setOther_handle(Const.PROCESS_OTHER_STATUS_INIT);
            pfi.setAgent_user("");
            pfi.setProduct_code(productCode);
            processFlowMapper.insertSelective(pfi);
            pre_id = id;
        }
        processFlowMapper.updateIsEnd(pre_id, Const.END);
        String url = ConfigUtil.getValue(Const.ZDH_SYSTEM_DNS, "http://127.0.0.1:8081/").toString();
        if (!StringUtils.isEmpty(auditors)) {
            for (String auditor : auditors.split(",")) {
                EmailJob.send_notice(auditor, "审批通知", "你有一条审批待处理, 流程名: 【" + context + "】 请登录平台审批, " + url, EmailJob.MSG_TYPE_NOTICE);
            }
        }
        EmailJob.send_notice(userAccount, "流程进度", "你的流程【" + context + "】 已到下一环节, 审批人: " + auditors, EmailJob.MSG_TYPE_NOTICE);
        return flow_id;
    }

    /**
     * 模糊查询条件拼接
     */
    private String getLikeCondition(String condition) {
        return "%" + condition + "%";
    }
}
