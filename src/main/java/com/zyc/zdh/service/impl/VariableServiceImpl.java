package com.zyc.zdh.service.impl;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.service.VariableService;
import com.zyc.zdh.service.ZdhPermissionService;
import com.zyc.zdh.shiro.RedisUtil;
import com.zyc.zdh.util.JsonUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 智能营销-变量业务实现
 */
@Service
public class VariableServiceImpl implements VariableService {

    @Autowired
    private RedisUtil redisUtil;

    @Autowired
    private ZdhPermissionService zdhPermissionService;

    @Override
    public Map variableDetail(UserContext ctx, String product_code, String uid, String variable_code) throws Exception {
        checkPermissionByProduct(ctx, product_code);

        String variable_uid=product_code+"_tag_"+uid;
        String params = redisUtil.getRedisTemplate().opsForHash().get(variable_uid, variable_code).toString();

        Map map = JsonUtil.toJavaMap(params);
        return map;
    }

    @Override
    public void variableUpdate(UserContext ctx, String product_code, String uid, String variable_code, String param) throws Exception {
        checkPermissionByProduct(ctx, product_code);
        String variable_uid=product_code+"_tag_"+uid;
        redisUtil.getRedisTemplate().opsForHash().put(variable_uid, variable_code, param);
    }

    @Override
    public void variableDelete(UserContext ctx, String product_code, String uid, String variable_code) throws Exception {
        checkPermissionByProduct(ctx, product_code);
        String variable_uid=product_code+"_tag_"+uid;
        redisUtil.getRedisTemplate().opsForHash().delete(variable_uid, variable_code);
    }

    @Override
    public Map<Object, Object> variableAll(UserContext ctx, String product_code, String uid) throws Exception {
        checkPermissionByProduct(ctx, product_code);
        String variable_uid=product_code+"_tag_"+uid;

        //根据product_code获取所有变量

        Map<Object, Object> variable= redisUtil.getRedisTemplate().opsForHash().entries(variable_uid);

        return variable;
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
}
