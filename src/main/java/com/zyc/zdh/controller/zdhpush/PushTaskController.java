package com.zyc.zdh.controller.zdhpush;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.google.common.collect.Lists;
import com.zyc.zdh.controller.BaseController;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.PushTaskLog;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.service.PushTaskService;
import com.zyc.zdh.util.LogUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.ArrayList;
import java.util.List;

/**
 * 推送任务基础表服务
 *
 * 使用权限控制需要PushTaskLog 继承BaseProductAuthInfo 或者 BaseProductAndDimGroupAuthInfo
 * 负责会话信息构建与请求转发, 数据权限校验与业务逻辑下沉至PushTaskService
 */
@Controller
public class PushTaskController extends BaseController {

    @Autowired
    private PushTaskService pushTaskService;

    /**
     * 推送任务基础表列表首页
     * @return
     */
    @RequestMapping(value = "/push_task_index", method = RequestMethod.GET)
    public String push_task_index() {

        return "push/push_task_index";
    }

    /**
     * 推送任务基础表列表
     * @param context 关键字
     * @param product_code 产品
     * @param dim_group 归属组
     * @return
     */
    @SentinelResource(value = "push_task_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_task_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<PushTaskLog>> push_task_list(String context, String product_code, String dim_group) {
        try{
            List<PushTaskLog> pushTaskLogs = pushTaskService.selectByParams(userContext(), context, product_code, dim_group);
            return ReturnInfo.buildSuccess(pushTaskLogs);
        }catch(Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("推送任务基础表列表查询失败", e);
        }

    }


    /**
    * 推送任务基础表分页列表
    * @param context 关键字
    * @param product_code 产品code
    * @param dim_group 归属组code
    * @param limit 分页大小
    * @param offset 分页下标
    * @return
    */
    @SentinelResource(value = "push_task_list_by_page", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_task_list_by_page", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PageResult<List<PushTaskLog>>> push_task_list_by_page(String context,String product_code, String dim_group, int limit, int offset) {
        try{
            PageResult<List<PushTaskLog>> pageResult = pushTaskService.selectByParamsByPage(userContext(), context, product_code, dim_group, limit, offset);
            return ReturnInfo.buildSuccess(pageResult);
        }catch(Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("推送任务基础表列表分页查询失败", e);
        }

    }

    /**
     * 推送任务基础表新增首页
     * @return
     */
    @RequestMapping(value = "/push_task_add_index", method = RequestMethod.GET)
    public String push_task_add_index() {

        return "push/push_task_add_index";
    }

    /**
     * 推送任务基础表明细
     * @param id 主键ID
     * @return
     */
    @SentinelResource(value = "push_task_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_task_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PushTaskLog> push_task_detail(String id) {
        try {
            PushTaskLog pushTaskLog = pushTaskService.selectById(userContext(), id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", pushTaskLog);
        } catch (Exception e) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 推送任务基础表更新
     * @param pushTaskLog
     * @return
     */
    @SentinelResource(value = "push_task_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_task_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PushTaskLog> push_task_update(PushTaskLog pushTaskLog) {
        try {
            pushTaskLog = pushTaskService.update(userContext(), pushTaskLog);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", pushTaskLog);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }


    /**
     * 推送任务基础表新增
     * @param pushTaskLog
     * @return
     */
    @SentinelResource(value = "push_task_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_task_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PushTaskLog> push_task_add(PushTaskLog pushTaskLog) {
        try {
            pushTaskLog = pushTaskService.add(userContext(), pushTaskLog);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "新增成功", pushTaskLog);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "新增失败", e);
        }
    }

    /**
     * 推送任务基础表删除
     * @param ids
     * @return
     */
    @SentinelResource(value = "push_task_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_task_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo push_task_delete(String[] ids) {
        try {
            pushTaskService.delete(userContext(), ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e.getMessage());
        }
    }

        /**
     * 推送任务基础表重试策略配置
     * @param template_id 模板ID
     * @param acc 账号
     * @param push_servers 推送服务器列表
     * @param start_time 开始时间
     * @param end_time 结束时间
     * @param error_code 错误码
     * @param third_code 第三方错误码
     * @param request_id 请求ID
     * @param message_id 消息ID
     * @return
     */
    @SentinelResource(value = "push_task_retry_strategy", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_task_retry_strategy", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo push_task_retry_strategy(String template_id, String acc, String push_servers, Long start_time, Long end_time, String error_code, String third_code, Long request_id, Long message_id) {
        try {
            pushTaskService.retryStrategy(userContext(), template_id, acc, StringUtils.isEmpty(push_servers)?new ArrayList<>() : Lists.newArrayList(push_servers.split(",")), start_time, end_time, error_code, third_code, request_id, message_id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "重试策略配置成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "重试策略配置失败", e.getMessage());
        }
    }
    
}
