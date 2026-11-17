package com.zyc.zdh.controller.beaconfire;

import com.zyc.zdh.controller.BaseController;
import com.zyc.zdh.entity.BeaconFireAlarmGroupInfo;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.service.BeaconFireAlarmGroupService;
import com.zyc.zdh.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * 烽火台告警组信息服务
 * 负责会话信息构建与请求转发, 数据权限校验与业务逻辑下沉至BeaconFireAlarmGroupService
 */
@Controller
public class BeaconFireAlarmGroupController extends BaseController {

    @Autowired
    private BeaconFireAlarmGroupService beaconFireAlarmGroupService;

    /**
     * 烽火台告警组信息列表首页
     * @return
     */
    @RequestMapping(value = "/beacon_fire_alarm_group_index", method = RequestMethod.GET)
    public String beacon_fire_alarm_group_index() {

        return "beaconfire/beacon_fire_alarm_group_index";
    }

    /**
     * 烽火台告警组信息列表
     * @param context 关键字
     * @return
     */
    @RequestMapping(value = "/beacon_fire_alarm_group_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PageResult<List<BeaconFireAlarmGroupInfo>>> beacon_fire_alarm_group_list(String context,String product_code, String dim_group, int limit, int offset) {
        try{
            PageResult<List<BeaconFireAlarmGroupInfo>> pageResult = beaconFireAlarmGroupService.beacon_fire_alarm_group_list(userContext(), context, product_code, dim_group, limit, offset);
            return ReturnInfo.buildSuccess(pageResult);
        }catch(Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("烽火台告警组信息列表查询失败", e);
        }

    }

    /**
     * 烽火台告警组信息新增首页
     * @return
     */
    @RequestMapping(value = "/beacon_fire_alarm_group_add_index", method = RequestMethod.GET)
    public String beacon_fire_alarm_group_add_index() {

        return "beaconfire/beacon_fire_alarm_group_add_index";
    }

    /**
     * xx明细
     * @param id 主键ID
     * @return
     */
    @RequestMapping(value = "/beacon_fire_alarm_group_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<BeaconFireAlarmGroupInfo> beacon_fire_alarm_group_detail(String id) {
        try {
            BeaconFireAlarmGroupInfo beaconFireAlarmGroupInfo = beaconFireAlarmGroupService.beacon_fire_alarm_group_detail(id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", beaconFireAlarmGroupInfo);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 烽火台告警组信息更新
     * @param beaconFireAlarmGroupInfo
     * @return
     */
    @RequestMapping(value = "/beacon_fire_alarm_group_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<BeaconFireAlarmGroupInfo> beacon_fire_alarm_group_update(BeaconFireAlarmGroupInfo beaconFireAlarmGroupInfo,String[] phone, String[] sms, String[] email) {
        try {
            BeaconFireAlarmGroupInfo update = beaconFireAlarmGroupService.beacon_fire_alarm_group_update(userContext(), beaconFireAlarmGroupInfo, phone, sms, email);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", update);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }


    /**
     * 烽火台告警组信息新增
     * @param beaconFireAlarmGroupInfo
     * @return
     */
    @RequestMapping(value = "/beacon_fire_alarm_group_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<BeaconFireAlarmGroupInfo> beacon_fire_alarm_group_add(BeaconFireAlarmGroupInfo beaconFireAlarmGroupInfo,String[] phone, String[] sms, String[] email) {
        try {
            BeaconFireAlarmGroupInfo add = beaconFireAlarmGroupService.beacon_fire_alarm_group_add(userContext(), beaconFireAlarmGroupInfo, phone, sms, email);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "新增成功", add);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "新增失败", e);
        }
    }

    /**
     * 烽火台告警组信息删除
     * @param ids
     * @return
     */
    @RequestMapping(value = "/beacon_fire_alarm_group_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo beacon_fire_alarm_group_delete(String[] ids) {
        try {
            beaconFireAlarmGroupService.beacon_fire_alarm_group_delete(userContext(), ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e.getMessage());
        }
    }

    /**
     * 烽火台告警组信息列表
     * @param product_code 产品code
     * @param dim_group 归属组
     * @return
     */
    @RequestMapping(value = "/beacon_fire_alarm_group_list_by_owner", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<BeaconFireAlarmGroupInfo>> beacon_fire_alarm_group_list_by_owner(String product_code, String dim_group) {
        try{
            List<BeaconFireAlarmGroupInfo> beaconFireAlarmGroupInfos = beaconFireAlarmGroupService.beacon_fire_alarm_group_list_by_owner(userContext(), product_code, dim_group);
            return ReturnInfo.buildSuccess(beaconFireAlarmGroupInfos);
        }catch(Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("烽火台告警组信息列表查询失败", e);
        }

    }

}
