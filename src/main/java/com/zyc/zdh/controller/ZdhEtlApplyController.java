package com.zyc.zdh.controller;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.entity.EtlApplyTaskInfo;
import com.zyc.zdh.entity.EtlTaskInfo;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.service.ZdhEtlApplyService;
import com.zyc.zdh.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 申请源ETL任务服务
 * 负责会话信息构建与请求转发, 数据权限校验与业务逻辑下沉至ZdhEtlApplyService
 */
@Controller
public class ZdhEtlApplyController extends BaseController{

    @Autowired
    private ZdhEtlApplyService zdhEtlApplyService;


    /**
     * 申请源首页
     * @return
     */
    @RequestMapping("/etl_task_apply_index")
    public String etl_task_apply_index() {

        return "etl/etl_task_apply_index";
    }

    /**
     * 申请源明细
     * @param id 数据发布ID
     * @return
     */
    @SentinelResource(value = "etl_task_apply_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/etl_task_apply_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<EtlApplyTaskInfo> etl_task_apply_detail(String id) {

        try{
            EtlApplyTaskInfo etlApplyTaskInfo = zdhEtlApplyService.selectById(userContext(), id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", etlApplyTaskInfo);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 根据条件模糊查询申请源ETL任务信息
     * @param etl_context
     * @param file_name
     * @return
     */
    @SentinelResource(value = "etl_task_apply_list2", blockHandler = "handleReturn")
    @RequestMapping(value = "/etl_task_apply_list2", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<EtlTaskInfo>> etl_task_apply_list2(String etl_context, String file_name, String product_code, String dim_group) {
        try{
            List<EtlTaskInfo> list = zdhEtlApplyService.selectByParams(userContext(), etl_context, file_name, product_code, dim_group);
            return ReturnInfo.buildSuccess(list);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("申请源ETL查询失败", e);
        }

    }

    /**
     * 根据条件模糊查询申请源ETL任务信息
     * @param etl_context
     * @param file_name
     * @return
     */
    @SentinelResource(value = "etl_task_apply_list_by_page", blockHandler = "handleReturn")
    @RequestMapping(value = "/etl_task_apply_list_by_page", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PageResult<List<EtlTaskInfo>>> etl_task_apply_list_by_page(String etl_context, String file_name, String product_code, String dim_group, Integer limit, Integer offset) {
        try{
            PageResult<List<EtlTaskInfo>> pageResult = zdhEtlApplyService.selectByParamsByPage(userContext(), etl_context, file_name, product_code, dim_group, limit, offset);
            return ReturnInfo.buildSuccess(pageResult);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("申请源ETL查询失败", e);
        }

    }

    /**
     * 批量删除申请源ETL任务
     * @param ids
     * @return
     */
    @SentinelResource(value = "etl_task_apply_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/etl_task_apply_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo etl_apply_task_delete(String[] ids) {
        try{
            zdhEtlApplyService.deleteTasks(userContext(), ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(),"删除成功", null);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(),"删除失败", e);
        }
    }

    /**
     * 新增Apply ETL任务首页
     * @param request
     * @param response
     * @param id
     * @param edit
     * @return
     */
    @RequestMapping("/etl_task_apply_add_index")
    public String etl_task_apply_add_index(HttpServletRequest request, HttpServletResponse response, Long id, String edit) {

        request.setAttribute("edit", edit);
        return "etl/etl_task_apply_add_index";
    }


    /**
     * 新增申请源ETL任务
     * 如果输入数据源类型是外部上传,会补充文件服务器信息
     * @param etlApplyTaskInfo
     * @return
     */
    @SentinelResource(value = "etl_task_apply_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/etl_task_apply_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo etl_apply_task_add(EtlApplyTaskInfo etlApplyTaskInfo) {
        try{
            zdhEtlApplyService.addTask(userContext(), etlApplyTaskInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(),"新增成功", null);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(),"新增失败", e);
        }
    }




    /**
     * 申请源ETL任务更新
     *
     * @param etlApplyTaskInfo
     * @return
     */
    @SentinelResource(value = "etl_task_apply_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/etl_task_apply_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo etl_task_apply_update(EtlApplyTaskInfo etlApplyTaskInfo) {
        try{
            zdhEtlApplyService.updateTask(userContext(), etlApplyTaskInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(),"更新成功", null);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(),"更新失败", e);
        }
    }

}
