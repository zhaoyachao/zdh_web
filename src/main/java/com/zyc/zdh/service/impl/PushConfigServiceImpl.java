package com.zyc.zdh.service.impl;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.PushConfigMapper;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.PushConfigInfo;
import com.zyc.zdh.entity.UserAndGroupPermissionDimensionValueInfo;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.service.PushConfigService;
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

/**
 * push 通用配置业务服务实现
 *
 * 使用权限控制需要PushConfigInfo 继承BaseProductAuthInfo 或者 BaseProductAndDimGroupAuthInfo
 */
@Service
public class PushConfigServiceImpl implements PushConfigService {

    /** 数据权限过滤:无权限时用于占位过滤的值(不存在的维度值,保证查询结果为空) */
    private static final String PERM_FILTER_NONE = "-1";

    @Autowired
    private PushConfigMapper pushConfigMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;

    @Override
    public List<PushConfigInfo> list(UserContext ctx, String context, String product_code) throws Exception {
        Example example=new Example(PushConfigInfo.class);
        Example.Criteria criteria=example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        //dynamicPermissionByProductAndGroup(zdhPermissionService, criteria);
        dynamicPermissionByProduct(ctx, criteria);

        if(!StringUtils.isEmpty(product_code)){
            criteria.andEqualTo("product_code", product_code);
        }
        Example.Criteria criteria2=example.createCriteria();
        if(!StringUtils.isEmpty(context)){
            criteria2.orLike("config_key", getLikeCondition(context));
            criteria2.orLike("config_name", getLikeCondition(context));
            criteria2.orLike("config", getLikeCondition(context));
            example.and(criteria2);
        }
        example.setOrderByClause("id desc");
        List<PushConfigInfo> pushConfigInfos = pushConfigMapper.selectByExample(example);
        zdhPermissionService.dynamicAuth(ctx, pushConfigInfos);

        return pushConfigInfos;
    }

    @Override
    public PageResult<List<PushConfigInfo>> listByPage(UserContext ctx, String context, String product_code,
                                                       int limit, int offset) throws Exception {
        Example example=new Example(PushConfigInfo.class);
        Example.Criteria criteria=example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);

        //dynamicPermissionByProductAndGroup(zdhPermissionService, criteria);
        dynamicPermissionByProduct(ctx, criteria);

        if(!StringUtils.isEmpty(product_code)){
            criteria.andEqualTo("product_code", product_code);
        }

        Example.Criteria criteria2=example.createCriteria();
        if(!StringUtils.isEmpty(context)){
            criteria2.orLike("config_key", getLikeCondition(context));
            criteria2.orLike("config_name", getLikeCondition(context));
            criteria2.orLike("config", getLikeCondition(context));
            example.and(criteria2);
        }
        example.setOrderByClause("id desc");
        RowBounds rowBounds=new RowBounds(offset,limit);
        int total = pushConfigMapper.selectCountByExample(example);

        List<PushConfigInfo> pushConfigInfos = pushConfigMapper.selectByExampleAndRowBounds(example, rowBounds);
        zdhPermissionService.dynamicAuth(ctx, pushConfigInfos);

        PageResult<List<PushConfigInfo>> pageResult=new PageResult<>();
        pageResult.setTotal(total);
        pageResult.setRows(pushConfigInfos);

        return pageResult;
    }

    @Override
    public PushConfigInfo detail(UserContext ctx, String id) throws Exception {
        PushConfigInfo pushConfigInfo = pushConfigMapper.selectByPrimaryKey(id);
        //zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx,  pushConfigInfo.getProduct_code(), pushConfigInfo.getDim_group(), Const.ATTR_ACTIONS_SELECT);
        checkAttrPermissionByProduct(ctx,  pushConfigInfo.getProduct_code(), Const.ATTR_ACTIONS_SELECT);
        return pushConfigInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void update(UserContext ctx, PushConfigInfo pushConfigInfo) throws Exception {

        PushConfigInfo oldPushConfigInfo = pushConfigMapper.selectByPrimaryKey(pushConfigInfo.getId());

        //zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, pushConfigInfo.getProduct_code(), pushConfigInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);
        //zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, oldPushConfigInfo.getProduct_code(), oldPushConfigInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);
        checkAttrPermissionByProduct(ctx, pushConfigInfo.getProduct_code(), Const.ATTR_ACTIONS_EDIT);
        checkAttrPermissionByProduct(ctx, oldPushConfigInfo.getProduct_code(), Const.ATTR_ACTIONS_EDIT);


        pushConfigInfo.setCreate_time(oldPushConfigInfo.getCreate_time());
        pushConfigInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        pushConfigInfo.setIs_delete(Const.NOT_DELETE);
        pushConfigMapper.updateByPrimaryKeySelective(pushConfigInfo);
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void add(UserContext ctx, PushConfigInfo pushConfigInfo) throws Exception {
        pushConfigInfo.setId(SnowflakeIdWorker.getInstance().nextId()+"");
        pushConfigInfo.setOwner(ctx.getOwner());
        pushConfigInfo.setIs_delete(Const.NOT_DELETE);
        pushConfigInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
        pushConfigInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));

        //zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, pushConfigInfo.getProduct_code(), pushConfigInfo.getDim_group(), Const.ATTR_ACTIONS_ADD);
        checkAttrPermissionByProduct(ctx, pushConfigInfo.getProduct_code(), Const.ATTR_ACTIONS_ADD);
        pushConfigMapper.insertSelective(pushConfigInfo);
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void delete(UserContext ctx, String[] ids) throws Exception {
        zdhPermissionService.checkAttrPermissionByIds(ctx, pushConfigMapper, pushConfigMapper.getTable(), ids, Const.ATTR_ACTIONS_DEL);
        pushConfigMapper.deleteLogicByIds(pushConfigMapper.getTable(),ids, new Timestamp(System.currentTimeMillis()));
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
     * 通过归属产品控制数据权限(product_code in 可见产品集合)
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
        Map<String, Map<String, String>> dim_product_attrs = zdhPermissionService.get_dim_value_attr_by_user_account(ctx.getProductCode(), ctx.getOwner(), ctx.getUserGroup(), Const.PERMISSION_DIM_PRODUCT_CODE);
        for (String action: actions){
            if(action.equalsIgnoreCase(Const.ATTR_ACTION_SELECT)){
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
