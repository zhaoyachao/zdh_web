package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.entity.StrategyGroupInfo;
import com.zyc.zdh.entity.StrategyGroupInstance;
import com.zyc.zdh.entity.StrategyInstance;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 智能营销-策略组业务服务
 * 负责数据权限校验、策略组增删改查、策略组实例执行/重启/重试/杀死/跳过、小流量配置、quartz调度管理、版本保存、任务日志下载
 * 用户账号及相关信息通过UserContext传入
 */
public interface StrategyGroupService {

    /**
     * 策略组列表(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param group_context 关键字
     * @param product_code 产品code
     * @param dim_group 维度-归属组
     * @param limit 分页大小
     * @param offset 偏移量
     * @return
     */
    PageResult<List<StrategyGroupInfo>> strategyGroupList(UserContext ctx, String group_context, String product_code, String dim_group, int limit, int offset) throws Exception;

    /**
     * 策略组明细(含产品+归属组权限校验)
     * @param ctx 用户上下文
     * @param id 主键ID
     * @return
     */
    StrategyGroupInfo strategyGroupDetail(UserContext ctx, String id) throws Exception;

    /**
     * 策略组更新(含数据权限校验)
     * @param ctx 用户上下文
     * @param strategyGroupInfo 策略组信息
     * @return
     */
    StrategyGroupInfo strategyGroupUpdate(UserContext ctx, StrategyGroupInfo strategyGroupInfo) throws Exception;

    /**
     * 策略组新增(含数据权限校验)
     * @param ctx 用户上下文
     * @param strategyGroupInfo 策略组信息
     */
    void strategyGroupAdd(UserContext ctx, StrategyGroupInfo strategyGroupInfo) throws Exception;

    /**
     * 策略组删除(含数据权限校验, 逻辑删除)
     * @param ctx 用户上下文
     * @param ids id数组
     */
    void strategyGroupDelete(UserContext ctx, String[] ids) throws Exception;

    /**
     * 策略组手动执行: 生成策略组实例并拆分子策略实例
     * @param strategyGroupInfo 策略组信息(含手动执行开始时间)
     */
    void strategyGroupTaskExecute(StrategyGroupInfo strategyGroupInfo) throws Exception;

    /**
     * 策略组执行列表(含小流量同步状态)
     * @param group_id 策略组id
     * @param group_context 关键字
     * @param limit 分页大小
     * @param offset 偏移量
     * @return
     */
    PageResult<List<StrategyGroupInstance>> strategyGroupInstanceList(String group_id, String group_context, int limit, int offset) throws Exception;

    /**
     * 获取组策略实例信息
     * @param id 主键ID
     * @return
     */
    StrategyGroupInstance strategyGroupInstanceList2(String id) throws Exception;

    /**
     * 策略组实例更新(含数据权限校验)
     * @param ctx 用户上下文
     * @param strategyGroupInstance 策略组实例信息
     * @return
     */
    StrategyGroupInstance strategyGroupInstanceUpdate(UserContext ctx, StrategyGroupInstance strategyGroupInstance) throws Exception;

    /**
     * 获取策略组实例下的所有子策略实例
     * @param strategy_group_instance_id 策略组实例id
     * @param status 策略实例状态
     * @return
     */
    List<StrategyInstance> strategyInstanceList(String strategy_group_instance_id, String status) throws Exception;

    /**
     * 策略组实例重启: 策略信息按原始数据恢复后重新调度(含数据权限校验)
     * @param ctx 用户上下文
     * @param id 策略组实例ID
     */
    void strategyGroupInstanceRestart(UserContext ctx, String id) throws Exception;

    /**
     * 策略组实例重试: 用户可选择重试单独任务
     * @param strategy_group_instance_id 策略组实例id
     * @param sub_tasks 需重试的子任务id(divId)数组
     * @return
     */
    List<StrategyInstance> retryStrategyGroupInstance(String strategy_group_instance_id, String[] sub_tasks) throws Exception;

    /**
     * 根据策略实例任务id获取下载地址
     * @param id 策略实例任务id
     * @return
     */
    String getStrategyTaskDownload(String id) throws Exception;

    /**
     * 策略实例任务日志下载(本地或文件存储)
     * @param response 响应
     * @param id 策略实例任务id
     */
    void strategyTaskDownload(HttpServletResponse response, String id) throws Exception;

    /**
     * 小流量更新
     * @param id 策略组实例id
     * @param small_flow_rate 小流量区间(分号分隔)
     * @return
     */
    StrategyGroupInstance smallFlowRateUpdate(String id, String small_flow_rate) throws Exception;

    /**
     * 小流量-生效: 组内实例小流量配置写入redis
     * @param ids 策略组实例id数组
     */
    void smallFlowRateRefash(String[] ids) throws Exception;

    /**
     * 杀死策略组: 不走策略流转逻辑, 终结当前组下所有的操作
     * @param id 策略组实例ID
     */
    void killJobGroup(String id) throws Exception;

    /**
     * 杀死单个任务
     * @param id 任务实例ID
     */
    void killStrategy(String id) throws Exception;

    /**
     * 手动跳过任务: 更新策略组状态为执行中, 策略实例状态为执行中, 并禁用实例
     * @param id 任务实例ID
     */
    void strategySkip(String id) throws Exception;

    /**
     * 手动重试: 支持按下游依赖联动重试
     * @param id 任务实例ID
     * @param downstream 是否重试下游任务
     */
    void strategyRetry(String id, String downstream) throws Exception;

    /**
     * 自动执行调度任务: 添加调度器并更新quartzjobinfo
     * @param id 策略组id
     * @param reset 废弃
     * @return
     */
    ReturnInfo strategyGroupExecuteQuartz(String id, String reset) throws Exception;

    /**
     * 暂停调度任务(含运行中恢复逻辑)
     * @param ctx 用户上下文
     * @param strategyGroupInfo 策略组信息
     */
    void strategyGroupQuartzPause(UserContext ctx, StrategyGroupInfo strategyGroupInfo) throws Exception;

    /**
     * 删除调度任务
     * @param strategyGroupInfo 策略组信息
     */
    void strategyGroupQuartzDel(StrategyGroupInfo strategyGroupInfo) throws Exception;

    /**
     * 更新优先级: 更新策略组实例下所有子策略实例优先级
     * @param ids 策略组实例id数组
     * @param priority 优先级
     */
    void strategyInstancePriority(String[] ids, String priority) throws Exception;

    /**
     * 策略组版本保存(含数据权限校验)
     * @param ctx 用户上下文
     * @param strategyGroupInfo 策略组信息
     */
    void strategyGroupVersionAdd(UserContext ctx, StrategyGroupInfo strategyGroupInfo) throws Exception;
}
