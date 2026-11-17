package com.zyc.zdh.controller;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.entity.ServerTaskInfo;
import com.zyc.zdh.entity.ServerTaskInstance;
import com.zyc.zdh.entity.ZdhHaInfo;
import com.zyc.zdh.service.NodeService;
import com.zyc.zdh.util.JsonUtil;
import com.zyc.zdh.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * 升级扩容服务
 * 负责会话信息构建与请求转发, 业务逻辑下沉至NodeService
 */
@Controller
public class NodeController extends BaseController{

    @Autowired
    private NodeService nodeService;

    /**
     * server构建首页
     * @return
     */
    @RequestMapping(value = "/server_manager_index", method = RequestMethod.GET)
    public String server_manager_index() {

        return "admin/server_manager_index";
    }

    /**
     * server构建列表
     * @param id id,非必填
     * @param context 关键字
     * @return
     */
    @RequestMapping(value = "/server_manager_list", method = RequestMethod.POST, produces = "text/html;charset=UTF-8")
    @ResponseBody
    public String server_manager_list(String id,String context) {
        List<ServerTaskInfo> serverTaskInfos = nodeService.serverList(id,context);

        return JsonUtil.formatJsonString(serverTaskInfos);

    }

    /**
     * server服务列表
     * @param online 0下线/1在线
     * @param context 关键字
     * @return
     */
    @RequestMapping(value = "/server_manager_online_list", method = RequestMethod.POST, produces = "text/html;charset=UTF-8")
    @ResponseBody
    public String server_manager_online_list(String online,String context) {
        List<ZdhHaInfo> zdhHaInfos = nodeService.onlineList(online,context);

        return JsonUtil.formatJsonString(zdhHaInfos);

    }

    /**
     * server服务更新上下线
     * @param id 主键ID
     * @param online 0:逻辑下线,1:逻辑上线,2:物理下线
     * @return
     */
    @SentinelResource(value = "server_manager_online_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/server_manager_online_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo server_manager_online_update(String id,String online) {
        try{
            nodeService.onlineUpdate(id, online);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", null);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }

    /**
     * server新增模板首页
     * @return
     */
    @RequestMapping(value = "/server_add_index", method = RequestMethod.GET)
    public String server_add_index() {

        return "admin/server_add_index";
    }

    /**
     * server新增
     * @param serverTaskInfo
     * @return
     */
    @SentinelResource(value = "server_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/server_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo server_add(ServerTaskInfo serverTaskInfo) {
        try{
            nodeService.add(userContext(), serverTaskInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "新增成功", null);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "新增失败", e);
        }

    }

    /**
     * server模板更新
     * @param serverTaskInfo
     * @return
     */
    @SentinelResource(value = "server_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/server_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo server_update(ServerTaskInfo serverTaskInfo) {
        try{
            nodeService.update(userContext(), serverTaskInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", null);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }

    }

    /**
     * 手动构建配置
     * @return
     */
    @RequestMapping(value = "/server_build_exe_detail_index", method = RequestMethod.GET)
    public String server_build_exe_detail_index() {

        return "admin/server_build_exe_detail_index";
    }

    /**
     * server 一键部署
     */
    @SentinelResource(value = "server_setup", blockHandler = "handleReturn")
    @RequestMapping(value = "/server_setup", method = RequestMethod.GET, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo server_setup(String id,String build_branch){
        try {
            ServerTaskInstance sti = nodeService.setup(id, build_branch);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(),"一键部署任务已生成", sti);
        } catch (Exception e) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(),"一键部署失败", e);
        }
    }

    /**
     * 获取server部署记录
     * @return
     */
    @RequestMapping(value = "/server_log_instance", method = RequestMethod.GET)
    public String server_log_instance(){

        return "admin/server_log_instance";
    }

    /**
     * 获取server部署记录
     * @param templete_id
     * @return
     */
    @RequestMapping(value = "/build_server_log", method = RequestMethod.GET, produces = "text/html;charset=UTF-8")
    @ResponseBody
    public String build_server_log(String templete_id){

        List<ServerTaskInstance> serverTaskInstances = nodeService.buildLog(templete_id);

        return JsonUtil.formatJsonString(serverTaskInstances);
    }


    @SentinelResource(value = "server_logs_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/server_logs_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo server_logs_delete(String[] ids){

        try{
            nodeService.deleteLogs(ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e);
        }

    }

}
