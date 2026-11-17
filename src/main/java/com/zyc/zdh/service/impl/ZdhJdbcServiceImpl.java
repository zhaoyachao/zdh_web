package com.zyc.zdh.service.impl;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.EtlTaskJdbcMapper;
import com.zyc.zdh.dao.primary.EtlTaskUpdateLogsMapper;
import com.zyc.zdh.entity.EtlTaskJdbcInfo;
import com.zyc.zdh.entity.EtlTaskUpdateLogs;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.service.ZdhJdbcService;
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
 * MPP jdbc任务业务服务实现
 */
@Service
public class ZdhJdbcServiceImpl implements ZdhJdbcService {

    @Autowired
    private EtlTaskJdbcMapper etlTaskJdbcMapper;
    @Autowired
    private EtlTaskUpdateLogsMapper etlTaskUpdateLogsMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;

    @Override
    public List<EtlTaskJdbcInfo> listByParams(UserContext ctx, String etl_context, String id,
                                              String product_code, String dim_group) throws Exception {
        if (!StringUtils.isEmpty(etl_context)) {
            etl_context = getLikeCondition(etl_context);
        }
        Map<String, List<String>> dimMap = zdhPermissionService.dynamicPermissionByProductAndGroup(ctx);
        List<EtlTaskJdbcInfo> etlTaskJdbcInfos = etlTaskJdbcMapper.selectByParams(ctx.getOwner(), etl_context, id,
                product_code, dim_group, dimMap.get("product_codes"), dimMap.get("dim_groups"));
        zdhPermissionService.dynamicAuth(ctx, etlTaskJdbcInfos);
        return etlTaskJdbcInfos;
    }

    @Override
    public PageResult<List<EtlTaskJdbcInfo>> listByParamsByPage(UserContext ctx, String etl_context, String id,
                                                                String product_code, String dim_group,
                                                                Integer limit, Integer offset) throws Exception {
        if (!StringUtils.isEmpty(etl_context)) {
            etl_context = getLikeCondition(etl_context);
        }
        Map<String, List<String>> dimMap = zdhPermissionService.dynamicPermissionByProductAndGroup(ctx);

        Integer total = etlTaskJdbcMapper.selectCountByParams(ctx.getOwner(), etl_context, id, product_code,
                dim_group, dimMap.get("product_codes"), dimMap.get("dim_groups"));
        List<EtlTaskJdbcInfo> etlTaskJdbcInfos = etlTaskJdbcMapper.selectByParamsAndByPage(ctx.getOwner(), etl_context,
                id, product_code, dim_group, dimMap.get("product_codes"), dimMap.get("dim_groups"), limit, offset);
        zdhPermissionService.dynamicAuth(ctx, etlTaskJdbcInfos);

        PageResult<List<EtlTaskJdbcInfo>> pageResult = new PageResult<>();
        pageResult.setTotal(total);
        pageResult.setRows(etlTaskJdbcInfos);
        return pageResult;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public int delete(UserContext ctx, String[] ids) throws Exception {
        zdhPermissionService.checkAttrPermissionByIds(ctx, etlTaskJdbcMapper, etlTaskJdbcMapper.getTable(), ids, Const.ATTR_ACTIONS_DEL);
        return etlTaskJdbcMapper.deleteLogicByIds(etlTaskJdbcMapper.getTable(), ids, new Timestamp(System.currentTimeMillis()));
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public int add(UserContext ctx, EtlTaskJdbcInfo etlTaskJdbcInfo) throws Exception {
        String owner = ctx.getOwner();
        etlTaskJdbcInfo.setOwner(owner);
        etlTaskJdbcInfo.setId(SnowflakeIdWorker.getInstance().nextId() + "");
        etlTaskJdbcInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
        etlTaskJdbcInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        etlTaskJdbcInfo.setIs_delete(Const.NOT_DELETE);

        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, etlTaskJdbcInfo.getProduct_code(),
                etlTaskJdbcInfo.getDim_group(), Const.ATTR_ACTIONS_ADD);
        etlTaskJdbcMapper.insertSelective(etlTaskJdbcInfo);

        if (etlTaskJdbcInfo.getUpdate_context() != null && !etlTaskJdbcInfo.getUpdate_context().equals("")) {
            //插入更新日志表
            insertUpdateLogs(etlTaskJdbcInfo.getId(), etlTaskJdbcInfo.getUpdate_context(), owner);
        }
        return 1;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public int update(UserContext ctx, EtlTaskJdbcInfo etlTaskJdbcInfo) throws Exception {
        String owner = ctx.getOwner();
        etlTaskJdbcInfo.setOwner(owner);
        etlTaskJdbcInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        etlTaskJdbcInfo.setIs_delete(Const.NOT_DELETE);

        EtlTaskJdbcInfo oldEtlTaskJdbcInfo = etlTaskJdbcMapper.selectByPrimaryKey(etlTaskJdbcInfo.getId());

        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, etlTaskJdbcInfo.getProduct_code(),
                etlTaskJdbcInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, oldEtlTaskJdbcInfo.getProduct_code(),
                oldEtlTaskJdbcInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);

        etlTaskJdbcMapper.updateByPrimaryKeySelective(etlTaskJdbcInfo);

        if (etlTaskJdbcInfo.getUpdate_context() != null && !etlTaskJdbcInfo.getUpdate_context().equals("")
                && !etlTaskJdbcInfo.getUpdate_context().equals(oldEtlTaskJdbcInfo.getUpdate_context())) {
            //插入更新日志表
            insertUpdateLogs(etlTaskJdbcInfo.getId(), etlTaskJdbcInfo.getUpdate_context(), owner);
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
