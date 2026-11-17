package com.zyc.zdh.controller;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.entity.JarFileInfo;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.entity.SshTaskInfo;
import com.zyc.zdh.service.ZdhSshService;
import com.zyc.zdh.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * SSH服务
 * 负责会话信息构建与请求转发, 数据权限校验与业务逻辑下沉至ZdhSshService
 */
@Controller
public class ZdhSshController extends BaseController{

    @Autowired
    private ZdhSshService zdhSshService;
    /**
     * SSH 任务首页
     * @return
     */
    @RequestMapping("/etl_task_ssh_index")
    public String etl_task_ssh_index() {

        return "etl/etl_task_ssh_index";
    }

    /**
     * SSH任务新增首页
     * @return
     */
    @RequestMapping("/etl_task_ssh_add_index")
    public String etl_task_ssh_add_index() {

        return "etl/etl_task_ssh_add_index";
    }

    /**
     * ssh任务明细
     * @param ssh_context 关键字
     * @param id 主键ID
     * @return
     */
    @SentinelResource(value = "etl_task_ssh_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/etl_task_ssh_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<SshTaskInfo>> etl_task_ssh_list(String ssh_context, String id, String product_code, String dim_group) {
        try{
            List<SshTaskInfo> sshTaskInfos = zdhSshService.listTasks(userContext(), ssh_context, id, product_code, dim_group);
            return ReturnInfo.buildSuccess(sshTaskInfos);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("ssh任务列表查询失败", e);
        }

    }

    /**
     * ssh任务明细
     * @param ssh_context 关键字
     * @param id 主键ID
     * @return
     */
    @SentinelResource(value = "etl_task_ssh_list_by_page", blockHandler = "handleReturn")
    @RequestMapping(value = "/etl_task_ssh_list_by_page", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PageResult<List<SshTaskInfo>>> etl_task_ssh_list_by_page(String ssh_context, String id, String product_code, String dim_group,  Integer limit, Integer offset) {
        try{
            PageResult<List<SshTaskInfo>> pageResult = zdhSshService.listTasksByPage(userContext(), ssh_context, id, product_code, dim_group, limit, offset);
            return ReturnInfo.buildSuccess(pageResult);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("ssh任务列表查询失败", e);
        }

    }

    /**
     * 删除ssh任务
     * @param ids id数组
     * @return
     */
    @SentinelResource(value = "etl_task_ssh_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/etl_task_ssh_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo etl_task_ssh_delete(String[] ids) {

        try{
            zdhSshService.deleteTasks(userContext(), ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(),"删除成功", null);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(),"删除失败", e);
        }
    }

    /**
     * 新增ssh任务
     * @param sshTaskInfo
     * @param jar_files 文件
     * @return
     */
    @SentinelResource(value = "etl_task_ssh_add", blockHandler = "handleReturn")
    @RequestMapping(value="/etl_task_ssh_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo etl_task_ssh_add(SshTaskInfo sshTaskInfo,MultipartFile[] jar_files) {
        try{
            zdhSshService.addTask(userContext(), sshTaskInfo, jar_files);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(),"新增成功", null);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(),"新增失败", e);
        }
    }

    /**
     * 更新ssh任务
     * @param sshTaskInfo
     * @param jar_files 文件
     * @return
     */
    @SentinelResource(value = "etl_task_ssh_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/etl_task_ssh_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo sql_task_update(SshTaskInfo sshTaskInfo,MultipartFile[] jar_files) {
        try{
            zdhSshService.updateTask(userContext(), sshTaskInfo, jar_files);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(),"更新成功", null);

        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(),"更新失败", e);
        }
    }

    /**
     * ssh任务删除文件
     * @param ids
     * @return
     */
    @SentinelResource(value = "etl_task_ssh_del_file", blockHandler = "handleReturn")
    @RequestMapping(value = "/etl_task_ssh_del_file", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo etl_task_ssh_del_file(String[] ids) {
        try{
            zdhSshService.deleteFiles(userContext(), ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(),"删除文件成功", null);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(),"删除文件失败", e);
        }
    }

    /**
     * ssh任务已上传文件明细
     * @param id
     * @return
     */
    @SentinelResource(value = "etl_task_ssh_file_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/etl_task_ssh_file_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<JarFileInfo>> etl_task_ssh_file_list(String id) throws Exception {
        try{
            List<JarFileInfo> jarFileInfos = zdhSshService.listFiles(userContext(), id);
            return ReturnInfo.buildSuccess(jarFileInfos);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("ssh任务上传文件查询失败",e);
        }
    }

}
