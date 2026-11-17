package com.zyc.zdh.controller;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.entity.EtlTaskInfo;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.service.ZdhEtlService;
import com.zyc.zdh.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 单源ETL任务服务
 * 负责会话信息构建与请求转发, 数据权限校验与业务逻辑下沉至ZdhEtlService
 */
@Controller
public class ZdhEtlController extends BaseController{

    @Autowired
    private ZdhEtlService zdhEtlService;


    /**
     * 系统参数
     * @return
     */
    @RequestMapping("/system_params_index")
    public String system_params() {

        return "etl/system_params_index";
    }

    /**
     * 单源ETL首页
     * @return
     */
    @RequestMapping("/etl_task_index")
    public String etl_task_index() {

        return "etl/etl_task_index";
    }

    /**
     * 获取单源ETL任务明细
     * @param id 主键ID
     * @return
     */
    @SentinelResource(value = "etl_task_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/etl_task_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<EtlTaskInfo> etl_task_detail(String id) {
        try{
            EtlTaskInfo eti = zdhEtlService.selectById(userContext(), id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", eti);
        }catch (Exception e){
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }

    }

    /**
     * 根据条件模糊查询单源ETL任务信息
     * @param etl_context 关键字
     * @param file_name 数据源关键字
     * @return
     */
    @SentinelResource(value = "etl_task_list2", blockHandler = "handleReturn")
    @RequestMapping(value = "/etl_task_list2", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<EtlTaskInfo>> etl_task_list2(String etl_context, String file_name, String product_code, String dim_group) {
        try{
            List<EtlTaskInfo> list = zdhEtlService.selectByParams(userContext(), etl_context, file_name, product_code, dim_group);
            return ReturnInfo.buildSuccess(list);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("单源ETL任务列表查询失败", e);
        }

    }

    @SentinelResource(value = "etl_task_list_by_page", blockHandler = "handleReturn")
    @RequestMapping(value = "/etl_task_list_by_page", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PageResult<List<EtlTaskInfo>>> etl_task_list_by_page(String etl_context, String file_name, String product_code, String dim_group, Integer limit, Integer offset) {
        try{
            PageResult<List<EtlTaskInfo>> pageResult = zdhEtlService.selectByParamsByPage(userContext(), etl_context, file_name, product_code, dim_group, limit, offset);
            return ReturnInfo.buildSuccess(pageResult);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("单源ETL任务列表查询失败", e);
        }

    }

    /**
     * 批量删除单源ETL任务
     * @param ids id数组
     * @return
     */
    @SentinelResource(value = "etl_task_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/etl_task_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo etl_task_delete(String[] ids) {
        try{
            zdhEtlService.deleteTasks(userContext(), ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(),RETURN_CODE.SUCCESS.getDesc(), null);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(),e.getMessage(), null);
        }
    }

    /**
     * 新增单源ETL任务首页
     * @param request
     * @param edit 废弃
     * @return
     */
    @RequestMapping("/etl_task_add_index")
    public String etl_task_add(HttpServletRequest request, String edit) {
        return "etl/etl_task_add_index";
    }


    /**
     * 新增单源ETL任务
     * 如果输入数据源类型是外部上传,会补充文件服务器信息
     * @param etlTaskInfo
     * @return
     */
    @SentinelResource(value = "etl_task_add", blockHandler = "handleReturn")
    @RequestMapping(value="/etl_task_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo etl_task_add(EtlTaskInfo etlTaskInfo) {
        try{
            zdhEtlService.addTask(userContext(), etlTaskInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(),RETURN_CODE.SUCCESS.getDesc(), null);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(),e.getMessage(), null);
        }
    }


    /**
     * 单源ETL任务输入数据源是外部上传时,上传文件服务
     * @param up_file 上传文件
     * @param request 请求回话
     * @return
     */
    @SentinelResource(value = "etl_task_add_file", blockHandler = "handleReturn")
    @RequestMapping(value="/etl_task_add_file", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo etl_task_add_file(MultipartFile up_file, HttpServletRequest request) {
        try{
            zdhEtlService.uploadExternalFile(userContext(), up_file);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(),RETURN_CODE.SUCCESS.getDesc(), null);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(),e.getMessage(), null);
        }
    }

    /**
     * 单源ETL任务更新
     * todo 此次是否每次都更新文件服务器信息,待优化
     * @param etlTaskInfo
     * @return
     */
    @SentinelResource(value = "etl_task_update", blockHandler = "handleReturn")
    @RequestMapping(value="/etl_task_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo etl_task_update(EtlTaskInfo etlTaskInfo) {
        try{
            zdhEtlService.updateTask(userContext(), etlTaskInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(),RETURN_CODE.SUCCESS.getDesc(), null);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(),e.getMessage(), null);
        }
    }


    /**
     * 根据数据源id 获取数据源下所有的表名字
     * @param id 数据源id
     * @return
     */
    @SentinelResource(value = "etl_task_tables", blockHandler = "handleReturn")
    @RequestMapping(value = "/etl_task_tables", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<String>> etl_task_tables(String id) {
        try{
            List<String> tables = zdhEtlService.listTables(id);
            return ReturnInfo.buildSuccess(tables);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("获取数据源表列表失败",e);
        }

    }


    /**
     * 根据数据源id,表名获取表的schema
     * @param id
     * @param table_name
     * @return
     */
    @SentinelResource(value = "etl_task_schema", blockHandler = "handleReturn")
    @RequestMapping(value="/etl_task_schema", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<String>> etl_task_schema(String id, String table_name) {

        List<String> columns = zdhEtlService.listSchema(id, table_name);
        if(columns==null || columns.size()==0){
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询结果为空", columns);
        }
        return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", columns);
    }

    public void create_etl(){
        //整库迁移-生成小工具,根据输入源(JDBC)获取对应的表,批量生成ETL任务


    }
}
