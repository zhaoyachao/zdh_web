package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.BeaconFireAlarmGroupInfo;
import com.zyc.zdh.entity.PageResult;

import java.util.List;

/**
 * 烽火台告警组信息服务
 * 负责数据权限校验、告警组信息增删改查、告警组列表查询
 * 用户账号及相关信息通过UserContext传入
 */
public interface BeaconFireAlarmGroupService {

    /**
     * 烽火台告警组信息列表(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param context 关键字
     * @param product_code 产品code
     * @param dim_group 维度-归属组
     * @param limit 分页大小
     * @param offset 偏移量
     * @return
     */
    PageResult<List<BeaconFireAlarmGroupInfo>> beacon_fire_alarm_group_list(UserContext ctx, String context, String product_code, String dim_group, int limit, int offset) throws Exception;

    /**
     * 烽火台告警组信息明细
     * @param id 主键ID
     * @return
     */
    BeaconFireAlarmGroupInfo beacon_fire_alarm_group_detail(String id) throws Exception;

    /**
     * 烽火台告警组信息更新(含数据权限校验, 告警配置由phone/sms/email数组拼接)
     * @param ctx 用户上下文
     * @param beaconFireAlarmGroupInfo 告警组信息
     * @param phone 电话数组
     * @param sms 短信数组
     * @param email 邮箱数组
     * @return
     */
    BeaconFireAlarmGroupInfo beacon_fire_alarm_group_update(UserContext ctx, BeaconFireAlarmGroupInfo beaconFireAlarmGroupInfo, String[] phone, String[] sms, String[] email) throws Exception;

    /**
     * 烽火台告警组信息新增(含数据权限校验, 告警配置由phone/sms/email数组拼接)
     * @param ctx 用户上下文
     * @param beaconFireAlarmGroupInfo 告警组信息
     * @param phone 电话数组
     * @param sms 短信数组
     * @param email 邮箱数组
     * @return
     */
    BeaconFireAlarmGroupInfo beacon_fire_alarm_group_add(UserContext ctx, BeaconFireAlarmGroupInfo beaconFireAlarmGroupInfo, String[] phone, String[] sms, String[] email) throws Exception;

    /**
     * 烽火台告警组信息删除(含数据权限校验, 逻辑删除)
     * @param ctx 用户上下文
     * @param ids id数组
     * @return
     */
    void beacon_fire_alarm_group_delete(UserContext ctx, String[] ids) throws Exception;

    /**
     * 烽火台告警组信息列表(按数据权限过滤, 不分页)
     * @param ctx 用户上下文
     * @param product_code 产品code
     * @param dim_group 归属组
     * @return
     */
    List<BeaconFireAlarmGroupInfo> beacon_fire_alarm_group_list_by_owner(UserContext ctx, String product_code, String dim_group) throws Exception;
}
