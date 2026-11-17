package com.zyc.zdh.service.impl;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.DataSourcesMapper;
import com.zyc.zdh.dao.primary.EtlTaskBatchMapper;
import com.zyc.zdh.dao.primary.EtlTaskUpdateLogsMapper;
import com.zyc.zdh.entity.DataSourcesInfo;
import com.zyc.zdh.entity.EtlTaskBatchInfo;
import com.zyc.zdh.entity.EtlTaskInfo;
import com.zyc.zdh.entity.EtlTaskUpdateLogs;
import com.zyc.zdh.entity.column_data;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.service.EtlTaskService;
import com.zyc.zdh.service.ZdhEtlBatchService;
import com.zyc.zdh.service.ZdhPermissionService;
import com.zyc.zdh.util.Const;
import com.zyc.zdh.util.DBUtil;
import com.zyc.zdh.util.JsonUtil;
import com.zyc.zdh.util.LogUtil;
import com.zyc.zdh.util.MapStructMapper;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 批量任务业务服务实现
 */
@Service
public class ZdhEtlBatchServiceImpl implements ZdhEtlBatchService {

    /** 数据权限过滤:无权限时用于占位过滤的值(不存在的维度值,保证查询结果为空) */
    private static final String PERM_FILTER_NONE = "-1";

    @Autowired
    private EtlTaskService etlTaskService;
    @Autowired
    private EtlTaskBatchMapper etlTaskBatchMapper;
    @Autowired
    private EtlTaskUpdateLogsMapper etlTaskUpdateLogsMapper;
    @Autowired
    private DataSourcesMapper dataSourcesMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;

    @Override
    public EtlTaskBatchInfo selectById(UserContext ctx, String id) throws Exception {
        EtlTaskBatchInfo eti = etlTaskBatchMapper.selectByPrimaryKey(id);
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, eti.getProduct_code(),
                eti.getDim_group(), Const.ATTR_ACTIONS_SELECT);
        return eti;
    }

    @Override
    public List<EtlTaskBatchInfo> selectByParams(UserContext ctx, String etl_context,
                                                 String product_code, String dim_group) throws Exception {
        Example example = new Example(EtlTaskBatchInfo.class);

        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        //动态增加数据权限控制
        dynamicPermissionByProductAndGroup(ctx, criteria);

        if(!StringUtils.isEmpty(product_code)){
            criteria.andEqualTo("product_code", product_code);
        }
        if(!StringUtils.isEmpty(dim_group)){
            criteria.andEqualTo("dim_group", dim_group);
        }

        Example.Criteria criteria2 = example.createCriteria();
        if (!StringUtils.isEmpty(etl_context)) {
            criteria2.andLike("etl_pre_context", getLikeCondition(etl_context));
            criteria2.orLike("etl_suffix_context", getLikeCondition(etl_context));
            example.and(criteria2);
        }
        example.setOrderByClause("id desc");
        List<EtlTaskBatchInfo> list = etlTaskBatchMapper.selectByExample(example);
        zdhPermissionService.dynamicAuth(ctx, list);
        return list;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public int deleteTasks(UserContext ctx, String[] ids) throws Exception {
        zdhPermissionService.checkAttrPermissionByIds(ctx, etlTaskBatchMapper, etlTaskBatchMapper.getTable(), ids, Const.ATTR_ACTIONS_DEL);
        return etlTaskBatchMapper.deleteLogicByIds(etlTaskBatchMapper.getTable(), ids, new Timestamp(System.currentTimeMillis()));
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public int addTask(UserContext ctx, EtlTaskBatchInfo etlTaskBatchInfo) throws Exception {
        String owner = ctx.getOwner();
        etlTaskBatchInfo.setOwner(owner);

        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, etlTaskBatchInfo.getProduct_code(),
                etlTaskBatchInfo.getDim_group(), Const.ATTR_ACTIONS_ADD);

        etlTaskBatchInfo.setId(SnowflakeIdWorker.getInstance().nextId() + "");
        etlTaskBatchInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
        etlTaskBatchInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        etlTaskBatchInfo.setIs_delete(Const.NOT_DELETE);
        etlTaskBatchInfo.setStatus(Const.BATCH_INIT);
        int rows = etlTaskBatchMapper.insertSelective(etlTaskBatchInfo);

        insertUpdateLogs(etlTaskBatchInfo.getId(), owner, etlTaskBatchInfo.getUpdate_context(), new Timestamp(System.currentTimeMillis()));
        return rows;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public int updateTask(UserContext ctx, EtlTaskBatchInfo etlTaskBatchInfo) throws Exception {
        String owner = ctx.getOwner();
        etlTaskBatchInfo.setOwner(owner);
        etlTaskBatchInfo.setIs_delete(Const.NOT_DELETE);
        etlTaskBatchInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));

        //获取旧数据用于权限校验与更新说明对比
        EtlTaskBatchInfo oldEtlTaskBatchInfo = etlTaskBatchMapper.selectByPrimaryKey(etlTaskBatchInfo.getId());

        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, etlTaskBatchInfo.getProduct_code(),
                etlTaskBatchInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, oldEtlTaskBatchInfo.getProduct_code(),
                oldEtlTaskBatchInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);

        int rows = etlTaskBatchMapper.updateByPrimaryKeySelective(etlTaskBatchInfo);

        if (etlTaskBatchInfo.getUpdate_context() != null && !etlTaskBatchInfo.getUpdate_context().equals("")
                && !StringUtils.equals(etlTaskBatchInfo.getUpdate_context(),
                oldEtlTaskBatchInfo == null ? null : oldEtlTaskBatchInfo.getUpdate_context())) {
            //插入更新日志表
            insertUpdateLogs(etlTaskBatchInfo.getId(), owner, etlTaskBatchInfo.getUpdate_context(), new Timestamp(System.currentTimeMillis()));
        }
        return rows;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public List<String> createTasks(UserContext ctx, EtlTaskBatchInfo etlTaskBatchInfo) throws Exception {
        EtlTaskBatchInfo etbi = etlTaskBatchMapper.selectByPrimaryKey(etlTaskBatchInfo);

        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, etbi.getProduct_code(), etbi.getDim_group(), Const.ATTR_ACTIONS_ADD);
        //校验状态
        if (!etbi.getStatus().equalsIgnoreCase(Const.BATCH_INIT) && !etbi.getStatus().equalsIgnoreCase(Const.BATCH_FAIL)) {
            throw new Exception("批量任务状态必须是未执行或失败");
        }
        //校验数据源是否JDBC类型
        if (!etbi.getData_source_type_input().equalsIgnoreCase("jdbc")) {
            throw new Exception("批量任务输入数据源必须是JDBC类型");
        }

        //拉取JDBC下满足的表
        DataSourcesInfo dataSourcesInfo = dataSourcesMapper.selectByPrimaryKey(etbi.getData_sources_choose_input());

        List<String> tables = new DBUtil().R3(dataSourcesInfo.getDriver(), dataSourcesInfo.getUrl(), dataSourcesInfo.getUsername(),
                dataSourcesInfo.getPassword(), "");
        List<String> tab = new ArrayList<>();
        for (String table : tables) {
            if (StringUtils.isEmpty(etbi.getData_sources_file_name_input()) || table.matches(etbi.getData_sources_file_name_input())) {
                tab.add(table);
            }
        }

        etbi.setStatus(Const.BATCH_RUNNING);
        etbi.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        etlTaskBatchMapper.updateByPrimaryKeySelective(etbi);

        //生成单源ETL
        for (String table : tab) {
            EtlTaskInfo eti = MapStructMapper.INSTANCE.etlTaskBatchInfoToEtlTaskInfo(etbi);
            eti.setId(SnowflakeIdWorker.getInstance().nextId() + "");
            eti.setEtl_context(etbi.getEtl_pre_context() + "_" + table);
            if (!StringUtils.isEmpty(etbi.getEtl_suffix_context())) {
                eti.setEtl_context(etbi.getEtl_pre_context() + "_" + table + "_" + etbi.getEtl_suffix_context());
            }

            eti.setData_sources_table_name_input(table);
            eti.setData_sources_file_name_input(table);

            List<column_data> cds = new ArrayList<>();
            List<String> cols = schema(dataSourcesInfo, table);
            for (String col : cols) {
                column_data cd = new column_data();
                cd.setColumn_expr(col);
                cd.setColumn_alias(col);
                cd.setColumn_type("string");
                cd.setColumn_md5(SnowflakeIdWorker.getInstance().nextId() + "");
                cds.add(cd);
            }

            eti.setData_sources_table_columns(StringUtils.join(cols, ","));
            eti.setData_sources_file_columns(StringUtils.join(cols, ","));
            eti.setColumn_datas(JsonUtil.formatJsonString(cds));

            eti.setData_sources_table_name_output(table);
            eti.setData_sources_file_name_output(table);

            etlTaskService.insert(eti);
        }
        etbi.setStatus(Const.BATCH_SUCCESS);
        etbi.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        etlTaskBatchMapper.updateByPrimaryKeySelective(etbi);

        return tab;
    }

    /**
     * 通过归属产品+归属组双重控制数据权限(内联自BaseController.dynamicPermissionByProductAndGroup, 语义不变)
     */
    private void dynamicPermissionByProductAndGroup(UserContext ctx, Example.Criteria criteria) throws Exception {
        Map<String, List<String>> dimMap = zdhPermissionService.dynamicPermissionByProductAndGroup(ctx);
        criteria.andIn("dim_group", dimMap.getOrDefault("dim_groups", Collections.singletonList(PERM_FILTER_NONE)));
        criteria.andIn("product_code", dimMap.getOrDefault("product_codes", Collections.singletonList(PERM_FILTER_NONE)));
    }

    /**
     * 获取表的schema
     */
    private List<String> schema(DataSourcesInfo dataSourcesInfo, String table_name) {

        try {
            return new DBUtil().R4(dataSourcesInfo.getDriver(), dataSourcesInfo.getUrl(), dataSourcesInfo.getUsername(), dataSourcesInfo.getPassword(),
                    "select * from " + table_name + " where 1=2 limit 1", table_name);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return new ArrayList<String>();
        }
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

    /**
     * 插入更新日志
     */
    private void insertUpdateLogs(String id, String owner, String update_context, Timestamp update_time) {
        if (StringUtils.isEmpty(update_context)) {
            return;
        }
        EtlTaskUpdateLogs etlTaskUpdateLogs = new EtlTaskUpdateLogs();
        etlTaskUpdateLogs.setId(id);
        etlTaskUpdateLogs.setUpdate_context(update_context);
        etlTaskUpdateLogs.setUpdate_time(update_time);
        etlTaskUpdateLogs.setOwner(owner);
        etlTaskUpdateLogsMapper.insertSelective(etlTaskUpdateLogs);
    }
}
