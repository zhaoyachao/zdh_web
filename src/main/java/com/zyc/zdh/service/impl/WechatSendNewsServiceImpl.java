package com.zyc.zdh.service.impl;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.WechatMapper;
import com.zyc.zdh.dao.primary.WechatSendNewsMapper;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.WechatSendNewsInfo;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.pushx.PushxWechatCommentService;
import com.zyc.zdh.pushx.entity.WechatCommentRequest;
import com.zyc.zdh.service.BaseService;
import com.zyc.zdh.service.WechatSendNewsService;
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
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 微信草稿发布明细业务服务实现
 */
@Service
public class WechatSendNewsServiceImpl extends BaseService implements WechatSendNewsService {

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
        criteria.andIn("wechat_channel", zdhPermissionService.getWechatChannelList(ctx));
        //dynamicPermissionByProductAndGroup(zdhPermissionService, criteria);
        //dynamicPermissionByProduct(zdhPermissionService, criteria);

        if(!StringUtils.isEmpty(wechat_channel)){
            criteria.andEqualTo("wechat_channel", wechat_channel);
        }

        Example.Criteria criteria2=example.createCriteria();
        if(!StringUtils.isEmpty(context)){
            criteria2.orLike("wechat_channel", getLikeCondition(context));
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
        criteria.andIn("wechat_channel", zdhPermissionService.getWechatChannelList(ctx));

        if(!StringUtils.isEmpty(wechat_channel)){
            criteria.andEqualTo("wechat_channel", wechat_channel);
        }

        Example.Criteria criteria2=example.createCriteria();
        if(!StringUtils.isEmpty(context)){
            criteria2.orLike("wechat_channel", getLikeCondition(context));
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
        zdhPermissionService.checkAttrPermissionByProduct(ctx,  zdhPermissionService.getBaseWechatChannelAuthInfoByChannel(ctx, wechatSendNewsInfo.getWechat_channel()).getProduct_code(), Const.ATTR_ACTIONS_SELECT);
        //checkAttrPermissionByProductAndDimGroup(ctx,  wechatSendNewsInfo.getProduct_code(), wechatSendNewsInfo.getDim_group(), Const.ATTR_ACTIONS_SELECT);
        //checkAttrPermissionByProduct(ctx,  wechatSendNewsInfo.getProduct_code(), Const.ATTR_ACTIONS_SELECT);
        return wechatSendNewsInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public WechatSendNewsInfo update(UserContext ctx, WechatSendNewsInfo wechatSendNewsInfo) throws Exception {

        WechatSendNewsInfo oldWechatSendNewsInfo = wechatSendNewsMapper.selectByPrimaryKey(wechatSendNewsInfo.getId());

        zdhPermissionService.checkAttrPermissionByProduct(ctx,  zdhPermissionService.getBaseWechatChannelAuthInfoByChannel(ctx, oldWechatSendNewsInfo.getWechat_channel()).getProduct_code(), Const.ATTR_ACTIONS_EDIT);
        zdhPermissionService.checkAttrPermissionByProduct(ctx,  zdhPermissionService.getBaseWechatChannelAuthInfoByChannel(ctx, wechatSendNewsInfo.getWechat_channel()).getProduct_code(), Const.ATTR_ACTIONS_EDIT);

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

        zdhPermissionService.checkAttrPermissionByProduct(ctx,  zdhPermissionService.getBaseWechatChannelAuthInfoByChannel(ctx, wechatSendNewsInfo.getWechat_channel()).getProduct_code(), Const.ATTR_ACTIONS_ADD);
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
            zdhPermissionService.checkAttrPermissionByProduct(ctx,  zdhPermissionService.getBaseWechatChannelAuthInfoByChannel(ctx, wechat_channel).getProduct_code(), Const.ATTR_ACTIONS_DEL);
        }
        wechatSendNewsMapper.deleteLogicByIds(wechatSendNewsMapper.getTable(),ids, new Timestamp(System.currentTimeMillis()));
    }

    @Override
    public WechatSendNewsInfo refreshComment(UserContext ctx, String id) throws Exception {
        WechatSendNewsInfo wechatSendNewsInfo = wechatSendNewsMapper.selectByPrimaryKey(id);
        zdhPermissionService.checkAttrPermissionByProduct(ctx,  zdhPermissionService.getBaseWechatChannelAuthInfoByChannel(ctx, wechatSendNewsInfo.getWechat_channel()).getProduct_code(), Const.ATTR_ACTIONS_EDIT);
        //获取上次同步的时间
        String last_sync_time =wechatSendNewsInfo.getWechat_comment_sync_time();

        WechatCommentRequest wechatCommentRequest = new WechatCommentRequest();
        wechatCommentRequest.setWechat_channel(wechatSendNewsInfo.getWechat_channel());
        wechatCommentRequest.setMsg_data_id(wechatSendNewsInfo.getMsg_data_id());
        wechatCommentRequest.setBegin_create_time(last_sync_time);
        pushxWechatCommentService.commentSync(wechatCommentRequest);

        return wechatSendNewsInfo;
    }
}
