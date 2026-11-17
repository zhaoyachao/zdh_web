package com.zyc.zdh.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.google.common.collect.Lists;
import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.PluginMapper;
import com.zyc.zdh.entity.PluginInfo;
import com.zyc.zdh.entity.UserAndGroupPermissionDimensionValueInfo;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.service.PluginService;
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
 * 智能营销-插件业务服务实现
 */
@Service
public class PluginServiceImpl implements PluginService {

    private String ZDH_PERMISSION_PRODUCT_DIM_GROUP_SELECT="zdh_permission_product_dim_group_select";

    /**
     * 数据权限过滤:无权限时用于占位过滤的值(不存在的维度值,保证查询结果为空)
     */
    private static final String PERM_FILTER_NONE = "-1";

    @Autowired
    private PluginMapper pluginMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;

    @Override
    public List<PluginInfo> selectByParams(UserContext ctx, String plugin_name, String product_code, String dim_group) throws Exception {
        Example example=new Example(PluginInfo.class);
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
        if(!StringUtils.isEmpty(plugin_name)){
            criteria2.orLike("plugin_code", getLikeCondition(plugin_name));
            criteria2.orLike("plugin_name", getLikeCondition(plugin_name));
            criteria2.orLike("plugin_json", getLikeCondition(plugin_name));
            example.and(criteria2);
        }
        example.setOrderByClause("id desc");
        List<PluginInfo> pluginInfos = pluginMapper.selectByExample(example);
        zdhPermissionService.dynamicAuth(ctx, pluginInfos);

        return pluginInfos;
    }

    @Override
    public PluginInfo selectById(UserContext ctx, String id) throws Exception {
        PluginInfo pluginInfo = pluginMapper.selectByPrimaryKey(id);
        checkPermissionByProduct(ctx, pluginInfo.getProduct_code());
        return pluginInfo;
    }

    @Override
    public PluginInfo selectByCode(UserContext ctx, String plugin_code) throws Exception {

        PluginInfo pluginInfo = new PluginInfo();
        pluginInfo.setPlugin_code(plugin_code);
        pluginInfo = pluginMapper.selectOne(pluginInfo);
        checkPermissionByProduct(ctx, pluginInfo.getProduct_code());
        return pluginInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public PluginInfo update(UserContext ctx, PluginInfo pluginInfo, String[] param_code, String[] param_context, String[] param_type, String[] param_operate, String[] param_value) throws Exception {
        if(param_code==null || param_code.length<1){
            throw new Exception("参数不可为空");
        }

        List<Map<String, Object>> jsonArray= JsonUtil.createEmptyListMap();
        for (int i=0;i<param_code.length;i++){
            Map<String, Object> jsonObject= JsonUtil.createEmptyMap();
            jsonObject.put("param_code", param_code[i]);
            jsonObject.put("param_context", param_context[i]);
            jsonObject.put("param_operate", param_operate[i]);
            jsonObject.put("param_type", param_type[i]);
            if(i>=param_value.length){
                jsonObject.put("param_value", "");
            }else{
                jsonObject.put("param_value", param_value[i]);
            }
            jsonArray.add(jsonObject);
        }

        pluginInfo.setPlugin_json(JsonUtil.formatJsonString(jsonArray));

        PluginInfo oldPluginInfo = pluginMapper.selectByPrimaryKey(pluginInfo.getId());

        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, pluginInfo.getProduct_code(), pluginInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, oldPluginInfo.getProduct_code(), oldPluginInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);


        pluginInfo.setOwner(oldPluginInfo.getOwner());
        pluginInfo.setCreate_time(oldPluginInfo.getCreate_time());
        pluginInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        pluginInfo.setIs_delete(Const.NOT_DELETE);
        pluginMapper.updateByPrimaryKeySelective(pluginInfo);

        return pluginInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public PluginInfo add(UserContext ctx, PluginInfo pluginInfo, String[] param_code, String[] param_context, String[] param_type, String[] param_operate, String[] param_value) throws Exception {
        if(param_code==null || param_code.length<1){
           throw new Exception("参数不可为空");
        }
        List<Map<String, Object>> jsonArray= JsonUtil.createEmptyListMap();
        for (int i=0;i<param_code.length;i++){
            Map<String, Object> jsonObject= JsonUtil.createEmptyMap();
            jsonObject.put("param_code", param_code[i]);
            jsonObject.put("param_context", param_context[i]);
            jsonObject.put("param_operate", param_operate[i]);
            jsonObject.put("param_type", param_type[i]);
            if(i>=param_value.length){
                jsonObject.put("param_value", "");
            }else{
                jsonObject.put("param_value", param_value[i]);
            }
            jsonArray.add(jsonObject);
        }

        pluginInfo.setPlugin_json(JsonUtil.formatJsonString(jsonArray));

        pluginInfo.setId(SnowflakeIdWorker.getInstance().nextId()+"");
        pluginInfo.setOwner(ctx.getOwner());
        pluginInfo.setIs_delete(Const.NOT_DELETE);
        pluginInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
        pluginInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));

        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, pluginInfo.getProduct_code(), pluginInfo.getDim_group(), Const.ATTR_ACTIONS_ADD);

        pluginMapper.insertSelective(pluginInfo);
        return pluginInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public int delete(UserContext ctx, String[] ids) throws Exception {
        zdhPermissionService.checkAttrPermissionByIds(ctx, pluginMapper, pluginMapper.getTable(), ids, Const.ATTR_ACTIONS_DEL);
        return pluginMapper.deleteLogicByIds(pluginMapper.getTable(),ids, new Timestamp(System.currentTimeMillis()));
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
