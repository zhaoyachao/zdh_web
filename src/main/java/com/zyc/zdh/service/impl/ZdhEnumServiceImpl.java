package com.zyc.zdh.service.impl;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.EnumMapper;
import com.zyc.zdh.entity.EnumInfo;
import com.zyc.zdh.entity.UserAndGroupPermissionDimensionValueInfo;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.service.ZdhEnumService;
import com.zyc.zdh.service.ZdhPermissionService;
import com.zyc.zdh.util.Const;
import com.zyc.zdh.util.JsonUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 枚举业务服务实现
 */
@Service
public class ZdhEnumServiceImpl implements ZdhEnumService {

    /** 数据权限过滤:无权限时用于占位过滤的值(不存在的维度值,保证查询结果为空) */
    private static final String PERM_FILTER_NONE = "-1";

    @Autowired
    private EnumMapper enumMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;

    @Override
    public EnumInfo selectById(UserContext ctx, String id) throws Exception {
        EnumInfo enumInfo = enumMapper.selectByPrimaryKey(id);
        checkAttrPermissionByProduct(ctx, enumInfo.getProduct_code(), Const.ATTR_ACTIONS_SELECT);
        return enumInfo;
    }

    @Override
    public List<EnumInfo> selectByParams(UserContext ctx, String enum_context) throws Exception {
        Example example = new Example(EnumInfo.class);
        Example.Criteria criteria = example.createCriteria();

        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        //通过归属产品控制数据权限
        dynamicPermissionByProduct(ctx, criteria);

        Example.Criteria criteria2 = example.createCriteria();
        if(!StringUtils.isEmpty(enum_context)){
            criteria2.orLike("enum_context", getLikeCondition(enum_context));
            criteria2.orLike("enum_json", getLikeCondition(enum_context));
            criteria2.orLike("enum_code", getLikeCondition(enum_context));
            example.and(criteria2);
        }
        example.setOrderByClause("id desc");
        List<EnumInfo> list = enumMapper.selectByExample(example);
        zdhPermissionService.dynamicAuth(ctx, list);
        return list;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public int deleteTasks(UserContext ctx, String[] ids) throws Exception {
        zdhPermissionService.checkAttrPermissionByIds(ctx, enumMapper, enumMapper.getTable(), ids, Const.ATTR_ACTIONS_DEL);
        return enumMapper.deleteBatchByIds(ids);
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public boolean addEnum(UserContext ctx, EnumInfo enumInfo, String[] enum_value, String[] enum_value_context) throws Exception {
        checkAttrPermissionByProduct(ctx, enumInfo.getProduct_code(), Const.ATTR_ACTIONS_ADD);

        enumInfo.setOwner(ctx.getOwner());

        //校验枚举code是否唯一
        EnumInfo ei = new EnumInfo();
        ei.setEnum_code(enumInfo.getEnum_code());
        ei.setProduct_code(enumInfo.getProduct_code());
        ei.setIs_delete(Const.NOT_DELETE);

        EnumInfo enumInfo1 = enumMapper.selectOne(ei);
        if(enumInfo1 != null){
            return true;
        }

        List<Map<String, Object>> jsonArray = new ArrayList<>();
        for(int i=0;i<enum_value.length;i++){
            Map<String, Object> jsonObject = new LinkedHashMap<>();
            jsonObject.put("enum_value", enum_value[i]);
            jsonObject.put("enum_value_context", enum_value_context[i]);
            jsonArray.add(jsonObject);
        }

        enumInfo.setEnum_json(JsonUtil.formatJsonString(jsonArray));
        enumInfo.setId(SnowflakeIdWorker.getInstance().nextId() + "");
        enumInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
        enumInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        enumInfo.setIs_delete(Const.NOT_DELETE);
        enumMapper.insertSelective(enumInfo);
        return false;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void updateEnum(UserContext ctx, EnumInfo enumInfo, String[] enum_value, String[] enum_value_context) throws Exception {
        checkAttrPermissionByProduct(ctx, enumInfo.getProduct_code(), Const.ATTR_ACTIONS_EDIT);

        enumInfo.setOwner(ctx.getOwner());
        enumInfo.setIs_delete(Const.NOT_DELETE);
        enumInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        List<Map<String, Object>> jsonArray = new ArrayList<>();
        for(int i=0;i<enum_value.length;i++){
            Map<String, Object> jsonObject = new LinkedHashMap<>();
            jsonObject.put("enum_value", enum_value[i]);
            jsonObject.put("enum_value_context", enum_value_context[i]);
            jsonArray.add(jsonObject);
        }

        enumInfo.setEnum_json(JsonUtil.formatJsonString(jsonArray));

        enumMapper.updateByPrimaryKeySelective(enumInfo);
    }

    @Override
    public EnumInfo selectByCode(UserContext ctx, String enum_code) throws Exception {
        List<EnumInfo> list;
        Example example = new Example(EnumInfo.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("enum_code", enum_code);
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        criteria.andEqualTo("product_code", ctx.getProductCode());

        list = enumMapper.selectByExample(example);

        if(list != null && list.size() == 1){
            return list.get(0);
        }
        throw new Exception("未找到对应枚举值");
    }

    /**
     * 通过归属产品控制数据权限(内联自BaseController.dynamicPermissionByProduct, 语义不变)
     */
    private void dynamicPermissionByProduct(UserContext ctx, Example.Criteria criteria) throws Exception {
        //根据账号,查询归属产品
        UserAndGroupPermissionDimensionValueInfo dim_permission = zdhPermissionService.get_dim_permission(
                ctx.getProductCode(), ctx.getOwner(), ctx.getUserGroup());

        List<String> dim_products = dim_permission.getDim_products();
        if(dim_products != null && dim_products.size() == 0){
            dim_products.add(PERM_FILTER_NONE);
        }
        criteria.andIn("product_code", dim_products);
    }

    /**
     * 通过指定产品校验是否有对应(增,删,改,查)权限(内联自BaseController.checkAttrPermissionByProduct, 语义不变)
     */
    private void checkAttrPermissionByProduct(UserContext ctx, String product_code, String[] actions) throws Exception {
        if(StringUtils.isEmpty(product_code)){
            throw new Exception("产品code为空");
        }
        Map<String, List<String>> dims = zdhPermissionService.dynamicPermissionByProductAndGroup(ctx);
        if(!dims.get("product_codes").contains(product_code)){
            throw new Exception("无产品权限,产品code: "+product_code);
        }

        //检查是否有维度对应自定义权限(增,删,改,审批等)
        Map<String, Map<String, String>> dim_product_attrs = zdhPermissionService.get_dim_value_attr_by_user_account(
                ctx.getProductCode(), ctx.getOwner(), ctx.getUserGroup(), "dim_product");
        for (String action: actions){
            if(action.equalsIgnoreCase("select")){
                continue;
            }
            if(!dim_product_attrs.containsKey(product_code)){
                throw new Exception("无归属产品权限,归属产品code: "+product_code);
            }
            if(!dim_product_attrs.get(product_code).containsKey(action) || !dim_product_attrs.get(product_code).get(action).equalsIgnoreCase("true")){
                throw new Exception("归属产品code: "+product_code+", 无"+action+"权限");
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
}
