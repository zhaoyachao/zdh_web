package com.zyc.zdh.service.impl;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.RiskEventMapper;
import com.zyc.zdh.dao.primary.RiskLogMapper;
import com.zyc.zdh.dao.primary.StrategyGroupInstanceMapper;
import com.zyc.zdh.dao.primary.ZdhLogsMapper;
import com.zyc.zdh.entity.*;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.service.BaseService;
import com.zyc.zdh.service.RiskEventService;
import com.zyc.zdh.service.ZdhPermissionService;
import com.zyc.zdh.util.*;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.session.RowBounds;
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
public class RiskEventServiceImpl extends BaseService implements RiskEventService {

    @Autowired
    private RiskEventMapper riskEventMapper;

    @Autowired
    private ZdhPermissionService zdhPermissionService;

    @Autowired
    private ZdhLogsMapper zdhLogsMapper;

    @Autowired
    private RiskLogMapper riskLogMapper;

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
        zdhPermissionService.dynamicPermissionByProductAndDimGroup(ctx, criteria);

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
        zdhPermissionService.checkAttrPermissionByProduct(ctx, riskEventInfo.getProduct_code(), Const.ATTR_ACTIONS_SELECT);
        return riskEventInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public RiskEventInfo riskEventUpdate(UserContext ctx, RiskEventInfo riskEventInfo, String[] param_code, String[] param_context, String[] param_type, String[] param_operate, String[] param_value) throws Exception {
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
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, riskEventInfo.getProduct_code(), riskEventInfo.getDim_group(), Const.ATTR_ACTIONS_ADD);
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, oldRiskEventInfo.getProduct_code(), riskEventInfo.getDim_group(), Const.ATTR_ACTIONS_ADD);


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
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, riskEventInfo.getProduct_code(), riskEventInfo.getDim_group(), Const.ATTR_ACTIONS_ADD);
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
    public RiskEventInfo riskEventDetailByCode(UserContext ctx, String event_code, String product_code) throws Exception {
        RiskEventInfo riskEventInfo = new RiskEventInfo();
        riskEventInfo.setEvent_code(event_code);
        if(!StringUtils.isEmpty(product_code)){
            riskEventInfo.setProduct_code(product_code);
        }
        riskEventInfo = riskEventMapper.selectOne(riskEventInfo);
        zdhPermissionService.checkAttrPermissionByProduct(ctx, riskEventInfo.getProduct_code(), Const.ATTR_ACTIONS_SELECT);
        return riskEventInfo;
    }

    @Override
    public PageResult<List<RiskLog>> riskStrategyGroupInstanceByRequestId(UserContext ctx, String request_id, int limit, int offset) throws Exception {
        Example example = new Example(RiskLog.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("request_id", request_id);
        criteria.andEqualTo("is_delete", "0");
        //动态增加数据权限控制
        zdhPermissionService.dynamicPermissionByProductAndDimGroup(ctx, criteria);

        RowBounds rowBounds=new RowBounds(offset,limit);
        int total = riskLogMapper.selectCountByExample(example);

        List<RiskLog> riskLogs = riskLogMapper.selectByExampleAndRowBounds(example, rowBounds);

        zdhPermissionService.dynamicAuth(ctx, riskLogs);

        PageResult<List<RiskLog>> pageResult=new PageResult<>();
        pageResult.setTotal(total);
        pageResult.setRows(riskLogs);

        return pageResult;
    }

    @Override
    public Map<String, Object> riskResultByRequestIdAndStrategyGroupInstanceId(UserContext ctx, String log_id, String request_id, String strategy_group_instance_id) throws Exception {
        RiskLog riskLog = riskLogMapper.selectByPrimaryKey(log_id);
        zdhPermissionService.checkAttrPermissionByProduct(ctx, riskLog.getProduct_code(), Const.ATTR_ACTIONS_SELECT);
        Map<String, Object> jsonObject = JsonUtil.createEmptyMap();
        if(riskLog != null){
            jsonObject = JsonUtil.toJavaMap(riskLog.getMsg());
        }
        return jsonObject;
    }
}
