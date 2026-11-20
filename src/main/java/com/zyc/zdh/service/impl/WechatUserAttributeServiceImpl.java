package com.zyc.zdh.service.impl;

import com.zyc.notscan.ExampleBuilder;
import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.WechatMapper;
import com.zyc.zdh.dao.primary.WechatUserAttributeMapper;
import com.zyc.zdh.entity.BaseWechatChannelAuthInfo;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.UserAndGroupPermissionDimensionValueInfo;
import com.zyc.zdh.entity.WechatInfo;
import com.zyc.zdh.entity.WechatUserAttribute;
import com.zyc.zdh.service.WechatUserAttributeService;
import com.zyc.zdh.service.ZdhPermissionService;
import com.zyc.zdh.shiro.RedisUtil;
import com.zyc.zdh.util.Const;
import com.zyc.zdh.util.JsonUtil;
import com.zyc.zdh.util.SpringContext;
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
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 微信用户属性绑定表业务服务实现
 */
@Service
public class WechatUserAttributeServiceImpl implements WechatUserAttributeService {

    private String ZDH_PERMISSION_WECHAT_CHANNEL="zdh_permission_wechat_channel";

    /** 数据权限过滤:无权限时用于占位过滤的值(不存在的维度值,保证查询结果为空) */
    private static final String PERM_FILTER_NONE = "-1";

    @Autowired
    private WechatMapper wechatMapper;
    @Autowired
    private WechatUserAttributeMapper wechatUserAttributeMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;

    @Override
    public List<WechatUserAttribute> selectByParams(UserContext ctx, String context, String product_code, String dim_group) throws Exception {
        Example example=new Example(WechatUserAttribute.class);
        Example.Criteria criteria=example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        criteria.andIn("wechat_channel", zdhPermissionService.getWechatChannelList(ctx));
        //dynamicPermissionByProductAndGroup(zdhPermissionService, criteria);
        //dynamicPermissionByProduct(zdhPermissionService, criteria);

        Example.Criteria criteria2=example.createCriteria();
        if(!StringUtils.isEmpty(context)){
            criteria2.orLike("context", getLikeCondition(context));
            example.and(criteria2);
        }
        example.setOrderByClause("id desc");
        List<WechatUserAttribute> wechatUserAttributes = wechatUserAttributeMapper.selectByExample(example);
        zdhPermissionService.dynamicAuth(ctx, wechatUserAttributes);

        return wechatUserAttributes;
    }

    @Override
    public PageResult<List<WechatUserAttribute>> selectByParamsByPage(UserContext ctx, String context, String openid, String wechat_channel, int limit, int offset) throws Exception {
        Example example=new Example(WechatUserAttribute.class);
        Example.Criteria criteria=example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        criteria.andIn("wechat_channel", zdhPermissionService.getWechatChannelList(ctx));
        //dynamicPermissionByProductAndGroup(zdhPermissionService, criteria);
        //dynamicPermissionByProduct(zdhPermissionService, criteria);

        if(!StringUtils.isEmpty(openid)){
            criteria.andEqualTo("openid", openid);
        }
        if(!StringUtils.isEmpty(wechat_channel)){
            criteria.andEqualTo("wechat_channel", wechat_channel);
        }

        Example.Criteria criteria2=example.createCriteria();
        if(!StringUtils.isEmpty(context)){
            criteria2.orLike("attribute_type", getLikeCondition(context));
            criteria2.orLike("attribute_value", getLikeCondition(context));
            example.and(criteria2);
        }
        example.setOrderByClause("id desc");
        RowBounds rowBounds=new RowBounds(offset,limit);
        int total = wechatUserAttributeMapper.selectCountByExample(example);

        List<WechatUserAttribute> wechatUserAttributes = wechatUserAttributeMapper.selectByExampleAndRowBounds(example, rowBounds);
        zdhPermissionService.dynamicAuth(ctx, wechatUserAttributes);

        PageResult<List<WechatUserAttribute>> pageResult=new PageResult<>();
        pageResult.setTotal(total);
        pageResult.setRows(wechatUserAttributes);

        return pageResult;
    }

    @Override
    public WechatUserAttribute selectById(UserContext ctx, String id) throws Exception {
        WechatUserAttribute wechatUserAttribute = wechatUserAttributeMapper.selectByPrimaryKey(id);
        String product_code = zdhPermissionService.getBaseWechatChannelAuthInfoByChannel(ctx, wechatUserAttribute.getWechat_channel()).getProduct_code();
        //checkAttrPermissionByProductAndDimGroup(ctx,  wechatSubscriptionInfo.getProduct_code(), wechatSubscriptionInfo.getDim_group(), Const.ATTR_ACTIONS_SELECT);
        zdhPermissionService.checkAttrPermissionByProduct(ctx,  product_code, Const.ATTR_ACTIONS_SELECT);
        return wechatUserAttribute;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public WechatUserAttribute update(UserContext ctx, WechatUserAttribute wechatUserAttribute) throws Exception {

        WechatUserAttribute oldWechatUserAttribute = wechatUserAttributeMapper.selectByPrimaryKey(wechatUserAttribute.getId());

        zdhPermissionService.checkAttrPermissionByProduct(ctx,  zdhPermissionService.getBaseWechatChannelAuthInfoByChannel(ctx, oldWechatUserAttribute.getWechat_channel()).getProduct_code(), Const.ATTR_ACTIONS_EDIT);
        zdhPermissionService.checkAttrPermissionByProduct(ctx,  zdhPermissionService.getBaseWechatChannelAuthInfoByChannel(ctx, wechatUserAttribute.getWechat_channel()).getProduct_code(), Const.ATTR_ACTIONS_EDIT);



        wechatUserAttribute.setCreate_time(oldWechatUserAttribute.getCreate_time());
        wechatUserAttribute.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        wechatUserAttribute.setIs_delete(Const.NOT_DELETE);
        wechatUserAttributeMapper.updateByPrimaryKeySelective(wechatUserAttribute);

        return wechatUserAttribute;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public WechatUserAttribute add(UserContext ctx, WechatUserAttribute wechatUserAttribute) throws Exception {
        //wechatUserAttribute.setId(SnowflakeIdWorker.getInstance().nextId()+"");

        wechatUserAttribute.setIs_delete(Const.NOT_DELETE);
        wechatUserAttribute.setCreate_time(new Timestamp(System.currentTimeMillis()));
        wechatUserAttribute.setUpdate_time(new Timestamp(System.currentTimeMillis()));

        zdhPermissionService.checkAttrPermissionByProduct(ctx,  zdhPermissionService.getBaseWechatChannelAuthInfoByChannel(ctx, wechatUserAttribute.getWechat_channel()).getProduct_code(), Const.ATTR_ACTIONS_ADD);

        //checkAttrPermissionByProductAndDimGroup(ctx, wechatUserAttribute.getProduct_code(), wechatUserAttribute.getDim_group(), Const.ATTR_ACTIONS_ADD);
        //checkAttrPermissionByProduct(ctx, wechatUserAttribute.getProduct_code(), Const.ATTR_ACTIONS_ADD);
        wechatUserAttributeMapper.insertSelective(wechatUserAttribute);
        return wechatUserAttribute;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void delete(UserContext ctx, String[] ids) throws Exception {
        //checkAttrPermissionByProductAndDimGroup(zdhPermissionService, wechatUserAttributeMapper, wechatUserAttributeMapper.getTable(), ids, getAttrDel());
        List<WechatUserAttribute> wechatUserAttributes = wechatUserAttributeMapper.selectObjectByIds(wechatUserAttributeMapper.getTable(), ids);
        Set<String> collect = wechatUserAttributes.stream().map(wechatSubscriptionInfo -> wechatSubscriptionInfo.getWechat_channel()).collect(Collectors.toSet());
        for (String wechat_channel:collect){
            zdhPermissionService.checkAttrPermissionByProduct(ctx,  zdhPermissionService.getBaseWechatChannelAuthInfoByChannel(ctx, wechat_channel).getProduct_code(), Const.ATTR_ACTIONS_DEL);
        }
        wechatUserAttributeMapper.deleteLogicByIds(wechatUserAttributeMapper.getTable(),ids, new Timestamp(System.currentTimeMillis()));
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
