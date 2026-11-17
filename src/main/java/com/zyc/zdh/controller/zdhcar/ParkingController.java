package com.zyc.zdh.controller.zdhcar;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.controller.BaseController;
import com.zyc.zdh.entity.ParkingSpot;
import com.zyc.zdh.entity.ParkingUser;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.service.ParkingService;
import com.zyc.zdh.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;
import java.util.Map;

/**
 * 停车位管理Controller
 * 支持微信浏览器访问，提供可视化配置功能
 * 负责会话信息构建与请求转发, 业务逻辑下沉至ParkingService
 */
@Controller
public class ParkingController extends BaseController {

    @Autowired
    private ParkingService parkingService;

    /**
     * 停车场管理主页（支持移动端）
     * @return
     */
    @RequestMapping(value = "/parking_index", method = RequestMethod.GET)
    public String parking_index() {
        return "car/parking_index";
    }

    /**
     * 停车位配置页面（可视化编辑）
     * @return
     */
    @RequestMapping(value = "/parking_config", method = RequestMethod.GET)
    public String parking_config() {
        return "car/parking_config";
    }

    /**
     * 用户信息管理页面
     * @return
     */
    @RequestMapping(value = "/parking_user", method = RequestMethod.GET)
    public String parking_user() {
        return "car/parking_user";
    }

    /**
     * 获取所有停车位信息（用于可视化展示）
     * @return
     */
    @SentinelResource(value = "parking_spot_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/parking_spot_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<Map<String, Object>> parking_spot_list(String buildingName, String status) {
        try {
            Map<String, Object> resultData = parkingService.parking_spot_list(buildingName, status);
            return ReturnInfo.buildSuccess(resultData);

        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("查询失败: " + e.getMessage(), e);
        }
    }

    /**
     * 保存或更新停车位信息
     * @param spot
     * @return
     */
    @SentinelResource(value = "parking_spot_save", blockHandler = "handleReturn")
    @RequestMapping(value = "/parking_spot_save", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<String> parking_spot_save(ParkingSpot spot) {
        try {
            String id = parkingService.parking_spot_save(spot);
            return ReturnInfo.buildSuccess(id);

        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("保存失败: " + e.getMessage(), e);
        }
    }

    /**
     * 删除停车位
     * @param id
     * @return
     */
    @SentinelResource(value = "parking_spot_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/parking_spot_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<String> parking_spot_delete(String id) {
        try {
            parkingService.parking_spot_delete(id);

            return ReturnInfo.buildSuccess("删除成功");

        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("删除失败: " + e.getMessage(), e);
        }
    }

    /**
     * 占用/释放停车位
     * @param id 车位ID
     * @param action 操作类型：occupy-占用, release-释放
     * @param uid 用户ID（占用时必填）
     * @param plateNumber 车牌号（占用时可选）
     * @return
     */
    @SentinelResource(value = "parking_spot_occupy", blockHandler = "handleReturn")
    @RequestMapping(value = "/parking_spot_occupy", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<String> parking_spot_occupy(String id, String action, String uid, String phone, String plateNumber) {
        try {
            parkingService.parking_spot_occupy(id, action, uid, phone, plateNumber);

            return ReturnInfo.buildSuccess("操作成功");

        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError( "操作失败: " + e.getMessage(), e);
        }
    }

    /**
     * 获取用户列表
     * @param keyword 关键字搜索（姓名、手机号、车牌号）
     * @return
     */
    @SentinelResource(value = "parking_user_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/parking_user_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<ParkingUser>> parking_user_list(String uid, String phone) {
        try {
            List<ParkingUser> list = parkingService.parking_user_list(uid, phone);
            return ReturnInfo.buildSuccess(list);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError( "查询失败: " + e.getMessage(), e);
        }
    }

    /**
     * 保存或更新用户信息
     * @param user
     * @return
     */
    @SentinelResource(value = "parking_user_save", blockHandler = "handleReturn")
    @RequestMapping(value = "/parking_user_save", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<String> parking_user_save(ParkingUser user) {
        try {
            String id = parkingService.parking_user_save(user);
            return ReturnInfo.buildSuccess(id);

        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("保存失败: " + e.getMessage(), e);
        }
    }

    /**
     * 删除用户
     * @param id
     * @return
     */
    @SentinelResource(value = "parking_user_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/parking_user_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<String> parking_user_delete(String id) {
        try {
            parkingService.parking_user_delete(id);

            return ReturnInfo.buildSuccess("删除成功");

        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("删除失败: " + e.getMessage(), e);
        }
    }
}
