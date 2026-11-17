package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.GeofenceTask;
import com.zyc.zdh.entity.PageResult;

import java.util.List;

/**
 * 地图围栏任务服务
 * 负责数据权限校验、围栏任务增删改查
 * 用户账号及相关信息通过UserContext传入
 */
public interface GeofenceService {

    /**
     * 围栏任务分页列表(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param context 关键字
     * @param product_code 产品code
     * @param fence_type 围栏类型
     * @param status 状态
     * @param limit 分页大小
     * @param offset 偏移量
     * @return
     */
    PageResult<List<GeofenceTask>> geofence_list_by_page(UserContext ctx, String context, String product_code, String fence_type, String status, int limit, int offset) throws Exception;

    /**
     * 围栏任务明细(含产品权限校验)
     * @param ctx 用户上下文
     * @param id 主键ID
     * @return
     */
    GeofenceTask geofence_detail(UserContext ctx, String id) throws Exception;

    /**
     * 围栏任务新增(含产品权限校验)
     * @param ctx 用户上下文
     * @param task 围栏任务
     * @return
     */
    GeofenceTask geofence_add(UserContext ctx, GeofenceTask task) throws Exception;

    /**
     * 围栏任务更新(含产品权限校验)
     * @param ctx 用户上下文
     * @param task 围栏任务
     * @return
     */
    GeofenceTask geofence_update(UserContext ctx, GeofenceTask task) throws Exception;

    /**
     * 围栏任务删除(含产品权限校验, 逻辑删除)
     * @param ctx 用户上下文
     * @param ids id数组
     * @return
     */
    void geofence_delete(UserContext ctx, String[] ids) throws Exception;
}
