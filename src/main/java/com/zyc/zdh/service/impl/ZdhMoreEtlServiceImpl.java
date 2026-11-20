package com.zyc.zdh.service.impl;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.EtlMoreTaskMapper;
import com.zyc.zdh.entity.EtlMoreTaskInfo;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.service.ZdhMoreEtlService;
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
 * 多源ETL任务业务服务实现
 */
@Service
public class ZdhMoreEtlServiceImpl implements ZdhMoreEtlService {

    @Autowired
    private EtlMoreTaskMapper etlMoreTaskMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;

    @Override
    public EtlMoreTaskInfo detail(UserContext ctx, String id) throws Exception {
        EtlMoreTaskInfo etlMoreTaskInfo = etlMoreTaskMapper.selectByPrimaryKey(id);
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, etlMoreTaskInfo.getProduct_code(), etlMoreTaskInfo.getDim_group(), Const.ATTR_ACTIONS_SELECT);
        return etlMoreTaskInfo;
    }

    @Override
    public List<EtlMoreTaskInfo> listByParams(UserContext ctx, String etl_context, String file_name,
                                              String product_code, String dim_group) throws Exception {
        if (!StringUtils.isEmpty(etl_context)) {
            etl_context = getLikeCondition(etl_context);
        }
        if (!StringUtils.isEmpty(file_name)) {
            file_name = getLikeCondition(file_name);
        }
        Map<String, List<String>> dimMap = zdhPermissionService.dynamicPermissionByProductAndGroup(ctx);
        List<EtlMoreTaskInfo> etlMoreTaskInfos = etlMoreTaskMapper.selectByParams(ctx.getOwner(), etl_context, file_name,
                product_code, dim_group, dimMap.get("product_codes"), dimMap.get("dim_groups"));
        zdhPermissionService.dynamicAuth(ctx, etlMoreTaskInfos);
        return etlMoreTaskInfos;
    }

    @Override
    public PageResult<List<EtlMoreTaskInfo>> listByParamsByPage(UserContext ctx, String etl_context, String file_name,
                                                                String product_code, String dim_group,
                                                                Integer limit, Integer offset) throws Exception {
        if (!StringUtils.isEmpty(etl_context)) {
            etl_context = getLikeCondition(etl_context);
        }
        if (!StringUtils.isEmpty(file_name)) {
            file_name = getLikeCondition(file_name);
        }
        Map<String, List<String>> dimMap = zdhPermissionService.dynamicPermissionByProductAndGroup(ctx);

        Integer total = etlMoreTaskMapper.selectCountByParams(ctx.getOwner(), etl_context, file_name, product_code,
                dim_group, dimMap.get("product_codes"), dimMap.get("dim_groups"));

        List<EtlMoreTaskInfo> etlMoreTaskInfos = etlMoreTaskMapper.selectByParamsAndByPage(ctx.getOwner(), etl_context,
                file_name, product_code, dim_group, dimMap.get("product_codes"), dimMap.get("dim_groups"), limit, offset);
        zdhPermissionService.dynamicAuth(ctx, etlMoreTaskInfos);

        PageResult<List<EtlMoreTaskInfo>> pageResult = new PageResult<>();
        pageResult.setTotal(total);
        pageResult.setRows(etlMoreTaskInfos);
        return pageResult;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public int add(UserContext ctx, EtlMoreTaskInfo etlMoreTaskInfo) throws Exception {
        etlMoreTaskInfo.setOwner(ctx.getOwner());
        etlMoreTaskInfo.setId(SnowflakeIdWorker.getInstance().nextId() + "");
        etlMoreTaskInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
        etlMoreTaskInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        etlMoreTaskInfo.setIs_delete(Const.NOT_DELETE);

        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, etlMoreTaskInfo.getProduct_code(),
                etlMoreTaskInfo.getDim_group(), Const.ATTR_ACTIONS_ADD);
        etlMoreTaskMapper.insertSelective(etlMoreTaskInfo);
        return 1;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public int delete(UserContext ctx, String[] ids) throws Exception {
        zdhPermissionService.checkAttrPermissionByIds(ctx, etlMoreTaskMapper, etlMoreTaskMapper.getTable(), ids, Const.ATTR_ACTIONS_DEL);
        return etlMoreTaskMapper.deleteLogicByIds(etlMoreTaskMapper.getTable(), ids, new Timestamp(System.currentTimeMillis()));
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public int update(UserContext ctx, EtlMoreTaskInfo etlMoreTaskInfo) throws Exception {
        etlMoreTaskInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        etlMoreTaskInfo.setIs_delete(Const.NOT_DELETE);
        etlMoreTaskInfo.setOwner(ctx.getOwner());

        EtlMoreTaskInfo oldEtlMoreTaskInfo = etlMoreTaskMapper.selectByPrimaryKey(etlMoreTaskInfo.getId());

        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, etlMoreTaskInfo.getProduct_code(),
                etlMoreTaskInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, oldEtlMoreTaskInfo.getProduct_code(),
                oldEtlMoreTaskInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);

        etlMoreTaskMapper.updateByPrimaryKeySelective(etlMoreTaskInfo);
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
}
