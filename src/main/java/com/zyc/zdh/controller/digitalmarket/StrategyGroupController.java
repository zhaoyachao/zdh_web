package com.zyc.zdh.controller.digitalmarket;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.annotation.White;
import com.zyc.zdh.controller.BaseController;
import com.zyc.zdh.entity.*;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.service.StrategyGroupService;
import com.zyc.zdh.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 智能营销-策略组服务
 * 负责会话信息构建与请求转发, 数据权限校验与业务逻辑下沉至StrategyGroupService
 */
@Controller
public class StrategyGroupController extends BaseController {

    @Autowired
    private StrategyGroupService strategyGroupService;

    @RequestMapping(value = "/get_id", method = RequestMethod.GET)
    @ResponseBody
    @White
    public String get_id() {
        return SnowflakeIdWorker.getInstance().nextId()+"";
    }

    /**
     * 策略组列表首页
     * @return
     */
    @RequestMapping(value = "/strategy_group_index", method = RequestMethod.GET)
    public String strategy_group_index() {

        return "digitalmarket/strategy_group_index";
    }


    /**
     * 策略组列表
     * @param group_context 关键字
     * @return
     */
    @SentinelResource(value = "strategy_group_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/strategy_group_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PageResult<List<StrategyGroupInfo>>> strategy_group_list(String group_context, String product_code, String dim_group, int limit, int offset) {
        try{
            PageResult<List<StrategyGroupInfo>> pageResult = strategyGroupService.strategyGroupList(userContext(), group_context, product_code, dim_group, limit, offset);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", pageResult);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 策略组新增首页
     * @return
     */
    @RequestMapping(value = "/strategy_group_add_index", method = RequestMethod.GET)
    public String strategy_group_add_index() {

        return "digitalmarket/strategy_group_add_index";
    }


    /**
     * 策略组明细
     * @param id 主键ID
     * @return
     */
    @SentinelResource(value = "strategy_group_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/strategy_group_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo strategy_group_detail(String id) {
        try {
            StrategyGroupInfo strategyGroupInfo = strategyGroupService.strategyGroupDetail(userContext(), id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", strategyGroupInfo);
        } catch (Exception e) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 策略组更新
     * @param strategyGroupInfo
     * @return
     */
    @SentinelResource(value = "strategy_group_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/strategy_group_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo strategy_group_update(StrategyGroupInfo strategyGroupInfo) {
        try {
            StrategyGroupInfo update = strategyGroupService.strategyGroupUpdate(userContext(), strategyGroupInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", update);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }


    /**
     * 策略组新增
     * @param strategyGroupInfo
     * @return
     */
    @SentinelResource(value = "strategy_group_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/strategy_group_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo strategy_group_add(StrategyGroupInfo strategyGroupInfo) {
        try {
            strategyGroupService.strategyGroupAdd(userContext(), strategyGroupInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "新增成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "新增失败", e.getMessage());
        }
    }

    /**
     * 策略组删除
     * @param ids id数组
     * @return
     */
    @SentinelResource(value = "strategy_group_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/strategy_group_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo strategy_group_delete(String[] ids) {
        try {
            strategyGroupService.strategyGroupDelete(userContext(), ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e.getMessage());
        }
    }

    /**
     * 策略组手动执行页面
     * @return
     */
    @RequestMapping(value = "/strategy_group_task_exe_detail_index", method = RequestMethod.GET)
    public String strategy_group_task_exe_detail_index() {

        return "digitalmarket/strategy_group_task_exe_detail_index";
    }


    /**
     * 策略组手动执行
     * @param strategyGroupInfo
     * @return
     */
    @SentinelResource(value = "strategy_group_task_execute", blockHandler = "handleReturn")
    @RequestMapping(value = "/strategy_group_task_execute", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo strategy_group_task_execute(StrategyGroupInfo strategyGroupInfo) {
        try {
            strategyGroupService.strategyGroupTaskExecute(strategyGroupInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "新增成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "新增失败", e.getMessage());
        }
    }


    /**
     * 策略组执行实例页面
     * @return
     */
    @RequestMapping(value = "/strategy_group_instance_index", method = RequestMethod.GET)
    public String strategy_group_instance_index() {

        return "digitalmarket/strategy_group_instance_index";
    }

    /**
     * 策略组执行列表
     * @param group_id 关键字
     * @return
     */
    @SentinelResource(value = "strategy_group_instance_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/strategy_group_instance_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PageResult<List<StrategyGroupInstance>>> strategy_group_instance_list(String group_id,String group_context, int limit, int offset) {
        try{
            PageResult<List<StrategyGroupInstance>> pageResult = strategyGroupService.strategyGroupInstanceList(group_id, group_context, limit, offset);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", pageResult);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }


    /**
     * 获取组策略实例信息
     * @param id
     * @return
     */
    @SentinelResource(value = "strategy_group_instance_list2", blockHandler = "handleReturn")
    @RequestMapping(value = "/strategy_group_instance_list2", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<StrategyGroupInstance> strategy_group_instance_list2(String id) {
        try{
            StrategyGroupInstance strategyGroupInstance = strategyGroupService.strategyGroupInstanceList2(id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", strategyGroupInstance);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }



    /**
     * 策略实例更新配置
     * @return
     */
    @RequestMapping(value = "/strategy_group_instance_update_index", method = RequestMethod.GET)
    public String strategy_group_instance_update_index() {

        return "digitalmarket/strategy_group_instance_update_index";
    }

    /**
     * 策略组实例更新
     * @param strategyGroupInstance
     * @return
     */
    @SentinelResource(value = "strategy_group_instance_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/strategy_group_instance_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo strategy_group_instance_update(StrategyGroupInstance strategyGroupInstance) {
        try {
            StrategyGroupInstance newStrategyGroupInstance = strategyGroupService.strategyGroupInstanceUpdate(userContext(), strategyGroupInstance);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", newStrategyGroupInstance);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }


    /**
     * 策略实例执行日志首页
     * @return
     */
    @RequestMapping(value = "/strategy_instance_index", method = RequestMethod.GET)
    public String strategy_instance_index() {

        return "digitalmarket/strategy_instance_index";
    }

    /**
     * 获取策略组实例下的所有子策略实例
     * @param strategy_group_instance_id
     * @return
     */
    @SentinelResource(value = "strategy_instance_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/strategy_instance_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<StrategyInstance>> strategy_instance_list(String strategy_group_instance_id,String status) {
        try{
            List<StrategyInstance> strategyGroupInstances = strategyGroupService.strategyInstanceList(strategy_group_instance_id, status);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", strategyGroupInstances);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }


    /**
     * 策略组实例重启
     * 重启任务组-重启任务组下所有任务
     * 和重试任务组有部分差异,重试可选择重试的任务
     * @param id
     * @return
     */
    @SentinelResource(value = "strategy_group_instance_restart", blockHandler = "handleReturn")
    @RequestMapping(value = "/strategy_group_instance_restart", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo strategy_group_instance_restart(String id) {
        try {
            strategyGroupService.strategyGroupInstanceRestart(userContext(), id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }

    /**
     * 策略组实例重试首页
     * @return
     */
    @RequestMapping(value = "/strategy_group_retry_detail_index", method = RequestMethod.GET)
    public String strategy_group_retry_detail_index() {

        return "digitalmarket/strategy_group_retry_detail_index";
    }

    /**
     * 策略组实例重试
     * 重试任务组-用户可以选择重试单独任务
     * @param strategy_group_instance_id
     * @param sub_tasks
     * @return
     */
    @SentinelResource(value = "retry_strategy_group_instance", blockHandler = "handleReturn")
    @RequestMapping(value = "/retry_strategy_group_instance", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<StrategyInstance>> retry_strategy_group_instance(String strategy_group_instance_id, String[] sub_tasks) {
        try{
            List<StrategyInstance> strategyInstances = strategyGroupService.retryStrategyGroupInstance(strategy_group_instance_id, sub_tasks);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", strategyInstances);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 获取下载地址
     * @param id 策略实例任务id
     */
    @SentinelResource(value = "get_strategy_task_download", blockHandler = "handleReturn")
    @RequestMapping(value = "/get_strategy_task_download", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<String> get_strategy_task_download(String id) throws Exception {

        //根据id 获取策略任务信息
        String url = strategyGroupService.getStrategyTaskDownload(id);

        return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "",url);
    }

    /**
     * 下载地址
     * @param id 策略实例任务id
     */
    @RequestMapping(value = "/strategy_task_download", method = RequestMethod.GET, produces = "text/html;charset=UTF-8")
    @ResponseBody
    public void strategy_task_download(HttpServletResponse response, String id) throws Exception {
        strategyGroupService.strategyTaskDownload(response, id);
    }


    /**
     * 小流量配置页面
     * @return
     */
    @RequestMapping(value = "/small_flow_rate_index", method = RequestMethod.GET)
    public String small_flow_rate_index() {

        return "digitalmarket/small_flow_rate_index";
    }




    /**
     * 小流量更新
     * @param id
     * @param small_flow_rate
     * @return
     */
    @SentinelResource(value = "small_flow_rate_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/small_flow_rate_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo small_flow_rate_update(String id, String small_flow_rate) {
        try {
            StrategyGroupInstance oldStrategyGroupInstance = strategyGroupService.smallFlowRateUpdate(id, small_flow_rate);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", oldStrategyGroupInstance);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }

    /**
     * 小流量-生效
     * @param ids
     * @return
     */
    @SentinelResource(value = "small_flow_rate_refash", blockHandler = "handleReturn")
    @RequestMapping(value = "/small_flow_rate_refash", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo small_flow_rate_refash(String[] ids) {
        try {
            strategyGroupService.smallFlowRateRefash(ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }


    /**
     * 杀死策略组
     * 杀死策略组-不走策略流转逻辑(杀死整个策略组时,意味着用户想要终结当前组下所有的操作)
     * @param id 策略组实例ID
     * @return
     */
    @SentinelResource(value = "killStrategyGroup", blockHandler = "handleReturn")
    @RequestMapping(value = "/killStrategyGroup", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo killJobGroup(String id) {
        try {
            strategyGroupService.killJobGroup(id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "杀死任务组成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "杀死任务组失败", e);
        }
    }

    /**
     * 杀死单个任务
     *
     * @param id 任务实例ID
     * @return
     */
    @SentinelResource(value = "killStrategy", blockHandler = "handleReturn")
    @RequestMapping(value = "/killStrategy", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo killStrategy(String id) {
        try {
            strategyGroupService.killStrategy(id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "杀死任务成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "杀死任务失败", e);
        }
    }

    /**
     * 手动跳过任务
     * 更新策略组状态为执行中,策略实例状态为执行中,并策略实例执行信息中is_disenable更新为true(禁用)
     * @param id 任务实例ID
     * @return
     */
    @SentinelResource(value = "strategy_skip", blockHandler = "handleReturn")
    @RequestMapping(value = "/strategy_skip", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo strategy_skip(String id) {
        try {
            strategyGroupService.strategySkip(id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "手动跳过任务成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "手动跳过任务失败", e);
        }
    }

    /**
     * 手动重试
     * @param id
     * @param downstream
     * @return
     */
    @SentinelResource(value = "strategy_retry", blockHandler = "handleReturn")
    @RequestMapping(value = "/strategy_retry", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo strategy_retry(String id, String downstream) {
        try {
            strategyGroupService.strategyRetry(id, downstream);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "手动重试任务成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "手动重试任务失败", e);
        }
    }


    /**
     * 自动执行调度任务
     *
     * @param id
     * @return
     */
    @SentinelResource(value = "strategy_group_execute_quartz", blockHandler = "handleReturn")
    @RequestMapping(value = "/strategy_group_execute_quartz", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo strategy_group_execute_quartz(String id,String reset) throws Exception {
        return strategyGroupService.strategyGroupExecuteQuartz(id, reset);
    }


    /**
     * 暂停调度任务
     *
     * @param strategyGroupInfo
     * @return
     */
    @SentinelResource(value = "strategy_group_quartz_pause", blockHandler = "handleReturn")
    @RequestMapping(value = "/strategy_group_quartz_pause",method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo strategy_group_quartz_pause(StrategyGroupInfo strategyGroupInfo) {

        try{
            strategyGroupService.strategyGroupQuartzPause(userContext(), strategyGroupInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(),"暂停成功", null);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(),"暂停失败", e);
        }

    }

    /**
     * 删除调度任务
     *
     * @param strategyGroupInfo
     * @return
     */
    @SentinelResource(value = "strategy_group_quartz_del", blockHandler = "handleReturn")
    @RequestMapping(value = "/strategy_group_quartz_del", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo strategy_group_quartz_del(StrategyGroupInfo strategyGroupInfo) {

        try{
            strategyGroupService.strategyGroupQuartzDel(strategyGroupInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(),"删除成功", null);
        }catch (Exception e){
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(),"删除失败", e);
        }

    }

    /**
     * 更新优先级
     * @param ids
     * @param priority
     * @return
     */
    @SentinelResource(value = "strategy_instance_priority", blockHandler = "handleReturn")
    @RequestMapping(value = "/strategy_instance_priority", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo strategy_instance_priority(String[] ids, String priority) {

        try{
            strategyGroupService.strategyInstancePriority(ids, priority);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(),"更新成功", null);
        }catch (Exception e){
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(),"更新失败", e);
        }

    }

    /**
     * 策略组版本保存
     * @param strategyGroupInfo
     * @return
     */
    @SentinelResource(value = "strategy_group_version_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/strategy_group_version_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo strategy_group_version_add(StrategyGroupInfo strategyGroupInfo) {
        try {
            strategyGroupService.strategyGroupVersionAdd(userContext(), strategyGroupInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "新增成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "新增失败", e.getMessage());
        }
    }

}
