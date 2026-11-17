package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.EtlEcharts;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.QuartzJobInfo;
import com.zyc.zdh.entity.TaskGroupLogInstance;
import com.zyc.zdh.entity.TaskLogInstance;
import com.zyc.zdh.entity.ZdhHaInfo;

import java.util.List;
import java.util.Map;

/**
 * 监控业务服务
 * 负责数据权限校验、任务实例/任务组实例查询与删除、杀死/跳过/重试操作、调度任务与总览查询、执行日志查询
 * 用户账号及相关信息通过UserContext传入
 */
public interface ZdhMonitorService {

    /**
     * 调度任务监控统计(含数据权限过滤)
     * @param ctx 用户上下文
     * @return
     */
    List<EtlEcharts> etlEcharts(UserContext ctx) throws Exception;

    /**
     * 当日调度任务监控统计(含数据权限过滤)
     * @param ctx 用户上下文
     * @return
     */
    List<EtlEcharts> etlEchartsCurrent(UserContext ctx) throws Exception;

    /**
     * 任务实例日志列表(按时间范围与状态)
     * @param ctx 用户上下文
     * @param start_time 开始日期
     * @param end_time 结束日期
     * @param status 状态
     * @return
     */
    List<TaskLogInstance> taskLogs(UserContext ctx, String start_time, String end_time, String status) throws Exception;

    /**
     * 批量删除任务实例(含数据权限校验)
     * @param ctx 用户上下文
     * @param ids id数组
     * @return
     */
    int taskLogsDelete(UserContext ctx, String[] ids) throws Exception;

    /**
     * 批量删除任务组实例(含数据权限校验)
     * @param ctx 用户上下文
     * @param ids id数组
     * @return
     */
    int taskGroupLogsDelete(UserContext ctx, String[] ids) throws Exception;

    /**
     * 杀死单个任务(含数据权限校验), 写入杀死操作日志
     * @param ctx 用户上下文
     * @param id 任务实例ID
     * @return
     */
    void killJob(UserContext ctx, String id) throws Exception;

    /**
     * 手动跳过任务(含数据权限校验)
     * @param ctx 用户上下文
     * @param id 任务实例ID
     * @return
     */
    void skipJob(UserContext ctx, String id) throws Exception;

    /**
     * 杀死任务组(含数据权限校验), 同时更新组下任务实例状态并写入杀死操作日志
     * @param ctx 用户上下文
     * @param id 任务组实例ID
     * @return
     */
    void killJobGroup(UserContext ctx, String id) throws Exception;

    /**
     * 重试任务实例(废弃)(含数据权限校验), 按需拉取最新版调度任务配置后重建任务实例
     * @param ctx 用户上下文
     * @param id 任务实例ID
     * @param new_version 是否最新版
     * @return
     */
    void retryJob(UserContext ctx, String id, String new_version) throws Exception;

    /**
     * 重试任务组(含数据权限校验), 按需拉取最新版调度任务配置后重建任务组实例及子任务
     * @param ctx 用户上下文
     * @param id 任务组实例ID
     * @param new_version 是否最新版 true/false
     * @param sub_tasks   重试的子任务,不可为空
     * @return
     */
    void retryJobGroup(UserContext ctx, String id, String new_version, String[] sub_tasks) throws Exception;

    /**
     * 获取正在执行中调度任务(含数据权限过滤)
     * @param ctx 用户上下文
     * @return
     */
    List<QuartzJobInfo> getScheduleTask(UserContext ctx) throws Exception;

    /**
     * 获取spark历史服务器地址
     * @param executor 执行器
     * @return
     */
    ZdhHaInfo getSparkMonitor(String executor) throws Exception;

    /**
     * 获取任务总览统计
     * @return
     */
    Map<String, Object> getTotalNum() throws Exception;

    /**
     * 任务实例列表(含任务组归属权限校验)
     * @param ctx 用户上下文
     * @param status 状态
     * @param group_id 调度任务ID
     * @return
     */
    List<TaskLogInstance> taskLogInstanceList(UserContext ctx, String status, String group_id) throws Exception;

    /**
     * 任务组实例列表(含数据权限过滤)
     * @param ctx 用户上下文
     * @param start_time 开始日期
     * @param end_time 结束日期
     * @param status 状态
     * @param job_id 调度任务ID
     * @return
     */
    List<TaskGroupLogInstance> taskGroupLogInstanceList(UserContext ctx, String start_time, String end_time, String status, String job_id) throws Exception;

    /**
     * 任务组实例列表-分页(含数据权限过滤)
     * @param ctx 用户上下文
     * @param start_time 开始日期
     * @param end_time 结束日期
     * @param status 状态
     * @param limit 分页大小
     * @param offset 偏移量
     * @return
     */
    PageResult<List<TaskGroupLogInstance>> taskGroupLogInstanceList2(UserContext ctx, String start_time, String end_time, String status, int limit, int offset) throws Exception;

    /**
     * 任务组实例列表(按主键集合, 含数据权限校验)
     * @param ctx 用户上下文
     * @param ids id数组
     * @return
     */
    List<TaskGroupLogInstance> taskGroupLogInstanceList3(UserContext ctx, String[] ids) throws Exception;

    /**
     * 获取任务执行日志(mock/mysql/mongodb), del非空时按时间清理日志
     * @param job_id 调度任务ID
     * @param task_log_id 任务实例ID
     * @param start_time 开始时间
     * @param end_time 结束时间
     * @param del 是否清理
     * @param level 日志级别
     * @param log_type 日志类型
     * @return
     */
    String zdhLogs(String job_id, String task_log_id, String start_time, String end_time, String del, String level, String log_type) throws Exception;

    /**
     * 构建下载日志内容
     * @param job_id 调度任务ID
     * @param task_log_id 任务实例ID
     * @return
     */
    String downloadLog(String job_id, String task_log_id) throws Exception;
}
