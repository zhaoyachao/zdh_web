package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.RiskEventInfo;
import com.zyc.zdh.entity.RiskLog;
import com.zyc.zdh.entity.StrategyGroupInstance;

import java.util.List;
import java.util.Map;

/**
 * 风控事件信息服务
 * 负责数据权限校验、风控事件增删改查、风控测试调用、策略组实例执行结果查询
 * 用户账号及相关信息通过UserContext传入
 */
public interface RiskEventService {

    /**
     * 风控测试: 组装参数并签名后转发到ship服务
     * @param uid 用户id
     * @param data_node 数据节点
     * @param scene 场景
     * @param source 来源
     * @param id_type id类型
     * @param param 参数
     * @return
     */
    Map<String, Object> riskTest(String uid, String data_node, String scene, String source, String id_type, String param) throws Exception;

    /**
     * 风控事件信息列表(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param context 关键字
     * @param product_code 产品code
     * @param dim_group 维度-归属组
     * @return
     */
    List<RiskEventInfo> riskEventList(UserContext ctx, String context, String product_code, String dim_group) throws Exception;

    /**
     * 风控事件信息明细(含产品权限校验)
     * @param ctx 用户上下文
     * @param id 主键ID
     * @return
     */
    RiskEventInfo riskEventDetail(UserContext ctx, String id) throws Exception;

    /**
     * 风控事件信息更新
     * @param riskEventInfo 事件信息
     * @param param_code 参数code数组
     * @param param_context 参数说明数组
     * @param param_type 参数类型数组
     * @param param_operate 参数操作数组
     * @param param_value 参数值数组
     * @return
     */
    RiskEventInfo riskEventUpdate(UserContext ctx, RiskEventInfo riskEventInfo, String[] param_code, String[] param_context, String[] param_type, String[] param_operate, String[] param_value) throws Exception;

    /**
     * 风控事件信息新增
     * @param ctx 用户上下文
     * @param riskEventInfo 事件信息
     * @param param_code 参数code数组
     * @param param_context 参数说明数组
     * @param param_type 参数类型数组
     * @param param_operate 参数操作数组
     * @param param_value 参数值数组
     * @return
     */
    RiskEventInfo riskEventAdd(UserContext ctx, RiskEventInfo riskEventInfo, String[] param_code, String[] param_context, String[] param_type, String[] param_operate, String[] param_value) throws Exception;

    /**
     * 风控事件信息删除(含数据权限校验, 逻辑删除)
     * @param ctx 用户上下文
     * @param ids id数组
     */
    void riskEventDelete(UserContext ctx, String[] ids) throws Exception;

    /**
     * 根据code查询风控事件明细
     * @param event_code 事件code
     * @param product_code 产品code
     * @return
     */
    RiskEventInfo riskEventDetailByCode(UserContext ctx, String event_code, String product_code) throws Exception;

    /**
     * 根据请求id获取命中的策略组实例id
     * @param request_id 请求id
     * @return
     */
    PageResult<List<RiskLog>> riskStrategyGroupInstanceByRequestId(UserContext ctx, String request_id, int limit, int offset) throws Exception;

    /**
     * 根据请求id与策略组实例id获取风控执行结果
     * @param request_id 请求id
     * @param strategy_group_instance_id 策略组实例id
     * @return
     */
    Map<String, Object> riskResultByRequestIdAndStrategyGroupInstanceId(UserContext ctx, String log_id, String request_id, String strategy_group_instance_id) throws Exception;
}
