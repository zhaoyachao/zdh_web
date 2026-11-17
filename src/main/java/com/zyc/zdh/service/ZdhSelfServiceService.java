package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.SelfHistory;

import java.util.List;
import java.util.Map;

/**
 * 自助服务业务服务
 * 负责自助历史记录的增删改查(按用户归属过滤), 自助SQL执行
 * 用户账号及相关信息通过UserContext传入
 */
public interface ZdhSelfServiceService {

    /**
     * 自助服务列表(按当前用户查询)
     * @param ctx 用户上下文
     * @param history_context 关键字
     * @return
     */
    List<SelfHistory> listHistory(UserContext ctx, String history_context) throws Exception;

    /**
     * 自助服务明细
     * @param id id
     * @return
     */
    SelfHistory detail(String id) throws Exception;

    /**
     * 自助服务更新(保留原归属人与创建时间)
     * @param selfHistory 历史记录
     * @return 校验失败原因, null表示成功
     */
    String updateHistory(SelfHistory selfHistory) throws Exception;

    /**
     * 自助服务新增
     * @param ctx 用户上下文
     * @param selfHistory 历史记录
     * @return 校验失败原因, null表示成功
     */
    String addHistory(UserContext ctx, SelfHistory selfHistory) throws Exception;

    /**
     * 自助服务删除(逻辑删除)
     * @param ids id数组
     * @return
     */
    int deleteHistory(String[] ids) throws Exception;

    /**
     * 自助服务执行SQL查询
     * @param etl_sql 执行SQL
     * @param data_sources_choose_input 数据源id
     * @return
     */
    List<Map<String, Object>> executeQuery(String etl_sql, String data_sources_choose_input) throws Exception;
}
