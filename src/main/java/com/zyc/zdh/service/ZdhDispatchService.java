package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.QrtzSchedulerState;
import com.zyc.zdh.entity.QuartzJobInfo;
import com.zyc.zdh.entity.ReturnInfo;

import java.util.List;

/**
 * 调度业务服务
 * 负责调度任务查询(含数据权限过滤与动态权限)、新增/更新/删除、手动执行(生成任务组实例与依赖关系)、
 * quartz调度开启/暂停/删除、执行器与系统调度任务管理
 * 用户账号及相关信息通过UserContext传入
 */
public interface ZdhDispatchService {

    /**
     * 调度任务列表(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param ids ids数组,可为空
     * @param product_code 产品code
     * @param dim_group 归属组
     * @return 调度任务列表
     */
    List<QuartzJobInfo> list(UserContext ctx, String[] ids, String product_code, String dim_group) throws Exception;

    /**
     * 模糊匹配调度任务明细(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param job_context 调度说明
     * @param etl_context etl任务说明
     * @param status 调度任务状态 create,finish,running,remove,pause
     * @param last_status etl任务状态(废弃)
     * @param product_code 产品code
     * @param dim_group 归属组
     * @return 调度任务列表
     */
    List<QuartzJobInfo> list2(UserContext ctx, String job_context, String etl_context, String status,
                              String last_status, String product_code, String dim_group) throws Exception;

    /**
     * 新增调度任务(含归属组新增权限校验)
     * @param ctx 用户上下文
     * @param quartzJobInfo 调度任务信息
     */
    void add(UserContext ctx, QuartzJobInfo quartzJobInfo) throws Exception;

    /**
     * 批量删除调度任务(逻辑删除,含权限校验)
     * @param ctx 用户上下文
     * @param ids id数组
     * @return 删除行数
     */
    int delete(UserContext ctx, String[] ids) throws Exception;

    /**
     * 更新调度任务(含新旧数据权限校验)
     * reset_last_time非ON时重置last_time
     * @param ctx 用户上下文
     * @param quartzJobInfo 调度任务信息
     * @param reset_last_time 是否重置上次执行时间
     */
    void update(UserContext ctx, QuartzJobInfo quartzJobInfo, String reset_last_time) throws Exception;

    /**
     * 手动执行调度任务(含归属组编辑权限校验)
     * 按表达式解析执行时间,提前生成任务组实例信息,串行时生成组依赖关系
     * @param ctx 用户上下文
     * @param quartzJobInfo 调度任务信息
     * @param reset_count true,false
     * @param concurrency 0:串行,1:并行
     * @param start_time 开始时间
     * @param end_time 结束时间
     * @param sub_tasks 子任务
     */
    void execute(UserContext ctx, QuartzJobInfo quartzJobInfo, String reset_count, String concurrency,
                 String start_time, String end_time, String[] sub_tasks) throws Exception;

    /**
     * 获取执行时间(按表达式解析,不做权限校验)
     * @param quartzJobInfo 调度任务信息
     * @param start_time 开始时间
     * @param end_time 结束时间
     * @return 执行时间列表
     */
    List<String> executeTime(QuartzJobInfo quartzJobInfo, String start_time, String end_time) throws Exception;

    /**
     * 自动执行调度任务(开启quartz调度,含归属组编辑权限校验)
     * reset=1时重置次数并清除上次运行日志id
     * @param ctx 用户上下文
     * @param quartzJobInfo 调度任务信息
     * @param reset 是否重置
     * @return 执行结果
     */
    ReturnInfo executeQuartz(UserContext ctx, QuartzJobInfo quartzJobInfo, String reset) throws Exception;

    /**
     * 暂停/恢复调度任务(含归属组编辑权限校验)
     * 状态为running时恢复任务,否则暂停任务
     * @param ctx 用户上下文
     * @param quartzJobInfo 调度任务信息
     */
    void pause(UserContext ctx, QuartzJobInfo quartzJobInfo) throws Exception;

    /**
     * 删除调度任务(如果是单源ETL的流任务需要做单独处理,含归属组编辑权限校验)
     * @param ctx 用户上下文
     * @param quartzJobInfo 调度任务信息
     */
    void deleteQuartz(UserContext ctx, QuartzJobInfo quartzJobInfo) throws Exception;

    /**
     * 获取server实例列表
     * @return 实例列表
     */
    List<String> listInstances() throws Exception;

    /**
     * 调度器列表
     * @param qrtzSchedulerState 查询条件
     * @return 调度器列表
     */
    List<QrtzSchedulerState> listExecutors(QrtzSchedulerState qrtzSchedulerState) throws Exception;

    /**
     * 更新调度器状态(新增执行器操作记录)
     * @param instance_name 实例名
     * @param status 状态
     */
    void updateExecutorStatus(String instance_name, String status) throws Exception;

    /**
     * 查询系统调度任务列表(检查任务触发器状态)
     * @param instance_name 实例名(模糊匹配任务说明)
     * @return 系统调度任务列表
     */
    List<QuartzJobInfo> listSystemTasks(String instance_name) throws Exception;

    /**
     * 新增系统调度任务(开启告警邮件/短信/zdh通知)
     * @param ctx 用户上下文
     * @param quartzJobInfo 调度任务信息
     */
    void addSystemTask(UserContext ctx, QuartzJobInfo quartzJobInfo) throws Exception;

    /**
     * 更新系统调度任务
     * @param quartzJobInfo 调度任务信息
     */
    void updateSystemTask(QuartzJobInfo quartzJobInfo) throws Exception;

    /**
     * 启用/创建系统调度任务(清理quartz触发器后重新注册)
     * @param id 主键ID
     * @return null=成功, 非null=业务失败信息
     */
    String createSystemTask(String id) throws Exception;

    /**
     * 删除/禁用系统调度任务(is_delete=true时物理删除任务记录)
     * @param id 主键ID
     * @param is_delete 是否物理删除
     * @return null=成功, 非null=业务失败信息
     */
    String deleteSystemTask(String id, String is_delete) throws Exception;
}
