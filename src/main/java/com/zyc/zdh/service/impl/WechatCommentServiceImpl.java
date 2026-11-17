package com.zyc.zdh.service.impl;

import com.zyc.notscan.ExampleBuilder;
import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.WechatCommentMapper;
import com.zyc.zdh.dao.primary.WechatMapper;
import com.zyc.zdh.dao.primary.WechatSendNewsMapper;
import com.zyc.zdh.entity.BaseWechatChannelAuthInfo;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.entity.UserAndGroupPermissionDimensionValueInfo;
import com.zyc.zdh.entity.WechatCommentInfo;
import com.zyc.zdh.entity.WechatInfo;
import com.zyc.zdh.entity.WechatSendNewsInfo;
import com.zyc.zdh.pushx.PushxWechatCommentService;
import com.zyc.zdh.pushx.entity.WechatCommentRequest;
import com.zyc.zdh.pushx.entity.WechatCommentResponse;
import com.zyc.zdh.service.WechatCommentService;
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
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 微信评论业务服务实现
 */
@Service
public class WechatCommentServiceImpl implements WechatCommentService {

    private String ZDH_PERMISSION_WECHAT_CHANNEL="zdh_permission_wechat_channel";

    /** 数据权限过滤:无权限时用于占位过滤的值(不存在的维度值,保证查询结果为空) */
    private static final String PERM_FILTER_NONE = "-1";

    @Autowired
    private WechatCommentMapper wechatCommentMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;
    @Autowired
    private PushxWechatCommentService pushxWechatCommentService;
    @Autowired
    private WechatMapper wechatMapper;
    @Autowired
    private WechatSendNewsMapper wechatSendNewsMapper;

    @Override
    public PageResult<List<WechatCommentInfo>> selectByParamsByPage(UserContext ctx, String context, String wechat_channel,
                                                                    String article_id, int limit, int offset) throws Exception {
        Example example = new Example(WechatCommentInfo.class);
        example.setOrderByClause("create_time desc");
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        criteria.andIn("wechat_channel", getWechatChannelList(ctx));

        if(!StringUtils.isEmpty(wechat_channel)){
            criteria.andEqualTo("wechat_channel", wechat_channel);
        }

        if (!StringUtils.isEmpty(article_id)) {
            criteria.andEqualTo("article_id", article_id);
        }

        if (!StringUtils.isEmpty(context)) {
            Example.Criteria criteria2 = example.createCriteria();
            criteria2.orLike("content", getLikeCondition(context));
            criteria2.orLike("reply_content", getLikeCondition(context));
            criteria2.orLike("openid", getLikeCondition(context));
            criteria2.orLike("comment_id", getLikeCondition(context));
            example.and(criteria2);
        }
        example.setOrderByClause("id desc");
        RowBounds rowBounds = new RowBounds(offset, limit);
        int total = wechatCommentMapper.selectCountByExample(example);
        List<WechatCommentInfo> list = wechatCommentMapper.selectByExampleAndRowBounds(example, rowBounds);
        zdhPermissionService.dynamicAuth(ctx, list);

        PageResult<List<WechatCommentInfo>> pageResult = new PageResult<>();
        pageResult.setRows(list);
        pageResult.setTotal(total);
        return pageResult;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public ReturnInfo replyAdd(UserContext ctx, String id, String content) throws Exception {
        if (StringUtils.isEmpty(id) || StringUtils.isEmpty(content)) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "参数缺失", null);
        }
        WechatCommentInfo parent = wechatCommentMapper.selectByPrimaryKey(id);
        if (parent == null || "1".equals(parent.getIs_delete())) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "父评论不存在", null);
        }
        checkAttrPermissionByProduct(ctx, getBaseWechatChannelAuthInfoByChannel(ctx, parent.getWechat_channel()).getProduct_code(), Const.ATTR_ACTIONS_SELECT);

        //根据wechat_channel和article_id查询文章
        WechatSendNewsInfo wechatSendNewsInfo = new WechatSendNewsInfo();
        wechatSendNewsInfo.setArticle_id(parent.getArticle_id());
        wechatSendNewsInfo.setWechat_channel(parent.getWechat_channel());

        List<WechatSendNewsInfo> wechatSendNewsInfos = wechatSendNewsMapper.select(wechatSendNewsInfo);
        if (wechatSendNewsInfos == null || wechatSendNewsInfos.size() == 0) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "文章不存在", null);
        }
        wechatSendNewsInfo = wechatSendNewsInfos.get(0);

        WechatCommentRequest request = new WechatCommentRequest();
        request.setWechat_channel(parent.getWechat_channel());
        request.setArticle_id(parent.getArticle_id());
        request.setMsg_data_id(wechatSendNewsInfo.getMsg_data_id());
        request.setComment_id(parent.getComment_id());
        request.setContent(content);

        WechatCommentResponse response = pushxWechatCommentService.replyAdd(request);
        if (response == null) {
            throw new RuntimeException("微信评论回复失败, 响应为空");
        }
        if (!response.isSuccess()) {
            throw new RuntimeException("微信评论回复失败, 微信失败码: " + response.getCode() + ", 微信失败信息: " + response.getMsg());
        }

        return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "回复成功", null);
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public ReturnInfo replyDelete(UserContext ctx, String id) throws Exception {
        if (StringUtils.isEmpty(id)) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "参数缺失", null);
        }
        WechatCommentInfo parent = wechatCommentMapper.selectByPrimaryKey(id);
        if (parent == null || "1".equals(parent.getIs_delete())) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "父评论不存在", null);
        }
        checkAttrPermissionByProduct(ctx, getBaseWechatChannelAuthInfoByChannel(ctx, parent.getWechat_channel()).getProduct_code(), Const.ATTR_ACTIONS_SELECT);

        //根据wechat_channel和article_id查询文章
        WechatSendNewsInfo wechatSendNewsInfo = new WechatSendNewsInfo();
        wechatSendNewsInfo.setArticle_id(parent.getArticle_id());
        wechatSendNewsInfo.setWechat_channel(parent.getWechat_channel());

        List<WechatSendNewsInfo> wechatSendNewsInfos = wechatSendNewsMapper.select(wechatSendNewsInfo);
        if (wechatSendNewsInfos == null || wechatSendNewsInfos.size() == 0) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "文章不存在", null);
        }
        wechatSendNewsInfo = wechatSendNewsInfos.get(0);

        WechatCommentRequest request = new WechatCommentRequest();
        request.setWechat_channel(parent.getWechat_channel());
        request.setArticle_id(parent.getArticle_id());
        request.setMsg_data_id(wechatSendNewsInfo.getMsg_data_id());
        request.setComment_id(parent.getComment_id());

        WechatCommentResponse response = pushxWechatCommentService.replyDelete(request);
        if (response == null) {
            throw new RuntimeException("微信评论回复删除失败, 响应为空");
        }
        if (!response.isSuccess()) {
            throw new RuntimeException("微信评论回复删除失败, 微信失败码: " + response.getCode() + ", 微信失败信息: " + response.getMsg());
        }
        parent.setReply_content("");
        parent.setReply_time("");
        parent.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        wechatCommentMapper.updateByPrimaryKey(parent);

        return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public ReturnInfo delete(UserContext ctx, String[] ids) throws Exception {
        if (ids == null || ids.length == 0) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "请选择要删除的记录", null);
        }
        List<WechatCommentInfo> comments = wechatCommentMapper.selectObjectByIds(wechatCommentMapper.getTable(), ids);
        for (WechatCommentInfo item : comments) {
            checkAttrPermissionByProduct(ctx, getBaseWechatChannelAuthInfoByChannel(ctx, item.getWechat_channel()).getProduct_code(), Const.ATTR_ACTIONS_DEL);

            //根据wechat_channel和article_id查询文章
            WechatSendNewsInfo wechatSendNewsInfo = new WechatSendNewsInfo();
            wechatSendNewsInfo.setArticle_id(item.getArticle_id());
            wechatSendNewsInfo.setWechat_channel(item.getWechat_channel());

            List<WechatSendNewsInfo> wechatSendNewsInfos = wechatSendNewsMapper.select(wechatSendNewsInfo);
            if (wechatSendNewsInfos == null || wechatSendNewsInfos.size() == 0) {
                return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "文章不存在", null);
            }
            wechatSendNewsInfo = wechatSendNewsInfos.get(0);

            WechatCommentRequest request = new WechatCommentRequest();
            request.setWechat_channel(item.getWechat_channel());
            request.setArticle_id(item.getArticle_id());
            request.setComment_id(item.getComment_id());
            request.setMsg_data_id(wechatSendNewsInfo.getMsg_data_id());
            WechatCommentResponse response = pushxWechatCommentService.commentDelete(request);
            if (response == null || !response.isSuccess()) {
                throw new RuntimeException("删除失败, comment_id=" + item.getComment_id());
            }
            wechatCommentMapper.deleteLogicByIds(wechatCommentMapper.getTable(), new String[]{item.getId()}, new Timestamp(System.currentTimeMillis()));
        }
        return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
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
     * 通过指定产品校验是否有对应(增,删,改,查)权限
     * @param ctx 用户上下文
     * @param product_code 产品code
     * @param actions 权限动作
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
        Map<String, Map<String, String>> dim_product_attrs = zdhPermissionService.get_dim_value_attr_by_user_account(ctx.getProductCode(),ctx.getOwner(),ctx.getUserGroup(), Const.PERMISSION_DIM_PRODUCT_CODE);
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

    /**
     * 获取微信服务号对应产品的属性权限, 支持缓存
     * @param ctx 用户上下文
     * @param wechat_channel 微信服务号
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
        Map<String, Map<String, String>> dim_product_attrs = zdhPermissionService.get_dim_value_attr_by_user_account(product_code,ctx.getOwner(),ctx.getUserGroup(), Const.PERMISSION_DIM_PRODUCT_CODE);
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

    /**
     * 返回 %conditon% 格式
     * @param condition
     * @return
     */
    private String getLikeCondition(String condition){
        return "%"+condition+"%";
    }
}
