package com.zyc.zdh.service.impl;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.ParamMapper;
import com.zyc.zdh.entity.ParamInfo;
import com.zyc.zdh.entity.UserAndGroupPermissionDimensionValueInfo;
import com.zyc.zdh.service.ZdhParamService;
import com.zyc.zdh.service.ZdhPermissionService;
import com.zyc.zdh.shiro.RedisUtil;
import com.zyc.zdh.util.Const;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;

import java.sql.Timestamp;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 系统参数业务服务实现
 */
@Service
public class ZdhParamServiceImpl implements ZdhParamService {

    /** 数据权限过滤:无权限时用于占位过滤的值(不存在的维度值,保证查询结果为空) */
    private static final String PERM_FILTER_NONE = "-1";

    @Autowired
    private ParamMapper paramMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;
    @Autowired
    private RedisUtil redisUtil;

    @Override
    public List<ParamInfo> list(UserContext ctx, String product_code, String param_context, String version) throws Exception {
        Example example = new Example(ParamInfo.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        if (!StringUtils.isEmpty(version)) {
            criteria.andEqualTo("version", version);
        }
        if (!StringUtils.isEmpty(product_code)) {
            criteria.andEqualTo("product_code", product_code);
        }

        dynamicPermissionByProduct(ctx, criteria);

        Example.Criteria criteria2 = example.createCriteria();
        if (!StringUtils.isEmpty(param_context)) {
            criteria2.orLike("param_name", getLikeCondition(param_context));
            criteria2.orLike("param_context", getLikeCondition(param_context));
            criteria2.orLike("param_value", getLikeCondition(param_context));
            criteria2.orLike("param_type", getLikeCondition(param_context));
            example.and(criteria2);
        }
        example.setOrderByClause("id desc");
        List<ParamInfo> paramInfos = paramMapper.selectByExample(example);
        zdhPermissionService.dynamicAuth(ctx, paramInfos);
        return paramInfos;
    }

    @Override
    public ParamInfo detail(UserContext ctx, String id) throws Exception {
        ParamInfo paramInfo = paramMapper.selectByPrimaryKey(id);
        checkAttrPermissionByProduct(ctx, paramInfo.getProduct_code(), Const.ATTR_ACTIONS_SELECT);
        return paramInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void add(UserContext ctx, ParamInfo paramInfo) throws Exception {
        checkAttrPermissionByProduct(ctx, paramInfo.getProduct_code(), Const.ATTR_ACTIONS_ADD);

        paramInfo.setIs_delete(Const.NOT_DELETE);
        paramInfo.setOwner(ctx.getOwner());
        paramInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
        paramInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        paramMapper.insertSelective(paramInfo);
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void update(UserContext ctx, ParamInfo paramInfo) throws Exception {
        checkAttrPermissionByProduct(ctx, paramInfo.getProduct_code(), Const.ATTR_ACTIONS_EDIT);

        paramInfo.setIs_delete(Const.NOT_DELETE);
        paramInfo.setOwner(ctx.getOwner());
        paramInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        paramMapper.updateByPrimaryKeySelective(paramInfo);
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void delete(UserContext ctx, String[] ids) throws Exception {
        zdhPermissionService.checkAttrPermissionByIds(ctx, paramMapper, paramMapper.getTable(), ids, Const.ATTR_ACTIONS_DEL);
        paramMapper.deleteLogicByIds("param_info", ids, new Timestamp(System.currentTimeMillis()));
    }

    @Override
    public void toRedis(UserContext ctx, String[] ids) throws Exception {
        Example example = new Example(ParamInfo.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andIn("id", Arrays.asList(ids));
        zdhPermissionService.checkAttrPermissionByIds(ctx, paramMapper, paramMapper.getTable(), ids, Const.ATTR_ACTIONS_EDIT);

        List<ParamInfo> paramInfos = paramMapper.selectByExample(example);
        for (ParamInfo paramInfo : paramInfos) {
            String version = paramInfo.getVersion();
            String key = paramInfo.getProduct_code() + "_" + paramInfo.getParam_name();
            if (!StringUtils.isEmpty(version)) {
                key = version + "_" + key;
            }

            if (paramInfo.getParam_timeout().equalsIgnoreCase("-1")) {
                redisUtil.set(key, paramInfo.getParam_value());
            } else {
                redisUtil.set(key, paramInfo.getParam_value(), StringUtils.isEmpty(paramInfo.getParam_timeout()) ? 300L : Long.parseLong(paramInfo.getParam_timeout()), TimeUnit.SECONDS);
            }
        }
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void merge(UserContext ctx, String id, String version, String is_delete) throws Exception {
        ParamInfo paramInfo = paramMapper.selectByPrimaryKey(id);

        checkAttrPermissionByProduct(ctx, paramInfo.getProduct_code(), Const.ATTR_ACTIONS_EDIT);

        if (version.equalsIgnoreCase("default")) {
            version = "";
        }
        //根据版本和参数code查询
        Example example = new Example(ParamInfo.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("product_code", paramInfo.getProduct_code());
        criteria.andEqualTo("version", version);
        criteria.andEqualTo("param_name", paramInfo.getParam_name());
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        List<ParamInfo> paramInfos = paramMapper.selectByExample(example);
        if (paramInfos == null || paramInfos.size() > 1 || paramInfos.size() == 0) {
            throw new Exception("未找到参数或者存在多个参数,无法更新");
        }
        ParamInfo oldVersionParamInfo = paramInfos.get(0);
        oldVersionParamInfo.setParam_value(paramInfo.getParam_value());
        oldVersionParamInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        paramMapper.updateByPrimaryKey(oldVersionParamInfo);
        if (!StringUtils.isEmpty(is_delete)) {
            if (is_delete.equalsIgnoreCase(Const.TRUR)) {
                paramMapper.deleteLogicByIds(paramMapper.getTable(), new String[]{id}, new Timestamp(System.currentTimeMillis()));
            }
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
     * 通过归属产品控制数据权限
     */
    private void dynamicPermissionByProduct(UserContext ctx, Example.Criteria criteria) throws Exception {
        //根据账号,查询归属产品
        UserAndGroupPermissionDimensionValueInfo dim_permission = zdhPermissionService.get_dim_permission(ctx.getProductCode(), ctx.getOwner(), ctx.getUserGroup());

        List<String> dim_products = dim_permission.getDim_products();
        if (dim_products != null && dim_products.size() == 0) {
            dim_products.add(PERM_FILTER_NONE);
        }
        criteria.andIn("product_code", dim_products);
    }

    /**
     * 通过指定产品校验是否有对应(增,删,改,查)权限
     */
    private void checkAttrPermissionByProduct(UserContext ctx, String product_code, String[] actions) throws Exception {
        if (StringUtils.isEmpty(product_code)) {
            throw new Exception("产品code为空");
        }
        Map<String, List<String>> dims = zdhPermissionService.dynamicPermissionByProductAndGroup(ctx);
        if (!dims.get("product_codes").contains(product_code)) {
            throw new Exception("无产品权限,产品code: " + product_code);
        }

        //检查是否有维度对应自定义权限(增,删,改,审批等)
        Map<String, Map<String, String>> dim_product_attrs = zdhPermissionService.get_dim_value_attr_by_user_account(ctx.getProductCode(), ctx.getOwner(), ctx.getUserGroup(), "dim_product");
        for (String action : actions) {
            if (action.equalsIgnoreCase("select")) {
                continue;
            }
            if (!dim_product_attrs.containsKey(product_code)) {
                throw new Exception("无归属产品权限,归属产品code: " + product_code);
            }
            if (!dim_product_attrs.get(product_code).containsKey(action) || !dim_product_attrs.get(product_code).get(action).equalsIgnoreCase("true")) {
                throw new Exception("归属产品code: " + product_code + ", 无" + action + "权限");
            }
        }
    }
}
