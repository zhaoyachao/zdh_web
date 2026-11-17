package com.zyc.zdh.controller;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.entity.QualityInfo;
import com.zyc.zdh.entity.QualityRuleInfo;
import com.zyc.zdh.entity.QualityTaskInfo;
import com.zyc.zdh.entity.QuotaInfo;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.service.ZdhQualityService;
import com.zyc.zdh.util.LogUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * 质量检测服务
 * 负责会话信息构建与请求转发, 数据权限校验与业务逻辑下沉至ZdhQualityService
 */
@Controller
public class ZdhQualityController extends BaseController {

    @Autowired
    private ZdhQualityService zdhQualityService;

    /**
     * 质量检测规则首页
     *
     * @return
     */
    @RequestMapping("/quality_rule_index")
    public String quality_rule_index() {

        return "etl/quality_rule_index";
    }

    /**
     * 质量检测规则新增首页
     * @return
     */
    @RequestMapping("/quality_rule_add_index")
    public String quality_rule_add_index() {

        return "etl/quality_rule_add_index";
    }

    /**
     * 质量检测规则列表
     * @param qualityRuleInfo
     * @return
     */
    @SentinelResource(value = "quality_rule_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/quality_rule_list",method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<QualityRuleInfo>> quality_rule_list(QualityRuleInfo qualityRuleInfo) {
        try{
            List<QualityRuleInfo> qualityRuleInfos = zdhQualityService.listRules(userContext(), qualityRuleInfo);
            return ReturnInfo.buildSuccess(qualityRuleInfos);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("质量检测规则列表查询失败", e);
        }

    }

    /**
     * 质量检测规则新增
     * @param qualityRuleInfo
     * @return
     */
    @SentinelResource(value = "quality_rule_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/quality_rule_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo quality_rule_add(QualityRuleInfo qualityRuleInfo) {
        try {
            String err = zdhQualityService.addRule(userContext(), qualityRuleInfo);
            if (StringUtils.isEmpty(err)) {
                return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "新增成功", null);
            }
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "新增失败", err);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "新增失败", e);
        }
    }

    /**
     * 质量检测规则更新
     * @param qualityRuleInfo
     * @return
     */
    @SentinelResource(value = "quality_rule_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/quality_rule_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo quality_rule_update(QualityRuleInfo qualityRuleInfo) {
        try {
            zdhQualityService.updateRule(userContext(), qualityRuleInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }

    /**
     * 数据质量任务
     *
     * @return
     */
    @RequestMapping("/quality_task_index")
    public String quality_task_index() {

        return "etl/quality_task_index";
    }

    /**
     * 质量检测任务新增首页
     * @return
     */
    @RequestMapping("/quality_task_add_index")
    public String quality_task_add_index() {

        return "etl/quality_task_add_index";
    }

    /**
     * 质量检测列表
     * @param qualityTaskInfo
     * @param rule_code 规则code
     * @return
     */
    @SentinelResource(value = "quality_task_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/quality_task_list",method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<QualityTaskInfo>> quality_task_list(QualityTaskInfo qualityTaskInfo, String rule_code) {

        try{
            List<QualityTaskInfo> qualityTaskInfos = zdhQualityService.listTasks(userContext(), qualityTaskInfo, rule_code);
            return ReturnInfo.buildSuccess(qualityTaskInfos);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("", e);
        }

    }

    /**
     * 质量检测任务新增
     * @param qualityTaskInfo
     * @param quality_rule 质量检测规则
     * @param quality_columns 质量检测字段
     * @return
     */
    @SentinelResource(value = "quality_task_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/quality_task_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo quality_task_add(QualityTaskInfo qualityTaskInfo, String[] quality_rule, String[] quality_columns) {
        try {
            zdhQualityService.addTask(userContext(), qualityTaskInfo, quality_rule, quality_columns);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "新增成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "新增失败", e);
        }
    }

    /**
     * 质量检测任务更新
     * @param qualityTaskInfo
     * @param quality_rule 质量检测规则
     * @param quality_columns 质量检测字段
     * @return
     */
    @SentinelResource(value = "quality_task_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/quality_task_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo quality_task_update(QualityTaskInfo qualityTaskInfo, String[] quality_rule, String[] quality_columns) {
        try {
            zdhQualityService.updateTask(userContext(), qualityTaskInfo, quality_rule, quality_columns);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }

    /**
     * 质量检测任务删除
     * @param ids id数组
     * @return
     */
    @SentinelResource(value = "quality_task_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/quality_task_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo quality_task_delete(String[] ids) {
        try {
            zdhQualityService.deleteTasks(userContext(), ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e);
        }
    }

    /**
     * 质量报告首页
     *
     * @return
     */
    @RequestMapping("/quality_index")
    public String etl_task_index() {

        return "etl/quality_index";
    }

    /**
     * 指标首页
     * @return
     */
    @RequestMapping("/quota_index")
    public String quota_index() {

        return "etl/quota_index";
    }

    /**
     * 指标明细
     *
     * @param column_desc
     * @param column_alias
     * @param company
     * @param section
     * @param service
     * @return
     */
    @SentinelResource(value = "quota_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/quota_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<QuotaInfo>> quota_list(String column_desc, String column_alias, String company, String section, String service) {

        try{
            List<QuotaInfo> etlTaskInfos = zdhQualityService.listQuota(userContext(), column_desc, column_alias, company, section, service);
            return ReturnInfo.buildSuccess(etlTaskInfos);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("指标列表查询失败", e);
        }

    }


    /**
     * 质量报告明细
     *
     * @param job_context
     * @param etl_context
     * @param status
     * @return
     */
    @SentinelResource(value = "quality_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/quality_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<QualityInfo>> quality_list(String job_context, String etl_context, String status) {

        try{
            List<QualityInfo> qualities = zdhQualityService.listQuality(userContext(), job_context, etl_context, status);
            return ReturnInfo.buildSuccess(qualities);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("质量报告列表查询失败", e);
        }
    }


    /**
     * 删除质量报告
     *
     * @param ids
     * @return
     */
    @SentinelResource(value = "quality_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/quality_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo quality_delete(String[] ids) {

        try {
            zdhQualityService.deleteQuality(ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e);
        }
    }

}
