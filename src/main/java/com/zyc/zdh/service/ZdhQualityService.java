package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.QualityInfo;
import com.zyc.zdh.entity.QualityRuleInfo;
import com.zyc.zdh.entity.QualityTaskInfo;
import com.zyc.zdh.entity.QuotaInfo;

import java.util.List;

/**
 * 质量检测业务服务
 * 负责质量检测规则、质量检测任务的增删改查(含数据权限校验), 质量报告与指标查询
 * 用户账号及相关信息通过UserContext传入
 */
public interface ZdhQualityService {

    /**
     * 质量检测规则列表(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param qualityRuleInfo 查询条件
     * @return
     */
    List<QualityRuleInfo> listRules(UserContext ctx, QualityRuleInfo qualityRuleInfo) throws Exception;

    /**
     * 新增质量检测规则(含数据权限校验)
     * @param ctx 用户上下文
     * @param qualityRuleInfo 规则信息
     * @return 校验失败原因, null表示成功
     */
    String addRule(UserContext ctx, QualityRuleInfo qualityRuleInfo) throws Exception;

    /**
     * 更新质量检测规则(含数据权限校验, 新旧数据双重校验)
     * @param ctx 用户上下文
     * @param qualityRuleInfo 规则信息
     * @return
     */
    int updateRule(UserContext ctx, QualityRuleInfo qualityRuleInfo) throws Exception;

    /**
     * 质量检测任务列表(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param qualityTaskInfo 查询条件
     * @param rule_code 规则code
     * @return
     */
    List<QualityTaskInfo> listTasks(UserContext ctx, QualityTaskInfo qualityTaskInfo, String rule_code) throws Exception;

    /**
     * 新增质量检测任务(含数据权限校验)
     * @param ctx 用户上下文
     * @param qualityTaskInfo 任务信息
     * @param quality_rule 质量检测规则
     * @param quality_columns 质量检测字段
     * @return
     */
    int addTask(UserContext ctx, QualityTaskInfo qualityTaskInfo, String[] quality_rule, String[] quality_columns) throws Exception;

    /**
     * 更新质量检测任务(含数据权限校验, 新旧数据双重校验)
     * @param ctx 用户上下文
     * @param qualityTaskInfo 任务信息
     * @param quality_rule 质量检测规则
     * @param quality_columns 质量检测字段
     * @return
     */
    int updateTask(UserContext ctx, QualityTaskInfo qualityTaskInfo, String[] quality_rule, String[] quality_columns) throws Exception;

    /**
     * 批量删除质量检测任务(含数据权限校验, 逻辑删除)
     * @param ctx 用户上下文
     * @param ids id数组
     * @return
     */
    int deleteTasks(UserContext ctx, String[] ids) throws Exception;

    /**
     * 指标列表(按当前用户查询)
     * @param ctx 用户上下文
     * @param column_desc 字段描述关键字
     * @param column_alias 字段别名关键字
     * @param company 公司关键字
     * @param section 部门关键字
     * @param service 服务关键字
     * @return
     */
    List<QuotaInfo> listQuota(UserContext ctx, String column_desc, String column_alias, String company, String section, String service) throws Exception;

    /**
     * 质量报告列表(按当前用户查询)
     * @param ctx 用户上下文
     * @param job_context 任务说明关键字
     * @param etl_context ETL说明关键字
     * @param status 状态
     * @return
     */
    List<QualityInfo> listQuality(UserContext ctx, String job_context, String etl_context, String status) throws Exception;

    /**
     * 批量删除质量报告
     * @param ids id数组
     * @return
     */
    int deleteQuality(String[] ids) throws Exception;
}
