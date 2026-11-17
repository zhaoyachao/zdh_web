package com.zyc.zdh.service.impl;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.WechatRuleMapper;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.UserAndGroupPermissionDimensionValueInfo;
import com.zyc.zdh.entity.WechatRuleInfo;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.service.WechatRuleService;
import com.zyc.zdh.service.ZdhPermissionService;
import com.zyc.zdh.util.Const;
import com.zyc.zdh.util.JsonUtil;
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
 * 微信回复规则表业务服务实现
 */
@Service
public class WechatRuleServiceImpl implements WechatRuleService {

    /** 数据权限过滤:无权限时用于占位过滤的值(不存在的维度值,保证查询结果为空) */
    private static final String PERM_FILTER_NONE = "-1";

    @Autowired
    private WechatRuleMapper wechatRuleMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;

    @Override
    public List<WechatRuleInfo> list(UserContext ctx, String context, String product_code) throws Exception {
        Example example=new Example(WechatRuleInfo.class);
        Example.Criteria criteria=example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        //dynamicPermissionByProductAndGroup(ctx, criteria);
        dynamicPermissionByProduct(ctx, criteria);

        if(!StringUtils.isEmpty(product_code)){
            criteria.andEqualTo("product_code", product_code);
        }

        Example.Criteria criteria2=example.createCriteria();
        if(!StringUtils.isEmpty(context)){
            criteria2.orLike("rule_config", getLikeCondition(context));
            criteria2.orLike("rule_name", getLikeCondition(context));
            criteria2.orLike("event_key", getLikeCondition(context));
            example.and(criteria2);
        }
        example.setOrderByClause("id desc");
        List<WechatRuleInfo> wechatRuleInfos = wechatRuleMapper.selectByExample(example);
        zdhPermissionService.dynamicAuth(ctx, wechatRuleInfos);

        return wechatRuleInfos;
    }

    @Override
    public PageResult<List<WechatRuleInfo>> listByPage(UserContext ctx, String context, String product_code,
                                                       int limit, int offset) throws Exception {
        Example example=new Example(WechatRuleInfo.class);
        Example.Criteria criteria=example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);

        //dynamicPermissionByProductAndGroup(ctx, criteria);
        dynamicPermissionByProduct(ctx, criteria);

        if(!StringUtils.isEmpty(product_code)){
            criteria.andEqualTo("product_code", product_code);
        }

        Example.Criteria criteria2=example.createCriteria();
        if(!StringUtils.isEmpty(context)){
            criteria2.orLike("rule_config", getLikeCondition(context));
            criteria2.orLike("rule_name", getLikeCondition(context));
            criteria2.orLike("event_key", getLikeCondition(context));
            example.and(criteria2);
        }
        example.setOrderByClause("id desc");
        RowBounds rowBounds=new RowBounds(offset,limit);
        int total = wechatRuleMapper.selectCountByExample(example);

        List<WechatRuleInfo> wechatRuleInfos = wechatRuleMapper.selectByExampleAndRowBounds(example, rowBounds);
        zdhPermissionService.dynamicAuth(ctx, wechatRuleInfos);

        PageResult<List<WechatRuleInfo>> pageResult=new PageResult<>();
        pageResult.setTotal(total);
        pageResult.setRows(wechatRuleInfos);

        return pageResult;
    }

    @Override
    public WechatRuleInfo detail(UserContext ctx, String id) throws Exception {
        WechatRuleInfo wechatRuleInfo = wechatRuleMapper.selectByPrimaryKey(id);
        //checkAttrPermissionByProductAndDimGroup(ctx, wechatRuleInfo.getProduct_code(), wechatRuleInfo.getDim_group(), Const.ATTR_ACTIONS_SELECT);
        checkAttrPermissionByProduct(ctx, wechatRuleInfo.getProduct_code(), Const.ATTR_ACTIONS_SELECT);
        return wechatRuleInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public WechatRuleInfo update(UserContext ctx, WechatRuleInfo wechatRuleInfo, String match_mode, String msg_type, String content, String title,
                                 String description, String musicurl, String hqmusicurl, String thumbmediaid, String picurl, String url) throws Exception {

        WechatRuleInfo oldWechatRuleInfo = wechatRuleMapper.selectByPrimaryKey(wechatRuleInfo.getId());

        //checkAttrPermissionByProductAndDimGroup(ctx, wechatRuleInfo.getProduct_code(), wechatRuleInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);
        //checkAttrPermissionByProductAndDimGroup(ctx, oldWechatRuleInfo.getProduct_code(), oldWechatRuleInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);
        checkAttrPermissionByProduct(ctx, wechatRuleInfo.getProduct_code(), Const.ATTR_ACTIONS_EDIT);
        checkAttrPermissionByProduct(ctx, oldWechatRuleInfo.getProduct_code(), Const.ATTR_ACTIONS_EDIT);

        WechatRuleInfo.RuleConfig ruleConfig = new WechatRuleInfo.RuleConfig();
        ruleConfig.setMatch_mode(match_mode);
        ruleConfig.setMsg_type(msg_type);
        ruleConfig.setContent(content);
        ruleConfig.setTitle(title);
        ruleConfig.setDescription(description);
        ruleConfig.setMusicurl(musicurl);
        ruleConfig.setHqmusicurl(hqmusicurl);
        ruleConfig.setThumbmediaid(thumbmediaid);
        ruleConfig.setPicurl(picurl);
        ruleConfig.setUrl(url);
        wechatRuleInfo.setRule_config(JsonUtil.formatJsonString(ruleConfig));

        wechatRuleInfo.setCreate_time(oldWechatRuleInfo.getCreate_time());
        wechatRuleInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        wechatRuleInfo.setIs_delete(Const.NOT_DELETE);
        wechatRuleMapper.updateByPrimaryKeySelective(wechatRuleInfo);

        return wechatRuleInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public WechatRuleInfo add(UserContext ctx, WechatRuleInfo wechatRuleInfo, String match_mode, String msg_type, String content, String title,
                              String description, String musicurl, String hqmusicurl, String thumbmediaid, String picurl, String url) throws Exception {
        wechatRuleInfo.setId(SnowflakeIdWorker.getInstance().nextId()+"");

        WechatRuleInfo.RuleConfig ruleConfig = new WechatRuleInfo.RuleConfig();
        ruleConfig.setMatch_mode(match_mode);
        ruleConfig.setMsg_type(msg_type);
        ruleConfig.setContent(content);
        ruleConfig.setTitle(title);
        ruleConfig.setDescription(description);
        ruleConfig.setMusicurl(musicurl);
        ruleConfig.setHqmusicurl(hqmusicurl);
        ruleConfig.setThumbmediaid(thumbmediaid);
        ruleConfig.setPicurl(picurl);
        ruleConfig.setUrl(url);
        wechatRuleInfo.setRule_config(JsonUtil.formatJsonString(ruleConfig));

        wechatRuleInfo.setOwner(ctx.getOwner());
        wechatRuleInfo.setIs_delete(Const.NOT_DELETE);
        wechatRuleInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
        wechatRuleInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));

        //checkAttrPermissionByProductAndDimGroup(ctx, wechatRuleInfo.getProduct_code(), wechatRuleInfo.getDim_group(), Const.ATTR_ACTIONS_ADD);
        checkAttrPermissionByProduct(ctx, wechatRuleInfo.getProduct_code(), Const.ATTR_ACTIONS_ADD);
        wechatRuleMapper.insertSelective(wechatRuleInfo);
        return wechatRuleInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void delete(UserContext ctx, String[] ids) throws Exception {
        zdhPermissionService.checkAttrPermissionByIds(ctx, wechatRuleMapper, wechatRuleMapper.getTable(), ids, Const.ATTR_ACTIONS_DEL);
        wechatRuleMapper.deleteLogicByIds(wechatRuleMapper.getTable(),ids, new Timestamp(System.currentTimeMillis()));
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void updateStatus(UserContext ctx, String id, String status) throws Exception {
        WechatRuleInfo oldWechatRuleInfo = wechatRuleMapper.selectByPrimaryKey(id);
        checkAttrPermissionByProduct(ctx, oldWechatRuleInfo.getProduct_code(), Const.ATTR_ACTIONS_EDIT);
        oldWechatRuleInfo.setStatus(status);
        oldWechatRuleInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        wechatRuleMapper.updateByPrimaryKeySelective(oldWechatRuleInfo);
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
