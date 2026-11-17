package com.zyc.zdh.controller;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.entity.EtlDroolsTaskInfo;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.service.ZdhDroolsService;
import com.zyc.zdh.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * drools服务-废弃
 * 负责会话信息构建与请求转发, 数据权限校验与业务逻辑下沉至ZdhDroolsService
 */
@Controller
public class ZdhDroolsController extends BaseController{

    @Autowired
    private ZdhDroolsService zdhDroolsService;

    /**
     * drools任务首页
     * @return
     */
    @RequestMapping("/etl_task_drools_index")
    public String etl_task_drools_index() {

        return "etl/etl_task_drools_index";
    }

    /**
     * drools任务新增首页
     * @return
     */
    @RequestMapping("/etl_task_drools_add_index")
    public String etl_task_drools_add_index() {

        return "etl/etl_task_drools_add_index";
    }

    /**
     * 获取drools任务明细
     * @param id 主键ID
     * @return
     */
    @SentinelResource(value = "etl_task_drools_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/etl_task_drools_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo etl_task_drools_detail(String id) {
        try{
            EtlDroolsTaskInfo etlDroolsTaskInfo = zdhDroolsService.selectById(userContext(), id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", etlDroolsTaskInfo);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 模糊查询drools任务明细
     * @param etl_context 关键字
     * @param file_name 输出数据源关键字
     * @return
     */
    @SentinelResource(value = "etl_task_drools_list2", blockHandler = "handleReturn")
    @RequestMapping(value = "/etl_task_drools_list2", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<EtlDroolsTaskInfo>> etl_task_drools_list2(String etl_context, String file_name, String product_code, String dim_group) {
        try{
            List<EtlDroolsTaskInfo> etlDroolsTaskInfos = zdhDroolsService.selectByParams(userContext(), etl_context, file_name, product_code, dim_group);
            return ReturnInfo.buildSuccess(etlDroolsTaskInfos);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("drools任务列表查询失败", e);
        }

    }


    /**
     * 新增drools任务
     * @param etlDroolsTaskInfo
     * @return
     */
    @SentinelResource(value = "etl_task_drools_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/etl_task_drools_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo etl_task_drools_add(EtlDroolsTaskInfo etlDroolsTaskInfo) {
        try{
            zdhDroolsService.addTask(userContext(), etlDroolsTaskInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(),"新增成功", null);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(),"新增失败", e);
        }
    }

    /**
     * 删除drools任务
     * @param ids id数组
     * @return
     */
    @SentinelResource(value = "etl_task_drools_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/etl_task_drools_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo etl_task_drools_delete(String[] ids) {
        try{
            zdhDroolsService.deleteTasks(userContext(), ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(),"删除成功", null);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(),"删除失败", e);
        }
    }

    /**
     * 更新drools 任务
     * @param etlDroolsTaskInfo
     * @return
     */
    @SentinelResource(value = "etl_task_drools_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/etl_task_drools_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo etl_task_drools_update(EtlDroolsTaskInfo etlDroolsTaskInfo) {
        try{
            zdhDroolsService.updateTask(userContext(), etlDroolsTaskInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(),"更新成功", null);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(),"更新失败", e);
        }
    }

}
