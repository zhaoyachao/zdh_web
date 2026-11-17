package com.zyc.zdh.service.impl;

import com.zyc.notscan.ExampleBuilder;
import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.WechatMapper;
import com.zyc.zdh.dao.primary.WechatSignalEnumMapper;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.UserAndGroupPermissionDimensionValueInfo;
import com.zyc.zdh.entity.WechatInfo;
import com.zyc.zdh.entity.WechatSignalEnum;
import com.zyc.zdh.service.WechatSignalEnumService;
import com.zyc.zdh.service.ZdhPermissionService;
import com.zyc.zdh.util.Const;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.session.RowBounds;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;

import java.sql.Timestamp;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 信令枚举管理业务服务实现
 */
@Service
public class WechatSignalEnumServiceImpl implements WechatSignalEnumService {

    /** 数据权限过滤:无权限时用于占位过滤的值(不存在的维度值,保证查询结果为空) */
    private static final String PERM_FILTER_NONE = "-1";

    @Autowired
    private WechatMapper wechatMapper;
    @Autowired
    private WechatSignalEnumMapper wechatSignalEnumMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;

    @Override
    public PageResult<List<WechatSignalEnum>> selectByParamsByPage(UserContext ctx, String context, String product_code, String wechat_channel, int limit, int offset) throws Exception {
        Example example=new Example(WechatSignalEnum.class);
        Example.Criteria criteria=example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        criteria.andIn("wechat_channel", getWechatChannelList(ctx));

        if(!StringUtils.isEmpty(product_code)){
            criteria.andEqualTo("product_code", product_code);
        }
        if(!StringUtils.isEmpty(wechat_channel)){
            criteria.andEqualTo("wechat_channel", wechat_channel);
        }

        Example.Criteria criteria2=example.createCriteria();
        if(!StringUtils.isEmpty(context)){
            criteria2.orLike("signal_code", getLikeCondition(context));
            criteria2.orLike("signal_name", getLikeCondition(context));
            example.and(criteria2);
        }
        example.setOrderByClause("id desc");
        RowBounds rowBounds=new RowBounds(offset,limit);
        int total = wechatSignalEnumMapper.selectCountByExample(example);

        List<WechatSignalEnum> list = wechatSignalEnumMapper.selectByExampleAndRowBounds(example, rowBounds);
        zdhPermissionService.dynamicAuth(ctx, list);

        PageResult<List<WechatSignalEnum>> pageResult=new PageResult<>();
        pageResult.setTotal(total);
        pageResult.setRows(list);

        return pageResult;
    }

    @Override
    public WechatSignalEnum selectById(UserContext ctx, String id) throws Exception {
        WechatSignalEnum wechatSignalEnum = wechatSignalEnumMapper.selectByPrimaryKey(id);
        checkAttrPermissionByProduct(ctx, wechatSignalEnum.getProduct_code(), Const.ATTR_ACTIONS_SELECT);
        return wechatSignalEnum;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public WechatSignalEnum add(UserContext ctx, WechatSignalEnum wechatSignalEnum) throws Exception {
        wechatSignalEnum.setIs_delete(Const.NOT_DELETE);
        wechatSignalEnum.setOwner(ctx.getOwner());
        wechatSignalEnum.setCreate_time(new Timestamp(System.currentTimeMillis()));
        wechatSignalEnum.setUpdate_time(new Timestamp(System.currentTimeMillis()));

        checkAttrPermissionByProduct(ctx, wechatSignalEnum.getProduct_code(), Const.ATTR_ACTIONS_ADD);

        wechatSignalEnumMapper.insertSelective(wechatSignalEnum);
        return wechatSignalEnum;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public WechatSignalEnum update(UserContext ctx, WechatSignalEnum wechatSignalEnum) throws Exception {
        WechatSignalEnum old = wechatSignalEnumMapper.selectByPrimaryKey(wechatSignalEnum.getId());

        checkAttrPermissionByProduct(ctx, old.getProduct_code(), Const.ATTR_ACTIONS_EDIT);
        checkAttrPermissionByProduct(ctx, wechatSignalEnum.getProduct_code(), Const.ATTR_ACTIONS_EDIT);

        wechatSignalEnum.setCreate_time(old.getCreate_time());
        wechatSignalEnum.setOwner(old.getOwner());
        wechatSignalEnum.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        wechatSignalEnum.setIs_delete(Const.NOT_DELETE);
        wechatSignalEnumMapper.updateByPrimaryKeySelective(wechatSignalEnum);

        return wechatSignalEnum;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void delete(UserContext ctx, String[] ids) throws Exception {
        List<WechatSignalEnum> list = wechatSignalEnumMapper.selectObjectByIds(wechatSignalEnumMapper.getTable(), ids);
        Set<String> collect = list.stream().map(item -> item.getProduct_code()).collect(Collectors.toSet());
        for (String pc : collect){
            checkAttrPermissionByProduct(ctx, pc, Const.ATTR_ACTIONS_DEL);
        }
        wechatSignalEnumMapper.deleteLogicByIds(wechatSignalEnumMapper.getTable(), ids, new Timestamp(System.currentTimeMillis()));
    }

    /**
     * 返回 %conditon% 格式
     * @param condition
     * @return
     */
    private String getLikeCondition(String condition){
        return "%"+condition+"%";
    }

    /**
     * 查询用户及用户组绑定的产品code集合
     * @param ctx 用户上下文
     * @return
     * @throws Exception
     */
    private List<String> getPermissionByProduct(UserContext ctx) throws Exception {

        //根据账号,查询归属产品
        UserAndGroupPermissionDimensionValueInfo dim_permission = zdhPermissionService.get_dim_permission(ctx.getProductCode(), ctx.getOwner(), ctx.getUserGroup());

        List<String> dim_products = dim_permission.getDim_products();
        if(dim_products != null && dim_products.size() == 0){
            dim_products.add(PERM_FILTER_NONE);
        }
        return dim_products;
    }

    /**
     * 获取有权限的服务号列表
     * @param ctx 用户上下文
     * @return
     * @throws Exception
     */
    private List<String> getWechatChannelList(UserContext ctx) throws Exception {
        List<String> permissionByProduct = getPermissionByProduct(ctx);
        //根据产品code查询所有的服务号
        Example example = ExampleBuilder.forEntity(WechatInfo.class)
                .andEqualTo("is_delete", Const.NOT_DELETE)
                .andIn("product_code", permissionByProduct)
                .build();
        List<WechatInfo> wechatInfos = wechatMapper.selectByExample(example);
        List<String> collect = wechatInfos.stream().map(wechatInfo -> wechatInfo.getWechat_channel()).collect(Collectors.toList());
        if(collect.isEmpty()){
            collect.add("");
        }
        return collect;
    }

    /**
     * 通过指定产品校验是否有对应(增,删,改,查)权限
     * @param ctx 用户上下文
     * @param product_code
     * @param actions
     * @throws Exception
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
        Map<String, Map<String, String>> dim_product_attrs = zdhPermissionService.get_dim_value_attr_by_user_account(ctx.getProductCode(),ctx.getOwner(),ctx.getUserGroup(), "dim_product");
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
}
