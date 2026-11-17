package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.SqlTaskInfo;

import java.util.List;
import java.util.Map;

/**
 * spark sql任务业务服务
 * 负责sql任务的增删改查(含数据权限校验), 元数据同步与数据仓库库表查询
 * 用户账号及相关信息通过UserContext传入
 */
public interface ZdhSqlService {

    /**
     * 模糊查询Sql任务(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param sql_context sql任务说明关键字
     * @param id sql任务id
     * @param product_code 产品code
     * @param dim_group 维度-归属组
     * @return
     */
    List<SqlTaskInfo> listTasks(UserContext ctx, String sql_context, String id, String product_code, String dim_group) throws Exception;

    /**
     * 分页模糊查询Sql任务(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param sql_context sql任务说明关键字
     * @param id sql任务id
     * @param product_code 产品code
     * @param dim_group 维度-归属组
     * @param limit 分页大小
     * @param offset 偏移量
     * @return
     */
    PageResult<List<SqlTaskInfo>> listTasksByPage(UserContext ctx, String sql_context, String id, String product_code, String dim_group,
                                                  Integer limit, Integer offset) throws Exception;

    /**
     * 批量删除sql任务(含数据权限校验, 逻辑删除)
     * @param ctx 用户上下文
     * @param ids id数组
     * @return
     */
    int deleteTasks(UserContext ctx, String[] ids) throws Exception;

    /**
     * 新增sql任务(含数据权限校验, 含更新日志写入)
     * @param ctx 用户上下文
     * @param sqlTaskInfo 任务信息
     * @return
     */
    int addTask(UserContext ctx, SqlTaskInfo sqlTaskInfo) throws Exception;

    /**
     * 更新sql任务(含数据权限校验, 新旧数据双重校验, 含更新日志写入)
     * @param ctx 用户上下文
     * @param sqlTaskInfo 任务信息
     * @return
     */
    int updateTask(UserContext ctx, SqlTaskInfo sqlTaskInfo) throws Exception;

    /**
     * 加载元数据信息: 从后台服务同步数据仓库库表到本地元数据表(按当前用户归属)
     * @param ctx 用户上下文
     */
    void syncMetaDatabases(UserContext ctx) throws Exception;

    /**
     * 查询当前数据仓库的所有库表, 组装为树形结构
     * @param ctx 用户上下文
     * @return
     */
    List<Map<String, Object>> showDatabases(UserContext ctx) throws Exception;

    /**
     * 获取表结构说明(转调后台服务)
     * @param table 表名
     * @return
     */
    String descTable(String table) throws Exception;
}
