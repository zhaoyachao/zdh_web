package com.zyc.zdh.service.impl;

import com.zyc.notscan.ExampleBuilder;
import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.WechatMapper;
import com.zyc.zdh.dao.primary.WechatSendNewsMapper;
import com.zyc.zdh.entity.BaseWechatChannelAuthInfo;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.UserAndGroupPermissionDimensionValueInfo;
import com.zyc.zdh.entity.WechatInfo;
import com.zyc.zdh.entity.WechatSendNewsInfo;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.pushx.PushxWechatCommentService;
import com.zyc.zdh.pushx.entity.WechatCommentRequest;
import com.zyc.zdh.service.WechatSendNewsService;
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
 * 微信草稿发布明细业务服务实现
 */
@Service
public class WechatSendNewsServiceImpl implements WechatSendNewsService {

    private String ZDH_PERMISSION_WECHAT_CHANNEL="zdh_permission_wechat_channel";

    /** 数据权限过滤:无权限时用于占位过滤的值(不存在的维度值,保证查询结果为空) */
    private static final String PERM_FILTER_NONE = "-1";

    @Autowired
    private WechatSendNewsMapper wechatSendNewsMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;
    @Autowired
    private WechatMapper wechatMapper;
    @Autowired
    private PushxWechatCommentService pushxWechatCommentService;

    @Override
    public List<WechatSendNewsInfo> selectByParams(UserContext ctx, String context, String wechat_channel) throws Exception {
        Example example=new Example(WechatSendNewsInfo.class);
        Example.Criteria criteria=example.createCriteria();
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
        List<WechatSendNewsInfo> wechatSendNewsInfos = wechatSendNewsMapper.selectByExample(example);
        zdhPermissionService.dynamicAuth(ctx, wechatSendNewsInfos);

        return wechatSendNewsInfos;
    }

    @Override
    public PageResult<List<WechatSendNewsInfo>> selectByParamsByPage(UserContext ctx, String context, String wechat_channel, int limit, int offset) throws Exception {
        Example example=new Example(WechatSendNewsInfo.class);
        Example.Criteria criteria=example.createCriteria();
        criteria.andIn("wechat_channel", getWechatChannelList(ctx));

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
        int total = wechatSendNewsMapper.selectCountByExample(example);

        List<WechatSendNewsInfo> wechatSendNewsInfos = wechatSendNewsMapper.selectByExampleAndRowBounds(example, rowBounds);
        zdhPermissionService.dynamicAuth(ctx, wechatSendNewsInfos);

        PageResult<List<WechatSendNewsInfo>> pageResult=new PageResult<>();
        pageResult.setTotal(total);
        pageResult.setRows(wechatSendNewsInfos);

        return pageResult;
    }

    @Override
    public WechatSendNewsInfo selectById(UserContext ctx, String id) throws Exception {
        WechatSendNewsInfo wechatSendNewsInfo = wechatSendNewsMapper.selectByPrimaryKey(id);
        checkAttrPermissionByProduct(ctx,  getBaseWechatChannelAuthInfoByChannel(ctx, wechatSendNewsInfo.getWechat_channel()).getProduct_code(), Const.ATTR_ACTIONS_SELECT);
        //checkAttrPermissionByProductAndDimGroup(ctx,  wechatSendNewsInfo.getProduct_code(), wechatSendNewsInfo.getDim_group(), Const.ATTR_ACTIONS_SELECT);
        //checkAttrPermissionByProduct(ctx,  wechatSendNewsInfo.getProduct_code(), Const.ATTR_ACTIONS_SELECT);
        return wechatSendNewsInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public WechatSendNewsInfo update(UserContext ctx, WechatSendNewsInfo wechatSendNewsInfo) throws Exception {

        WechatSendNewsInfo oldWechatSendNewsInfo = wechatSendNewsMapper.selectByPrimaryKey(wechatSendNewsInfo.getId());

        checkAttrPermissionByProduct(ctx,  getBaseWechatChannelAuthInfoByChannel(ctx, oldWechatSendNewsInfo.getWechat_channel()).getProduct_code(), Const.ATTR_ACTIONS_EDIT);
        checkAttrPermissionByProduct(ctx,  getBaseWechatChannelAuthInfoByChannel(ctx, wechatSendNewsInfo.getWechat_channel()).getProduct_code(), Const.ATTR_ACTIONS_EDIT);

        wechatSendNewsInfo.setCreate_time(oldWechatSendNewsInfo.getCreate_time());
        wechatSendNewsInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        wechatSendNewsMapper.updateByPrimaryKeySelective(wechatSendNewsInfo);

        return wechatSendNewsInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public WechatSendNewsInfo add(UserContext ctx, WechatSendNewsInfo wechatSendNewsInfo) throws Exception {
        wechatSendNewsInfo.setId(SnowflakeIdWorker.getInstance().nextId()+"");
        wechatSendNewsInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
        wechatSendNewsInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));

        checkAttrPermissionByProduct(ctx,  getBaseWechatChannelAuthInfoByChannel(ctx, wechatSendNewsInfo.getWechat_channel()).getProduct_code(), Const.ATTR_ACTIONS_ADD);
        wechatSendNewsMapper.insertSelective(wechatSendNewsInfo);
        return wechatSendNewsInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void delete(UserContext ctx, String[] ids) throws Exception {
        //checkAttrPermissionByProductAndDimGroup(zdhPermissionService, wechatSendNewsMapper, wechatSendNewsMapper.getTable(), ids, getAttrDel());
        List<WechatSendNewsInfo> wechatSendNewsInfos = wechatSendNewsMapper.selectObjectByIds(wechatSendNewsMapper.getTable(), ids);

        Set<String> collect = wechatSendNewsInfos.stream().map(wechatSendNewsInfo -> wechatSendNewsInfo.getWechat_channel()).collect(Collectors.toSet());
        for (String wechat_channel:collect){
            checkAttrPermissionByProduct(ctx,  getBaseWechatChannelAuthInfoByChannel(ctx, wechat_channel).getProduct_code(), Const.ATTR_ACTIONS_DEL);
        }
        wechatSendNewsMapper.deleteLogicByIds(wechatSendNewsMapper.getTable(),ids, new Timestamp(System.currentTimeMillis()));
    }

    @Override
    public WechatSendNewsInfo refreshComment(UserContext ctx, String id) throws Exception {
        WechatSendNewsInfo wechatSendNewsInfo = wechatSendNewsMapper.selectByPrimaryKey(id);
        checkAttrPermissionByProduct(ctx,  getBaseWechatChannelAuthInfoByChannel(ctx, wechatSendNewsInfo.getWechat_channel()).getProduct_code(), Const.ATTR_ACTIONS_EDIT);
        //获取上次同步的时间
        String last_sync_time =wechatSendNewsInfo.getWechat_comment_sync_time();

        WechatCommentRequest wechatCommentRequest = new WechatCommentRequest();
        wechatCommentRequest.setWechat_channel(wechatSendNewsInfo.getWechat_channel());
        wechatCommentRequest.setMsg_data_id(wechatSendNewsInfo.getMsg_data_id());
        wechatCommentRequest.setBegin_create_time(last_sync_time);
        pushxWechatCommentService.commentSync(wechatCommentRequest);

        return wechatSendNewsInfo;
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
