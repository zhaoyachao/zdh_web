package com.zyc.zdh.controller;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.EtlTaskUnstructureInfo;
import com.zyc.zdh.entity.EtlTaskUnstructureLogInfo;
import com.zyc.zdh.entity.JarFileInfo;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.service.ZdhUnstructureService;
import com.zyc.zdh.util.LogUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 非结构化数据服务
 * 负责会话信息构建与请求转发, 数据权限校验与业务逻辑下沉至ZdhUnstructureService
 */
@Controller
public class ZdhUnstructureController extends BaseController{

    @Autowired
    private ZdhUnstructureService zdhUnstructureService;

    /**
     * 非结构化任务首页
     * @return
     */
    @RequestMapping("/etl_task_unstructure_index")
    public String etl_task_unstructure_index() {

        return "etl/etl_task_unstructure_index";
    }

    /**
     * 非结构化任务新增首页
     * @return
     */
    @RequestMapping("/etl_task_unstructure_add_index")
    public String etl_task_unstructure_add_index() {

        return "etl/etl_task_unstructure_add_index";
    }

    /**
     * 非结构化任务上传首页
     * @return
     */
    @RequestMapping("/etl_task_unstructure_upload_index")
    public String etl_task_unstructure_upload_index() {

        return "etl/etl_task_unstructure_upload_index";
    }

    /**
     * 非结构化任务日志首页
     * @return
     */
    @RequestMapping("/etl_task_unstructure_log_index")
    public String etl_task_unstructure_log_index() {

        return "etl/etl_task_unstructure_log_index";
    }

    /**
     *  非结构化任务列表
     * @param unstructure_context 关键字
     * @param id id
     * @return
     */
    @SentinelResource(value = "etl_task_unstructure_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/etl_task_unstructure_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<EtlTaskUnstructureInfo>> etl_task_unstructure_list(String unstructure_context, String id, String product_code, String dim_group) {

        try{
            List<EtlTaskUnstructureInfo> etlTaskUnstructureInfos = zdhUnstructureService.listTasks(userContext(), unstructure_context, id, product_code, dim_group);
            return ReturnInfo.buildSuccess(etlTaskUnstructureInfos);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("查询失败", e);
        }

    }


    /**
     *  非结构化任务列表
     * @param unstructure_context 关键字
     * @param id id
     * @return
     */
    @SentinelResource(value = "etl_task_unstructure_list_by_page", blockHandler = "handleReturn")
    @RequestMapping(value = "/etl_task_unstructure_list_by_page", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PageResult<List<EtlTaskUnstructureInfo>>> etl_task_unstructure_list_by_page(String unstructure_context, String id, String product_code, String dim_group, Integer limit, Integer offset) {

        try{
            PageResult<List<EtlTaskUnstructureInfo>> pageResult = zdhUnstructureService.listTasksByPage(userContext(), unstructure_context, id, product_code, dim_group, limit, offset);
            return ReturnInfo.buildSuccess(pageResult);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("查询失败", e);
        }

    }

    /**
     * 删除 非结构化任务
     * @param ids id数组
     * @return
     */
    @SentinelResource(value = "etl_task_unstructure_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/etl_task_unstructure_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo etl_task_unstructure_delete(String[] ids) {

        try{
            zdhUnstructureService.deleteTasks(userContext(), ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(),"删除成功", null);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(),"删除失败", e);
        }
    }

    /**
     * 新增 非结构化任务
     * @param etlTaskUnstructureInfo
     * @param jar_files 文件
     * @return
     */
    @SentinelResource(value = "etl_task_unstructure_add", blockHandler = "handleReturn")
    @RequestMapping(value="/etl_task_unstructure_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo etl_task_unstructure_add(EtlTaskUnstructureInfo etlTaskUnstructureInfo,MultipartFile[] jar_files) {
        try{
            zdhUnstructureService.addTask(userContext(), etlTaskUnstructureInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(),"新增成功", null);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(),"新增失败", e);
        }
    }

    /**
     * 更新 非结构化任务
     * @param etlTaskUnstructureInfo
     * @param jar_files 文件
     * @return
     */
    @SentinelResource(value = "etl_task_unstructure_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/etl_task_unstructure_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo sql_task_update(EtlTaskUnstructureInfo etlTaskUnstructureInfo,MultipartFile[] jar_files) {
        try{
            zdhUnstructureService.updateTask(userContext(), etlTaskUnstructureInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(),"更新成功", null);

        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(),"更新失败", e);
        }
    }

    /**
     * 手动上传文件-生成源信息
     * @param etlTaskUnstructureInfo
     * @param files 文件
     * @return
     */
    @SentinelResource(value = "etl_task_unstructure_upload", blockHandler = "handleReturn")
    @RequestMapping(value="/etl_task_unstructure_upload", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo etl_task_unstructure_upload(EtlTaskUnstructureInfo etlTaskUnstructureInfo,MultipartFile[] files) {
        UserContext ctx;
        try {
            ctx = userContext();
        } catch (Exception e) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(),"新增失败", e);
        }

        try{
            String err = zdhUnstructureService.uploadTask(ctx, etlTaskUnstructureInfo, files);
            if (StringUtils.isEmpty(err)) {
                return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(),"新增成功", null);
            }
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(),"新增失败", err);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(),"新增失败", e);
        }
    }

    /**
     *  非结构化任务删除文件
     * @param ids id数组
     * @return
     */
    @SentinelResource(value = "etl_task_unstructure_del_file", blockHandler = "handleReturn")
    @RequestMapping(value = "/etl_task_unstructure_del_file", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo etl_task_unstructure_del_file(String[] ids) {
        try{
            zdhUnstructureService.deleteFiles(userContext(), ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(),"删除文件成功", null);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(),"删除文件失败", e);
        }
    }

    /**
     *  非结构化任务已上传文件明细
     * @param id id
     * @return
     */
    @SentinelResource(value = "etl_task_unstructure_file_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/etl_task_unstructure_file_list", method = RequestMethod.GET)
    @ResponseBody
    public ReturnInfo<List<JarFileInfo>> etl_task_unstructure_file_list(String id) throws Exception {
        try{
            List<JarFileInfo> jarFileInfos = zdhUnstructureService.listFiles(userContext(), id);
            return ReturnInfo.buildSuccess(jarFileInfos);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("非结构化任务上传文件查询失败", e);
        }

    }

    /**
     * 非结构化任务日志列表
     * @param id
     * @return
     */
    @SentinelResource(value = "etl_task_unstructure_log_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/etl_task_unstructure_log_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<EtlTaskUnstructureLogInfo>> etl_task_unstructure_log_list(String id, String unstructure_id) {

        try{
            List<EtlTaskUnstructureLogInfo> etlTaskUnstructureInfos = zdhUnstructureService.listLogs(userContext(), id, unstructure_id);
            return ReturnInfo.buildSuccess(etlTaskUnstructureInfos);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("非结构化任务日志查询失败", e);
        }

    }

    /**
     * 删除 非结构化任务日志
     * @param ids
     * @return
     */
    @SentinelResource(value = "etl_task_unstructure_log_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/etl_task_unstructure_log_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo etl_task_unstructure_log_delete(String[] ids) {

        try{
            zdhUnstructureService.deleteLogs(userContext(), ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(),"删除成功", null);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(),"删除失败", e);
        }
    }

}
