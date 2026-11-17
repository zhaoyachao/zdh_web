package com.zyc.zdh.service.impl;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.EtlTaskMapper;
import com.zyc.zdh.dao.primary.QualityMapper;
import com.zyc.zdh.dao.primary.QualityRuleMapper;
import com.zyc.zdh.dao.primary.QualityTaskMapper;
import com.zyc.zdh.entity.QualityInfo;
import com.zyc.zdh.entity.QualityRuleInfo;
import com.zyc.zdh.entity.QualityTaskInfo;
import com.zyc.zdh.entity.QuotaInfo;
import com.zyc.zdh.entity.UserAndGroupPermissionDimensionValueInfo;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.service.ZdhPermissionService;
import com.zyc.zdh.service.ZdhQualityService;
import com.zyc.zdh.util.Const;
import com.zyc.zdh.util.JsonUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 质量检测业务服务实现
 */
@Service
public class ZdhQualityServiceImpl implements ZdhQualityService {

    /** 数据权限过滤:无权限时用于占位过滤的值(不存在的维度值,保证查询结果为空) */
    private static final String PERM_FILTER_NONE = "-1";

    @Autowired
    private QualityMapper qualityMapper;
    @Autowired
    private QualityRuleMapper qualityRuleMapper;
    @Autowired
    private QualityTaskMapper qualityTaskMapper;
    @Autowired
    private EtlTaskMapper etlTaskMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;

    @Override
    public List<QualityRuleInfo> listRules(UserContext ctx, QualityRuleInfo qualityRuleInfo) throws Exception {
        List<QualityRuleInfo> qualityRuleInfos = new ArrayList<>();
        Example example = new Example(qualityRuleInfo.getClass());
        Example.Criteria criteria = example.createCriteria();
        if (!StringUtils.isEmpty(qualityRuleInfo.getId())) {
            criteria.andEqualTo("id", qualityRuleInfo.getId());
        }
        if (!StringUtils.isEmpty(qualityRuleInfo.getRule_code())) {
            criteria.andLike("rule_code", getLikeCondition(qualityRuleInfo.getRule_code()));
        }
        if (!StringUtils.isEmpty(qualityRuleInfo.getRule_name())) {
            criteria.andLike("rule_name", getLikeCondition(qualityRuleInfo.getRule_name()));
        }

        //通过归属产品控制数据权限
        criteria.andIn("product_code", getPermissionByProduct(ctx));

        if (!StringUtils.isEmpty(qualityRuleInfo.getProduct_code())) {
            criteria.andEqualTo("product_code", qualityRuleInfo.getProduct_code());
        }
        if (!StringUtils.isEmpty(qualityRuleInfo.getDim_group())) {
            criteria.andEqualTo("dim_group", qualityRuleInfo.getDim_group());
        }
        example.setOrderByClause("id desc");
        qualityRuleInfos = qualityRuleMapper.selectByExample(example);
        zdhPermissionService.dynamicAuth(ctx, qualityRuleInfos);

        return qualityRuleInfos;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public String addRule(UserContext ctx, QualityRuleInfo qualityRuleInfo) throws Exception {
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, qualityRuleInfo.getProduct_code(), qualityRuleInfo.getDim_group(), Const.ATTR_ACTIONS_ADD);

        if (StringUtils.isEmpty(qualityRuleInfo.getRule_code())) {
            return "规则code不可为空";
        }
        Example example = new Example(qualityRuleInfo.getClass());
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("rule_code", qualityRuleInfo.getRule_code());
        int count = qualityRuleMapper.selectCountByExample(example);
        if (count > 0) {
            return "规则code已存在,不可重复";
        }
        qualityRuleInfo.setId(SnowflakeIdWorker.getInstance().nextId() + "");
        qualityRuleInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
        qualityRuleInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        qualityRuleInfo.setOwner(ctx.getOwner());
        qualityRuleInfo.setIs_delete(Const.NOT_DELETE);

        qualityRuleMapper.insertSelective(qualityRuleInfo);
        return null;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public int updateRule(UserContext ctx, QualityRuleInfo qualityRuleInfo) throws Exception {
        QualityRuleInfo oldQualityRuleInfo = qualityRuleMapper.selectByPrimaryKey(qualityRuleInfo.getId());
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, qualityRuleInfo.getProduct_code(), qualityRuleInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, oldQualityRuleInfo.getProduct_code(), oldQualityRuleInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);

        qualityRuleInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        qualityRuleInfo.setOwner(ctx.getOwner());
        qualityRuleInfo.setIs_delete(Const.NOT_DELETE);
        return qualityRuleMapper.updateByPrimaryKeySelective(qualityRuleInfo);
    }

    @Override
    public List<QualityTaskInfo> listTasks(UserContext ctx, QualityTaskInfo qualityTaskInfo, String rule_code) throws Exception {
        List<QualityTaskInfo> qualityTaskInfos = new ArrayList<>();
        Example example = new Example(qualityTaskInfo.getClass());
        Example.Criteria criteria = example.createCriteria();
        if (!StringUtils.isEmpty(qualityTaskInfo.getId())) {
            criteria.andEqualTo("id", qualityTaskInfo.getId());
        }

        //通过归属产品控制数据权限
        criteria.andIn("product_code", getPermissionByProduct(ctx));

        if (!StringUtils.isEmpty(qualityTaskInfo.getProduct_code())) {
            criteria.andEqualTo("product_code", qualityTaskInfo.getProduct_code());
        }
        if (!StringUtils.isEmpty(qualityTaskInfo.getDim_group())) {
            criteria.andEqualTo("dim_group", qualityTaskInfo.getDim_group());
        }

        if (!StringUtils.isEmpty(qualityTaskInfo.getQuality_context())) {
            Example.Criteria criteria1 = example.createCriteria();
            criteria1.orLike("quality_context", getLikeCondition(qualityTaskInfo.getQuality_context()));
            criteria1.orLike("data_sources_table_name_input", getLikeCondition(qualityTaskInfo.getQuality_context()));
            criteria1.orLike("data_sources_file_name_input", getLikeCondition(qualityTaskInfo.getQuality_context()));
            criteria1.orLike("data_source_type_input", getLikeCondition(qualityTaskInfo.getQuality_context()));
            criteria1.orLike("quality_rule_config", getLikeCondition(qualityTaskInfo.getQuality_context()));
            example.and(criteria1);
        }
        if (!StringUtils.isEmpty(rule_code)) {
            criteria.andLike("quality_rule_config", getLikeCondition(rule_code));
        }

        qualityTaskInfos = qualityTaskMapper.selectByExample(example);
        zdhPermissionService.dynamicAuth(ctx, qualityTaskInfos);

        return qualityTaskInfos;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public int addTask(UserContext ctx, QualityTaskInfo qualityTaskInfo, String[] quality_rule, String[] quality_columns) throws Exception {
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, qualityTaskInfo.getProduct_code(), qualityTaskInfo.getDim_group(), Const.ATTR_ACTIONS_ADD);

        qualityTaskInfo.setId(SnowflakeIdWorker.getInstance().nextId() + "");
        qualityTaskInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
        qualityTaskInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        qualityTaskInfo.setOwner(ctx.getOwner());
        qualityTaskInfo.setIs_delete(Const.NOT_DELETE);

        List<Map<String, Object>> jsonArray = new ArrayList<>();
        for (int i = 0; i < quality_rule.length; i++) {
            Map<String, Object> jsonObject = new LinkedHashMap<>();
            jsonObject.put("quality_rule", quality_rule[i]);
            jsonObject.put("quality_columns", quality_columns[i]);
            jsonArray.add(jsonObject);
        }
        qualityTaskInfo.setQuality_rule_config(JsonUtil.formatJsonString(jsonArray));
        return qualityTaskMapper.insertSelective(qualityTaskInfo);
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public int updateTask(UserContext ctx, QualityTaskInfo qualityTaskInfo, String[] quality_rule, String[] quality_columns) throws Exception {
        QualityTaskInfo oldQualityTaskInfo = qualityTaskMapper.selectByPrimaryKey(qualityTaskInfo.getId());
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, qualityTaskInfo.getProduct_code(), qualityTaskInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, oldQualityTaskInfo.getProduct_code(), oldQualityTaskInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);

        qualityTaskInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        qualityTaskInfo.setOwner(ctx.getOwner());
        qualityTaskInfo.setIs_delete(Const.NOT_DELETE);

        List<Map<String, Object>> emptyListMap = JsonUtil.createEmptyListMap();
        for (int i = 0; i < quality_rule.length; i++) {
            Map<String, Object> emptyLinkMap = JsonUtil.createEmptyMap();
            emptyLinkMap.put("quality_rule", quality_rule[i]);
            emptyLinkMap.put("quality_columns", quality_columns[i]);
            emptyListMap.add(emptyLinkMap);
        }
        qualityTaskInfo.setQuality_rule_config(JsonUtil.formatJsonString(emptyListMap));
        return qualityTaskMapper.updateByPrimaryKeySelective(qualityTaskInfo);
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public int deleteTasks(UserContext ctx, String[] ids) throws Exception {
        zdhPermissionService.checkAttrPermissionByIds(ctx, qualityTaskMapper, qualityTaskMapper.getTable(), ids, Const.ATTR_ACTIONS_DEL);
        return qualityTaskMapper.deleteLogicByIds(qualityTaskMapper.getTable(), ids, new Timestamp(System.currentTimeMillis()));
    }

    @Override
    public List<QuotaInfo> listQuota(UserContext ctx, String column_desc, String column_alias, String company, String section, String service) throws Exception {
        List<QuotaInfo> etlTaskInfos = new ArrayList<>();
        if (!StringUtils.isEmpty(column_desc)) {
            column_desc = getLikeCondition(column_desc);
        }
        if (!StringUtils.isEmpty(column_alias)) {
            column_alias = getLikeCondition(column_alias);
        }
        if (!StringUtils.isEmpty(company)) {
            company = getLikeCondition(company);
        }
        if (!StringUtils.isEmpty(section)) {
            section = getLikeCondition(section);
        }
        if (!StringUtils.isEmpty(service)) {
            service = getLikeCondition(service);
        }
        etlTaskInfos = etlTaskMapper.selectByColumn(ctx.getOwner(), column_desc, column_alias, company, section, service);
        return etlTaskInfos;
    }

    @Override
    public List<QualityInfo> listQuality(UserContext ctx, String job_context, String etl_context, String status) throws Exception {
        List<QualityInfo> qualities = new ArrayList<>();

        Example example = new Example(QualityInfo.class);
        Example.Criteria criteria = example.createCriteria();
        if (!StringUtils.isEmpty(job_context)) {
            criteria.andLike("job_context", "%" + job_context + "%");
        }
        if (!StringUtils.isEmpty(etl_context)) {
            criteria.andLike("etl_context", "%" + etl_context + "%");
        }
        if (!StringUtils.isEmpty(status)) {
            criteria.andEqualTo("status", status);
        }

        criteria.andEqualTo("owner", ctx.getOwner());

        qualities = qualityMapper.selectByExample(example);

        return qualities;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public int deleteQuality(String[] ids) throws Exception {
        Example example = new Example(QualityInfo.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andIn("id", Arrays.asList(ids));
        return qualityMapper.deleteByExample(example);
    }

    /**
     * 通过归属产品控制数据权限, 返回当前用户绑定的产品code集合
     * @param ctx 用户上下文
     * @return
     */
    private List<String> getPermissionByProduct(UserContext ctx) throws Exception {
        //根据账号,查询归属产品
        UserAndGroupPermissionDimensionValueInfo dim_permission = zdhPermissionService.get_dim_permission(
                ctx.getProductCode(), ctx.getOwner(), ctx.getUserGroup());

        List<String> dim_products = dim_permission.getDim_products();
        if (dim_products != null && dim_products.size() == 0) {
            dim_products.add(PERM_FILTER_NONE);
        }
        return dim_products;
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
