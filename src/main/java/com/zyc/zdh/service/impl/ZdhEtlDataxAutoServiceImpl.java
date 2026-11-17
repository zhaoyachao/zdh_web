package com.zyc.zdh.service.impl;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.EtlTaskDataxAutoMapper;
import com.zyc.zdh.entity.EtlTaskDataxAutoInfo;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.service.ZdhEtlDataxAutoService;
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
 * datax ETL任务业务服务实现
 */
@Service
public class ZdhEtlDataxAutoServiceImpl implements ZdhEtlDataxAutoService {

    /** 数据权限过滤:无权限时用于占位过滤的值(不存在的维度值,保证查询结果为空) */
    private static final String PERM_FILTER_NONE = "-1";

    @Autowired
    private EtlTaskDataxAutoMapper etlTaskDataxAutoMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;

    @Override
    public EtlTaskDataxAutoInfo selectById(UserContext ctx, String id) throws Exception {
        EtlTaskDataxAutoInfo eti = etlTaskDataxAutoMapper.selectByPrimaryKey(id);
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, eti.getProduct_code(),
                eti.getDim_group(), Const.ATTR_ACTIONS_SELECT);
        return eti;
    }

    @Override
    public PageResult<List<EtlTaskDataxAutoInfo>> selectByParamsByPage(UserContext ctx, String etl_context, String file_name,
                                                                       String product_code, String dim_group,
                                                                       int limit, int offset) throws Exception {
        Example example = new Example(EtlTaskDataxAutoInfo.class);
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

        if (!StringUtils.isEmpty(etl_context)) {
            Example.Criteria cri2 = example.and();
            cri2.andLike("etl_context", getLikeCondition(etl_context));
        }
        example.setOrderByClause("update_time desc");
        RowBounds rowBounds = new RowBounds(offset, limit);
        int total = etlTaskDataxAutoMapper.selectCountByExample(example);

        List<EtlTaskDataxAutoInfo> etlTaskDataxAutoInfos = etlTaskDataxAutoMapper.selectByExampleAndRowBounds(example, rowBounds);
        zdhPermissionService.dynamicAuth(ctx, etlTaskDataxAutoInfos);

        PageResult<List<EtlTaskDataxAutoInfo>> pageResult = new PageResult<>();
        pageResult.setTotal(total);
        pageResult.setRows(etlTaskDataxAutoInfos);
        return pageResult;
    }

    @Override
    public List<EtlTaskDataxAutoInfo> selectAll(UserContext ctx) throws Exception {
        Example example = new Example(EtlTaskDataxAutoInfo.class);
        Example.Criteria cri = example.createCriteria();
        cri.andEqualTo("is_delete", Const.NOT_DELETE);

        dynamicPermissionByProductAndGroup(ctx, cri);

        example.setOrderByClause("update_time desc");

        return etlTaskDataxAutoMapper.selectByExample(example);
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public int deleteTasks(UserContext ctx, String[] ids) throws Exception {
        zdhPermissionService.checkAttrPermissionByIds(ctx, etlTaskDataxAutoMapper, etlTaskDataxAutoMapper.getTable(), ids, Const.ATTR_ACTIONS_DEL);
        return etlTaskDataxAutoMapper.deleteLogicByIds(etlTaskDataxAutoMapper.getTable(), ids, new Timestamp(System.currentTimeMillis()));
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public int addTask(UserContext ctx, EtlTaskDataxAutoInfo etlTaskDataxAutoInfo) throws Exception {
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, etlTaskDataxAutoInfo.getProduct_code(),
                etlTaskDataxAutoInfo.getDim_group(), Const.ATTR_ACTIONS_ADD);

        etlTaskDataxAutoInfo.setId(SnowflakeIdWorker.getInstance().nextId() + "");
        etlTaskDataxAutoInfo.setOwner(ctx.getOwner());
        etlTaskDataxAutoInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
        etlTaskDataxAutoInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        etlTaskDataxAutoInfo.setIs_delete(Const.NOT_DELETE);

        return etlTaskDataxAutoMapper.insertSelective(etlTaskDataxAutoInfo);
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public int updateTask(UserContext ctx, EtlTaskDataxAutoInfo etlTaskDataxAutoInfo) throws Exception {
        EtlTaskDataxAutoInfo oldEtlTaskDataxAutoInfo = etlTaskDataxAutoMapper.selectByPrimaryKey(etlTaskDataxAutoInfo.getId());

        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, etlTaskDataxAutoInfo.getProduct_code(),
                etlTaskDataxAutoInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, oldEtlTaskDataxAutoInfo.getProduct_code(),
                oldEtlTaskDataxAutoInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);

        etlTaskDataxAutoInfo.setOwner(oldEtlTaskDataxAutoInfo.getOwner());
        etlTaskDataxAutoInfo.setCreate_time(oldEtlTaskDataxAutoInfo.getCreate_time());
        etlTaskDataxAutoInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        etlTaskDataxAutoInfo.setIs_delete(Const.NOT_DELETE);
        return etlTaskDataxAutoMapper.updateByPrimaryKeySelective(etlTaskDataxAutoInfo);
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
