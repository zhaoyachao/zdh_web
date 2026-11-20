package com.zyc.zdh.controller;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.entity.ApprovalAuditorFlowInfo;
import com.zyc.zdh.entity.ApprovalAuditorInfo;
import com.zyc.zdh.entity.ApprovalConfigInfo;
import com.zyc.zdh.entity.ApprovalEventInfo;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.service.ZdhApprovalService;
import com.zyc.zdh.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * 审批流服务
 * 负责会话信息构建与请求转发, 数据权限校验与业务逻辑下沉至ZdhApprovalService
 * 废弃
 */
@Deprecated
@Controller
public class ZdhApprovalController extends BaseController{

    @Autowired
    private ZdhApprovalService zdhApprovalService;

    /**
     * 审批节点首页
     * @return
     */
    @RequestMapping("/approval_config_index")
    public String approve_config_index() {

        return "admin/approval_config_index";
    }


    /**
     * 审批节点配置
     * @param approval_context 关键字
     * @return
     */
    @SentinelResource(value = "approval_config_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/approval_config_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<ApprovalConfigInfo>> approve_config_list(String product_code,String approval_context) {
        try{
            List<ApprovalConfigInfo> approvalConfigInfos = zdhApprovalService.selectConfigList(userContext(), product_code, approval_context);
            return ReturnInfo.buildSuccess(approvalConfigInfos);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError(e);
        }
    }


    /**
     * 审批节点新增页面
     * @return
     */
    @RequestMapping("/approval_config_add_index")
    public String approval_config_add_index() {

        return "admin/approval_config_add_index";
    }

    /**
     * 审批节点明细
     * @param id 主键ID
     * @return
     */
    @SentinelResource(value = "approval_config_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/approval_config_detail", method = RequestMethod.GET, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<ApprovalConfigInfo> approval_config_detail(String id) {
        try{
            ApprovalConfigInfo approvalConfigInfo = zdhApprovalService.selectConfigById(userContext(), id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", approvalConfigInfo);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }


    /**
     * 审批节点新增
     * @param approvalConfigInfo
     * @return
     */
    @SentinelResource(value = "approval_config_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/approval_config_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<Object> approval_config_add(ApprovalConfigInfo approvalConfigInfo) {
        try{
            zdhApprovalService.addConfig(userContext(), approvalConfigInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "新增成功", null);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "新增失败", e);
        }
    }

    /**
     * 审批节点更新
     * @param approvalConfigInfo
     * @return
     */
    @SentinelResource(value = "approval_config_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/approval_config_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<Object> approval_config_update(ApprovalConfigInfo approvalConfigInfo) {
        try{
            zdhApprovalService.updateConfig(userContext(), approvalConfigInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", null);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }

    /**
     * 审批人首页
     * @return
     */
    @RequestMapping("/approval_auditor_index")
    public String approval_auditor_index() {

        return "admin/approval_auditor_index";
    }

    /**
     * 审批人列表
     * @param approval_context 关键字
     * @param auditor_id 审批人账号
     * @return
     */
    @SentinelResource(value = "approval_auditor_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/approval_auditor_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<ApprovalAuditorInfo>> approval_auditor_list(String approval_context, String auditor_id) {
        try{
            List<ApprovalAuditorInfo> approvalAuditorInfos = zdhApprovalService.selectAuditorList(approval_context, auditor_id);
            return ReturnInfo.buildSuccess(approvalAuditorInfos);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError(e);
        }
    }

    /**
     * 审批人新增首页
     * @return
     */
    @RequestMapping("/approval_auditor_add_index")
    public String approval_auditor_add_index() {

        return "admin/approval_auditor_add_index";
    }


    /**
     * 审批流首页
     * @return
     */
    @RequestMapping("/approval_auditor_flow_index")
    public String approval_auditor_flow_index() {

        return "admin/approval_auditor_flow_index";
    }

    /**
     * 审批流新增首页
     * @return
     */
    @RequestMapping("/approval_auditor_flow_add_index")
    public String approval_auditor_flow_add_index() {

        return "admin/approval_auditor_flow_add_index";
    }


    /**
     * 审批人新增
     * @param approvalAuditorInfo
     * @return
     */
    @SentinelResource(value = "approval_auditor_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/approval_auditor_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<ApprovalAuditorInfo> approval_auditor_add(ApprovalAuditorInfo approvalAuditorInfo) {
        try{
            zdhApprovalService.addAuditor(userContext(), approvalAuditorInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "新增成功", approvalAuditorInfo);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "新增失败", e);
        }
    }

    /**
     * 审批人说明
     * @param ids id数组
     * @return
     */
    @SentinelResource(value = "approval_auditor_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/approval_auditor_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<Object> approval_auditor_delete(String[] ids) {
        try{
            zdhApprovalService.deleteAuditors(userContext(), ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e);
        }
    }

    /**
     * 审批人更新
     * @param approvalAuditorInfo
     * @return
     */
    @SentinelResource(value = "approval_auditor_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/approval_auditor_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<ApprovalAuditorInfo> approval_auditor_update(ApprovalAuditorInfo approvalAuditorInfo) {
        try{
            zdhApprovalService.updateAuditor(userContext(), approvalAuditorInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", approvalAuditorInfo);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }

    /**
     * 审批人明细
     * @param id 主键ID
     * @return
     */
    @SentinelResource(value = "approval_auditor_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/approval_auditor_detail", method = RequestMethod.GET, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<ApprovalAuditorInfo> approval_auditor_detail(String id) {
        try{
            ApprovalAuditorInfo approvalAuditorInfo = zdhApprovalService.selectAuditorById(userContext(), id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", approvalAuditorInfo);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }


    /**
     * 审批流列表
     * @param flow_context 关键字
     * @return
     */
    @SentinelResource(value = "approval_auditor_flow_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/approval_auditor_flow_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PageResult<List<ApprovalAuditorFlowInfo>>> approval_auditor_flow_list(String flow_context, int limit, int offset, String product_code) {
        try{
            PageResult<List<ApprovalAuditorFlowInfo>> pageResult = zdhApprovalService.selectAuditorFlowList(userContext(), flow_context, limit, offset, product_code);
            return ReturnInfo.buildSuccess(pageResult);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError(e);
        }
    }


    /**
     * 审批流新增
     * @param approvalAuditorFlowInfo
     * @return
     */
    @SentinelResource(value = "approval_auditor_flow_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/approval_auditor_flow_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<ApprovalAuditorFlowInfo> approval_auditor_flow_add(ApprovalAuditorFlowInfo approvalAuditorFlowInfo) {
        try{
            zdhApprovalService.addAuditorFlow(userContext(), approvalAuditorFlowInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "新增成功", approvalAuditorFlowInfo);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "新增失败", e);
        }
    }

    /**
     * 审批流删除
     * @param ids
     * @return
     */
    @SentinelResource(value = "approval_auditor_flow_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/approval_auditor_flow_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<Object> approval_auditor_flow_delete(String[] ids) {
        try{
            zdhApprovalService.deleteAuditorFlows(userContext(), ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e);
        }
    }

    /**
     * 审批流-更新
     * @param approvalAuditorFlowInfo
     * @return
     */
    @SentinelResource(value = "approval_auditor_flow_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/approval_auditor_flow_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<ApprovalAuditorFlowInfo> approval_auditor_flow_update(ApprovalAuditorFlowInfo approvalAuditorFlowInfo) {
        try{
            zdhApprovalService.updateAuditorFlow(userContext(), approvalAuditorFlowInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", approvalAuditorFlowInfo);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }


    /**
     * 审批流明细
     * @param id 主键ID
     * @return
     */
    @SentinelResource(value = "approval_auditor_flow_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/approval_auditor_flow_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<ApprovalAuditorFlowInfo> approval_auditor_flow_detail(String id) {
        try{
            ApprovalAuditorFlowInfo approvalAuditorFlowInfo = zdhApprovalService.selectAuditorFlowById(userContext(), id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", approvalAuditorFlowInfo);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }


    /**
     * 审批事件首页(废弃,使用审批流代替)
     * @return
     */
    @RequestMapping("/approval_event_index")
    public String approval_event_index() {

        return "admin/approval_event_index";
    }

    /**
     * 审批事件新增首页(废弃,使用审批流代替)
     * @return
     */
    @RequestMapping("/approval_event_add_index")
    public String approval_event_add_index() {

        return "admin/approval_event_add_index";
    }


    /**
     * 审批事件新增
     * @param approvalEventInfo
     * @return
     */
    @SentinelResource(value = "approval_event_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/approval_event_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<Object> approval_event_add(ApprovalEventInfo approvalEventInfo) {
        try{
            zdhApprovalService.addEvent(userContext(), approvalEventInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "新增成功", null);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "新增失败", e);
        }
    }

    /**
     * 审批事件明细
     * @param id 主键ID
     * @return
     */
    @SentinelResource(value = "approval_event_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/approval_event_detail", method = RequestMethod.GET, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<ApprovalEventInfo> approval_event_detail(String id) {
        try{
            ApprovalEventInfo approvalEventInfo = zdhApprovalService.selectEventById(userContext(), id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", approvalEventInfo);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 审批事件列表
     * @param event_context 关键字
     * @return
     */
    @SentinelResource(value = "approval_event_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/approval_event_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<ApprovalEventInfo>> approval_event_list(String product_code,String event_context) {
        try{
            List<ApprovalEventInfo> approvalEventInfos = zdhApprovalService.selectEventList(userContext(), product_code, event_context);
            return ReturnInfo.buildSuccess(approvalEventInfos);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError(e);
        }
    }

    /**
     * 审批事件更新
     * @param approvalEventInfo
     * @return
     */
    @SentinelResource(value = "approval_event_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/approval_event_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<ApprovalEventInfo> approval_event_update(ApprovalEventInfo approvalEventInfo) {
        try{
            zdhApprovalService.updateEvent(userContext(), approvalEventInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", approvalEventInfo);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }

}
