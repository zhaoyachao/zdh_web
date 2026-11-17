package com.zyc.zdh.controller;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.entity.SurveyAnswerInfo;
import com.zyc.zdh.entity.SurveyInfo;
import com.zyc.zdh.survey.SurveyService;
import com.zyc.zdh.service.ZdhSurveyService;
import com.zyc.zdh.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;
import java.util.Map;

/**
 * 问卷调研服务
 * 负责会话信息构建与请求转发, 业务逻辑下沉至ZdhSurveyService
 */
@Controller
public class SurveyController extends BaseController {

    @Autowired
    private ZdhSurveyService zdhSurveyService;

    @Autowired
    private SurveyService surveyService;

    @RequestMapping("survey_index")
    public String survey_index() {
        return "survey/survey_index";
    }

    @RequestMapping("survey_design_index")
    public String survey_design_index() {
        return "survey/survey_design_index";
    }

    @RequestMapping("survey_preview")
    public String survey_preview() {
        LogUtil.info(this.getClass(), "访问问卷预览页面");
        return "survey/survey_preview";
    }

    @RequestMapping("survey_statistics_index")
    public String survey_statistics_index() {
        return "survey/survey_statistics_index";
    }

    @SentinelResource(value = "survey_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/survey_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<SurveyInfo>> survey_list() {
        try {
            List<SurveyInfo> surveys = zdhSurveyService.listAll();
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", surveys);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    @SentinelResource(value = "survey_list_by_page", blockHandler = "handleReturn")
    @RequestMapping(value = "/survey_list_by_page", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PageResult<List<SurveyInfo>>> survey_list_by_page(String context, String product_code, Integer limit, Integer offset) {
        try {
            PageResult<List<SurveyInfo>> pageResult = zdhSurveyService.selectByParamsByPage(context, product_code, limit, offset);
            return ReturnInfo.buildSuccess(pageResult);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("问卷列表分页查询失败", e);
        }
    }

    @SentinelResource(value = "survey_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/survey_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<Map<String, Object>> survey_detail(String id) {
        try {
            return surveyService.survey_detail(id);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    @SentinelResource(value = "survey_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/survey_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<String> survey_add(String request) {
        try {
            String surveyId = zdhSurveyService.saveSurvey(userContext(), request);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "保存成功", surveyId);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "保存失败: " + e.getMessage(), e);
        }
    }

    @SentinelResource(value = "survey_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/survey_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<String> survey_delete(String ids) {
        try {
            zdhSurveyService.deleteSurveys(ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e);
        }
    }

    @SentinelResource(value = "survey_get_page", blockHandler = "handleReturn")
    @RequestMapping(value = "/survey_get_page", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<Map<String, Object>> survey_get_page(String id) {
        try {
            Map<String, Object> result = zdhSurveyService.getPage(id);
            if (result == null) {
                return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "问卷不存在", null);
            }
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "获取成功", result);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "获取失败", e);
        }
    }

    @SentinelResource(value = "survey_submit", blockHandler = "handleReturn")
    @RequestMapping(value = "/survey_submit", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<String> survey_submit(String request) {
        return surveyService.survey_submit(request);
    }

    @SentinelResource(value = "survey_answer_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/survey_answer_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<SurveyAnswerInfo>> survey_answer_list(String survey_id) {
        try {
            List<SurveyAnswerInfo> answers = null;
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", answers);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    @SentinelResource(value = "survey_statistics", blockHandler = "handleReturn")
    @RequestMapping(value = "/survey_statistics", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<Map<String, Object>> survey_statistics(String survey_id) {
        try {
            if (survey_id == null || survey_id.isEmpty()) {
                return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "问卷ID不能为空", null);
            }
            Map<String, Object> statistics = zdhSurveyService.statistics(survey_id);
            if (statistics == null) {
                return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "问卷不存在", null);
            }
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "统计成功", statistics);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "统计失败: " + e.getMessage(), e);
        }
    }
}
