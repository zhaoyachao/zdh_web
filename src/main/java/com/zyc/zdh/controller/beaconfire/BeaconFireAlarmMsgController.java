package com.zyc.zdh.controller.beaconfire;

import com.zyc.zdh.controller.BaseController;
import com.zyc.zdh.entity.BeaconFireAlarmMsgInfo;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.service.BeaconFireAlarmMsgService;
import com.zyc.zdh.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * 烽火台告警信息服务
 * 负责会话信息构建与请求转发, 数据权限校验与业务逻辑下沉至BeaconFireAlarmMsgService
 */
@Controller
public class BeaconFireAlarmMsgController extends BaseController {

    @Autowired
    private BeaconFireAlarmMsgService beaconFireAlarmMsgService;

    /**
     * 烽火台告警信息列表首页
     * @return
     */
    @RequestMapping(value = "/beacon_fire_alarm_msg_index", method = RequestMethod.GET)
    public String beacon_fire_alarm_msg_index() {

        return "beaconfire/beacon_fire_alarm_msg_index";
    }

    /**
     * 烽火台告警信息列表
     * @param context 关键字
     * @return
     */
    @RequestMapping(value = "/beacon_fire_alarm_msg_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PageResult<List<BeaconFireAlarmMsgInfo>>> beacon_fire_alarm_msg_list(String context,String product_code, String dim_group, int limit, int offset) {
        try{
            PageResult<List<BeaconFireAlarmMsgInfo>> pageResult = beaconFireAlarmMsgService.beacon_fire_alarm_msg_list(userContext(), context, product_code, dim_group, limit, offset);
            return ReturnInfo.buildSuccess(pageResult);
        }catch(Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("烽火台告警信息列表查询失败", e);
        }

    }

    /**
     * 烽火台告警信息删除
     * @param ids
     * @return
     */
    @RequestMapping(value = "/beacon_fire_alarm_msg_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo beacon_fire_alarm_msg_delete(String[] ids) {
        try {
            beaconFireAlarmMsgService.beacon_fire_alarm_msg_delete(userContext(), ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e.getMessage());
        }
    }

}
