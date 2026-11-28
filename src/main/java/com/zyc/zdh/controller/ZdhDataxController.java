package com.zyc.zdh.controller;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.entity.EtlTaskDataxInfo;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.service.ZdhDataxService;
import com.zyc.zdh.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * ETL-datax服务
 * 负责会话信息构建与请求转发, 数据权限校验与业务逻辑下沉至ZdhDataxService
 */
@Controller
public class ZdhDataxController extends BaseController{

    @Autowired
    private ZdhDataxService zdhDataxService;

    /**
     * datax 任务首页
     * @return
     */
    @RequestMapping("/etl_task_datax_index")
    public String etl_task_datax_index() {

        return "etl/etl_task_datax_index";
    }

    /**
     * datax任务新增首页
     * @return
     */
    @RequestMapping("/etl_task_datax_add_index")
    public String etl_task_datax_add_index() {

        return "etl/etl_task_datax_add_index";
    }


    /**
     * datax任务列表
     * @param datax_context 关键字
     * @param id 主键ID
     * @return
     */
    @SentinelResource(value = "etl_task_datax_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/etl_task_datax_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<EtlTaskDataxInfo>> etl_task_datax_list(String datax_context, String id) {
        try{
            List<EtlTaskDataxInfo> etlTaskDataxInfos = zdhDataxService.list(userContext(), datax_context, id);
            return ReturnInfo.buildSuccess(etlTaskDataxInfos);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("查询datax任务列表",e);
        }

    }

    /**
     * datax任务列表
     * @param datax_context 关键字
     * @param id 主键ID
     * @return
     */
    @SentinelResource(value = "etl_task_datax_list_by_page", blockHandler = "handleReturn")
    @RequestMapping(value = "/etl_task_datax_list_by_page", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PageResult<List<EtlTaskDataxInfo>>> etl_task_datax_list_by_page(String datax_context, String id, Integer limit, Integer offset) {
        try{
            PageResult<List<EtlTaskDataxInfo>> pageResult = zdhDataxService.listByPage(userContext(), datax_context, id, limit, offset);
            return ReturnInfo.buildSuccess(pageResult);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("查询datax任务列表",e);
        }

    }

    /**
     * 删除datax任务
     * @param ids id数组
     * @return
     */
    @SentinelResource(value = "etl_task_datax_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/etl_task_datax_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<Object> etl_task_datax_delete(String[] ids) {

        try{
            zdhDataxService.delete(userContext(), ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(),"删除成功", null);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(),"删除失败", e);
        }
    }

    /**
     * 新增datax任务
     * @param etlTaskDataxInfo
     * @return
     */
    @SentinelResource(value = "etl_task_datax_add", blockHandler = "handleReturn")
    @RequestMapping(value="/etl_task_datax_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo etl_task_datax_add(EtlTaskDataxInfo etlTaskDataxInfo) {
        try{
            zdhDataxService.add(userContext(), etlTaskDataxInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(),"新增成功", null);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(),"新增失败", e);
        }
    }

    /**
     * 更新datax任务
     * @param etlTaskDataxInfo
     * @return
     */
    @SentinelResource(value = "etl_task_datax_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/etl_task_datax_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo etl_task_datax_update(EtlTaskDataxInfo etlTaskDataxInfo) {
        try{
            zdhDataxService.update(userContext(), etlTaskDataxInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(),"更新成功", null);

        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(),"更新失败", e);
        }
    }
}
