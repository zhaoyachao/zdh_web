package com.zyc.zdh.service;

import com.zyc.zdh.entity.ParkingSpot;
import com.zyc.zdh.entity.ParkingUser;

import java.util.List;
import java.util.Map;

/**
 * 停车位管理服务
 * 负责停车位与停车用户的增删改查、车位占用/释放及统计
 * 支持微信浏览器访问，提供可视化配置功能
 */
public interface ParkingService {

    /**
     * 获取所有停车位信息(用于可视化展示, 含状态统计)
     * @param buildingName 楼宇名称
     * @param status 状态
     * @return list: 停车位列表, stats: 状态统计
     */
    Map<String, Object> parking_spot_list(String buildingName, String status) throws Exception;

    /**
     * 保存或更新停车位信息(id为空时新增, 否则更新)
     * @param spot 停车位信息
     * @return 停车位id
     */
    String parking_spot_save(ParkingSpot spot) throws Exception;

    /**
     * 删除停车位(逻辑删除)
     * @param id 车位ID
     * @return
     */
    void parking_spot_delete(String id) throws Exception;

    /**
     * 占用/释放停车位
     * @param id 车位ID
     * @param action 操作类型：occupy-占用, release-释放
     * @param uid 用户ID（占用时必填）
     * @param phone 手机号（占用时可选）
     * @param plateNumber 车牌号（占用时可选）
     * @return
     */
    void parking_spot_occupy(String id, String action, String uid, String phone, String plateNumber) throws Exception;

    /**
     * 获取用户列表(uid或phone精确查询)
     * @param uid 用户ID
     * @param phone 手机号
     * @return
     */
    List<ParkingUser> parking_user_list(String uid, String phone) throws Exception;

    /**
     * 保存或更新用户信息(id为空时新增, 否则更新)
     * @param user 用户信息
     * @return 用户id
     */
    String parking_user_save(ParkingUser user) throws Exception;

    /**
     * 删除用户(逻辑删除, 同时释放该用户占用的车位)
     * @param id 用户ID
     * @return
     */
    void parking_user_delete(String id) throws Exception;
}
