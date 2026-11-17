package com.zyc.zdh.controller.geofence;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.controller.BaseController;
import com.zyc.zdh.entity.GeofenceTask;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.service.GeofenceService;
import com.zyc.zdh.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * 地图围栏任务管理
 * 负责会话信息构建与请求转发, 数据权限校验与业务逻辑下沉至GeofenceService
 */
@Controller
public class GeofenceController extends BaseController {

    @Autowired
    private GeofenceService geofenceService;

    /**
     * 围栏任务列表首页
     */
    @RequestMapping(value = "/geofence_index", method = RequestMethod.GET)
    public String geofence_index() {
        return "geofence/geofence_index";
    }

    /**
     * 围栏任务分页列表
     */
    @SentinelResource(value = "geofence_list_by_page", blockHandler = "handleReturn")
    @RequestMapping(value = "/geofence_list_by_page", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PageResult<List<GeofenceTask>>> geofence_list_by_page(String context, String product_code, String fence_type, String status, int limit, int offset) {
        try {
            PageResult<List<GeofenceTask>> pageResult = geofenceService.geofence_list_by_page(userContext(), context, product_code, fence_type, status, limit, offset);
            return ReturnInfo.buildSuccess(pageResult);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("围栏任务列表查询失败", e);
        }
    }

    /**
     * 围栏任务新增/编辑首页
     */
    @RequestMapping(value = "/geofence_add_index", method = RequestMethod.GET)
    public String geofence_add_index() {
        return "geofence/geofence_add_index";
    }

    /**
     * 围栏任务明细
     */
    @SentinelResource(value = "geofence_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/geofence_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<GeofenceTask> geofence_detail(String id) {
        try {
            GeofenceTask task = geofenceService.geofence_detail(userContext(), id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", task);
        } catch (Exception e) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 围栏任务新增
     */
    @SentinelResource(value = "geofence_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/geofence_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<GeofenceTask> geofence_add(GeofenceTask task) {
        try {
            GeofenceTask add = geofenceService.geofence_add(userContext(), task);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "新增成功", add);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "新增失败", e);
        }
    }

    /**
     * 围栏任务更新
     */
    @SentinelResource(value = "geofence_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/geofence_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<GeofenceTask> geofence_update(GeofenceTask task) {
        try {
            GeofenceTask update = geofenceService.geofence_update(userContext(), task);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", update);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }

    /**
     * 围栏任务删除
     */
    @SentinelResource(value = "geofence_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/geofence_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo geofence_delete(String[] ids) {
        try {
            geofenceService.geofence_delete(userContext(), ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e.getMessage());
        }
    }
}
