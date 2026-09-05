package com.zyc.zdh.controller.zdhcar;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.controller.BaseController;
import com.zyc.zdh.dao.primary.ParkingSpotMapper;
import com.zyc.zdh.dao.primary.ParkingUserMapper;
import com.zyc.zdh.entity.ParkingSpot;
import com.zyc.zdh.entity.ParkingUser;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.util.Const;
import com.zyc.zdh.util.LogUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import tk.mybatis.mapper.entity.Example;

import java.sql.Timestamp;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 停车位管理Controller
 * 支持微信浏览器访问，提供可视化配置功能
 */
@Controller
public class ParkingController extends BaseController {

    @Autowired
    private ParkingSpotMapper parkingSpotMapper;

    @Autowired
    private ParkingUserMapper parkingUserMapper;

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
            Example example = new Example(ParkingSpot.class);
            Example.Criteria criteria = example.createCriteria();
            criteria.andEqualTo("is_delete", Const.NOT_DELETE);

            if (StringUtils.isNotEmpty(buildingName)) {
                criteria.andEqualTo("building_name", buildingName);
            }

            if (StringUtils.isNotEmpty(status)) {
                criteria.andEqualTo("status", status);
            }

            List<ParkingSpot> list = parkingSpotMapper.selectByExample(example);

            // 只统计停车位类型（排除楼房、公园等其他组件）
            List<ParkingSpot> parkingOnly = list.stream()
                .filter(s -> s.getComponent_type() == null || "parking_spot".equals(s.getComponent_type()))
                .collect(java.util.stream.Collectors.toList());

            // 统计各状态数量（仅停车位）
            Map<String, Object> stats = new HashMap<>();
            long freeCount = parkingOnly.stream().filter(s -> "0".equals(s.getStatus())).count();
            long occupiedCount = parkingOnly.stream().filter(s -> "1".equals(s.getStatus())).count();
            long maintenanceCount = parkingOnly.stream().filter(s -> "2".equals(s.getStatus())).count();
            stats.put("total", parkingOnly.size());
            stats.put("free", freeCount);
            stats.put("occupied", occupiedCount);
            stats.put("maintenance", maintenanceCount);

            // 返回包含 list 和 stats 的 Map
            Map<String, Object> resultData = new HashMap<>();
            resultData.put("list", list);
            resultData.put("stats", stats);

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
            if (StringUtils.isEmpty(spot.getId())) {
                // 新增
                spot.setId(String.valueOf(SnowflakeIdWorker.getInstance().nextId()));
                spot.setIs_delete(0);
                spot.setStatus("0");  // 默认空闲状态
                spot.setCreate_time(new Timestamp(System.currentTimeMillis()));
                spot.setUpdate_time(new Timestamp(System.currentTimeMillis()));

                // 设置默认尺寸
                if (spot.getWidth() == null) {
                    spot.setWidth(60);   // 默认宽度60px
                }
                if (spot.getHeight() == null) {
                    spot.setHeight(100);  // 默认高度100px
                }

                parkingSpotMapper.insertSelective(spot);
                LogUtil.info(this.getClass(), "新增停车位: {}", spot.getSpot_code());

            } else {
                // 更新
                spot.setUpdate_time(new Timestamp(System.currentTimeMillis()));
                parkingSpotMapper.updateByPrimaryKeySelective(spot);
                LogUtil.info(this.getClass(), "更新停车位: {}", spot.getId());
            }

            return ReturnInfo.buildSuccess(spot.getId());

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
            ParkingSpot spot = new ParkingSpot();
            spot.setId(id);
            spot.setIs_delete(1);
            spot.setUpdate_time(new Timestamp(System.currentTimeMillis()));
            parkingSpotMapper.updateByPrimaryKeySelective(spot);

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
            ParkingSpot spot = parkingSpotMapper.selectByPrimaryKey(id);
            if (spot == null) {
                throw new Exception("停车位不存在");
            }

            // 根据uid或phone查询用户信息，获取手机号和userId
            ParkingUser user = null;
            String userId = null;
            String resolvedPhone = null;

            if (StringUtils.isNotEmpty(uid)) {
                user = parkingUserMapper.selectByUid(uid);
            } else if (StringUtils.isNotEmpty(phone)) {
                user = parkingUserMapper.selectByPhone(phone);
            }

            if (user != null) {
                userId = user.getId();
                resolvedPhone = user.getPhone_number();
            }

            if ("occupy".equals(action)) {
                // 占用车位
                if (!"0".equals(spot.getStatus()) && !"3".equals(spot.getStatus())) {
                    throw new Exception("该车位当前不可用");
                }

                spot.setStatus("1");  // 占用状态
                spot.setOwner_id(userId);

                // 优先使用传入的车牌号，否则用查询到的手机号（作为plateNumber）
                if (StringUtils.isNotEmpty(plateNumber)) {
                    spot.setPlate_number(plateNumber);
                } else if (StringUtils.isNotEmpty(resolvedPhone)) {
                    spot.setPlate_number(resolvedPhone);
                } else if (StringUtils.isNotEmpty(phone)) {
                    // 直接用传入的phone参数作为车牌号
                    spot.setPlate_number(phone);
                }

                LogUtil.info(this.getClass(), "用户 {} 占用停车位 {}", userId != null ? userId : phone, spot.getSpot_code());

            } else if ("release".equals(action)) {
                // 释放车位
                spot.setStatus("0");  // 空闲状态
                spot.setOwner_id(null);
                spot.setPlate_number(null);

                LogUtil.info(this.getClass(), "释放停车位 {}", spot.getSpot_code());

            } else {
                throw new Exception("无效的操作类型");
            }

            spot.setUpdate_time(new Timestamp(System.currentTimeMillis()));
            parkingSpotMapper.updateByPrimaryKeySelective(spot);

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
            // 优先通过uid或phone精确查询
            if (StringUtils.isNotEmpty(uid)) {
                ParkingUser user = parkingUserMapper.selectByUid(uid);
                return ReturnInfo.buildSuccess(user != null ? java.util.Collections.singletonList(user) : new java.util.ArrayList<>());
            }
            if (StringUtils.isNotEmpty(phone)) {
                ParkingUser user = parkingUserMapper.selectByPhone(phone);
                return ReturnInfo.buildSuccess(user != null ? java.util.Collections.singletonList(user) : new java.util.ArrayList<>());
            }
            throw new Exception("请输入用户ID或手机号");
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
            if (StringUtils.isEmpty(user.getId())) {
                // 新增
                user.setId(String.valueOf(SnowflakeIdWorker.getInstance().nextId()));
                user.setIs_delete(0);
                user.setCreate_time(new Timestamp(System.currentTimeMillis()));
                user.setUpdate_time(new Timestamp(System.currentTimeMillis()));
                parkingUserMapper.insertSelective(user);

                LogUtil.info(this.getClass(), "新增用户: {}", user.getUser_name());
            } else {
                // 更新
                user.setUpdate_time(new Timestamp(System.currentTimeMillis()));
                parkingUserMapper.updateByPrimaryKeySelective(user);

                LogUtil.info(this.getClass(), "更新用户: {}", user.getId());
            }

            return ReturnInfo.buildSuccess(user.getId());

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
            ParkingUser user = new ParkingUser();
            user.setId(id);
            user.setIs_delete(1);
            user.setUpdate_time(new Timestamp(System.currentTimeMillis()));
            parkingUserMapper.updateByPrimaryKeySelective(user);

            // 同时释放该用户占用的车位
            Example example = new Example(ParkingSpot.class);
            Example.Criteria criteria = example.createCriteria();
            criteria.andEqualTo("owner_id", id);
            criteria.andEqualTo("status", "1");

            ParkingSpot updateSpot = new ParkingSpot();
            updateSpot.setStatus("0");
            updateSpot.setOwner_id(null);
            updateSpot.setPlate_number(null);
            updateSpot.setUpdate_time(new Timestamp(System.currentTimeMillis()));
            parkingSpotMapper.updateByExampleSelective(updateSpot, example);

            return ReturnInfo.buildSuccess("删除成功");

        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("删除失败: " + e.getMessage(), e);
        }
    }
}
