package com.zyc.zdh.controller;


import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.entity.EtlTaskKettleInfo;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.service.EtlTaskKettleService;
import com.zyc.zdh.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.HashMap;
import java.util.List;

/**
 * kettle服务
 * 负责会话信息构建与请求转发, 数据权限校验与业务逻辑下沉至EtlTaskKettleService
 */
@Controller
public class EtlTaskKettleController extends BaseController {

    @Autowired
    private EtlTaskKettleService etlTaskKettleService;

    /**
     * 列表首页
     * @return
     */
    @RequestMapping(value = "/etl_task_kettle_index", method = RequestMethod.GET)
    public String etl_task_kettle_index() {

        return "etl/etl_task_kettle_index";
    }

    /**
     * 列表
     * @param context 关键字
     * @param product_code
     * @param dim_group
     * @return
     */
    @SentinelResource(value = "etl_task_kettle_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/etl_task_kettle_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<EtlTaskKettleInfo>> etl_task_kettle_list(String context, String product_code, String dim_group) {
        try{
            List<EtlTaskKettleInfo> etlTaskKettleInfos = etlTaskKettleService.selectByParams(userContext(), context, product_code, dim_group);
            return ReturnInfo.buildSuccess(etlTaskKettleInfos);
        }catch(Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("列表查询失败", e);
        }

    }


    /**
    * 列表
    * @param context 关键字
    * @param product_code 产品code
    * @param dim_group 归属组code
    * @param limit 分页大小
    * @param offset 分页下标
    * @return
    */
    @SentinelResource(value = "etl_task_kettle_list_by_page", blockHandler = "handleReturn")
    @RequestMapping(value = "/etl_task_kettle_list_by_page", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PageResult<List<EtlTaskKettleInfo>>> etl_task_kettle_list_by_page(String context,String product_code, String dim_group, int limit, int offset) {
        try{
            PageResult<List<EtlTaskKettleInfo>> pageResult = etlTaskKettleService.selectByParamsByPage(userContext(), context, product_code, dim_group, limit, offset);
            return ReturnInfo.buildSuccess(pageResult);
        }catch(Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("烽火台信息列表查询失败", e);
        }

    }

    /**
     * 新增首页
     * @return
     */
    @RequestMapping(value = "/etl_task_kettle_add_index", method = RequestMethod.GET)
    public String etl_task_kettle_add_index() {

        return "etl/etl_task_kettle_add_index";
    }

    /**
     * xx明细
     * @param id 主键ID
     * @return
     */
    @SentinelResource(value = "etl_task_kettle_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/etl_task_kettle_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<EtlTaskKettleInfo> etl_task_kettle_detail(String id) {
        try {
            EtlTaskKettleInfo etlTaskKettleInfo = etlTaskKettleService.selectById(userContext(), id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", etlTaskKettleInfo);
        } catch (Exception e) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 更新
     * @param etlTaskKettleInfo
     * @return
     */
    @SentinelResource(value = "etl_task_kettle_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/etl_task_kettle_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<EtlTaskKettleInfo> etl_task_kettle_update(EtlTaskKettleInfo etlTaskKettleInfo) {
        try {
            EtlTaskKettleInfo updated = etlTaskKettleService.update(userContext(), etlTaskKettleInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", updated);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }


    /**
     * 新增
     * @param etlTaskKettleInfo
     * @return
     */
    @SentinelResource(value = "etl_task_kettle_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/etl_task_kettle_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<EtlTaskKettleInfo> etl_task_kettle_add(EtlTaskKettleInfo etlTaskKettleInfo) {
        try {
            EtlTaskKettleInfo added = etlTaskKettleService.add(userContext(), etlTaskKettleInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "新增成功", added);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "新增失败", e);
        }
    }

    /**
     * 删除
     * @param ids
     * @return
     */
    @SentinelResource(value = "etl_task_kettle_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/etl_task_kettle_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo etl_task_kettle_delete(String[] ids) {
        try {
            etlTaskKettleService.delete(userContext(), ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e.getMessage());
        }
    }

    /**
     * kettle job列表/trans列表
     * @param data_sources_choose_input 数据源ID
     * @param repository_name 存储库名
     * @param kettle_job_type 任务类型, job/trans
     * @return
     */
    @SentinelResource(value = "etl_task_kettle_job_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/etl_task_kettle_job_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<HashMap<Object, Object>>> etl_task_kettle_job_list(String search, String data_sources_choose_input, String repository_name, String kettle_job_type) {
        try {
            List<HashMap<Object, Object>> collect = etlTaskKettleService.listJobNames(search, data_sources_choose_input, repository_name, kettle_job_type);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", collect);
        } catch (Exception e) {
            e.printStackTrace();
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }
}
