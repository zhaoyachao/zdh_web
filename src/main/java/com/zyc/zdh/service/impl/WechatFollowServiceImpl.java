package com.zyc.zdh.service.impl;

import com.zyc.notscan.ExampleBuilder;
import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.WechatMapper;
import com.zyc.zdh.dao.primary.WechatSubscriptionMapper;
import com.zyc.zdh.entity.BaseWechatChannelAuthInfo;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.UserAndGroupPermissionDimensionValueInfo;
import com.zyc.zdh.entity.WechatInfo;
import com.zyc.zdh.entity.WechatSubscriptionInfo;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.pushx.PushxWechatUserService;
import com.zyc.zdh.pushx.entity.WechatUserRemarkResponse;
import com.zyc.zdh.service.WechatFollowService;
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
 * 微信关注状态表业务服务实现
 */
@Service
public class WechatFollowServiceImpl implements WechatFollowService {

    private String ZDH_PERMISSION_WECHAT_CHANNEL="zdh_permission_wechat_channel";

    /** 数据权限过滤:无权限时用于占位过滤的值(不存在的维度值,保证查询结果为空) */
    private static final String PERM_FILTER_NONE = "-1";

    @Autowired
    private WechatSubscriptionMapper wechatSubscriptionMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;
    @Autowired
    private WechatMapper wechatMapper;
    @Autowired
    private PushxWechatUserService pushxWechatUserService;

    @Override
    public List<WechatSubscriptionInfo> selectByParams(UserContext ctx, String context, String wechat_channel) throws Exception {
        Example example=new Example(WechatSubscriptionInfo.class);
        Example.Criteria criteria=example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        criteria.andIn("wechat_channel", zdhPermissionService.getWechatChannelList(ctx));

        if(!StringUtils.isEmpty(wechat_channel)){
            criteria.andEqualTo("wechat_channel", wechat_channel);
        }

        Example.Criteria criteria2=example.createCriteria();
        if(!StringUtils.isEmpty(context)){
            criteria2.orLike("context", getLikeCondition(context));
            example.and(criteria2);
        }
        example.setOrderByClause("id desc");
        List<WechatSubscriptionInfo> wechatSubscriptionInfos = wechatSubscriptionMapper.selectByExample(example);
        zdhPermissionService.dynamicAuth(ctx, wechatSubscriptionInfos);

        return wechatSubscriptionInfos;
    }

    @Override
    public PageResult<List<WechatSubscriptionInfo>> selectByParamsByPage(UserContext ctx, String context, String wechat_channel, int limit, int offset) throws Exception {
        Example example=new Example(WechatSubscriptionInfo.class);
        Example.Criteria criteria=example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        criteria.andIn("wechat_channel", zdhPermissionService.getWechatChannelList(ctx));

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
        int total = wechatSubscriptionMapper.selectCountByExample(example);

        List<WechatSubscriptionInfo> wechatSubscriptionInfos = wechatSubscriptionMapper.selectByExampleAndRowBounds(example, rowBounds);
        zdhPermissionService.dynamicAuth(ctx, wechatSubscriptionInfos);

        PageResult<List<WechatSubscriptionInfo>> pageResult=new PageResult<>();
        pageResult.setTotal(total);
        pageResult.setRows(wechatSubscriptionInfos);

        return pageResult;
    }

    @Override
    public WechatSubscriptionInfo selectById(UserContext ctx, String id) throws Exception {
        WechatSubscriptionInfo wechatSubscriptionInfo = wechatSubscriptionMapper.selectByPrimaryKey(id);
        BaseWechatChannelAuthInfo baseWechatChannelAuthInfo = zdhPermissionService.getBaseWechatChannelAuthInfoByChannel(ctx,wechatSubscriptionInfo.getWechat_channel());
        zdhPermissionService.checkAttrPermissionByProduct(ctx, baseWechatChannelAuthInfo.getProduct_code(), Const.ATTR_ACTIONS_SELECT);
        return wechatSubscriptionInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public WechatSubscriptionInfo update(UserContext ctx, WechatSubscriptionInfo wechatSubscriptionInfo) throws Exception {

        WechatSubscriptionInfo oldWechatSubscriptionInfo = wechatSubscriptionMapper.selectByPrimaryKey(wechatSubscriptionInfo.getId());

        zdhPermissionService.checkAttrPermissionByProduct(ctx, zdhPermissionService.getBaseWechatChannelAuthInfoByChannel(ctx,oldWechatSubscriptionInfo.getWechat_channel()).getProduct_code(), Const.ATTR_ACTIONS_EDIT);
        zdhPermissionService.checkAttrPermissionByProduct(ctx, zdhPermissionService.getBaseWechatChannelAuthInfoByChannel(ctx,wechatSubscriptionInfo.getWechat_channel()).getProduct_code(), Const.ATTR_ACTIONS_EDIT);

        wechatSubscriptionInfo.setCreate_time(oldWechatSubscriptionInfo.getCreate_time());
        wechatSubscriptionInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        wechatSubscriptionInfo.setIs_delete(Const.NOT_DELETE);
        wechatSubscriptionMapper.updateByPrimaryKeySelective(wechatSubscriptionInfo);

        //如果修改修改备注需要同步微信
        if(!StringUtils.isEmpty(wechatSubscriptionInfo.getRemark()) && !wechatSubscriptionInfo.getRemark().equals(oldWechatSubscriptionInfo.getRemark())){
            WechatUserRemarkResponse remarkResponse = pushxWechatUserService.updateRemark(wechatSubscriptionInfo.getWechat_channel(), wechatSubscriptionInfo.getOpenid(), wechatSubscriptionInfo.getRemark());
            if(!remarkResponse.isSuccess()){
                throw new Exception(remarkResponse.getMsg());
            }
        }

        return wechatSubscriptionInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public WechatSubscriptionInfo add(UserContext ctx, WechatSubscriptionInfo wechatSubscriptionInfo) throws Exception {
        wechatSubscriptionInfo.setId(SnowflakeIdWorker.getInstance().nextId()+"");
        wechatSubscriptionInfo.setIs_delete(Const.NOT_DELETE);
        wechatSubscriptionInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
        wechatSubscriptionInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));

        zdhPermissionService.checkAttrPermissionByProduct(ctx, zdhPermissionService.getBaseWechatChannelAuthInfoByChannel(ctx,wechatSubscriptionInfo.getWechat_channel()).getProduct_code(), Const.ATTR_ACTIONS_ADD);
        wechatSubscriptionMapper.insertSelective(wechatSubscriptionInfo);
        return wechatSubscriptionInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void delete(UserContext ctx, String[] ids) throws Exception {
        List<WechatSubscriptionInfo> wechatSubscriptionInfos = wechatSubscriptionMapper.selectObjectByIds(wechatSubscriptionMapper.getTable(), ids);
        Set<String> collect = wechatSubscriptionInfos.stream().map(wechatSubscriptionInfo -> wechatSubscriptionInfo.getWechat_channel()).collect(Collectors.toSet());
        for (String wechat_channel:collect){
            zdhPermissionService.checkAttrPermissionByProduct(ctx, zdhPermissionService.getBaseWechatChannelAuthInfoByChannel(ctx,wechat_channel).getProduct_code(), Const.ATTR_ACTIONS_DEL);
        }
        wechatSubscriptionMapper.deleteLogicByIds(wechatSubscriptionMapper.getTable(),ids, new Timestamp(System.currentTimeMillis()));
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
