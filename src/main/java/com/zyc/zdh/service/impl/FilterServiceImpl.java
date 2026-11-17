package com.zyc.zdh.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.google.common.collect.Lists;
import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.FilterMapper;
import com.zyc.zdh.entity.FilterInfo;
import com.zyc.zdh.entity.UserAndGroupPermissionDimensionValueInfo;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.service.FilterService;
import com.zyc.zdh.service.ZdhPermissionService;
import com.zyc.zdh.shiro.RedisUtil;
import com.zyc.zdh.util.Const;
import com.zyc.zdh.util.JsonUtil;
import com.zyc.zdh.util.SpringContext;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;

import java.sql.Timestamp;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 智能营销-过滤规则业务服务实现
 */
@Service
public class FilterServiceImpl implements FilterService {

    private String ZDH_PERMISSION_PRODUCT_DIM_GROUP_SELECT="zdh_permission_product_dim_group_select";

    /**
     * 数据权限过滤:无权限时用于占位过滤的值(不存在的维度值,保证查询结果为空)
     */
    private static final String PERM_FILTER_NONE = "-1";

    @Autowired
    private FilterMapper filterMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;
    @Autowired
    private RedisUtil redisUtil;

    @Override
    public List<FilterInfo> selectByParams(UserContext ctx, String filter_name, String product_code, String dim_group) throws Exception {
        Example example=new Example(FilterInfo.class);
        Example.Criteria criteria=example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);

        //动态增加数据权限控制
        dynamicPermissionByProductAndGroup(ctx, criteria);

        if(!StringUtils.isEmpty(product_code)){
            criteria.andEqualTo("product_code", product_code);
        }
        if(!StringUtils.isEmpty(dim_group)){
            criteria.andEqualTo("dim_group", dim_group);
        }

        Example.Criteria criteria2=example.createCriteria();
        if(!StringUtils.isEmpty(filter_name)){
            criteria2.orLike("filter_name", getLikeCondition(filter_name));
            criteria2.orLike("filter_code", getLikeCondition(filter_name));
            example.and(criteria2);
        }
        example.setOrderByClause("id desc");

        List<FilterInfo> filterInfos = filterMapper.selectByExample(example);
        zdhPermissionService.dynamicAuth(ctx, filterInfos);

        return filterInfos;
    }

    @Override
    public FilterInfo selectById(UserContext ctx, String id) throws Exception {
        FilterInfo filterInfo = filterMapper.selectByPrimaryKey(id);
        checkPermissionByProduct(ctx, filterInfo.getProduct_code());
        return filterInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public FilterInfo update(UserContext ctx, FilterInfo filterInfo) throws Exception {

        FilterInfo oldFilterInfo = filterMapper.selectByPrimaryKey(filterInfo.getId());

        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, filterInfo.getProduct_code(), filterInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, oldFilterInfo.getProduct_code(), oldFilterInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);

        //strategyGroupInfo.setRule_json(jsonArray.toJSONString());
        filterInfo.setOwner(oldFilterInfo.getOwner());
        filterInfo.setCreate_time(oldFilterInfo.getCreate_time());
        filterInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        filterInfo.setIs_delete(Const.NOT_DELETE);
        filterMapper.updateByPrimaryKeySelective(filterInfo);

        return filterInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public int add(UserContext ctx, FilterInfo filterInfo) throws Exception {

        filterInfo.setId(SnowflakeIdWorker.getInstance().nextId()+"");
        filterInfo.setOwner(ctx.getOwner());
        filterInfo.setIs_delete(Const.NOT_DELETE);
        filterInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
        filterInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));

        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, filterInfo.getProduct_code(), filterInfo.getDim_group(), Const.ATTR_ACTIONS_ADD);

        return filterMapper.insertSelective(filterInfo);
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public int delete(UserContext ctx, String[] ids) throws Exception {
        zdhPermissionService.checkAttrPermissionByIds(ctx, filterMapper, filterMapper.getTable(), ids, Const.ATTR_ACTIONS_DEL);
        return filterMapper.deleteLogicByIds(filterMapper.getTable(),ids, new Timestamp(System.currentTimeMillis()));
    }

    @Override
    public void addValue(UserContext ctx, String id, String filter_value, String filter_operate) throws Exception {
        if(StringUtils.isEmpty(filter_value)){
            throw new Exception("过滤值不可为空");
        }
        if(StringUtils.isEmpty(filter_operate)){
            throw new Exception("过滤操作不可为空");
        }
        zdhPermissionService.checkAttrPermissionByIds(ctx, filterMapper, filterMapper.getTable(), new String[]{id}, Const.ATTR_ACTIONS_ADD);
        FilterInfo filterInfo = filterMapper.selectByPrimaryKey(id);
        if(!filterInfo.getEngine_type().equalsIgnoreCase("redis")){
            throw new Exception("过滤值新增当前仅支持redis引擎的过滤规则");
        }

        if(filter_operate.equalsIgnoreCase(Const.FILTER_OPERATE_ADD)){
            redisUtil.getRedisTemplate().opsForValue().set(filterInfo.getProduct_code()+"_filter:"+filterInfo.getFilter_code()+":"+filter_value, filter_value);
        }
        if(filter_operate.equalsIgnoreCase(Const.FILTER_OPERATE_DEL)){
            redisUtil.getRedisTemplate().delete(filterInfo.getProduct_code()+"_filter:"+filterInfo.getFilter_code()+":"+filter_value);
        }
    }

    /**
     * 通过归属产品+归属组双重控制数据权限
     *
     * 对于查询权限,支持外部归属组控制,需要单独配置dim_group_select维度信息
     *
     * @param ctx 用户上下文
     * @param criteria
     * @throws Exception
     */
    private void dynamicPermissionByProductAndGroup(UserContext ctx, Example.Criteria criteria) throws Exception {
        Map<String,List<String>> dimMap = new HashMap<>();
        String cacheKey = ZDH_PERMISSION_PRODUCT_DIM_GROUP_SELECT+"-"+ctx.getOwner();
        //检查缓存
        String cache = getCache(cacheKey);
        if(!StringUtils.isEmpty(cache)){
            dimMap = JsonUtil.toJavaObj(cache, new TypeReference<Map<String,List<String>>>(){});
            criteria.andIn("dim_group", dimMap.getOrDefault("dim_groups", Lists.newArrayList(PERM_FILTER_NONE)));
            criteria.andIn("product_code", dimMap.getOrDefault("product_codes", Lists.newArrayList(PERM_FILTER_NONE)));
            return;
        }

        //查询用户是否有所在组
        UserAndGroupPermissionDimensionValueInfo dim_permission = zdhPermissionService.get_dim_permission(ctx.getProductCode(), ctx.getOwner(), ctx.getUserGroup());

        List<String> dim_groups = dim_permission.getDim_groups();

        if(dim_groups != null && dim_groups.size() == 0){
            dim_groups.add(PERM_FILTER_NONE);
        }

        List<String> dim_products = dim_permission.getDim_products();

        if(dim_products != null && dim_products.size() == 0){
            dim_products.add(PERM_FILTER_NONE);
        }


        dimMap.put("dim_groups", dim_groups);
        dimMap.put("product_codes", dim_products);

        setCache(cacheKey, JsonUtil.formatJsonString(dimMap));
        criteria.andIn("dim_group", dim_groups);
        criteria.andIn("product_code", dim_products);
    }

    /**
     * 通过产品校验权限
     * @param ctx 用户上下文
     * @param product_code
     * @throws Exception
     */
    private void checkPermissionByProduct(UserContext ctx, String product_code) throws Exception {
        if(StringUtils.isEmpty(product_code)){
            throw new Exception("产品code为空");
        }
        Map<String, List<String>> dims = zdhPermissionService.dynamicPermissionByProductAndGroup(ctx);
        if(!dims.get("product_codes").contains(product_code)){
            throw new Exception("无产品权限,产品code: "+product_code);
        }
    }

    /**
     * 返回 %conditon% 格式
     * @param condition
     * @return
     */
    private String getLikeCondition(String condition){
        return "%"+condition+"%";
    }

    private void setCache(String key, String data){
        RedisUtil redisUtil= (RedisUtil) SpringContext.getBean("redisUtil");
        redisUtil.set(key, data, 300L, TimeUnit.SECONDS);
    }

    private String getCache(String key){
        RedisUtil redisUtil= (RedisUtil) SpringContext.getBean("redisUtil");
        return redisUtil.get(key,"").toString();
    }
}
