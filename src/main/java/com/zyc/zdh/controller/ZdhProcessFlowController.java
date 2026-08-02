package com.zyc.zdh.controller;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.dao.ApplyMapper;
import com.zyc.zdh.dao.IssueDataMapper;
import com.zyc.zdh.dao.PermissionApplyMapper;
import com.zyc.zdh.entity.*;
import com.zyc.zdh.service.ProcessFlowService;
import com.zyc.zdh.util.LogUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 审批服务
 */
@Controller
public class ZdhProcessFlowController extends BaseController {

    @Autowired
    private ProcessFlowService processFlowService;

    @Autowired
    private IssueDataMapper issueDataMapper;

    @Autowired
    private ApplyMapper applyMapper;

    @Autowired
    private PermissionApplyMapper permissionApplyMapper;

    /**
     * 流程审批页面
     *
     * @return
     */
    @RequestMapping("/process_flow_index")
    public String process_flow_index() {

        return "bpm2/process_flow_index";
    }

    /**
     * 我的发起流程
     *
     * @return
     */
    @RequestMapping("/process_flow_index2")
    public String process_flow_index2() {

        return "bpm2/process_flow_index2";
    }

    /**
     * 审批列表
     * @param context 关键字
     * @return
     */
    @SentinelResource(value = "process_flow_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/process_flow_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<ProcessFlowInfo>> process_flow_list(String context) {
        try{
            List<ProcessFlowInfo> pfis = processFlowService.listByAuditor(getUser().getUserName(), context);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "获取流程列表成功", pfis);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "获取流程列表", e);
        }

    }

    /**
     * 审批列表
     * @param context 关键字
     * @return
     */
    @SentinelResource(value = "process_flow_list_by_page", blockHandler = "handleReturn")
    @RequestMapping(value = "/process_flow_list_by_page", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PageResult<List<ProcessFlowInfo>>> process_flow_list_by_page(String context, int limit, int offset) {
        try{
            PageResult<List<ProcessFlowInfo>> pageResult = processFlowService.listByAuditorByPage(getUser().getUserName(), context, limit, offset);

            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "获取流程列表", pageResult);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "获取流程列表", e);
        }

    }

    /**
     * 我的发起流程列表
     * 根据流程表process_flow_info 按用户+flow_id去重
     * @param context 关键字
     * @return
     */
    @SentinelResource(value = "process_flow_list2", blockHandler = "handleReturn")
    @RequestMapping(value = "/process_flow_list2", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<ProcessFlowInfo>> process_flow_list2(String context) {
        try{
            List<ProcessFlowInfo> pfis = processFlowService.listByOwner(getUser().getUserName(), context);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "获取流程列表", pfis);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "获取流程列表", e);
        }

    }

    /**
     * 审批列表
     * @param context 关键字
     * @return
     */
    @SentinelResource(value = "process_flow_list2_by_page", blockHandler = "handleReturn")
    @RequestMapping(value = "/process_flow_list2_by_page", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PageResult<List<ProcessFlowInfo>>> process_flow_list2_by_page(String context, int limit, int offset) {
        try{
            PageResult<List<ProcessFlowInfo>> pageResult = processFlowService.listByOwnerByPage(getUser().getUserName(), context, limit, offset);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "获取流程列表", pageResult);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "获取流程列表", e);
        }
    }

    /**
     * 查询流程节点的操作按钮配置（点击审批时实时查询）
     * @param id 流程id
     * @return
     */
    @SentinelResource(value = "process_flow_action_buttons", blockHandler = "handleReturn")
    @RequestMapping(value = "/process_flow_action_buttons", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<ApprovalAuditorInfo> process_flow_action_buttons(String id) {
        try {
            // 旧路径: 从approval_auditor_info查询
            ApprovalAuditorInfo auditor = processFlowService.getActionButtons(id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", auditor);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询按钮配置失败", e);
        }
    }

    /**
     * 审批
     * @param pfi
     * @return
     */
    @SentinelResource(value = "process_flow_status", blockHandler = "handleReturn")
    @RequestMapping(value = "/process_flow_status", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<ProcessFlowInfo> process_flow_status(ProcessFlowInfo pfi, String action, String action_code, String comment) {
        ProcessFlowInfo pfi1 = processFlowService.approveProcess(pfi.getId(), pfi.getStatus(), action, action_code, comment);

        return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "审批", pfi1);
    }

    /**
     * 撤销申请
     *
     * @param pfi
     * @return
     */
    @SentinelResource(value = "process_flow_status2", blockHandler = "handleReturn")
    @RequestMapping(value = "/process_flow_status2", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<ProcessFlowInfo> process_flow_status2(ProcessFlowInfo pfi) {
        processFlowService.revokeProcess(pfi.getFlow_id(), pfi.getStatus());
        return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "撤销", pfi);
    }


    /**
     * 流程审批进度
     *
     * @return
     */
    @RequestMapping("/process_flow_detail_index")
    public String process_flow_detail() {

        return "bpm2/process_flow_detail_index";
    }

    /**
     * 审批详情页（新标签页打开）
     *
     * @return
     */
    @RequestMapping("/process_flow_detail_view_index")
    public String process_flow_detail_view() {

        return "bpm2/process_flow_detail_view_index";
    }

    /**
     * 根据ID查询单条审批记录
     * @param id 审批记录主键
     * @return
     */
    @SentinelResource(value = "process_flow_detail_by_id", blockHandler = "handleReturn")
    @RequestMapping(value = "/process_flow_detail_by_id", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<ProcessFlowInfo> process_flow_detail_by_id(String id) {
        try {
            ProcessFlowInfo pfi = processFlowService.getProcessFlowById(id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", pfi);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 根据事件类型和事件ID查询事件详情
     * @param event_code 事件编码
     * @param event_id 事件ID
     * @return
     */
    @SentinelResource(value = "process_flow_event_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/process_flow_event_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<Map<String, Object>> process_flow_event_detail(String event_code, String event_id) {
        try {
            if (StringUtils.isEmpty(event_code) || StringUtils.isEmpty(event_id)) {
                return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "参数不可为空", null);
            }
            Map<String, Object> result = new HashMap<>();
            switch (event_code) {
                case "data_pub":
                    IssueDataInfo issueData = issueDataMapper.selectByPrimaryKey(event_id);
                    if (issueData != null) {
                        result.put("issueData", issueData);
                    }
                    break;
                case "data_apply":
                    ApplyInfo applyInfo = applyMapper.selectByPrimaryKey(event_id);
                    if (applyInfo != null) {
                        result.put("applyInfo", applyInfo);
                        // 同时查询关联的数据发布信息
                        if (StringUtils.isNotEmpty(applyInfo.getIssue_id())) {
                            IssueDataInfo relIssue = issueDataMapper.selectByPrimaryKey(applyInfo.getIssue_id());
                            if (relIssue != null) {
                                result.put("issueData", relIssue);
                            }
                        }
                    }
                    break;
                case "permission_apply":
                    PermissionApplyInfo permApply = permissionApplyMapper.selectByPrimaryKey(event_id);
                    if (permApply != null) {
                        result.put("permApply", permApply);
                    }
                    break;
                default:
                    break;
            }
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", result);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 审批明细
     * @param flow_id 审批流程ID
     * @return
     */
    @SentinelResource(value = "process_flow_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/process_flow_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<ProcessFlowInfo>> process_flow_detail(String flow_id) {
        try {
            List<ProcessFlowInfo> pfis = processFlowService.getProcessDetail(flow_id, getUser().getUserName());
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "获取流程进度", pfis);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "获取流程进度", e);
        }

    }

    /**
     * ZDH创建审批流统一入口(事件触发)
     * 在调用处处理异常
     * @param product_code
     * @param event_code
     * @param context
     * @param event_id
     * @param params json字符串
     */
    public void createProcess(String product_code, String event_code, String context, String event_id, String params) throws Exception{
        try{
            processFlowService.createProcess(getUser().getUserName(), getUserGroup(), product_code, event_code, context, event_id, params);
        }catch (Exception e){
            throw e;
        }
    }

    /**
     * ZDH创建审批流统一入口(指定审批流编码触发)
     * 在调用处处理异常
     * @param product_code
     * @param flow_code
     * @param context
     * @param event_id
     * @param params json字符串
     */
    public void createProcessByFlowCode(String product_code, String flow_code, String context, String event_id, String params) throws Exception{
        try{
            processFlowService.createProcessByFlowCode(getUser().getUserName(), getUserGroup(), product_code, flow_code, context, event_id, params);
        }catch (Exception e){
            throw e;
        }
    }

    /**
     * 外部系统创建审批流-统一入口
     * @param user_account
     * @param group
     * @param event_code
     * @param context
     * @param event_id
     * @return 返回审批流id
     */
    public String createProcess(String user_account,String group, String event_code, String context, String event_id, String product_code, String params) throws Exception {
        return processFlowService.createProcessExternal(user_account, group, event_code, context, event_id, product_code, params);
    }

    /**
     * 指定审批人审批流
     * @param user_account
     * @param auditor 多个逗号分割的字符串
     * @param event_code
     * @param context
     * @param event_id
     * @param product_code
     * @return
     * @throws Exception
     * todo 后期是否优化,任何审批都必须需要走直属领导?
     */
    public String createProcessByAuditor(String user_account,String auditor, String event_code, String context, String event_id, String product_code) {
        return processFlowService.createProcessByAuditor(user_account, auditor, event_code, context, event_id, product_code, getUser().getUserName());
    }

    /**
     * 流程代理首页
     *
     * @return
     */
    @RequestMapping("/process_flow_agent_detail_index")
    public String process_flow_agent_detail_index() {

        return "bpm2/process_flow_agent_detail_index";
    }

    /**
     * 更新流程代理人
     * @param flow_id 审批流程ID
     * @param id 审批流主键
     * @return
     */
    @SentinelResource(value = "process_flow_agent_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/process_flow_agent_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<ProcessFlowInfo> process_flow_agent_update(String flow_id, String id, String agent_user) {

        try {
            if(StringUtils.isEmpty(agent_user)){
                return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "代理人参数不可为空", null);
            }
            ProcessFlowInfo pfi = processFlowService.updateAgentUser(id, agent_user);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", pfi);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新代理失败", e);
        }

    }

}
