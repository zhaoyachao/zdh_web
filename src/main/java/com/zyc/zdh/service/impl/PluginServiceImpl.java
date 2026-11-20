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
        zdhPermissionService.dynamicPermissionByProductAndDimGroup(ctx, criteria);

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
        zdhPermissionService.checkAttrPermissionByProduct(ctx, pluginInfo.getProduct_code(), Const.ATTR_ACTIONS_SELECT);
        return pluginInfo;
    }

    @Override
    public PluginInfo selectByCode(UserContext ctx, String plugin_code) throws Exception {

        PluginInfo pluginInfo = new PluginInfo();
        pluginInfo.setPlugin_code(plugin_code);
        pluginInfo = pluginMapper.selectOne(pluginInfo);
        zdhPermissionService.checkAttrPermissionByProduct(ctx, pluginInfo.getProduct_code(), Const.ATTR_ACTIONS_SELECT);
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
