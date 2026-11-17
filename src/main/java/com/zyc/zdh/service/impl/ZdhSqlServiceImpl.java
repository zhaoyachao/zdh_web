package com.zyc.zdh.service.impl;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.EtlTaskUpdateLogsMapper;
import com.zyc.zdh.dao.primary.MetaDatabaseMapper;
import com.zyc.zdh.dao.primary.SqlTaskMapper;
import com.zyc.zdh.dao.primary.ZdhHaInfoMapper;
import com.zyc.zdh.entity.EtlTaskUpdateLogs;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.SqlTaskInfo;
import com.zyc.zdh.entity.meta_database_info;
import com.zyc.zdh.job.JobCommon2;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.service.ZdhPermissionService;
import com.zyc.zdh.service.ZdhSqlService;
import com.zyc.zdh.util.Const;
import com.zyc.zdh.util.HttpUtil;
import com.zyc.zdh.util.JsonUtil;
import com.zyc.zdh.util.LogUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * spark sql任务业务服务实现
 */
@Service
public class ZdhSqlServiceImpl implements ZdhSqlService {

    @Autowired
    private ZdhHaInfoMapper zdhHaInfoMapper;
    @Autowired
    private EtlTaskUpdateLogsMapper etlTaskUpdateLogsMapper;
    @Autowired
    private SqlTaskMapper sqlTaskMapper;
    @Autowired
    private MetaDatabaseMapper metaDatabaseMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;

    @Override
    public List<SqlTaskInfo> listTasks(UserContext ctx, String sql_context, String id, String product_code, String dim_group) throws Exception {
        List<SqlTaskInfo> sqlTaskInfos = new ArrayList<>();
        if (!StringUtils.isEmpty(sql_context)) {
            sql_context = getLikeCondition(sql_context);
        }
        Map<String, List<String>> dimMap = zdhPermissionService.dynamicPermissionByProductAndGroup(ctx);
        sqlTaskInfos = sqlTaskMapper.selectByParams(ctx.getOwner(), sql_context, id, product_code, dim_group, dimMap.get("product_codes"), dimMap.get("dim_groups"));
        zdhPermissionService.dynamicAuth(ctx, sqlTaskInfos);

        return sqlTaskInfos;
    }

    @Override
    public PageResult<List<SqlTaskInfo>> listTasksByPage(UserContext ctx, String sql_context, String id, String product_code, String dim_group,
                                                         Integer limit, Integer offset) throws Exception {
        List<SqlTaskInfo> sqlTaskInfos = new ArrayList<>();
        if (!StringUtils.isEmpty(sql_context)) {
            sql_context = getLikeCondition(sql_context);
        }
        Map<String, List<String>> dimMap = zdhPermissionService.dynamicPermissionByProductAndGroup(ctx);

        Integer total = sqlTaskMapper.selectCountByParams(ctx.getOwner(), sql_context, id, product_code, dim_group, dimMap.get("product_codes"), dimMap.get("dim_groups"));

        sqlTaskInfos = sqlTaskMapper.selectByParamsAndByPage(ctx.getOwner(), sql_context, id, product_code, dim_group, dimMap.get("product_codes"), dimMap.get("dim_groups"), limit, offset);
        zdhPermissionService.dynamicAuth(ctx, sqlTaskInfos);

        PageResult<List<SqlTaskInfo>> pageResult = new PageResult<>();
        pageResult.setTotal(total);
        pageResult.setRows(sqlTaskInfos);

        return pageResult;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public int deleteTasks(UserContext ctx, String[] ids) throws Exception {
        zdhPermissionService.checkAttrPermissionByIds(ctx, sqlTaskMapper, sqlTaskMapper.getTable(), ids, Const.ATTR_ACTIONS_DEL);
        return sqlTaskMapper.deleteLogicByIds(sqlTaskMapper.getTable(), ids, new Timestamp(System.currentTimeMillis()));
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public int addTask(UserContext ctx, SqlTaskInfo sqlTaskInfo) throws Exception {
        String owner = ctx.getOwner();
        sqlTaskInfo.setOwner(owner);

        sqlTaskInfo.setId(SnowflakeIdWorker.getInstance().nextId() + "");
        sqlTaskInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
        sqlTaskInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        sqlTaskInfo.setIs_delete(Const.NOT_DELETE);

        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, sqlTaskInfo.getProduct_code(), sqlTaskInfo.getDim_group(), Const.ATTR_ACTIONS_ADD);

        sqlTaskMapper.insertSelective(sqlTaskInfo);


        if (sqlTaskInfo.getUpdate_context() != null && !sqlTaskInfo.getUpdate_context().equals("")) {
            //插入更新日志表
            EtlTaskUpdateLogs etlTaskUpdateLogs = new EtlTaskUpdateLogs();
            etlTaskUpdateLogs.setId(sqlTaskInfo.getId());
            etlTaskUpdateLogs.setUpdate_context(sqlTaskInfo.getUpdate_context());
            etlTaskUpdateLogs.setUpdate_time(new Timestamp(System.currentTimeMillis()));
            etlTaskUpdateLogs.setOwner(owner);
            etlTaskUpdateLogsMapper.insertSelective(etlTaskUpdateLogs);
        }
        return 1;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public int updateTask(UserContext ctx, SqlTaskInfo sqlTaskInfo) throws Exception {
        String owner = ctx.getOwner();
        sqlTaskInfo.setOwner(owner);
        sqlTaskInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        sqlTaskInfo.setIs_delete(Const.NOT_DELETE);

        SqlTaskInfo oldSqlTaskInfo = sqlTaskMapper.selectByPrimaryKey(sqlTaskInfo.getId());

        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, sqlTaskInfo.getProduct_code(), sqlTaskInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, oldSqlTaskInfo.getProduct_code(), oldSqlTaskInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);

        sqlTaskMapper.updateByPrimaryKeySelective(sqlTaskInfo);

        if (sqlTaskInfo.getUpdate_context() != null && !sqlTaskInfo.getUpdate_context().equals("")
                && !sqlTaskInfo.getUpdate_context().equals(oldSqlTaskInfo.getUpdate_context())) {
            //插入更新日志表
            EtlTaskUpdateLogs etlTaskUpdateLogs = new EtlTaskUpdateLogs();
            etlTaskUpdateLogs.setId(sqlTaskInfo.getId());
            etlTaskUpdateLogs.setUpdate_context(sqlTaskInfo.getUpdate_context());
            etlTaskUpdateLogs.setUpdate_time(new Timestamp(System.currentTimeMillis()));
            etlTaskUpdateLogs.setOwner(owner);
            etlTaskUpdateLogsMapper.insertSelective(etlTaskUpdateLogs);
        }
        return 1;
    }

    @Override
    public void syncMetaDatabases(UserContext ctx) throws Exception {
        String url = JobCommon2.getZdhUrl(zdhHaInfoMapper, "").getZdh_url();
        try {
            String owner = ctx.getOwner();
            String databases = HttpUtil.builder().retryCount(0).postJSON(url + "/show_databases", JsonUtil.formatJsonString(JsonUtil.createEmptyMap()));

            List<meta_database_info> meta_database_infos = new ArrayList<meta_database_info>();

            System.out.println("databases:" + databases);
            List<Object> jary = JsonUtil.toJavaList(databases);
            for (Object o : jary) {
                String tableNames = HttpUtil.builder().retryCount(0).postJSON(url + "/show_tables", "{\"databaseName\":\"" + o.toString() + "\"}");
                List<Object> tableAry = JsonUtil.toJavaList(tableNames);
                meta_database_info meta_database_info_d = new meta_database_info();
                meta_database_info_d.setOwner(owner);
                metaDatabaseMapper.delete(meta_database_info_d);
                if (tableAry.isEmpty()) {
                    meta_database_info meta_database_info = new meta_database_info();
                    meta_database_info.setDb_name(o.toString());
                    meta_database_info.setTb_name("");
                    meta_database_info.setOwner(owner);
                    meta_database_info.setCreate_time(new Timestamp(System.currentTimeMillis()));
                    metaDatabaseMapper.insertSelective(meta_database_info);
                }

                for (Object t : tableAry) {
                    meta_database_info meta_database_info = new meta_database_info();
                    meta_database_info.setDb_name(o.toString());
                    meta_database_info.setTb_name(t.toString());
                    meta_database_info.setOwner(owner);
                    meta_database_info.setCreate_time(new Timestamp(System.currentTimeMillis()));
                    meta_database_infos.add(meta_database_info);
                    metaDatabaseMapper.insertSelective(meta_database_info);
                }
            }
        } catch (Exception e) {
            throw e;
        }
    }

    @Override
    public List<Map<String, Object>> showDatabases(UserContext ctx) throws Exception {
        meta_database_info meta_database_info = new meta_database_info();
        try {
            String owner = ctx.getOwner();
            meta_database_info.setOwner(owner);
            List<meta_database_info> meta_database_infos = metaDatabaseMapper.select(meta_database_info);
            List<Map<String, Object>> jsa = JsonUtil.createEmptyListMap();
            Map<String, String> dbMap = new HashMap<>();

            for (meta_database_info o : meta_database_infos) {
                dbMap.put(o.getDb_name(), "");
                Map<String, Object> jo1 = JsonUtil.createEmptyMap();
                jo1.put("id", o.getDb_name() + "." + o.getTb_name());
                jo1.put("parent", o.getDb_name());
                jo1.put("text", o.getTb_name());
                jsa.add(jo1);
            }

            for (Map.Entry<String, String> entry : dbMap.entrySet()) {
                String dbName = entry.getKey();
                Map<String, Object> jo1 = JsonUtil.createEmptyMap();
                jo1.put("id", dbName);
                jo1.put("parent", "#");
                jo1.put("text", dbName);
                jsa.add(jo1);
            }

            return jsa;

        } catch (Exception e) {
            throw e;
        }
    }

    @Override
    public String descTable(String table) throws Exception {
        String url = JobCommon2.getZdhUrl(zdhHaInfoMapper, "").getZdh_url();
        try {
            Map<String, Object> p = JsonUtil.createEmptyMap();
            p.put("table", table);
            String desc_table = HttpUtil.builder().retryCount(0).postJSON(url + "/desc_table", JsonUtil.formatJsonString(p));
            return desc_table;
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
        }


        return "";
    }

    /**
     * 模糊查询条件, 返回 %condition% 格式
     */
    private String getLikeCondition(String condition) {
        if (StringUtils.isEmpty(condition)) {
            return condition;
        }
        return "%" + condition + "%";
    }
}
