package com.zyc.zdh.controller.digitalmarket;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.controller.BaseController;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.entity.RiskEventInfo;
import com.zyc.zdh.entity.StrategyGroupInstance;
import com.zyc.zdh.service.RiskEventService;
import com.zyc.zdh.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;
import java.util.Map;

/**
 * 风控事件信息服务
 * 负责会话信息构建与请求转发, 数据权限校验与业务逻辑下沉至RiskEventService
 */
@Controller
public class RiskEventController extends BaseController {

    @Autowired
    private RiskEventService riskEventService;

    /**
     * 风控事件测试首页
     * @return
     */
    @RequestMapping(value = "/risk_test_index", method = RequestMethod.GET)
    public String risk_test_index() {

        return "digitalmarket/risk_test_index";
    }

    /**
     * 风控测试
     * @param uid
     * @param data_node
     * @param scene
     * @param source
     * @param id_type
     * @param param
     * @return
     */
    @SentinelResource(value = "risk_test", blockHandler = "handleReturn")
    @RequestMapping(value = "/risk_test", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<Map<String, Object>> risk_test(String uid, String data_node, String scene, String source, String id_type, String param) {

        try{
            Map<String, Object> ret = riskEventService.riskTest(uid, data_node, scene, source, id_type, param);
            return ReturnInfo.buildSuccess(ret);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError(e);
        }
    }

    /**
     * 风控事件信息列表首页
     * @return
     */
    @RequestMapping(value = "/risk_event_index", method = RequestMethod.GET)
    public String risk_event_index() {

        return "digitalmarket/risk_event_index";
    }

    /**
     * 风控事件信息列表
     * @param context 关键字
     * @return
     */
    @SentinelResource(value = "risk_event_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/risk_event_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<RiskEventInfo>> risk_event_list(String context, String product_code, String dim_group) {

        try{
            List<RiskEventInfo> riskEventInfos = riskEventService.riskEventList(userContext(), context, product_code, dim_group);
            return ReturnInfo.buildSuccess(riskEventInfos);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }

    /**
     * 风控事件信息新增首页
     * @return
     */
    @RequestMapping(value = "/risk_event_add_index", method = RequestMethod.GET)
    public String risk_event_add_index() {

        return "digitalmarket/risk_event_add_index";
    }


    /**
     * 风控事件信息明细页面
     * @return
     */
    @RequestMapping(value = "/risk_event_detail2", method = RequestMethod.GET)
    public String risk_event_detail2() {

        return "digitalmarket/risk_event_detail2";
    }
    /**
     * xx明细
     * @param id 主键ID
     * @return
     */
    @SentinelResource(value = "risk_event_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/risk_event_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<RiskEventInfo> risk_event_detail(String id) {
        try {
            RiskEventInfo riskEventInfo = riskEventService.riskEventDetail(userContext(), id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", riskEventInfo);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 风控事件信息更新
     * @param riskEventInfo
     * @return
     */
    @SentinelResource(value = "risk_event_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/risk_event_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<RiskEventInfo> risk_event_update(RiskEventInfo riskEventInfo, String[] param_code, String[] param_context, String[] param_type,String[] param_operate, String[] param_value) {
        try {
            RiskEventInfo update = riskEventService.riskEventUpdate(userContext(), riskEventInfo, param_code, param_context, param_type, param_operate, param_value);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", update);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }


    /**
     * 风控事件信息新增
     * @param riskEventInfo
     * @return
     */
    @SentinelResource(value = "risk_event_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/risk_event_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<RiskEventInfo> risk_event_add(RiskEventInfo riskEventInfo,String[] param_code, String[] param_context, String[] param_type,String[] param_operate, String[] param_value) {
        try {
            RiskEventInfo add = riskEventService.riskEventAdd(userContext(), riskEventInfo, param_code, param_context, param_type, param_operate, param_value);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "新增成功", add);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "新增失败", e);
        }
    }

    /**
     * 风控事件信息删除
     * @param ids
     * @return
     */
    @SentinelResource(value = "risk_event_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/risk_event_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo risk_event_delete(String[] ids) {
        try {
            riskEventService.riskEventDelete(userContext(), ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e.getMessage());
        }
    }

    /**
     * 根据code查询风控事件明细
     * @param event_code
     * @return
     */
    @SentinelResource(value = "risk_event_detail_by_code", blockHandler = "handleReturn")
    @RequestMapping(value = "/risk_event_detail_by_code", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<RiskEventInfo> risk_event_detail_by_code(String event_code, String product_code) {
        try {
            RiskEventInfo riskEventInfo = riskEventService.riskEventDetailByCode(userContext(), event_code, product_code);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", riskEventInfo);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 根据请求id获取命中的策略组实例id
     * @param request_id
     * @return
     */
    @SentinelResource(value = "risk_strategygroupinstance_by_request_id", blockHandler = "handleReturn")
    @RequestMapping(value = "/risk_strategygroupinstance_by_request_id", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<StrategyGroupInstance>> risk_strategygroupinstance_by_request_id(String request_id) {
        try {
            List<StrategyGroupInstance> strategyGroupInstances = riskEventService.riskStrategyGroupInstanceByRequestId(request_id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", strategyGroupInstances);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 根据请求id获取命中的策略组实例id
     * @param request_id
     * @return
     */
    @SentinelResource(value = "risk_result_by_request_id_and_strategygroupinstance_id", blockHandler = "handleReturn")
    @RequestMapping(value = "/risk_result_by_request_id_and_strategygroupinstance_id", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<Map<String, Object>> risk_result_by_request_id_and_strategygroupinstance_id(String request_id, String strategy_group_instance_id) {
        try {
            Map<String, Object> jsonObject = riskEventService.riskResultByRequestIdAndStrategyGroupInstanceId(request_id, strategy_group_instance_id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", jsonObject);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }


}
