package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.BeaconFireAlarmMsgInfo;
import com.zyc.zdh.entity.PageResult;

import java.util.List;

/**
 * 烽火台告警信息服务
 * 负责数据权限校验、告警信息列表查询与删除
 * 用户账号及相关信息通过UserContext传入
 */
public interface BeaconFireAlarmMsgService {

    /**
     * 烽火台告警信息列表(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param context 关键字
     * @param product_code 产品code
     * @param dim_group 维度-归属组
     * @param limit 分页大小
     * @param offset 偏移量
     * @return
     */
    PageResult<List<BeaconFireAlarmMsgInfo>> beacon_fire_alarm_msg_list(UserContext ctx, String context, String product_code, String dim_group, int limit, int offset) throws Exception;

    /**
     * 烽火台告警信息删除(含数据权限校验, 逻辑删除)
     * @param ctx 用户上下文
     * @param ids id数组
     * @return
     */
    void beacon_fire_alarm_msg_delete(UserContext ctx, String[] ids) throws Exception;
}
