package com.zyc.zdh.controller;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.entity.EtlTaskBatchInfo;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.service.ZdhEtlBatchService;
import com.zyc.zdh.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * 批量任务服务
 * 负责会话信息构建与请求转发, 数据权限校验与业务逻辑下沉至ZdhEtlBatchService
 */
@Controller
public class ZdhEtlBatchController extends BaseController {

    @Autowired
    private ZdhEtlBatchService zdhEtlBatchService;

    /**
     * 批量任务首页
     *
     * @return
     */
    @RequestMapping("/etl_task_batch_index")
    public String etl_task_batch_index() {

        return "etl/etl_task_batch_index";
    }

    /**
     * 批量任务新增首页
     *
     * @return
     */
    @RequestMapping("/etl_task_batch_add_index")
    public String etl_task_batch_add_index() {
        return "etl/etl_task_batch_add_index";
    }

    /**
     * 批量任务明细
     *
     * @param id
     * @return
     */
    @SentinelResource(value = "etl_task_batch_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/etl_task_batch_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<EtlTaskBatchInfo> etl_task_batch_detail(String id) {
        try {
            EtlTaskBatchInfo eti = zdhEtlBatchService.selectById(userContext(), id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", eti);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }

    }

    /**
     * 根据条件模糊查询批量任务信息
     *
     * @param etl_context 关键字
     * @return
     */
    @SentinelResource(value = "etl_task_batch_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/etl_task_batch_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<EtlTaskBatchInfo>> etl_task_batch_list(String etl_context, String product_code, String dim_group) {
        try{
            List<EtlTaskBatchInfo> list = zdhEtlBatchService.selectByParams(userContext(), etl_context, product_code, dim_group);
            return ReturnInfo.buildSuccess(list);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("批量生成任务查询列表失败", e);
        }

    }

    /**
     * 批量删除'批量任务信息
     *
     * @param ids id数组
     * @return
     */
    @SentinelResource(value = "etl_task_batch_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/etl_task_batch_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo etl_task_batch_delete(String[] ids) {
        try {
            zdhEtlBatchService.deleteTasks(userContext(), ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), RETURN_CODE.SUCCESS.getDesc(), null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), e.getMessage(), null);
        }
    }


    /**
     * 新增批量任务
     *
     * @param etlTaskBatchInfo
     * @return
     */
    @SentinelResource(value = "etl_task_batch_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/etl_task_batch_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo etl_task_batch_add(EtlTaskBatchInfo etlTaskBatchInfo) {
        try {
            zdhEtlBatchService.addTask(userContext(), etlTaskBatchInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), RETURN_CODE.SUCCESS.getDesc(), null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), e.getMessage(), null);
        }
    }


    /**
     * 批量任务更新
     *
     * @param etlTaskBatchInfo
     * @return
     */
    @SentinelResource(value = "etl_task_batch_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/etl_task_batch_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo etl_task_batch_update(EtlTaskBatchInfo etlTaskBatchInfo) {
        try {
            zdhEtlBatchService.updateTask(userContext(), etlTaskBatchInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), RETURN_CODE.SUCCESS.getDesc(), null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), e.getMessage(), null);
        }
    }


    /**
     * 批量任务新增
     * @param etlTaskBatchInfo
     * @return
     */
    @SentinelResource(value = "etl_task_batch_create", blockHandler = "handleReturn")
    @RequestMapping(value = "/etl_task_batch_create", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<String>> etl_task_batch_create(EtlTaskBatchInfo etlTaskBatchInfo) {
        try {
            List<String> tab = zdhEtlBatchService.createTasks(userContext(), etlTaskBatchInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), RETURN_CODE.SUCCESS.getDesc(), tab);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), e.getMessage(), null);
        }
    }

}
