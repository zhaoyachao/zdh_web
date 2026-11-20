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
        criteria.andIn("wechat_channel", zdhPermissionService.getWechatChannelList(ctx));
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
        criteria.andIn("wechat_channel", zdhPermissionService.getWechatChannelList(ctx));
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
        zdhPermissionService.dynamicPermissionByProduct(ctx, criteria3);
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
        zdhPermissionService.checkAttrPermissionByProduct(ctx,  zdhPermissionService.getBaseWechatChannelAuthInfoByChannel(ctx, wechatUserTagInfo.getWechat_channel()).getProduct_code(), Const.ATTR_ACTIONS_SELECT);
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

        zdhPermissionService.checkAttrPermissionByProduct(ctx,  zdhPermissionService.getBaseWechatChannelAuthInfoByChannel(ctx, wechatUserTagInfo.getWechat_channel()).getProduct_code(), Const.ATTR_ACTIONS_ADD);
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
            zdhPermissionService.checkAttrPermissionByProduct(ctx,  zdhPermissionService.getBaseWechatChannelAuthInfoByChannel(ctx, wechat_channel).getProduct_code(), Const.ATTR_ACTIONS_DEL);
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
}
