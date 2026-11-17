package com.zyc.zdh.controller;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.entity.EtlTaskLogInfo;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.service.ZdhEtlLogService;
import com.zyc.zdh.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * 日志采集服务
 * 负责会话信息构建与请求转发, 数据权限校验与业务逻辑下沉至ZdhEtlLogService
 */
@Controller
public class ZdhEtlLogController extends BaseController{

    @Autowired
    private ZdhEtlLogService zdhEtlLogService;

    /**
     * 日志采集首页
     * @return
     */
    @RequestMapping("/etl_task_log_index")
    public String etl_task_log_index() {

        return "etl/etl_task_log_index";
    }

    /**
     * 获取日志任务明细
     * @param id 主键ID
     * @return
     */
    @SentinelResource(value = "etl_task_log_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/etl_task_log_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<EtlTaskLogInfo> etl_task_log_detail(String id) {
        try{
            EtlTaskLogInfo eti = zdhEtlLogService.selectById(userContext(), id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", eti);
        }catch (Exception e){
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }

    }

    /**
     * 根据条件模糊查询任务信息
     * @param log_context 关键字
     * @return
     */
    @SentinelResource(value = "etl_task_log_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/etl_task_log_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<EtlTaskLogInfo>> etl_task_log_list2(String log_context, String product_code, String dim_group) {
        try{
            List<EtlTaskLogInfo> list = zdhEtlLogService.selectByParams(userContext(), log_context, product_code, dim_group);
            return ReturnInfo.buildSuccess(list);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("查询失败", e);
        }

    }

    /**
     * 根据条件模糊查询任务信息
     * @param log_context 关键字
     * @return
     */
    @SentinelResource(value = "etl_task_log_list_by_page", blockHandler = "handleReturn")
    @RequestMapping(value = "/etl_task_log_list_by_page", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PageResult<List<EtlTaskLogInfo>>> etl_task_log_list_by_page(String log_context, String product_code, String dim_group, Integer limit, Integer offset) {
        try{
            PageResult<List<EtlTaskLogInfo>> pageResult = zdhEtlLogService.selectByParamsByPage(userContext(), log_context, product_code, dim_group, limit, offset);
            return ReturnInfo.buildSuccess(pageResult);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("查询失败", e);
        }

    }

    /**
     * 批量删除日志采集任务
     * @param ids id数组
     * @return
     */
    @SentinelResource(value = "etl_task_log_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/etl_task_log_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo etl_task_log_delete(String[] ids) {
        try{
            zdhEtlLogService.deleteTasks(userContext(), ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(),RETURN_CODE.SUCCESS.getDesc(), null);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(),e.getMessage(), null);
        }
    }

    /**
     * 新增日志采集任务首页
     * @return
     */
    @RequestMapping("/etl_task_log_add_index")
    public String etl_task_log_add() {
        return "etl/etl_task_log_add_index";
    }


    /**
     * 新增日志采集任务
     * 如果输入数据源类型是外部上传,会补充文件服务器信息
     * @param etlTasklogInfo
     * @return
     */
    @SentinelResource(value = "etl_task_log_add", blockHandler = "handleReturn")
    @RequestMapping(value="/etl_task_log_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo etl_task_log_add(EtlTaskLogInfo etlTasklogInfo) {
        try{
            zdhEtlLogService.addTask(userContext(), etlTasklogInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(),RETURN_CODE.SUCCESS.getDesc(), null);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(),e.getMessage(), null);
        }
    }

    /**
     * 日志采集任务更新
     * todo 此次是否每次都更新文件服务器信息,待优化
     * @param etlTaskLogInfo
     * @return
     */
    @SentinelResource(value = "etl_task_log_update", blockHandler = "handleReturn")
    @RequestMapping(value="/etl_task_log_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo etl_task_log_update(EtlTaskLogInfo etlTaskLogInfo) {
        try{
            zdhEtlLogService.updateTask(userContext(), etlTaskLogInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(),RETURN_CODE.SUCCESS.getDesc(), null);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(),e.getMessage(), null);
        }
    }

}
