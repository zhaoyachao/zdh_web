package com.zyc.zdh.controller.beaconfire;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.controller.BaseController;
import com.zyc.zdh.entity.BeaconFireInfo;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.service.BeaconFireService;
import com.zyc.zdh.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * 烽火台信息服务
 * 负责会话信息构建与请求转发, 数据权限校验与业务逻辑下沉至BeaconFireService
 */
@Controller
public class BeaconFireController extends BaseController {

    @Autowired
    private BeaconFireService beaconFireService;

    /**
     * 烽火台信息列表首页
     * @return
     */
    @RequestMapping(value = "/beacon_fire_index", method = RequestMethod.GET)
    public String beacon_fire_index() {

        return "beaconfire/beacon_fire_index";
    }

    /**
     * 烽火台信息列表
     * @param context 关键字
     * @return
     */
    @SentinelResource(value = "beacon_fire_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/beacon_fire_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PageResult<List<BeaconFireInfo>>> beacon_fire_list(String context,String product_code, String dim_group, int limit, int offset) {
        try{
            PageResult<List<BeaconFireInfo>> pageResult = beaconFireService.beacon_fire_list(userContext(), context, product_code, dim_group, limit, offset);
            return ReturnInfo.buildSuccess(pageResult);
        }catch(Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("烽火台信息列表查询失败", e);
        }

    }

    /**
     * 烽火台信息新增首页
     * @return
     */
    @RequestMapping(value = "/beacon_fire_add_index", method = RequestMethod.GET)
    public String beacon_fire_add_index() {

        return "beaconfire/beacon_fire_add_index";
    }

    /**
     * 烽火台-脚本demo首页
     * @return
     */
    @RequestMapping(value = "/beacon_fire_demo_index", method = RequestMethod.GET)
    public String beacon_fire_demo_index() {

        return "beaconfire/beacon_fire_demo_index";
    }

    /**
     * xx明细
     * @param id 主键ID
     * @return
     */
    @SentinelResource(value = "beacon_fire_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/beacon_fire_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<BeaconFireInfo> beacon_fire_detail(String id) {
        try {
            BeaconFireInfo beaconFireInfo = beaconFireService.beacon_fire_detail(id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", beaconFireInfo);
        } catch (Exception e) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 烽火台信息更新
     * @param beaconFireInfo
     * @return
     */
    @SentinelResource(value = "beacon_fire_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/beacon_fire_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<BeaconFireInfo> beacon_fire_update(BeaconFireInfo beaconFireInfo) {
        try {
            BeaconFireInfo update = beaconFireService.beacon_fire_update(userContext(), beaconFireInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", update);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }


    /**
     * 烽火台信息新增
     * @param beaconFireInfo
     * @return
     */
    @SentinelResource(value = "beacon_fire_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/beacon_fire_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<BeaconFireInfo> beacon_fire_add(BeaconFireInfo beaconFireInfo) {
        try {
            BeaconFireInfo add = beaconFireService.beacon_fire_add(userContext(), beaconFireInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "新增成功", add);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "新增失败", e);
        }
    }

    /**
     * 烽火台信息删除
     * @param ids
     * @return
     */
    @SentinelResource(value = "beacon_fire_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/beacon_fire_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo beacon_fire_delete(String[] ids) {
        try {
            beaconFireService.beacon_fire_delete(userContext(), ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e.getMessage());
        }
    }

    /**
     * 告警任务-开启/关闭
     * @param id
     * @param status
     * @return
     */
    @SentinelResource(value = "beacon_fire_status", blockHandler = "handleReturn")
    @RequestMapping(value = "/beacon_fire_status", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo beacon_fire_status(String id, String status) {
        try {
            BeaconFireInfo beaconFireInfo = beaconFireService.beacon_fire_status(id, status);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", beaconFireInfo);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e.getMessage());
        }
    }

}
