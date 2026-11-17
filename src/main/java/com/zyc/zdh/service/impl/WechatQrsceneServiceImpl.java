package com.zyc.zdh.service.impl;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.WechatQrsceneMapper;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.UserAndGroupPermissionDimensionValueInfo;
import com.zyc.zdh.entity.WechatQrsceneInfo;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.service.WechatQrsceneService;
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
 * 微信二维码场景信息表业务服务实现
 */
@Service
public class WechatQrsceneServiceImpl implements WechatQrsceneService {

    /** 数据权限过滤:无权限时用于占位过滤的值(不存在的维度值,保证查询结果为空) */
    private static final String PERM_FILTER_NONE = "-1";

    @Autowired
    private WechatQrsceneMapper wechatQrsceneMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;

    @Override
    public List<WechatQrsceneInfo> list(UserContext ctx, String context, String product_code, String dim_group) throws Exception {
        Example example=new Example(WechatQrsceneInfo.class);
        Example.Criteria criteria=example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        dynamicPermissionByProduct(ctx, criteria);

        if(!StringUtils.isEmpty(product_code)){
            criteria.andEqualTo("product_code", product_code);
        }
        if(!StringUtils.isEmpty(dim_group)){
            criteria.andEqualTo("dim_group", dim_group);
        }
        Example.Criteria criteria2=example.createCriteria();
        if(!StringUtils.isEmpty(context)){
            criteria2.orLike("qrscene", getLikeCondition(context));
            criteria2.orLike("qrscene_name", getLikeCondition(context));
            example.and(criteria2);
        }
        example.setOrderByClause("id desc");
        List<WechatQrsceneInfo> wechatQrsceneInfos = wechatQrsceneMapper.selectByExample(example);
        zdhPermissionService.dynamicAuth(ctx, wechatQrsceneInfos);

        return wechatQrsceneInfos;
    }

    @Override
    public PageResult<List<WechatQrsceneInfo>> listByPage(UserContext ctx, String context, String product_code, String dim_group,
                                                          int limit, int offset) throws Exception {
        Example example=new Example(WechatQrsceneInfo.class);
        Example.Criteria criteria=example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);

        dynamicPermissionByProduct(ctx, criteria);

        if(!StringUtils.isEmpty(product_code)){
            criteria.andEqualTo("product_code", product_code);
        }
        if(!StringUtils.isEmpty(dim_group)){
            criteria.andEqualTo("dim_group", dim_group);
        }

        Example.Criteria criteria2=example.createCriteria();
        if(!StringUtils.isEmpty(context)){
            criteria2.orLike("qrscene", getLikeCondition(context));
            criteria2.orLike("qrscene_name", getLikeCondition(context));
            example.and(criteria2);
        }
        example.setOrderByClause("id desc");
        RowBounds rowBounds=new RowBounds(offset,limit);
        int total = wechatQrsceneMapper.selectCountByExample(example);

        List<WechatQrsceneInfo> wechatQrsceneInfos = wechatQrsceneMapper.selectByExampleAndRowBounds(example, rowBounds);
        zdhPermissionService.dynamicAuth(ctx, wechatQrsceneInfos);

        PageResult<List<WechatQrsceneInfo>> pageResult=new PageResult<>();
        pageResult.setTotal(total);
        pageResult.setRows(wechatQrsceneInfos);

        return pageResult;
    }

    @Override
    public WechatQrsceneInfo detail(UserContext ctx, String id) throws Exception {
        WechatQrsceneInfo wechatQrsceneInfo = wechatQrsceneMapper.selectByPrimaryKey(id);
        checkAttrPermissionByProduct(ctx, wechatQrsceneInfo.getProduct_code(), Const.ATTR_ACTIONS_SELECT);
        return wechatQrsceneInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public WechatQrsceneInfo update(UserContext ctx, WechatQrsceneInfo wechatQrsceneInfo) throws Exception {

        WechatQrsceneInfo oldWechatQrsceneInfo = wechatQrsceneMapper.selectByPrimaryKey(wechatQrsceneInfo.getId());

        checkAttrPermissionByProduct(ctx, wechatQrsceneInfo.getProduct_code(), Const.ATTR_ACTIONS_EDIT);
        checkAttrPermissionByProduct(ctx, oldWechatQrsceneInfo.getProduct_code(), Const.ATTR_ACTIONS_EDIT);


        wechatQrsceneInfo.setCreate_time(oldWechatQrsceneInfo.getCreate_time());
        wechatQrsceneInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        wechatQrsceneInfo.setIs_delete(Const.NOT_DELETE);
        wechatQrsceneMapper.updateByPrimaryKeySelective(wechatQrsceneInfo);

        return wechatQrsceneInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public WechatQrsceneInfo add(UserContext ctx, WechatQrsceneInfo wechatQrsceneInfo) throws Exception {
        wechatQrsceneInfo.setId(SnowflakeIdWorker.getInstance().nextId()+"");
        wechatQrsceneInfo.setOwner(ctx.getOwner());
        wechatQrsceneInfo.setIs_delete(Const.NOT_DELETE);
        wechatQrsceneInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
        wechatQrsceneInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));

        checkAttrPermissionByProduct(ctx, wechatQrsceneInfo.getProduct_code(), Const.ATTR_ACTIONS_ADD);
        wechatQrsceneMapper.insertSelective(wechatQrsceneInfo);
        return wechatQrsceneInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void delete(UserContext ctx, String[] ids) throws Exception {
        zdhPermissionService.checkAttrPermissionByIds(ctx, wechatQrsceneMapper, wechatQrsceneMapper.getTable(), ids, Const.ATTR_ACTIONS_DEL);
        wechatQrsceneMapper.deleteLogicByIds(wechatQrsceneMapper.getTable(),ids, new Timestamp(System.currentTimeMillis()));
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

    /**
     * 返回 %conditon% 格式
     * @param condition
     * @return
     */
    private String getLikeCondition(String condition){
        return "%"+condition+"%";
    }
}
