package com.zyc.zdh.controller;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.annotation.White;
import com.zyc.zdh.entity.EtlEcharts;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.QuartzJobInfo;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.entity.TaskGroupLogInstance;
import com.zyc.zdh.entity.TaskLogInstance;
import com.zyc.zdh.entity.ZdhHaInfo;
import com.zyc.zdh.monitor.Server;
import com.zyc.zdh.service.ZdhMonitorService;
import com.zyc.zdh.util.Const;
import com.zyc.zdh.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletResponse;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.util.List;
import java.util.Map;

/**
 * 监控服务
 * 负责会话信息构建与请求转发, 数据权限校验与业务逻辑下沉至ZdhMonitorService
 */
@Controller
public class ZdhMonitorController extends BaseController {

    @Autowired
    private ZdhMonitorService zdhMonitorService;


    /**
     * 监控首页
     * @return
     */
    @RequestMapping("/monitor")
    public String index_v1() {
        return "etl/monitor";
    }


    /**
     * 调度任务监控
     * @return
     * @throws Exception
     */
    @SentinelResource(value = "etlEcharts", blockHandler = "handleReturn")
    @RequestMapping(value = "/etlEcharts", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<EtlEcharts>> get1() throws Exception {
//        调度总任务数：
//        正在执行任务数：
//        已完成任务数
//        失败任务数

        try{
            List<EtlEcharts> echartsList = zdhMonitorService.etlEcharts(userContext());
            return ReturnInfo.buildSuccess(echartsList);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError(e);
        }

    }
    @SentinelResource(value = "etlEchartsCurrent", blockHandler = "handleReturn")
    @RequestMapping(value = "/etlEchartsCurrent", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<EtlEcharts>> get2() throws Exception {
//        调度总任务数：
//        正在执行任务数：
//        已完成任务数
//        失败任务数

        try{
            List<EtlEcharts> echartsList = zdhMonitorService.etlEchartsCurrent(userContext());
            return ReturnInfo.buildSuccess(echartsList);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError(e);
        }

    }

    @SentinelResource(value = "task_logs", blockHandler = "handleReturn")
    @Deprecated
    @RequestMapping(value = "/task_logs", method = RequestMethod.POST,produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<TaskLogInstance>> task_logs(String start_time, String end_time, String status) throws Exception {

        //System.out.println("开始加载任务日志start_time:" + start_time + ",end_time:" + end_time + ",status:" + status);
        try{
            List<TaskLogInstance> list = zdhMonitorService.taskLogs(userContext(), start_time, end_time, status);
            return ReturnInfo.buildSuccess(list);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError(e);
        }

    }

    /**
     * 任务实例删除
     * @param ids id数组
     * @return
     */
    @SentinelResource(value = "task_logs_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/task_logs_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo task_logs_delete(String[] ids) {

        try {
            zdhMonitorService.taskLogsDelete(userContext(), ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e);
        }
    }


    /**
     * 组任务删除
     * @param ids id数组
     * @return
     */
    @SentinelResource(value = "task_group_logs_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/task_group_logs_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo task_group_logs_delete(String[] ids) {

        try {
            zdhMonitorService.taskGroupLogsDelete(userContext(), ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e);
        }
    }

    /**
     * 杀死单个任务
     *
     * @param id 任务实例ID
     * @return
     */
    @SentinelResource(value = "kill", blockHandler = "handleReturn")
    @RequestMapping(value = "/kill", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo killJob(String id) {
        // check_dep,wait_retry 状态 直接killed
        // dispatch,etl 状态 kill
        try {
            zdhMonitorService.killJob(userContext(), id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "杀死任务成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "杀死任务失败", e);
        }

    }

    /**
     * 手动跳过任务
     * @param id 任务实例ID
     * @return
     */
    @SentinelResource(value = "skip", blockHandler = "handleReturn")
    @RequestMapping(value = "/skip", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo skipJob(String id) {
        try {
            zdhMonitorService.skipJob(userContext(), id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "手动跳过任务成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "手动跳过任务失败", e);
        }

    }

    /**
     * 杀死任务组
     *
     * @param id 任务组实例ID
     * @return
     */
    @SentinelResource(value = "killJobGroup", blockHandler = "handleReturn")
    @RequestMapping(value = "/killJobGroup", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo killJobGroup(String id) {
        // check_dep,wait_retry,create,check_dep_finish 状态 直接killed
        // dispatch,etl 状态 kill
        try {
            zdhMonitorService.killJobGroup(userContext(), id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "杀死任务组成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "杀死任务组失败", e);
        }
    }

    /**
     * 重试任务实例(废弃)
     * @param id 任务实例ID
     * @param new_version 是否最新版
     * @return
     */
    @SentinelResource(value = "retryJob", blockHandler = "handleReturn")
    @RequestMapping(value = "/retryJob", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo retryJob(String id, String new_version) {
        try {
            zdhMonitorService.retryJob(userContext(), id, new_version);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "重试任务成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "重试任务失败", e);
        }

    }

    /**
     * 重试任务组
     * @param id 任务组实例ID
     * @param new_version 是否最新版 true/false
     * @param sub_tasks   重试的子任务,不可为空
     * @return
     */
    @SentinelResource(value = "retryJobGroup", blockHandler = "handleReturn")
    @RequestMapping(value = "/retryJobGroup", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo retryJobGroup(String id, String new_version, String[] sub_tasks) {
        try {
            if (sub_tasks == null || sub_tasks.length < 1) {
                return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "重试子任务不可为空", "");
            }
            zdhMonitorService.retryJobGroup(userContext(), id, new_version, sub_tasks);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "重试任务组成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "重试任务组失败", e);
        }
    }


    /**
     * 获取正在执行中调度任务
     * @return
     */
    @SentinelResource(value = "getScheduleTask", blockHandler = "handleReturn")
    @RequestMapping(value = "/getScheduleTask", method = RequestMethod.GET, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<QuartzJobInfo>> getScheduleTask() {
        try {
            List<QuartzJobInfo> quartzJobInfos = zdhMonitorService.getScheduleTask(userContext());
            return ReturnInfo.buildSuccess(quartzJobInfos);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("调度任务实例查询失败", e);
        }
    }


    /**
     * 获取spark历史服务器地址
     * @param executor
     * @return
     */
    @SentinelResource(value = "getSparkMonitor", blockHandler = "handleReturn")
    @RequestMapping(value = "/getSparkMonitor", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<ZdhHaInfo> getSparkMonitor(String executor) {
        try{
            ZdhHaInfo zdhHaInfo = zdhMonitorService.getSparkMonitor(executor);
            return ReturnInfo.buildSuccess(zdhHaInfo);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("spark监控地址查询失败", e);
        }

    }

    /**
     * 获取任务总览
     * @return
     */
    @SentinelResource(value = "getTotalNum", blockHandler = "handleReturn")
    @RequestMapping(value = "/getTotalNum", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<Map<String, Object>> getTotalNum() {
        try{
            Map<String, Object> js = zdhMonitorService.getTotalNum();
            return ReturnInfo.buildSuccess(js);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("任务总览查询失败", e);
        }
    }


    /**
     * 获取任务组实例首页
     * @return
     */
    @RequestMapping("/task_group_log_instance_index")
    public String task_group_log_instance_index() {
        return "etl/task_group_log_instance_index";
    }

    /**
     * 获取任务实例首页
     * @return
     */
    @RequestMapping("/task_log_instance_index")
    public String task_log_instance_index() {
        return "etl/task_log_instance_index";
    }

    /**
     * 任务组重试页面
     * @return
     */
    @RequestMapping("/task_group_retry_detail_index")
    public String task_group_retry_detail_index() {
        return "etl/task_group_retry_detail_index";
    }


    /**
     * 任务实例列表
     * @param status
     * @param group_id 调度任务ID
     * @return
     */
    @SentinelResource(value = "task_log_instance_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/task_log_instance_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<TaskLogInstance>> task_log_instance_list(String status, String group_id) {

        try{
            List<TaskLogInstance> list = zdhMonitorService.taskLogInstanceList(userContext(), status, group_id);
            return ReturnInfo.buildSuccess(list);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("任务实例列表查询失败", e);
        }

    }

    /**
     * 根据调用任务ID获取任务组实例列表
     * @param start_time
     * @param end_time
     * @param status
     * @param job_id 必填,调度任务ID
     * @return
     */
    @SentinelResource(value = "task_group_log_instance_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/task_group_log_instance_list",method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<TaskGroupLogInstance>> task_group_log_instance_list(String start_time, String end_time, String status, String job_id) {

        try{
            List<TaskGroupLogInstance> list = zdhMonitorService.taskGroupLogInstanceList(userContext(), start_time, end_time, status, job_id);
            return ReturnInfo.buildSuccess(list);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("任务组实例列表查询失败", e);
        }

    }

    /**
     * 任务组实例列表-分页
     * @param start_time
     * @param end_time
     * @param status
     * @return
     */
    @SentinelResource(value = "task_group_log_instance_list2", blockHandler = "handleReturn")
    @RequestMapping(value = "/task_group_log_instance_list2", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PageResult<List<TaskGroupLogInstance>>> task_group_log_instance_list2(String start_time, String end_time,
                                                                                            String status, int limit, int offset) {
        try{
            PageResult<List<TaskGroupLogInstance>> pageResult = zdhMonitorService.taskGroupLogInstanceList2(userContext(), start_time, end_time, status, limit, offset);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", pageResult);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 任务组实例列表
     * @param ids id数组
     * @return
     */
    @SentinelResource(value = "task_group_log_instance_list3", blockHandler = "handleReturn")
    @RequestMapping(value = "/task_group_log_instance_list3", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<TaskGroupLogInstance>> task_group_log_instance_list3(String[] ids) {
        try{
            List<TaskGroupLogInstance> list = zdhMonitorService.taskGroupLogInstanceList3(userContext(), ids);
            return ReturnInfo.buildSuccess(list);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("查询任务组实例列表失败", e);
        }

    }

    /**
     * 获取任务执行日志
     *
     * @param job_id
     * @param start_time
     * @param end_time
     * @param del
     * @param level
     * @return
     */
    @SentinelResource(value = "zdh_logs", blockHandler = "handleReturn")
    @RequestMapping(value = "/zdh_logs", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<String> zdh_logs(String job_id, String task_log_id, String start_time, String end_time, String del, String level,String log_type) throws Exception {
        return ReturnInfo.buildSuccess(zdhMonitorService.zdhLogs(job_id, task_log_id, start_time, end_time, del, level, log_type));
    }

    /**
     * 调度任务日志首页
     *
     * @return
     */
    @RequestMapping("/log_txt")
    public String log_txt() {

        return "etl/log_txt";
    }


    /**
     * 下载日志
     * @param response
     * @param job_id
     * @param task_log_id 日志
     */
    @RequestMapping(value = "/download_log", method = RequestMethod.GET, produces = "text/html;charset=UTF-8")
    @ResponseBody
    public void download_log(HttpServletResponse response, String job_id, String task_log_id) throws Exception {
        response.setHeader("content-type", "text/html;charset=UTF-8");

        response.setContentType("text/html;charset=UTF-8");
        OutputStream os = null;
        ByteArrayInputStream bis = null;
        try {
            response.setHeader("Content-Disposition", "attachment;filename=" + java.net.URLEncoder.encode("日志" + task_log_id + ".log", Const.UTF_8));
            byte[] buff = new byte[]{(byte) 0xEF, (byte) 0xBB, (byte) 0xBF};

            String content = zdhMonitorService.downloadLog(job_id, task_log_id);
            os = response.getOutputStream();
            bis = new ByteArrayInputStream(content.getBytes());
            int i = bis.read(buff);
            while (i != -1) {
                os.write(buff, 0, buff.length);
                os.flush();
                i = bis.read(buff);
            }


        } catch (UnsupportedEncodingException e) {
            LogUtil.error(this.getClass(), e);
        } catch (IOException e) {
            LogUtil.error(this.getClass(), e);
        } finally {
            try {
                bis.close();
                os.close();
            } catch (IOException e) {
                LogUtil.error(this.getClass(), e);
            }
        }


    }

    /**
     * 系统监控
     * @return
     * @throws Exception
     */
    @SentinelResource(value = "system_monitor", blockHandler = "handleReturn")
    @White()
    @RequestMapping(value = "/system_monitor", method = RequestMethod.GET, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo getInfo() throws Exception {
        Server server = new Server();
        server.copyTo();

        return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "成功", server);
    }

}
