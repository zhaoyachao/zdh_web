package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.BeaconFireInfo;
import com.zyc.zdh.entity.PageResult;

import java.util.List;

/**
 * 烽火台信息服务
 * 负责数据权限校验、烽火台信息增删改查、告警任务开启/关闭
 * 用户账号及相关信息通过UserContext传入
 */
public interface BeaconFireService {

    /**
     * 烽火台信息列表(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param context 关键字
     * @param product_code 产品code
     * @param dim_group 维度-归属组
     * @param limit 分页大小
     * @param offset 偏移量
     * @return
     */
    PageResult<List<BeaconFireInfo>> beacon_fire_list(UserContext ctx, String context, String product_code, String dim_group, int limit, int offset) throws Exception;

    /**
     * 烽火台信息明细
     * @param id 主键ID
     * @return
     */
    BeaconFireInfo beacon_fire_detail(String id) throws Exception;

    /**
     * 烽火台信息更新(含数据权限校验)
     * @param ctx 用户上下文
     * @param beaconFireInfo 烽火台信息
     * @return
     */
    BeaconFireInfo beacon_fire_update(UserContext ctx, BeaconFireInfo beaconFireInfo) throws Exception;

    /**
     * 烽火台信息新增(含数据权限校验)
     * @param ctx 用户上下文
     * @param beaconFireInfo 烽火台信息
     * @return
     */
    BeaconFireInfo beacon_fire_add(UserContext ctx, BeaconFireInfo beaconFireInfo) throws Exception;

    /**
     * 烽火台信息删除(含数据权限校验, 逻辑删除)
     * @param ctx 用户上下文
     * @param ids id数组
     * @return
     */
    void beacon_fire_delete(UserContext ctx, String[] ids) throws Exception;

    /**
     * 告警任务-开启/关闭
     * @param id 主键ID
     * @param status 状态
     * @return
     */
    BeaconFireInfo beacon_fire_status(String id, String status) throws Exception;
}
