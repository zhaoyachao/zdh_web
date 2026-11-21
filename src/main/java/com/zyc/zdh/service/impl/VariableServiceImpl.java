package com.zyc.zdh.service.impl;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.service.BaseService;
import com.zyc.zdh.service.VariableService;
import com.zyc.zdh.service.ZdhPermissionService;
import com.zyc.zdh.shiro.RedisUtil;
import com.zyc.zdh.util.Const;
import com.zyc.zdh.util.JsonUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 智能营销-变量业务实现
 */
@Service
public class VariableServiceImpl extends BaseService implements VariableService {

    @Autowired
    private RedisUtil redisUtil;

    @Autowired
    private ZdhPermissionService zdhPermissionService;

    @Override
    public Map variableDetail(UserContext ctx, String product_code, String uid, String variable_code) throws Exception {
        zdhPermissionService.checkAttrPermissionByProduct(ctx, product_code, Const.ATTR_ACTIONS_SELECT);

        String variable_uid=product_code+"_tag_"+uid;
        String params = redisUtil.getRedisTemplate().opsForHash().get(variable_uid, variable_code).toString();

        Map map = JsonUtil.toJavaMap(params);
        return map;
    }

    @Override
    public void variableUpdate(UserContext ctx, String product_code, String uid, String variable_code, String param) throws Exception {
        zdhPermissionService.checkAttrPermissionByProduct(ctx, product_code, Const.ATTR_ACTIONS_EDIT);
        String variable_uid=product_code+"_tag_"+uid;
        redisUtil.getRedisTemplate().opsForHash().put(variable_uid, variable_code, param);
    }

    @Override
    public void variableDelete(UserContext ctx, String product_code, String uid, String variable_code) throws Exception {
        zdhPermissionService.checkAttrPermissionByProduct(ctx, product_code, Const.ATTR_ACTIONS_DEL);
        String variable_uid=product_code+"_tag_"+uid;
        redisUtil.getRedisTemplate().opsForHash().delete(variable_uid, variable_code);
    }

    @Override
    public Map<Object, Object> variableAll(UserContext ctx, String product_code, String uid) throws Exception {
        zdhPermissionService.checkAttrPermissionByProduct(ctx, product_code, Const.ATTR_ACTIONS_SELECT);
        String variable_uid=product_code+"_tag_"+uid;

        //根据product_code获取所有变量

        Map<Object, Object> variable= redisUtil.getRedisTemplate().opsForHash().entries(variable_uid);

        return variable;
    }
}
