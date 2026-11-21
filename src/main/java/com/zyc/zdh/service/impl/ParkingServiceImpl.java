package com.zyc.zdh.service.impl;

import com.zyc.zdh.dao.primary.ParkingSpotMapper;
import com.zyc.zdh.dao.primary.ParkingUserMapper;
import com.zyc.zdh.entity.ParkingSpot;
import com.zyc.zdh.entity.ParkingUser;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.service.BaseService;
import com.zyc.zdh.service.ParkingService;
import com.zyc.zdh.util.Const;
import com.zyc.zdh.util.LogUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tk.mybatis.mapper.entity.Example;

import java.sql.Timestamp;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 停车位管理服务实现
 */
@Service
public class ParkingServiceImpl extends BaseService implements ParkingService {

    @Autowired
    private ParkingSpotMapper parkingSpotMapper;

    @Autowired
    private ParkingUserMapper parkingUserMapper;

    @Override
    public Map<String, Object> parking_spot_list(String buildingName, String status) throws Exception {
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

        return resultData;
    }

    @Override
    public String parking_spot_save(ParkingSpot spot) throws Exception {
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

        return spot.getId();
    }

    @Override
    public void parking_spot_delete(String id) throws Exception {
        ParkingSpot spot = new ParkingSpot();
        spot.setId(id);
        spot.setIs_delete(1);
        spot.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        parkingSpotMapper.updateByPrimaryKeySelective(spot);
    }

    @Override
    public void parking_spot_occupy(String id, String action, String uid, String phone, String plateNumber) throws Exception {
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
    }

    @Override
    public List<ParkingUser> parking_user_list(String uid, String phone) throws Exception {
        // 优先通过uid或phone精确查询
        if (StringUtils.isNotEmpty(uid)) {
            ParkingUser user = parkingUserMapper.selectByUid(uid);
            return user != null ? java.util.Collections.singletonList(user) : new java.util.ArrayList<>();
        }
        if (StringUtils.isNotEmpty(phone)) {
            ParkingUser user = parkingUserMapper.selectByPhone(phone);
            return user != null ? java.util.Collections.singletonList(user) : new java.util.ArrayList<>();
        }
        throw new Exception("请输入用户ID或手机号");
    }

    @Override
    public String parking_user_save(ParkingUser user) throws Exception {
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

        return user.getId();
    }

    @Override
    public void parking_user_delete(String id) throws Exception {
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
    }
}
