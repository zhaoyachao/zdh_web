package com.zyc.zdh.service.impl;

import com.google.common.collect.Lists;
import com.zyc.notscan.ExampleBuilder;
import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.WechatMapper;
import com.zyc.zdh.dao.primary.WechatTagMapper;
import com.zyc.zdh.dao.primary.WechatUserTagMapper;
import com.zyc.zdh.entity.BaseWechatChannelAuthInfo;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.UserAndGroupPermissionDimensionValueInfo;
import com.zyc.zdh.entity.WechatInfo;
import com.zyc.zdh.entity.WechatTagInfo;
import com.zyc.zdh.entity.WechatUserTagInfo;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.pushx.PushxWechatTagService;
import com.zyc.zdh.pushx.entity.WechatTagResponse;
import com.zyc.zdh.service.WechatUserTagService;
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
 * 微信用户标签明细业务服务实现
 */
@Service
public class WechatUserTagServiceImpl implements WechatUserTagService {

    private String ZDH_PERMISSION_WECHAT_CHANNEL="zdh_permission_wechat_channel";

    /** 数据权限过滤:无权限时用于占位过滤的值(不存在的维度值,保证查询结果为空) */
    private static final String PERM_FILTER_NONE = "-1";

    @Autowired
    private WechatTagMapper wechatTagMapper;
    @Autowired
    private WechatUserTagMapper wechatUserTagMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;
    @Autowired
    private PushxWechatTagService pushxWechatTagService;
    @Autowired
    private WechatMapper wechatMapper;

    @Override
    public List<WechatUserTagInfo> selectByParams(UserContext ctx, String context, String wechat_channel) throws Exception {
        Example example=new Example(WechatUserTagInfo.class);
        Example.Criteria criteria=example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        criteria.andIn("wechat_channel", getWechatChannelList(ctx));
        //dynamicPermissionByProductAndGroup(zdhPermissionService, criteria);
        //dynamicPermissionByProduct(zdhPermissionService, criteria);

        if(!StringUtils.isEmpty(wechat_channel)){
            criteria.andEqualTo("wechat_channel", wechat_channel);
        }

        Example.Criteria criteria2=example.createCriteria();
        if(!StringUtils.isEmpty(context)){
            criteria2.orLike("context", getLikeCondition(context));
            example.and(criteria2);
        }
        example.setOrderByClause("id desc");
        List<WechatUserTagInfo> wechatUserTagInfos = wechatUserTagMapper.selectByExample(example);
        zdhPermissionService.dynamicAuth(ctx, wechatUserTagInfos);

        return wechatUserTagInfos;
    }

    @Override
    public PageResult<List<WechatUserTagInfo>> selectByParamsByPage(UserContext ctx, String context, String wechat_channel, int limit, int offset) throws Exception {
        Example example=new Example(WechatUserTagInfo.class);
        Example.Criteria criteria=example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        criteria.andIn("wechat_channel", getWechatChannelList(ctx));
        //dynamicPermissionByProductAndGroup(zdhPermissionService, criteria);
        //dynamicPermissionByProduct(zdhPermissionService, criteria);

        if(!StringUtils.isEmpty(wechat_channel)){
            criteria.andEqualTo("wechat_channel", wechat_channel);
        }

        Example.Criteria criteria2=example.createCriteria();
        if(!StringUtils.isEmpty(context)){
            criteria2.orLike("context", getLikeCondition(context));
            example.and(criteria2);
        }
        example.setOrderByClause("id desc");
        RowBounds rowBounds=new RowBounds(offset,limit);
        int total = wechatUserTagMapper.selectCountByExample(example);

        List<WechatUserTagInfo> wechatUserTagInfos = wechatUserTagMapper.selectByExampleAndRowBounds(example, rowBounds);
        zdhPermissionService.dynamicAuth(ctx, wechatUserTagInfos);

        //替换tag枚举
        Example example3=new Example(WechatTagInfo.class);
        Example.Criteria criteria3=example3.createCriteria();
        criteria3.andEqualTo("is_delete", Const.NOT_DELETE);
        dynamicPermissionByProduct(ctx, criteria3);
        List<WechatTagInfo> wechatTagInfos = wechatTagMapper.selectByExample(example3);

        //生成tid和tname的映射关系
        Map<String, String> tidAndTname = wechatTagInfos.stream().collect(Collectors.toMap(WechatTagInfo::getTid, WechatTagInfo::getTname));

        wechatUserTagInfos.forEach(wechatUserTagInfo -> {
            wechatUserTagInfo.setTag_name(tidAndTname.get(wechatUserTagInfo.getTag_id()));
        });

        PageResult<List<WechatUserTagInfo>> pageResult=new PageResult<>();
        pageResult.setTotal(total);
        pageResult.setRows(wechatUserTagInfos);

        return pageResult;
    }

    @Override
    public WechatUserTagInfo selectById(UserContext ctx, String id) throws Exception {
        WechatUserTagInfo wechatUserTagInfo = wechatUserTagMapper.selectByPrimaryKey(id);
        checkAttrPermissionByProduct(ctx,  getBaseWechatChannelAuthInfoByChannel(ctx, wechatUserTagInfo.getWechat_channel()).getProduct_code(), Const.ATTR_ACTIONS_SELECT);
        //checkAttrPermissionByProductAndDimGroup(ctx,  wechatUserTagInfo.getProduct_code(), wechatUserTagInfo.getDim_group(), Const.ATTR_ACTIONS_SELECT);
        //checkAttrPermissionByProduct(ctx,  wechatUserTagInfo.getProduct_code(), Const.ATTR_ACTIONS_SELECT);
        return wechatUserTagInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public WechatUserTagInfo add(UserContext ctx, WechatUserTagInfo wechatUserTagInfo) throws Exception {
        wechatUserTagInfo.setId(SnowflakeIdWorker.getInstance().nextId()+"");
        //wechatUserTagInfo.setOwner(getOwner());
        wechatUserTagInfo.setIs_delete(Const.NOT_DELETE);
        wechatUserTagInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
        wechatUserTagInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));

        checkAttrPermissionByProduct(ctx,  getBaseWechatChannelAuthInfoByChannel(ctx, wechatUserTagInfo.getWechat_channel()).getProduct_code(), Const.ATTR_ACTIONS_ADD);
        //checkAttrPermissionByProductAndDimGroup(ctx, wechatUserTagInfo.getProduct_code(), wechatUserTagInfo.getDim_group(), Const.ATTR_ACTIONS_ADD);
        //checkAttrPermissionByProduct(ctx, wechatUserTagInfo.getProduct_code(), Const.ATTR_ACTIONS_ADD);
        WechatTagResponse tagResponse = pushxWechatTagService.batchtagging(wechatUserTagInfo, Lists.newArrayList(wechatUserTagInfo.getOpenid()));
        if(!tagResponse.isSuccess()){
            throw new Exception(tagResponse.getMsg());
        }
        wechatUserTagMapper.insertSelective(wechatUserTagInfo);
        return wechatUserTagInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void delete(UserContext ctx, String[] ids) throws Exception {
        //checkAttrPermissionByProductAndDimGroup(zdhPermissionService, wechatUserTagMapper, wechatUserTagMapper.getTable(), ids, getAttrDel());
        List<WechatUserTagInfo> wechatUserTagInfos = wechatUserTagMapper.selectObjectByIds(wechatUserTagMapper.getTable(), ids);
        String lastTagId = "";
        for (WechatUserTagInfo wechatUserTagInfo : wechatUserTagInfos) {
            if(!StringUtils.isEmpty(lastTagId) && !lastTagId.equals(wechatUserTagInfo.getTag_id())){
                throw new Exception("微信用户标签明细删除失败,请选择同一标签进行删除");
            }
        }
        Set<String> collect = wechatUserTagInfos.stream().map(wechatUserTagInfo -> wechatUserTagInfo.getWechat_channel()).collect(Collectors.toSet());
        for (String wechat_channel:collect){
            checkAttrPermissionByProduct(ctx,  getBaseWechatChannelAuthInfoByChannel(ctx, wechat_channel).getProduct_code(), Const.ATTR_ACTIONS_DEL);
        }

        WechatTagResponse batchuntagging = pushxWechatTagService.batchuntagging(wechatUserTagInfos.get(0), Lists.newArrayList(ids));
        if(!batchuntagging.isSuccess()){
            throw new Exception(batchuntagging.getMsg());
        }
        wechatUserTagMapper.deleteLogicByIds(wechatUserTagMapper.getTable(),ids, new Timestamp(System.currentTimeMillis()));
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
     * 获取微信服务号对应产品的属性权限, 支持缓存
     * @param ctx 用户上下文
     * @param wechat_channel
     * @return
     * @throws Exception
     */
    private BaseWechatChannelAuthInfo getBaseWechatChannelAuthInfoByChannel(UserContext ctx, String wechat_channel) throws Exception {

        String product_code = zdhPermissionService.getProductCodeByWechatChannel(wechat_channel);

        BaseWechatChannelAuthInfo baseWechatChannelAuthInfo = new BaseWechatChannelAuthInfo();
        BaseWechatChannelAuthInfo.Auth auth = new BaseWechatChannelAuthInfo.Auth();
        baseWechatChannelAuthInfo.setProduct_code(product_code);
        baseWechatChannelAuthInfo.setAuth(auth);
        if(StringUtils.isEmpty(product_code)){
            return baseWechatChannelAuthInfo;
        }

        String key = ZDH_PERMISSION_WECHAT_CHANNEL+"_"+product_code+"_"+ctx.getOwner();

        String cache = getCache(key);
        if(!StringUtils.isEmpty(cache)){
            return JsonUtil.toJavaBean(cache, BaseWechatChannelAuthInfo.class);
        }

        //检查是否有维度对应自定义权限(增,删,改,审批等)
        Map<String, Map<String, String>> dim_product_attrs = zdhPermissionService.get_dim_value_attr_by_user_account(product_code,ctx.getOwner(),ctx.getUserGroup(), "dim_product");
        if(dim_product_attrs.containsKey(product_code)){
            auth.setActions(dim_product_attrs.get(product_code));
        }

        setCache(key, JsonUtil.formatJsonString(baseWechatChannelAuthInfo));
        return baseWechatChannelAuthInfo;

    }

    private void setCache(String key, String data){
        RedisUtil redisUtil= (RedisUtil) SpringContext.getBean("redisUtil");
        redisUtil.set(key, data, 300L, TimeUnit.SECONDS);
    }

    private String getCache(String key){
        RedisUtil redisUtil= (RedisUtil) SpringContext.getBean("redisUtil");
        return redisUtil.get(key,"").toString();
    }
}
