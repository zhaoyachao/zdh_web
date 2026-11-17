package com.zyc.zdh.controller;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.entity.EtlTaskDataxAutoInfo;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.service.ZdhEtlDataxAutoService;
import com.zyc.zdh.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * datax ETL任务服务
 * 负责会话信息构建与请求转发, 数据权限校验与业务逻辑下沉至ZdhEtlDataxAutoService
 */
@Controller
public class ZdhEtlDataxAutoController extends BaseController{

    @Autowired
    private ZdhEtlDataxAutoService zdhEtlDataxAutoService;

    /**
     * DATAX ETL首页
     * @return
     */
    @RequestMapping("/etl_task_datax_auto_index")
    public String etl_task_datax_auto_index() {

        return "etl/etl_task_datax_auto_index";
    }

    /**
     * 获取DATAX ETL任务明细
     * @param id 主键ID
     * @return
     */
    @SentinelResource(value = "etl_task_datax_auto_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/etl_task_datax_auto_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<EtlTaskDataxAutoInfo> etl_task_datax_auto_detail(String id) {
        try{
            EtlTaskDataxAutoInfo eti = zdhEtlDataxAutoService.selectById(userContext(), id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", eti);
        }catch (Exception e){
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }

    }

    /**
     * 根据条件模糊查询DATAX ETL任务信息
     * @param etl_context 关键字
     * @param file_name 数据源关键字
     * @return
     */
    @SentinelResource(value = "etl_task_datax_auto_list_by_page", blockHandler = "handleReturn")
    @RequestMapping(value = "/etl_task_datax_auto_list_by_page", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PageResult<List<EtlTaskDataxAutoInfo>>> etl_task_datax_auto_list_by_page(String etl_context, String file_name,int limit, int offset, String product_code, String dim_group) {
        try{
            PageResult<List<EtlTaskDataxAutoInfo>> pageResult = zdhEtlDataxAutoService.selectByParamsByPage(userContext(), etl_context, file_name, product_code, dim_group, limit, offset);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", pageResult);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return  ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }

    }


    /**
     * 根据条件模糊查询DATAX ETL任务信息
     * @return
     */
    @SentinelResource(value = "etl_task_datax_auto_all_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/etl_task_datax_auto_all_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<EtlTaskDataxAutoInfo>> etl_task_datax_auto_all_list() {
        try{
            List<EtlTaskDataxAutoInfo> etlTaskDataxAutoInfos = zdhEtlDataxAutoService.selectAll(userContext());
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", etlTaskDataxAutoInfos);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return  ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }

    }


    /**
     * 批量删除DATAX ETL任务
     * @param ids id数组
     * @return
     */
    @SentinelResource(value = "etl_task_datax_auto_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/etl_task_datax_auto_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo etl_task_datax_auto_delete(String[] ids) {
        try{
            zdhEtlDataxAutoService.deleteTasks(userContext(), ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(),RETURN_CODE.SUCCESS.getDesc(), null);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(),e.getMessage(), null);
        }
    }

    /**
     * 新增DATAX ETL任务首页
     * @return
     */
    @RequestMapping("/etl_task_datax_auto_add_index")
    public String etl_task_datax_auto_add() {

        return "etl/etl_task_datax_auto_add_index";
    }


    /**
     * 新增DATAX ETL任务
     * 如果输入数据源类型是外部上传,会补充文件服务器信息
     * @param etlTaskDataxAutoInfo
     * @return
     */
    @SentinelResource(value = "etl_task_datax_auto_add", blockHandler = "handleReturn")
    @RequestMapping(value="/etl_task_datax_auto_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo etl_task_datax_auto_add(EtlTaskDataxAutoInfo etlTaskDataxAutoInfo) {
        try{
            zdhEtlDataxAutoService.addTask(userContext(), etlTaskDataxAutoInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(),RETURN_CODE.SUCCESS.getDesc(), null);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(),e.getMessage(), null);
        }
    }


    /**
     * DATAX ETL任务更新
     * todo 此次是否每次都更新文件服务器信息,待优化
     * @param etlTaskDataxAutoInfo
     * @return
     */
    @SentinelResource(value = "etl_task_datax_auto_update", blockHandler = "handleReturn")
    @RequestMapping(value="/etl_task_datax_auto_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo etl_task_datax_auto_update(EtlTaskDataxAutoInfo etlTaskDataxAutoInfo) {
        try{
            zdhEtlDataxAutoService.updateTask(userContext(), etlTaskDataxAutoInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(),RETURN_CODE.SUCCESS.getDesc(), null);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(),e.getMessage(), null);
        }
    }

}
