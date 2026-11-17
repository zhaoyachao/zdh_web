package com.zyc.zdh.service.impl;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.EtlTaskLogMapper;
import com.zyc.zdh.entity.EtlTaskLogInfo;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.service.ZdhEtlLogService;
import com.zyc.zdh.service.ZdhPermissionService;
import com.zyc.zdh.util.Const;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.session.RowBounds;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;

import java.sql.Timestamp;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 日志采集任务业务服务实现
 */
@Service
public class ZdhEtlLogServiceImpl implements ZdhEtlLogService {

    /** 数据权限过滤:无权限时用于占位过滤的值(不存在的维度值,保证查询结果为空) */
    private static final String PERM_FILTER_NONE = "-1";

    @Autowired
    private EtlTaskLogMapper etlTaskLogMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;

    @Override
    public EtlTaskLogInfo selectById(UserContext ctx, String id) throws Exception {
        EtlTaskLogInfo eti = etlTaskLogMapper.selectByPrimaryKey(id);
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, eti.getProduct_code(),
                eti.getDim_group(), Const.ATTR_ACTIONS_SELECT);
        return eti;
    }

    @Override
    public List<EtlTaskLogInfo> selectByParams(UserContext ctx, String log_context,
                                               String product_code, String dim_group) throws Exception {
        Example example = new Example(EtlTaskLogInfo.class);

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
        if (!StringUtils.isEmpty(log_context)) {
            criteria2.andLike("log_context", getLikeCondition(log_context));
            criteria2.orLike("data_sources_output", getLikeCondition(log_context));
            example.and(criteria2);
        }
        example.setOrderByClause("id desc");
        List<EtlTaskLogInfo> list = etlTaskLogMapper.selectByExample(example);
        zdhPermissionService.dynamicAuth(ctx, list);
        return list;
    }

    @Override
    public PageResult<List<EtlTaskLogInfo>> selectByParamsByPage(UserContext ctx, String log_context,
                                                                 String product_code, String dim_group,
                                                                 Integer limit, Integer offset) throws Exception {
        Example example = new Example(EtlTaskLogInfo.class);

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
        if (!StringUtils.isEmpty(log_context)) {
            criteria2.andLike("log_context", getLikeCondition(log_context));
            criteria2.orLike("data_sources_output", getLikeCondition(log_context));
            example.and(criteria2);
        }
        example.setOrderByClause("id desc");

        Integer total = etlTaskLogMapper.selectCountByExample(example);

        List<EtlTaskLogInfo> list = etlTaskLogMapper.selectByExampleAndRowBounds(example, new RowBounds(offset, limit));
        zdhPermissionService.dynamicAuth(ctx, list);

        PageResult<List<EtlTaskLogInfo>> pageResult = new PageResult<>();
        pageResult.setTotal(total);
        pageResult.setRows(list);
        return pageResult;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public int deleteTasks(UserContext ctx, String[] ids) throws Exception {
        zdhPermissionService.checkAttrPermissionByIds(ctx, etlTaskLogMapper, etlTaskLogMapper.getTable(), ids, Const.ATTR_ACTIONS_DEL);
        return etlTaskLogMapper.deleteLogicByIds(etlTaskLogMapper.getTable(), ids, new Timestamp(System.currentTimeMillis()));
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public int addTask(UserContext ctx, EtlTaskLogInfo etlTaskLogInfo) throws Exception {
        etlTaskLogInfo.setOwner(ctx.getOwner());

        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, etlTaskLogInfo.getProduct_code(),
                etlTaskLogInfo.getDim_group(), Const.ATTR_ACTIONS_ADD);

        etlTaskLogInfo.setId(SnowflakeIdWorker.getInstance().nextId() + "");
        etlTaskLogInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
        etlTaskLogInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        etlTaskLogInfo.setIs_delete(Const.NOT_DELETE);

        return etlTaskLogMapper.insertSelective(etlTaskLogInfo);
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public int updateTask(UserContext ctx, EtlTaskLogInfo etlTaskLogInfo) throws Exception {
        etlTaskLogInfo.setOwner(ctx.getOwner());
        etlTaskLogInfo.setIs_delete(Const.NOT_DELETE);
        etlTaskLogInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));

        EtlTaskLogInfo oldEtlTaskLogInfo = etlTaskLogMapper.selectByPrimaryKey(etlTaskLogInfo.getId());

        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, etlTaskLogInfo.getProduct_code(),
                etlTaskLogInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, oldEtlTaskLogInfo.getProduct_code(),
                oldEtlTaskLogInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);

        return etlTaskLogMapper.updateByPrimaryKeySelective(etlTaskLogInfo);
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
     * 模糊查询条件, 返回 %condition% 格式
     */
    private String getLikeCondition(String condition) {
        if (StringUtils.isEmpty(condition)) {
            return condition;
        }
        return "%" + condition + "%";
    }
}
