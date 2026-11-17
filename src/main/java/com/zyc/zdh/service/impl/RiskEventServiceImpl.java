package com.zyc.zdh.service.impl;

import com.google.common.collect.Lists;
import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.RiskEventMapper;
import com.zyc.zdh.dao.primary.StrategyGroupInstanceMapper;
import com.zyc.zdh.dao.primary.ZdhLogsMapper;
import com.zyc.zdh.entity.RiskEventInfo;
import com.zyc.zdh.entity.StrategyGroupInstance;
import com.zyc.zdh.entity.ZdhLogs;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.service.RiskEventService;
import com.zyc.zdh.service.ZdhPermissionService;
import com.zyc.zdh.util.ConfigUtil;
import com.zyc.zdh.util.Const;
import com.zyc.zdh.util.HttpServerSignUtil;
import com.zyc.zdh.util.HttpUtil;
import com.zyc.zdh.util.JsonUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 风控事件信息服务实现
 */
@Service
public class RiskEventServiceImpl implements RiskEventService {

    /**
     * 数据权限过滤:无权限时用于占位过滤的值(不存在的维度值,保证查询结果为空)
     */
    private static final String PERM_FILTER_NONE = "-1";

    @Autowired
    private RiskEventMapper riskEventMapper;

    @Autowired
    private ZdhPermissionService zdhPermissionService;

    @Autowired
    private ZdhLogsMapper zdhLogsMapper;

    @Autowired
    private StrategyGroupInstanceMapper strategyGroupInstanceMapper;

    @Override
    public Map<String, Object> riskTest(String uid, String data_node, String scene, String source, String id_type, String param) throws Exception {
        Map<String, Object> jsonObject = JsonUtil.createEmptyMap();
        jsonObject.put("uid", uid);
        jsonObject.put("data_node", data_node);
        jsonObject.put("scene", scene);
        jsonObject.put("source", source);
        jsonObject.put("id_type", id_type);
        jsonObject.put("param", param);
        jsonObject.put("product_code", source);

        String sign = HttpServerSignUtil.generatSign(jsonObject, ConfigUtil.getValue(ConfigUtil.ZDH_SHIP_SERVICE_KEY));
        jsonObject.put("sign", sign);

        String url = ConfigUtil.getValue(ConfigUtil.ZDH_SHIP_URL, "http://127.0.0.1:9002/api/v1/ship/accept");
        String ret = HttpUtil.builder().retryCount(0).postJSON(url, JsonUtil.formatJsonString(jsonObject));
        //System.out.println(ret);
        return JsonUtil.toJavaMap(ret);
    }

    @Override
    public List<RiskEventInfo> riskEventList(UserContext ctx, String context, String product_code, String dim_group) throws Exception {
        Example example=new Example(RiskEventInfo.class);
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
        if(!StringUtils.isEmpty(context)){
            criteria2.orLike("event_name", getLikeCondition(context));
            criteria2.orLike("event_code", getLikeCondition(context));
            example.and(criteria2);
        }

        List<RiskEventInfo> riskEventInfos = riskEventMapper.selectByExample(example);
        zdhPermissionService.dynamicAuth(ctx, riskEventInfos);

        return riskEventInfos;
    }

    @Override
    public RiskEventInfo riskEventDetail(UserContext ctx, String id) throws Exception {
        RiskEventInfo riskEventInfo = riskEventMapper.selectByPrimaryKey(id);
        checkPermissionByProduct(ctx, riskEventInfo.getProduct_code());
        return riskEventInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public RiskEventInfo riskEventUpdate(RiskEventInfo riskEventInfo, String[] param_code, String[] param_context, String[] param_type, String[] param_operate, String[] param_value) throws Exception {
        RiskEventInfo oldRiskEventInfo = riskEventMapper.selectByPrimaryKey(riskEventInfo.getId());

        List<Map<String, Object>> jsonArray = JsonUtil.createEmptyListMap();
        for (int i=0;i<param_code.length;i++){
            Map<String, Object> jsonObject=JsonUtil.createEmptyMap();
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
        riskEventInfo.setEvent_json(JsonUtil.formatJsonString(jsonArray));

        riskEventInfo.setOwner(oldRiskEventInfo.getOwner());
        riskEventInfo.setCreate_time(oldRiskEventInfo.getCreate_time());
        riskEventInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        riskEventInfo.setIs_delete(Const.NOT_DELETE);
        riskEventMapper.updateByPrimaryKeySelective(riskEventInfo);

        return riskEventInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public RiskEventInfo riskEventAdd(UserContext ctx, RiskEventInfo riskEventInfo, String[] param_code, String[] param_context, String[] param_type, String[] param_operate, String[] param_value) throws Exception {
        riskEventInfo.setId(SnowflakeIdWorker.getInstance().nextId()+"");

        List<Map<String, Object>> jsonArray = JsonUtil.createEmptyListMap();
        for (int i=0;i<param_code.length;i++){
            Map<String, Object> jsonObject=JsonUtil.createEmptyMap();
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
        riskEventInfo.setEvent_json(JsonUtil.formatJsonString(jsonArray));

        riskEventInfo.setOwner(ctx.getOwner());
        riskEventInfo.setIs_delete(Const.NOT_DELETE);
        riskEventInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
        riskEventInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        riskEventMapper.insertSelective(riskEventInfo);
        return riskEventInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void riskEventDelete(UserContext ctx, String[] ids) throws Exception {
        zdhPermissionService.checkAttrPermissionByIds(ctx, riskEventMapper, riskEventMapper.getTable(), ids, Const.ATTR_ACTIONS_DEL);
        riskEventMapper.deleteLogicByIds(riskEventMapper.getTable(),ids, new Timestamp(System.currentTimeMillis()));
    }

    @Override
    public RiskEventInfo riskEventDetailByCode(String plugin_code) throws Exception {
        RiskEventInfo riskEventInfo = new RiskEventInfo();
        riskEventInfo.setEvent_code(plugin_code);
        riskEventInfo = riskEventMapper.selectOne(riskEventInfo);
        return riskEventInfo;
    }

    @Override
    public List<StrategyGroupInstance> riskStrategyGroupInstanceByRequestId(String request_id) throws Exception {
        Example example = new Example(ZdhLogs.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("task_logs_id", request_id);
        List<ZdhLogs> zdhLogs = zdhLogsMapper.selectByExample(example);
        List<String> res = new ArrayList<>();
        if(zdhLogs != null && zdhLogs.size() > 0){
            res = zdhLogs.stream().map(s -> s.getJob_id()).collect(Collectors.toList());
        }
        List<StrategyGroupInstance> strategyGroupInstances = strategyGroupInstanceMapper.selectObjectByIds(strategyGroupInstanceMapper.getTable(), res.toArray(new String[]{}));

        return strategyGroupInstances;
    }

    @Override
    public Map<String, Object> riskResultByRequestIdAndStrategyGroupInstanceId(String request_id, String strategy_group_instance_id) throws Exception {
        Example example = new Example(ZdhLogs.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("task_logs_id", request_id);
        criteria.andEqualTo("job_id", strategy_group_instance_id);
        List<ZdhLogs> zdhLogs = zdhLogsMapper.selectByExample(example);
        List<String> res = new ArrayList<>();
        Map<String, Object> jsonObject = JsonUtil.createEmptyMap();
        if(zdhLogs != null && zdhLogs.size() > 0){
            jsonObject = JsonUtil.toJavaMap(zdhLogs.get(0).getMsg());
        }
        return jsonObject;
    }

    /**
     * 通过归属产品校验权限(按BaseController.checkPermissionByProduct原语义复刻)
     * @param ctx 用户上下文
     * @param product_code 产品code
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
     * 动态增加数据权限控制(按BaseController.dynamicPermissionByProductAndGroup原语义复刻)
     * @param ctx 用户上下文
     * @param criteria 查询条件
     * @throws Exception
     */
    private void dynamicPermissionByProductAndGroup(UserContext ctx, Example.Criteria criteria) throws Exception {
        Map<String, List<String>> dimMap = zdhPermissionService.dynamicPermissionByProductAndGroup(ctx);
        criteria.andIn("dim_group", dimMap.getOrDefault("dim_groups", Lists.newArrayList(PERM_FILTER_NONE)));
        criteria.andIn("product_code", dimMap.getOrDefault("product_codes", Lists.newArrayList(PERM_FILTER_NONE)));
    }

    /**
     * 返回 %conditon% 格式(按BaseController.getLikeCondition原语义复刻)
     * @param condition
     * @return
     */
    private String getLikeCondition(String condition){
        return "%"+condition+"%";
    }
}
