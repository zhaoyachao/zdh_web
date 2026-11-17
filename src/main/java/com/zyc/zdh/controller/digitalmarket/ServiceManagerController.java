package com.zyc.zdh.controller.digitalmarket;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.controller.BaseController;
import com.zyc.zdh.entity.CommonTreeInfo;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.service.ServiceManagerService;
import com.zyc.zdh.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;
import java.util.Map;

/**
 * 智能营销-服务控制
 * 负责会话信息构建与请求转发, 业务逻辑下沉至ServiceManagerService
 */
@Controller
public class ServiceManagerController extends BaseController {

    @Autowired
    private ServiceManagerService serviceManagerService;

    /**
     * 服务控制首页
     * @return
     */
    @RequestMapping(value = "/service_manager_index", method = RequestMethod.GET)
    public String service_manager_index() {

        return "digitalmarket/service_manager_index";
    }

    /**
     * 服务控制首页
     * @return
     */
    @RequestMapping(value = "/service_manager_detail_index", method = RequestMethod.GET)
    public String service_manager_detail_index() {

        return "digitalmarket/service_manager_detail_index";
    }

    @RequestMapping(value = "/service_manager_slot_index", method = RequestMethod.GET)
    public String service_manager_slot_index() {

        return "digitalmarket/service_manager_slot_index";
    }

    @RequestMapping(value = "/service_manager_version_index", method = RequestMethod.GET)
    public String service_manager_version_index() {

        return "digitalmarket/service_manager_version_index";
    }

    /**
     * 查询服务
     * @return
     */
    @SentinelResource(value = "service_manager_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/service_manager_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<CommonTreeInfo>> service_manager_list() {
        try{
            List<CommonTreeInfo> commonTreeInfos = serviceManagerService.serviceManagerList();
            return ReturnInfo.buildSuccess(commonTreeInfos);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("变量查询失败", e);
        }
    }

    /**
     * 查询服务
     * @return
     */
    @SentinelResource(value = "service_manager_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/service_manager_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<Map<String, Object>>> service_manager_detail(String service_name) {
        try{
            List<Map<String, Object>> serviceList = serviceManagerService.serviceManagerDetail(service_name);
            return ReturnInfo.buildSuccess(serviceList);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("服务查询失败", e);
        }
    }

    /**
     * 暂停服务
     * @return
     */
    @SentinelResource(value = "service_manager_suspend", blockHandler = "handleReturn")
    @RequestMapping(value = "/service_manager_suspend", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<String> service_manager_suspend(String service_name, String instance_id) {
        try{
            serviceManagerService.serviceManagerSuspend(service_name, instance_id);
            return ReturnInfo.buildSuccess();
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("服务暂停失败", e);
        }
    }

    /**
     * 停止服务
     * @return
     */
    @SentinelResource(value = "service_manager_stop", blockHandler = "handleReturn")
    @RequestMapping(value = "/service_manager_stop", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<Map<String, Object>>> service_manager_stop(String service_name, String instance_id) {
        try{
            serviceManagerService.serviceManagerStop(service_name, instance_id);
            return ReturnInfo.buildSuccess();
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("服务停止失败", e);
        }
    }

    /**
     * 重启服务
     * @return
     */
    @SentinelResource(value = "service_manager_run", blockHandler = "handleReturn")
    @RequestMapping(value = "/service_manager_run", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<Map<String, Object>>> service_manager_run(String service_name, String instance_id) {
        try{
            serviceManagerService.serviceManagerRun(service_name, instance_id);
            return ReturnInfo.buildSuccess();
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("服务重启失败", e);
        }
    }

    /**
     * 更新slot
     * @return
     */
    @SentinelResource(value = "service_manager_slot_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/service_manager_slot_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<Map<String, Object>>> service_manager_slot_update(String slot, String instance_id) {
        try{
            serviceManagerService.serviceManagerSlotUpdate(slot, instance_id);
            return ReturnInfo.buildSuccess();
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("更新槽位失败", e);
        }
    }

    /**
     * 更新version
     * @return
     */
    @SentinelResource(value = "service_manager_version_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/service_manager_version_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<Map<String, Object>>> service_manager_version_update(String version_tag, String instance_id) {
        try{
            serviceManagerService.serviceManagerVersionUpdate(version_tag, instance_id);
            return ReturnInfo.buildSuccess();
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("更新槽位失败", e);
        }
    }
}
