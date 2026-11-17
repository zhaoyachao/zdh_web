package com.zyc.zdh.service.impl;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.LabelMapper;
import com.zyc.zdh.entity.LabelInfo;
import com.zyc.zdh.entity.UserAndGroupPermissionDimensionValueInfo;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.service.LabelService;
import com.zyc.zdh.service.ZdhPermissionService;
import com.zyc.zdh.util.ConfigUtil;
import com.zyc.zdh.util.Const;
import com.zyc.zdh.util.HttpServerSignUtil;
import com.zyc.zdh.util.HttpUtil;
import com.zyc.zdh.util.JsonUtil;
import com.zyc.zdh.util.LogUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;

import java.sql.Timestamp;
import java.util.List;
import java.util.Map;

/**
 * 智能营销-标签业务服务实现
 */
@Service
public class LabelServiceImpl implements LabelService {

    /**
     * 数据权限过滤:无权限时用于占位过滤的值(不存在的维度值,保证查询结果为空)
     */
    private static final String PERM_FILTER_NONE = "-1";

    @Autowired
    private LabelMapper labelMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;

    @Override
    public List<LabelInfo> selectByParams(UserContext ctx, String label_context, String label_use_type, String product_code) throws Exception {
        Example example=new Example(LabelInfo.class);
        Example.Criteria criteria=example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);

        //动态增加数据权限控制
        dynamicPermissionByProduct(ctx, criteria);

        if(!StringUtils.isEmpty(product_code)){
            criteria.andEqualTo("product_code", product_code);
        }
        if(!StringUtils.isEmpty(label_use_type)){
            criteria.andEqualTo("label_use_type", label_use_type);
        }

        Example.Criteria criteria2=example.createCriteria();
        if(!org.apache.commons.lang3.StringUtils.isEmpty(label_context)){
            criteria2.orLike("label_code", getLikeCondition(label_context));
            criteria2.orLike("label_context", getLikeCondition(label_context));
            criteria2.orLike("param_json", getLikeCondition(label_context));
            example.and(criteria2);
        }
        example.setOrderByClause("id desc");

        List<LabelInfo> labelInfos = labelMapper.selectByExample(example);
        zdhPermissionService.dynamicAuth(ctx, labelInfos);

        return labelInfos;
    }

    @Override
    public LabelInfo selectById(UserContext ctx, String id) throws Exception {
        LabelInfo labelInfo = labelMapper.selectByPrimaryKey(id);
        checkPermissionByProduct(ctx, labelInfo.getProduct_code());
        return labelInfo;
    }

    @Override
    public LabelInfo selectByCode(UserContext ctx, String label_code, String label_use_type) throws Exception {

        LabelInfo labelInfo = new LabelInfo();
        labelInfo.setLabel_code(label_code);
        if(!StringUtils.isEmpty(label_use_type)){
            labelInfo.setLabel_use_type(label_use_type);
        }
        List<LabelInfo> labelInfos = labelMapper.select(labelInfo);
        if(labelInfos != null ){
            labelInfo = labelInfos.get(0);
        }
        checkPermissionByProduct(ctx, labelInfo.getProduct_code());
        return labelInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public LabelInfo update(UserContext ctx, LabelInfo labelInfo, String[] param_code, String[] param_context, String[] param_type, String[] param_operate, String[] param_value, String[] param_enum_key, String[] param_return_type) throws Exception {
        if(param_code==null || param_code.length<1){
            throw new Exception("参数不可为空");
        }
        if(StringUtils.isEmpty(labelInfo.getData_sources_choose_input())){
            throw new Exception("数据源参数不可为空");
        }

        checkParam(labelInfo.getLabel_code(),"标签名");
        if(!labelInfo.getLabel_code().startsWith("tag_")){
            throw new Exception("标签code 必须以tag_开头");
        }

        List<Map<String, Object>> jsonArray= JsonUtil.createEmptyListMap();
        for (int i=0;i<param_code.length;i++){
            Map<String, Object> jsonObject= JsonUtil.createEmptyMap();
            jsonObject.put("param_code", param_code[i]);
            jsonObject.put("param_context", param_context[i]);
            jsonObject.put("param_operate", param_operate[i]);
            jsonObject.put("param_type", param_type[i]);
            jsonObject.put("param_enum_key", param_enum_key[i]);
            jsonObject.put("param_return_type", param_return_type[i]);
            if(i>=param_value.length){
                jsonObject.put("param_value", "");
            }else{
                jsonObject.put("param_value", param_value[i]);
            }
            jsonArray.add(jsonObject);
        }

        LabelInfo oldLabelInfo = labelMapper.selectByPrimaryKey(labelInfo.getId());

        checkPermissionByProduct(ctx, labelInfo.getProduct_code());
        checkPermissionByProduct(ctx, oldLabelInfo.getProduct_code());

        labelInfo.setParam_json(JsonUtil.formatJsonString(jsonArray));
        labelInfo.setOwner(oldLabelInfo.getOwner());
        labelInfo.setCreate_time(oldLabelInfo.getCreate_time());
        labelInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        labelInfo.setIs_delete(Const.NOT_DELETE);
        labelInfo.setStatus(oldLabelInfo.getStatus());
        labelMapper.updateByPrimaryKeySelective(labelInfo);

        return labelInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public int add(UserContext ctx, LabelInfo labelInfo, String[] param_code, String[] param_context, String[] param_type, String[] param_operate, String[] param_value, String[] param_enum_key, String[] param_return_type) throws Exception {
        if(param_code==null || param_code.length<1){
           throw new Exception("参数不可为空");
        }

        if(StringUtils.isEmpty(labelInfo.getLabel_use_type())){
            throw new Exception("标签使用场景不可为空");
        }

        if(labelInfo.getLabel_use_type().equalsIgnoreCase("batch") && StringUtils.isEmpty(labelInfo.getData_sources_choose_input())){
            throw new Exception("数据源参数不可为空");
        }
        checkParam(labelInfo.getLabel_code(),"标签名");
        if(!labelInfo.getLabel_code().startsWith("tag_")){
            throw new Exception("标签code 必须以tag_开头");
        }

        List<Map<String, Object>> jsonArray= JsonUtil.createEmptyListMap();
        for (int i=0;i<param_code.length;i++){
            Map<String, Object> jsonObject= JsonUtil.createEmptyMap();
            jsonObject.put("param_code", param_code[i]);
            jsonObject.put("param_context", param_context[i]);
            jsonObject.put("param_operate", param_operate[i]);
            jsonObject.put("param_type", param_type[i]);
            jsonObject.put("param_enum_key", param_enum_key[i]);
            jsonObject.put("param_return_type", param_return_type[i]);
            if(i>=param_value.length){
                jsonObject.put("param_value", "");
            }else{
                jsonObject.put("param_value", param_value[i]);
            }
            jsonArray.add(jsonObject);
        }

        labelInfo.setParam_json(JsonUtil.formatJsonString(jsonArray));
        labelInfo.setId(SnowflakeIdWorker.getInstance().nextId()+"");
        labelInfo.setOwner(ctx.getOwner());
        labelInfo.setIs_delete(Const.NOT_DELETE);
        labelInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
        labelInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        labelInfo.setStatus(Const.STATUS_NOT_PUB);

        checkPermissionByProduct(ctx, labelInfo.getProduct_code());

        return labelMapper.insertSelective(labelInfo);
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public int delete(UserContext ctx, String[] ids) throws Exception {
        zdhPermissionService.checkAttrPermissionByIds(ctx, labelMapper, labelMapper.getTable(), ids, Const.ATTR_ACTIONS_DEL);
        return labelMapper.deleteLogicByIds(labelMapper.getTable(),ids, new Timestamp(System.currentTimeMillis()));
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public int enable(UserContext ctx, String id) throws Exception {
        LabelInfo labelInfo = labelMapper.selectByPrimaryKey(id);
        labelInfo.setStatus(labelInfo.getStatus().equalsIgnoreCase("2")?"1":"2");
        labelInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        return labelMapper.updateByPrimaryKeySelective(labelInfo);
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void onlineAddValue(UserContext ctx, LabelInfo labelInfo, String[] param_code, String[] param_context, String[] param_type, String[] param_value, String uid) throws Exception {
        if(param_code==null || param_code.length<1){
            throw new Exception("参数不可为空");
        }
        checkParam(labelInfo.getLabel_code(),"标签名");
        if(!labelInfo.getLabel_code().startsWith("tag_")){
            throw new Exception("标签code 必须以tag_开头");
        }
        if(StringUtils.isEmpty(uid)){
            throw new Exception("账号参数不可为空");
        }

        //验证是否在线标签
        LabelInfo labelInfo1 = labelMapper.selectByPrimaryKey(labelInfo.getId());
        if(!labelInfo1.getLabel_use_type().equalsIgnoreCase("single")){
            throw new Exception("仅支持人查值类标签");
        }

        Map<String, Object> jsonObject= JsonUtil.createEmptyMap();
        for (int i=0;i<param_code.length;i++){
            if(i>=param_value.length){
                jsonObject.put(param_code[i], "");
            }else{
                jsonObject.put(param_code[i], param_value[i]);
            }
        }

        checkPermissionByProduct(ctx, labelInfo.getProduct_code());

        String variable_uid=labelInfo.getProduct_code()+"_tag_"+uid;

        Map<String, Object> jsonObject2 = JsonUtil.createEmptyMap();
        jsonObject2.put("uid", uid);
        jsonObject2.put("product_code", labelInfo.getProduct_code());
        jsonObject2.put("variable", labelInfo.getLabel_code());
        jsonObject2.put("value", JsonUtil.formatJsonString(jsonObject));

        String sign = HttpServerSignUtil.generatSign(jsonObject2, ConfigUtil.getValue(ConfigUtil.ZDH_VARIABLE_SERVICE_KEY));
        jsonObject2.put("sign", sign);

        String url = ConfigUtil.getValue(ConfigUtil.ZDH_VARIABLE_URL, "http://127.0.0.1:9003/api/v1/variable/update");
        String ret = HttpUtil.builder().retryCount(0).postJSON(url, JsonUtil.formatJsonString(jsonObject2));

        Map<String, Object> resp = JsonUtil.toJavaMap(ret);
        if(resp.getOrDefault("code", "-1").toString().equals("0")){
            return;
        }

        throw new Exception(resp.getOrDefault("msg", "未知原因").toString());
    }

    /**
     * 通过归属产品控制数据权限
     * @param ctx 用户上下文
     * @param criteria
     * @throws Exception
     */
    private void dynamicPermissionByProduct(UserContext ctx, Example.Criteria criteria) throws Exception {

        //根据账号,查询归属产品
        UserAndGroupPermissionDimensionValueInfo dim_permission = zdhPermissionService.get_dim_permission(ctx.getProductCode(), ctx.getOwner(), ctx.getUserGroup());

        List<String> dim_products = dim_permission.getDim_products();
        if(dim_products != null && dim_products.size() == 0){
            dim_products.add(PERM_FILTER_NONE);
        }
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
     * 检查参数是否为空,为空直接抛出异常
     * @param param
     * @param name
     * @return
     * @throws Exception
     */
    private boolean checkParam(String param, String name) throws Exception {
        if(StringUtils.isEmpty(param)){
            throw  new Exception(name+"参数不可为空");
        }
        return true;
    }

    /**
     * 返回 %conditon% 格式
     * @param condition
     * @return
     */
    private String getLikeCondition(String condition){
        return "%"+condition+"%";
    }
}
