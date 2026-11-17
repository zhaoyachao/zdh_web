package com.zyc.zdh.service.impl;

import com.alibaba.druid.util.JdbcUtils;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.DataSourcesMapper;
import com.zyc.zdh.dao.primary.EtlTaskKettleMapper;
import com.zyc.zdh.entity.DataSourcesInfo;
import com.zyc.zdh.entity.EtlTaskKettleInfo;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.service.EtlTaskKettleService;
import com.zyc.zdh.service.ZdhPermissionService;
import com.zyc.zdh.util.Const;
import com.zyc.zdh.util.KettleUtil;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.session.RowBounds;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * kettle任务业务服务实现
 */
@Service
public class EtlTaskKettleServiceImpl implements EtlTaskKettleService {

    /** 数据权限过滤:无权限时用于占位过滤的值(不存在的维度值,保证查询结果为空) */
    private static final String PERM_FILTER_NONE = "-1";

    @Autowired
    private EtlTaskKettleMapper etlTaskKettleMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;
    @Autowired
    private DataSourcesMapper dataSourcesMapper;

    @Override
    public List<EtlTaskKettleInfo> selectByParams(UserContext ctx, String context, String product_code, String dim_group) throws Exception {
        Example example = new Example(EtlTaskKettleInfo.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        applyPermissionFilter(ctx, criteria);

        if (!StringUtils.isEmpty(product_code)) {
            criteria.andEqualTo("product_code", product_code);
        }
        if (!StringUtils.isEmpty(dim_group)) {
            criteria.andEqualTo("dim_group", dim_group);
        }

        Example.Criteria criteria2 = example.createCriteria();
        if (!StringUtils.isEmpty(context)) {
            criteria2.orLike("etl_context", getLikeCondition(context));
            criteria2.orLike("kettle_repository_path", getLikeCondition(context));
            example.and(criteria2);
        }
        example.setOrderByClause("id desc");
        List<EtlTaskKettleInfo> etlTaskKettleInfos = etlTaskKettleMapper.selectByExample(example);
        zdhPermissionService.dynamicAuth(ctx, etlTaskKettleInfos);

        return etlTaskKettleInfos;
    }

    @Override
    public PageResult<List<EtlTaskKettleInfo>> selectByParamsByPage(UserContext ctx, String context, String product_code,
                                                                    String dim_group, int limit, int offset) throws Exception {
        Example example = new Example(EtlTaskKettleInfo.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);

        applyPermissionFilter(ctx, criteria);

        if (!StringUtils.isEmpty(product_code)) {
            criteria.andEqualTo("product_code", product_code);
        }
        if (!StringUtils.isEmpty(dim_group)) {
            criteria.andEqualTo("dim_group", dim_group);
        }

        Example.Criteria criteria2 = example.createCriteria();
        if (!StringUtils.isEmpty(context)) {
            criteria2.orLike("context", getLikeCondition(context));
            example.and(criteria2);
        }
        example.setOrderByClause("id desc");
        RowBounds rowBounds = new RowBounds(offset, limit);
        int total = etlTaskKettleMapper.selectCountByExample(example);

        List<EtlTaskKettleInfo> etlTaskKettleInfos = etlTaskKettleMapper.selectByExampleAndRowBounds(example, rowBounds);
        zdhPermissionService.dynamicAuth(ctx, etlTaskKettleInfos);

        PageResult<List<EtlTaskKettleInfo>> pageResult = new PageResult<>();
        pageResult.setTotal(total);
        pageResult.setRows(etlTaskKettleInfos);

        return pageResult;
    }

    @Override
    public EtlTaskKettleInfo selectById(UserContext ctx, String id) throws Exception {
        EtlTaskKettleInfo etlTaskKettleInfo = etlTaskKettleMapper.selectByPrimaryKey(id);
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, etlTaskKettleInfo.getProduct_code(), etlTaskKettleInfo.getDim_group(), Const.ATTR_ACTIONS_SELECT);
        return etlTaskKettleInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public EtlTaskKettleInfo update(UserContext ctx, EtlTaskKettleInfo etlTaskKettleInfo) throws Exception {
        EtlTaskKettleInfo oldEtlTaskKettleInfo = etlTaskKettleMapper.selectByPrimaryKey(etlTaskKettleInfo.getId());

        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, etlTaskKettleInfo.getProduct_code(), etlTaskKettleInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, oldEtlTaskKettleInfo.getProduct_code(), oldEtlTaskKettleInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);

        etlTaskKettleInfo.setCreate_time(oldEtlTaskKettleInfo.getCreate_time());
        etlTaskKettleInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        etlTaskKettleInfo.setIs_delete(Const.NOT_DELETE);
        etlTaskKettleMapper.updateByPrimaryKeySelective(etlTaskKettleInfo);

        return etlTaskKettleInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public EtlTaskKettleInfo add(UserContext ctx, EtlTaskKettleInfo etlTaskKettleInfo) throws Exception {
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, etlTaskKettleInfo.getProduct_code(), etlTaskKettleInfo.getDim_group(), Const.ATTR_ACTIONS_ADD);

        etlTaskKettleInfo.setId(SnowflakeIdWorker.getInstance().nextId() + "");
        etlTaskKettleInfo.setOwner(ctx.getOwner());
        etlTaskKettleInfo.setIs_delete(Const.NOT_DELETE);
        etlTaskKettleInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
        etlTaskKettleInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        etlTaskKettleMapper.insertSelective(etlTaskKettleInfo);
        return etlTaskKettleInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public int delete(UserContext ctx, String[] ids) throws Exception {
        zdhPermissionService.checkAttrPermissionByIds(ctx, etlTaskKettleMapper, etlTaskKettleMapper.getTable(), ids, Const.ATTR_ACTIONS_DEL);
        return etlTaskKettleMapper.deleteLogicByIds("etl_task_kettle_info", ids, new Timestamp(System.currentTimeMillis()));
    }

    @Override
    public List<HashMap<Object, Object>> listJobNames(String search, String data_sources_choose_input,
                                                      String repository_name, String kettle_job_type) throws Exception {
        KettleUtil kettleUtil = new KettleUtil();
        DataSourcesInfo dataSourcesInfo = dataSourcesMapper.selectByPrimaryKey(data_sources_choose_input);
        String dbType = JdbcUtils.getDbType(dataSourcesInfo.getUrl(), dataSourcesInfo.getDriver());

        String jdbcUri = dataSourcesInfo.getUrl();
        if (!jdbcUri.startsWith("jdbc:")) {
            throw new IllegalArgumentException("Not a valid JDBC URI");
        }
        // 提取 scheme-specific part (去掉 "jdbc:")
        String schemeSpecificPart = jdbcUri.substring(5);
        URI uri = URI.create(schemeSpecificPart);

        String db = uri.getPath();
        if (db.startsWith("/")) {
            db = db.substring(1);
        }

        String query = uri.getQuery();
        Map<String, String> options = parseQuery(query);
        KettleUtil.DataSource dataSource = new KettleUtil.DataSource(repository_name, dbType, "Native", uri.getHost(), db, String.valueOf(uri.getPort()), dataSourcesInfo.getUsername(), dataSourcesInfo.getPassword());
        String repositoryUser = "admin";
        String repositoryPassword = "admin";
        List<String> jobNamesByRepository = new ArrayList<>();
        if (kettle_job_type.equalsIgnoreCase("job")) {
            jobNamesByRepository = kettleUtil.getJobNamesByRepository(dbType, repository_name, dataSource, options, repositoryUser, repositoryPassword);
        } else if (kettle_job_type.equalsIgnoreCase("trans")) {
            jobNamesByRepository = kettleUtil.getTransNamesByRepository(dbType, repository_name, dataSource, options, repositoryUser, repositoryPassword);
        }

        List<HashMap<Object, Object>> collect = jobNamesByRepository.stream().filter(s -> {
            if (StringUtils.isEmpty(search)) {
                return true;
            } else {
                return s.contains(search);
            }
        }).map(s -> {
            HashMap<Object, Object> objectObjectHashMap = Maps.newHashMap();
            objectObjectHashMap.put("id", s);
            objectObjectHashMap.put("name", s);
            return objectObjectHashMap;
        }).collect(Collectors.toList());

        return collect;
    }

    /**
     * 通过归属产品+归属组双重控制数据权限, 并入查询条件
     */
    private void applyPermissionFilter(UserContext ctx, Example.Criteria criteria) throws Exception {
        Map<String, List<String>> dimMap = zdhPermissionService.dynamicPermissionByProductAndGroup(ctx);
        criteria.andIn("dim_group", dimMap.getOrDefault("dim_groups", Lists.newArrayList(PERM_FILTER_NONE)));
        criteria.andIn("product_code", dimMap.getOrDefault("product_codes", Lists.newArrayList(PERM_FILTER_NONE)));
    }

    private static Map<String, String> parseQuery(String query) {
        Map<String, String> result = new HashMap<>();
        if (query == null || query.isEmpty()) {
            return result;
        }

        // 分割每个参数对
        String[] pairs = query.split("&");
        for (String pair : pairs) {
            int idx = pair.indexOf("=");
            if (idx != -1) {
                // 解码键值对（处理特殊字符如空格、% 等）
                String key = (pair.substring(0, idx));
                String value = (pair.substring(idx + 1));
                result.put(key, value);
            } else {
                // 处理没有值的参数（如 "param"）
                result.put(decodeUrlComponent(pair), "");
            }
        }
        return result;
    }

    private static String decodeUrlComponent(String component) {
        try {
            return URLDecoder.decode(component, StandardCharsets.UTF_8.toString());
        } catch (Exception e) {
            return component;
        }
    }

    /**
     * 模糊查询条件, 返回 %condition% 格式
     */
    private String getLikeCondition(String condition) {
        return "%" + condition + "%";
    }
}
