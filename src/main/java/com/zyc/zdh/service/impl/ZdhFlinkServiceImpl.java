package com.zyc.zdh.service.impl;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.EtlTaskFlinkMapper;
import com.zyc.zdh.dao.primary.EtlTaskUpdateLogsMapper;
import com.zyc.zdh.entity.EtlTaskFlinkInfo;
import com.zyc.zdh.entity.EtlTaskUpdateLogs;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.service.ZdhFlinkService;
import com.zyc.zdh.service.ZdhPermissionService;
import com.zyc.zdh.util.Const;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.util.List;
import java.util.Map;

/**
 * FLINK采集任务业务服务实现
 */
@Service
public class ZdhFlinkServiceImpl implements ZdhFlinkService {

    @Autowired
    private EtlTaskFlinkMapper etlTaskFlinkMapper;
    @Autowired
    private EtlTaskUpdateLogsMapper etlTaskUpdateLogsMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;

    @Override
    public List<EtlTaskFlinkInfo> listByParams(UserContext ctx, String sql_context, String id,
                                               String product_code, String dim_group) throws Exception {
        if (!StringUtils.isEmpty(sql_context)) {
            sql_context = getLikeCondition(sql_context);
        }
        Map<String, List<String>> dimMap = zdhPermissionService.dynamicPermissionByProductAndGroup(ctx);
        List<EtlTaskFlinkInfo> sqlTaskInfos = etlTaskFlinkMapper.selectByParams(ctx.getOwner(), sql_context, id,
                product_code, dim_group, dimMap.get("product_codes"), dimMap.get("dim_groups"));
        zdhPermissionService.dynamicAuth(ctx, sqlTaskInfos);
        return sqlTaskInfos;
    }

    @Override
    public PageResult<List<EtlTaskFlinkInfo>> listByParamsByPage(UserContext ctx, String sql_context, String id,
                                                                 String product_code, String dim_group,
                                                                 Integer limit, Integer offset) throws Exception {
        if (!StringUtils.isEmpty(sql_context)) {
            sql_context = getLikeCondition(sql_context);
        }
        Map<String, List<String>> dimMap = zdhPermissionService.dynamicPermissionByProductAndGroup(ctx);

        Integer total = etlTaskFlinkMapper.selectCountByParams(ctx.getOwner(), sql_context, id, product_code,
                dim_group, dimMap.get("product_codes"), dimMap.get("dim_groups"));

        List<EtlTaskFlinkInfo> sqlTaskInfos = etlTaskFlinkMapper.selectByParamsAndByPage(ctx.getOwner(), sql_context,
                id, product_code, dim_group, dimMap.get("product_codes"), dimMap.get("dim_groups"), limit, offset);
        zdhPermissionService.dynamicAuth(ctx, sqlTaskInfos);

        PageResult<List<EtlTaskFlinkInfo>> pageResult = new PageResult<>();
        pageResult.setTotal(total);
        pageResult.setRows(sqlTaskInfos);
        return pageResult;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public int delete(UserContext ctx, String[] ids) throws Exception {
        zdhPermissionService.checkAttrPermissionByIds(ctx, etlTaskFlinkMapper, etlTaskFlinkMapper.getTable(), ids, Const.ATTR_ACTIONS_DEL);
        return etlTaskFlinkMapper.deleteLogicByIds(etlTaskFlinkMapper.getTable(), ids, new Timestamp(System.currentTimeMillis()));
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public int add(UserContext ctx, EtlTaskFlinkInfo etlTaskFlinkInfo) throws Exception {
        String owner = ctx.getOwner();
        etlTaskFlinkInfo.setOwner(owner);
        etlTaskFlinkInfo.setId(SnowflakeIdWorker.getInstance().nextId() + "");
        etlTaskFlinkInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
        etlTaskFlinkInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        etlTaskFlinkInfo.setIs_delete(Const.NOT_DELETE);

        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, etlTaskFlinkInfo.getProduct_code(),
                etlTaskFlinkInfo.getDim_group(), Const.ATTR_ACTIONS_ADD);

        etlTaskFlinkMapper.insertSelective(etlTaskFlinkInfo);

        if (etlTaskFlinkInfo.getUpdate_context() != null && !etlTaskFlinkInfo.getUpdate_context().equals("")) {
            //插入更新日志表
            insertUpdateLogs(etlTaskFlinkInfo.getId(), etlTaskFlinkInfo.getUpdate_context(), owner);
        }
        return 1;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public int update(UserContext ctx, EtlTaskFlinkInfo etlTaskFlinkInfo) throws Exception {
        String owner = ctx.getOwner();
        etlTaskFlinkInfo.setOwner(owner);
        etlTaskFlinkInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        etlTaskFlinkInfo.setIs_delete(Const.NOT_DELETE);

        EtlTaskFlinkInfo oldEtlTaskFlinkInfo = etlTaskFlinkMapper.selectByPrimaryKey(etlTaskFlinkInfo.getId());

        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, etlTaskFlinkInfo.getProduct_code(),
                etlTaskFlinkInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, oldEtlTaskFlinkInfo.getProduct_code(),
                oldEtlTaskFlinkInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);

        etlTaskFlinkMapper.updateByPrimaryKeySelective(etlTaskFlinkInfo);

        if (etlTaskFlinkInfo.getUpdate_context() != null && !etlTaskFlinkInfo.getUpdate_context().equals("")
                && !etlTaskFlinkInfo.getUpdate_context().equals(oldEtlTaskFlinkInfo.getUpdate_context())) {
            //插入更新日志表
            insertUpdateLogs(etlTaskFlinkInfo.getId(), etlTaskFlinkInfo.getUpdate_context(), owner);
        }
        return 1;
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
    private void insertUpdateLogs(String id, String update_context, String owner) {
        EtlTaskUpdateLogs etlTaskUpdateLogs = new EtlTaskUpdateLogs();
        etlTaskUpdateLogs.setId(id);
        etlTaskUpdateLogs.setUpdate_context(update_context);
        etlTaskUpdateLogs.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        etlTaskUpdateLogs.setOwner(owner);
        etlTaskUpdateLogsMapper.insertSelective(etlTaskUpdateLogs);
    }
}
