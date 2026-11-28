package com.zyc.zdh.controller;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.entity.QrtzSchedulerState;
import com.zyc.zdh.entity.QuartzJobInfo;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.service.ZdhDispatchService;
import com.zyc.zdh.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * 调度服务
 * 负责会话信息构建与请求转发, 数据权限校验与业务逻辑下沉至ZdhDispatchService
 */
@Controller
public class ZdhDispatchController extends BaseController {

    @Autowired
    private ZdhDispatchService zdhDispatchService;

    /**
     * 调度任务首页
     *
     * @return
     */
    @RequestMapping("/dispatch_task_index")
    public String dispatch_task_index() {
        return "/etl/dispatch_task_index";
    }

    /**
     * 调度任务列表
     *
     * @param ids ids数组,可为空
     * @return
     */
    @SentinelResource(value = "dispatch_task_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/dispatch_task_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<QuartzJobInfo>> dispatch_task_list(String[] ids, String product_code, String dim_group) {
        try{
            List<QuartzJobInfo> list = zdhDispatchService.list(userContext(), ids, product_code, dim_group);
            return ReturnInfo.buildSuccess(list);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("查询调度任务列表失败", e);
        }

    }

    /**
     * 模糊匹配调度任务明细
     *
     * @param job_context 调度说明
     * @param etl_context etl任务说明
     * @param status 调度任务状态 create,finish,running,remove,pause
     * @param last_status etl任务状态(废弃)
     * @return
     */
    @SentinelResource(value = "dispatch_task_list2", blockHandler = "handleReturn")
    @RequestMapping(value = "/dispatch_task_list2",method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<QuartzJobInfo>> dispatch_task_list2(String job_context, String etl_context, String status, String last_status, String product_code, String dim_group) {
        try{
            List<QuartzJobInfo> list = zdhDispatchService.list2(userContext(), job_context, etl_context, status, last_status, product_code, dim_group);
            return ReturnInfo.buildSuccess(list);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("调度任务列表2查询失败", e);
        }

    }

    /**
     * 新增调度任务首页
     *
     * @return
     */
    @RequestMapping("/dispatch_task_add_index")
    public String dispatch_task_add_index() {
        return "etl/dispatch_task_add_index";
    }

    /**
     * 调度手动执行页面
     * @return
     */
    @RequestMapping("/task_group_exe_detail_index")
    public String task_group_exe_detail_index() {
        return "etl/task_group_exe_detail_index";
    }

    /**
     * 调度任务新增页面
     * @return
     */
    @RequestMapping("/dispatch_task_group_add_index")
    public String dispatch_task_group_add_index() {
        return "etl/dispatch_task_group_add_index";
    }


    /**
     * hdfs任务页面
     * @return
     */
    @RequestMapping("/hdfs_detail")
    public String hdfs_detail() {
        return "etl/hdfs_detail";
    }


    /**
     * etl任务页面
     * @return
     */
    @RequestMapping("/job_detail")
    public String job_detail() {
        return "etl/job_detail";
    }

    /**
     * jdbc任务页面
     * @return
     */
    @RequestMapping("/jdbc_detail")
    public String jdbc_detail() {
        return "etl/jdbc_detail";
    }

    /**
     * 调度任务组页面
     * @return
     */
    @RequestMapping("/group_detail")
    public String group_detail() {
        return "etl/group_detail";
    }

    /**
     * shell任务页面
     * @return
     */
    @RequestMapping("/shell_detail")
    public String shell_detail() {
        return "etl/shell_detail";
    }

    /**
     * http任务页面
     * @return
     */
    @RequestMapping("/http_detail")
    public String http_detail() {
        return "etl/http_detail";
    }

    /**
     * email任务页面
     * @return
     */
    @RequestMapping("/email_detail")
    public String email_detail() {
        return "etl/email_detail";
    }

    /**
     * fluem任务页面
     * @return
     */
    @RequestMapping("/flume_detail")
    public String flume_detail() {
        return "etl/flume_detail";
    }

    /**
     * 调度执行器首页
     * @return
     */
    @RequestMapping("/dispatch_executor_index")
    public String dispatch_executor_index() {
        return "etl/dispatch_executor_index";
    }
    /**
     * 新增调度任务
     *
     * @param quartzJobInfo
     * @return
     */
    @SentinelResource(value = "dispatch_task_group_add", blockHandler = "handleReturn")
    @RequestMapping(value="/dispatch_task_group_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo dispatch_task_group_add(QuartzJobInfo quartzJobInfo) {

        try{
            zdhDispatchService.add(userContext(), quartzJobInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(),"新增成功", null);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(),"新增失败", e);
        }
    }

    /**
     * 批量删除调度任务
     *
     * @param ids id数组
     * @return
     */
    @SentinelResource(value = "dispatch_task_group_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/dispatch_task_group_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo dispatch_task_group_delete(String[] ids) {
        try{
            zdhDispatchService.delete(userContext(), ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(),"删除成功", null);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(),"删除失败", e);
        }

    }

    /**
     * 更新调度任务
     *
     * @param quartzJobInfo
     * @param reset_last_time
     * @return
     */
    @SentinelResource(value = "dispatch_task_group_update", blockHandler = "handleReturn")
    @RequestMapping(value="/dispatch_task_group_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo dispatch_task_group_update(QuartzJobInfo quartzJobInfo, String reset_last_time) {

        try{
            zdhDispatchService.update(userContext(), quartzJobInfo, reset_last_time);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(),"更新成功", null);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(),"更新失败", e);
        }
    }


    /**
     * 手动执行调度任务
     * 手动执行都会提前生成实例信息,串行会生成组依赖关系
     * 串行并行都需要提前选择时间,调度本身时间和手动执行时间分开处理,手动执行不能影响调度时间,
     * 手动重试一定会确定好时间
     * @param quartzJobInfo
     * @param reset_count true,false
     * @param concurrency 0:串行,1:并行
     * @return
     */
    @SentinelResource(value = "dispatch_task_execute", blockHandler = "handleReturn")
    @RequestMapping(value = "/dispatch_task_execute", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo dispatch_task_execute(QuartzJobInfo quartzJobInfo, String reset_count,String concurrency,String start_time,String end_time,String[] sub_tasks) {
        try {
            zdhDispatchService.execute(userContext(), quartzJobInfo, reset_count, concurrency, start_time, end_time, sub_tasks);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(),"执行成功", null);

        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(),"执行失败", e);
        }
    }

    /**
     * 获取执行时间
     * @param quartzJobInfo
     * @param reset_count
     * @param concurrency
     * @param start_time
     * @param end_time
     * @param sub_tasks
     * @return
     */
    @SentinelResource(value = "dispatch_task_execute_time", blockHandler = "handleReturn")
    @RequestMapping(value = "/dispatch_task_execute_time",method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<String>> dispatch_task_execute_time(QuartzJobInfo quartzJobInfo, String reset_count,String concurrency,String start_time,String end_time,String[] sub_tasks) {
        try {
            List<String> result = zdhDispatchService.executeTime(quartzJobInfo, start_time, end_time);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(),"执行成功", result);

        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(),"执行失败", e);
        }
    }

    /**
     * 自动执行调度任务
     *
     * @param quartzJobInfo
     * @return
     */
    @SentinelResource(value = "dispatch_task_execute_quartz", blockHandler = "handleReturn")
    @RequestMapping(value = "/dispatch_task_execute_quartz", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo dispatch_task_execute_quartz(QuartzJobInfo quartzJobInfo,String reset) throws Exception {
        return zdhDispatchService.executeQuartz(userContext(), quartzJobInfo, reset);
    }


    /**
     * 暂停调度任务
     *
     * @param quartzJobInfo
     * @return
     */
    @SentinelResource(value = "dispatch_task_quartz_pause", blockHandler = "handleReturn")
    @RequestMapping(value = "/dispatch_task_quartz_pause",method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo dispatch_task_quartz_pause(QuartzJobInfo quartzJobInfo) {

        try{
            zdhDispatchService.pause(userContext(), quartzJobInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(),"暂停成功", null);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(),"暂停失败", e);
        }

    }

    /**
     * 删除调度任务,如果是单源 ETL的流任务需要做单独处理
     *
     * @param quartzJobInfo
     * @return
     */
    @SentinelResource(value = "dispatch_task_quartz_del", blockHandler = "handleReturn")
    @RequestMapping(value = "/dispatch_task_quartz_del", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo dispatch_task_quartz_del(QuartzJobInfo quartzJobInfo) {

        try{
            zdhDispatchService.deleteQuartz(userContext(), quartzJobInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(),"删除成功", null);
        }catch (Exception e){
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(),"删除失败", e);
        }
    }


    /**
     * 获取server实例列表
     * @return
     */
    @SentinelResource(value = "zdh_instance_list", blockHandler = "handleReturn")
    @RequestMapping(value = "zdh_instance_list", method = RequestMethod.POST)
    @ResponseBody
    public ReturnInfo<List<String>> zdh_instance_list() {
        try{
            List<String> instances = zdhDispatchService.listInstances();
            return ReturnInfo.buildSuccess(instances);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("查询执行server失败",e);
        }
    }

    /**
     * 调度器列表
     * @param qrtzSchedulerState
     * @return
     */
    @SentinelResource(value = "dispatch_executor_list", blockHandler = "handleReturn")
    @RequestMapping(value="/dispatch_executor_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<QrtzSchedulerState>> dispatch_executor_list(QrtzSchedulerState qrtzSchedulerState) {
        try{
            List<QrtzSchedulerState> qrtzSchedulerStates = zdhDispatchService.listExecutors(qrtzSchedulerState);
            return ReturnInfo.buildSuccess(qrtzSchedulerStates);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("查询失败", e);
        }
    }

    /**
     * 更新调度器状态
     * @param instance_name
     * @param status
     * @return
     */
    @SentinelResource(value = "dispatch_executor_status", blockHandler = "handleReturn")
    @RequestMapping(value="/dispatch_executor_status", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo dispatch_executor_status(String instance_name, String status) {
        try{
            zdhDispatchService.updateExecutorStatus(instance_name, status);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(),"新增成功", null);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(),"新增失败", e);
        }
    }


    /**
     * 新增系统调度任务首页
     * @return
     */
    @RequestMapping("/dispatch_system_task_add_index")
    public String dispatch_system_task_add_index() {
        return "etl/dispatch_system_task_add_index";
    }

    /**
     *查询系统调度任务列表
     * @param instance_name
     * @return
     */
    @SentinelResource(value = "dispatch_system_task_list", blockHandler = "handleReturn")
    @RequestMapping(value="/dispatch_system_task_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<QuartzJobInfo>> dispatch_system_task_list(String instance_name) {
        try{
            List<QuartzJobInfo> quartzJobInfos = zdhDispatchService.listSystemTasks(instance_name);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(),"查询成功", quartzJobInfos);
        }catch (Exception e){
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(),"查询失败", e);
        }
    }

    /**
     * 新增系统调度任务
     * @param quartzJobInfo
     * @return
     */
    @SentinelResource(value = "dispatch_system_task_add", blockHandler = "handleReturn")
    @RequestMapping(value="/dispatch_system_task_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo dispatch_system_task_add(QuartzJobInfo quartzJobInfo) {
        try{
            zdhDispatchService.addSystemTask(userContext(), quartzJobInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(),"新增成功", null);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(),"新增失败", e);
        }
    }

    /**
     * 更新系统调度任务
     * @param quartzJobInfo
     * @return
     */
    @SentinelResource(value = "dispatch_system_task_update", blockHandler = "handleReturn")
    @RequestMapping(value="/dispatch_system_task_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo dispatch_system_task_update(QuartzJobInfo quartzJobInfo) {
        try{
            zdhDispatchService.updateSystemTask(quartzJobInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(),"新增成功", null);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(),"新增失败", e);
        }
    }

    /**
     * 启用/创建系统调度任务
     * @param id
     * @return
     */
    @SentinelResource(value = "dispatch_system_task_create", blockHandler = "handleReturn")
    @RequestMapping(value="/dispatch_system_task_create", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo dispatch_system_task_create(String id) {
        try{
            String failData = zdhDispatchService.createSystemTask(id);
            if(failData != null){
                return ReturnInfo.build(RETURN_CODE.FAIL.getCode(),"新增失败", failData);
            }
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(),"新增成功", null);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(),"新增失败", e);
        }
    }

    /**
     * 删除/禁用系统调度任务
     * @param id
     * @param is_delete
     * @return
     */
    @SentinelResource(value = "dispatch_system_task_delete", blockHandler = "handleReturn")
    @RequestMapping(value="/dispatch_system_task_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo dispatch_system_task_delete(String id, String is_delete) {
        try{
            String failData = zdhDispatchService.deleteSystemTask(id, is_delete);
            if(failData != null){
                return ReturnInfo.build(RETURN_CODE.FAIL.getCode(),"禁用失败", failData);
            }
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(),"禁用成功", null);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(),"禁用失败", e);
        }
    }
}
