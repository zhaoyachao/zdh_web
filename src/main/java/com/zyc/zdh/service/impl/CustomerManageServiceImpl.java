package com.zyc.zdh.service.impl;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.LabelMapper;
import com.zyc.zdh.entity.LabelInfo;
import com.zyc.zdh.service.CustomerManageService;
import com.zyc.zdh.service.ZdhPermissionService;
import com.zyc.zdh.shiro.RedisUtil;
import com.zyc.zdh.util.Const;
import com.zyc.zdh.util.JsonUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 智能营销-客户管理业务服务实现
 */
@Service
public class CustomerManageServiceImpl implements CustomerManageService {

    @Autowired
    private RedisUtil redisUtil;

    @Autowired
    private LabelMapper labelMapper;

    @Autowired
    private ZdhPermissionService zdhPermissionService;

    @Override
    public Collection<Object> selectVariableDetail(UserContext ctx, String product_code, String uid) throws Exception {
        checkPermissionByProduct(ctx, product_code);

        LabelInfo labelInfo = new LabelInfo();
        labelInfo.setIs_delete(Const.NOT_DELETE);
        labelInfo.setLabel_use_type("single");
        labelInfo.setStatus("1");

        List<LabelInfo> labelInfoList = labelMapper.select(labelInfo);

        Map<String, LabelInfo> labelInfoMap = labelInfoList.stream()
                .collect(Collectors.toMap(LabelInfo::getLabel_code,  Function.identity()));


        String variable_uid=product_code+"_tag_"+uid;
        Map<Object, Object> variable= redisUtil.getRedisTemplate().opsForHash().entries(variable_uid);
        if(variable != null && variable.size()>0){

            for (Object key: variable.keySet()){
                String value = variable.get(key).toString();
                Map<String, Object> jsonObject = JsonUtil.toJavaMap(value);
                String label_value = "";
                if(labelInfoMap.containsKey(key.toString())){
                    jsonObject.put("label_name", labelInfoMap.get(key.toString()).getLabel_context());
                    List<Map<String, Object>> jsonArray = labelInfoMap.get(key.toString()).getParam_json_object();
                    if(jsonArray.size()>0){
                        for (Map<String, Object> jobject: jsonArray){
                            String param_code = jobject.getOrDefault("param_code", "").toString();
                            String param_name = jobject.getOrDefault("param_context", "").toString();
                            if(StringUtils.isEmpty(label_value)){
                                label_value = param_name+" : "+ jsonObject.getOrDefault(param_code, "").toString();
                            }else{
                                label_value = label_value + " " + param_name + " : "+ jsonObject.getOrDefault(param_code, "").toString();
                            }
                        }
                    }
                }
                jsonObject.put("label_value",label_value);
                jsonObject.put("label_code", key.toString());
                variable.put(key, jsonObject);
            }
        }

        List<String> keys = variable.keySet().stream().map(o->(String)o.toString()).collect(Collectors.toList());
        Collections.sort(keys);
        return keys.stream().map(key->variable.get(key)).collect(Collectors.toList());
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
}
