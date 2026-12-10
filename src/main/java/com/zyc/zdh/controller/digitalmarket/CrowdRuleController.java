package com.zyc.zdh.controller.digitalmarket;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.controller.BaseController;
import com.zyc.zdh.entity.CrowdRuleInfo;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.service.CrowdRuleService;
import com.zyc.zdh.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * 智能营销-客群规则服务
 * 废弃
 * 负责会话信息构建与请求转发, 数据权限校验与业务逻辑下沉至CrowdRuleService
 */
@Controller
public class CrowdRuleController extends BaseController {

    @Autowired
    private CrowdRuleService crowdRuleService;

    /**
     * 人群规则列表首页
     * @return
     */
    @RequestMapping(value = "/crowd_rule_index", method = RequestMethod.GET)
    public String label_index() {

        return "digitalmarket/crowd_rule_index";
    }

    /**
     * 人群规则列表
     * 废弃
     * @param rule_context 关键字
     * @param product_code 产品code
     * @return
     */
    @RequestMapping(value = "/crowd_rule_list", method = RequestMethod.POST, produces = "text/html;charset=UTF-8")
    @ResponseBody
    public ReturnInfo crowd_rule_list(String rule_context, String product_code) {
        try{
            List<CrowdRuleInfo> crowdRuleInfos = crowdRuleService.selectByParams(userContext(), rule_context, product_code);

            return ReturnInfo.buildSuccess(crowdRuleInfos);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }

    }

    /**
     * 人群规则新增首页
     * @return
     */
    @RequestMapping(value = "/crowd_rule_add_index", method = RequestMethod.GET)
    public String crowd_rule_add_index() {

        return "digitalmarket/crowd_rule_add_index";
    }


    /**
     * 人群规则更新
     * @param crowdRuleInfo
     * @return
     */
    @SentinelResource(value = "crowd_rule_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/crowd_rule_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo crowd_rule_update(CrowdRuleInfo crowdRuleInfo) {
        try {
            CrowdRuleInfo result = crowdRuleService.update(userContext(), crowdRuleInfo);

            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", result);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }


    /**
     * 人群规则新增
     * @param crowdRuleInfo
     * @return
     */
    @SentinelResource(value = "crowd_rule_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/crowd_rule_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo crowd_rule_add(CrowdRuleInfo crowdRuleInfo) {
        try {
            crowdRuleService.add(userContext(), crowdRuleInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "新增成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "新增失败", e.getMessage());
        }
    }

    /**
     * 人群规则删除
     * @param ids id数组
     * @return
     */
    @SentinelResource(value = "crowd_rule_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/crowd_rule_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo crowd_rule_delete(String[] ids) {
        try {
            crowdRuleService.delete(userContext(), ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e.getMessage());
        }
    }

    /**
     * 人群规则手动执行页面
     * @return
     */
    @RequestMapping(value = "/crowd_task_exe_detail_index", method = RequestMethod.GET)
    public String crowd_task_exe_detail_index() {

        return "digitalmarket/crowd_task_exe_detail_index";
    }

    /**
     * 手动执行人群规则,单独生成人群文件
     * @return
     */
    @SentinelResource(value = "crowd_task_execute", blockHandler = "handleReturn")
    @RequestMapping(value = "/crowd_task_execute", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo crowd_task_execute() {

        return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "功能暂未支持", "功能暂未支持");
    }


}
