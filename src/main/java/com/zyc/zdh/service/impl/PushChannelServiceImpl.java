package com.zyc.zdh.service.impl;

import com.zyc.notscan.BaseMapper;
import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.PushChannelMapper;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.PushChannelInfo;
import com.zyc.zdh.service.PushChannelService;
import com.zyc.zdh.service.ZdhPermissionService;
import com.zyc.zdh.shiro.RedisUtil;
import com.zyc.zdh.util.Const;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.session.RowBounds;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;

import java.sql.Timestamp;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * push通道配置业务服务实现
 */
@Service
public class PushChannelServiceImpl implements PushChannelService {

    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private PushChannelMapper pushChannelMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;

    @Override
    public List<PushChannelInfo> list(UserContext ctx, String context, String product_code,
                                      String dim_group, String channel_type) throws Exception {
        Example example=new Example(PushChannelInfo.class);
        Example.Criteria criteria=example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        zdhPermissionService.dynamicPermissionByProductAndDimGroup(ctx, criteria);

        if(!StringUtils.isEmpty(product_code)){
            criteria.andEqualTo("product_code", product_code);
        }
        if(!StringUtils.isEmpty(dim_group)){
            criteria.andEqualTo("dim_group", dim_group);
        }

        if(!StringUtils.isEmpty(channel_type)){
            criteria.andEqualTo("channel_type", channel_type);
        }

        Example.Criteria criteria2=example.createCriteria();
        if(!StringUtils.isEmpty(context)){
            criteria.orLike("channel_name", getLikeCondition(context));
            criteria.orLike("channel_code", getLikeCondition(context));
            criteria.orLike("config", getLikeCondition(context));
            example.and(criteria2);
        }
        example.setOrderByClause("id desc");
        List<PushChannelInfo> pushChannelInfos = pushChannelMapper.selectByExample(example);
        zdhPermissionService.dynamicAuth(ctx, pushChannelInfos);

        return pushChannelInfos;
    }

    @Override
    public PageResult<List<PushChannelInfo>> listByPage(UserContext ctx, String context, String product_code,
                                                        String dim_group, int limit, int offset) throws Exception {
        Example example=new Example(PushChannelInfo.class);
        Example.Criteria criteria=example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);

        zdhPermissionService.dynamicPermissionByProductAndDimGroup(ctx, criteria);

        if(!StringUtils.isEmpty(product_code)){
            criteria.andEqualTo("product_code", product_code);
        }
        if(!StringUtils.isEmpty(dim_group)){
            criteria.andEqualTo("dim_group", dim_group);
        }

        Example.Criteria criteria2=example.createCriteria();
        if(!StringUtils.isEmpty(context)){
            criteria.orLike("channel_name", getLikeCondition(context));
            criteria.orLike("channel_code", getLikeCondition(context));
            criteria.orLike("config", getLikeCondition(context));
            example.and(criteria2);
        }
        example.setOrderByClause("id desc");

        RowBounds rowBounds=new RowBounds(offset,limit);
        int total = pushChannelMapper.selectCountByExample(example);

        List<PushChannelInfo> pushChannelInfos = pushChannelMapper.selectByExampleAndRowBounds(example, rowBounds);
        zdhPermissionService.dynamicAuth(ctx, pushChannelInfos);

        PageResult<List<PushChannelInfo>> pageResult=new PageResult<>();
        pageResult.setTotal(total);
        pageResult.setRows(pushChannelInfos);

        return pageResult;
    }

    @Override
    public PushChannelInfo detail(UserContext ctx, String id) throws Exception {
        PushChannelInfo pushChannelInfo = pushChannelMapper.selectByPrimaryKey(id);
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, pushChannelInfo.getProduct_code(), pushChannelInfo.getDim_group(), Const.ATTR_ACTIONS_SELECT);
        return pushChannelInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public String update(UserContext ctx, PushChannelInfo pushChannelInfo) throws Exception {

        PushChannelInfo oldPushChannelInfo = pushChannelMapper.selectByPrimaryKey(pushChannelInfo.getId());

        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, pushChannelInfo.getProduct_code(), pushChannelInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, oldPushChannelInfo.getProduct_code(), oldPushChannelInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);

        Example example=new Example(PushChannelInfo.class);
        Example.Criteria criteria=example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        criteria.andNotEqualTo("id", pushChannelInfo.getId());
        criteria.andEqualTo("channel_code", pushChannelInfo.getChannel_code());
        int count = pushChannelMapper.selectCountByExample(example);
        if (count > 0) {
            return "通道编码已存在";
        }

        pushChannelInfo.setCreate_time(oldPushChannelInfo.getCreate_time());
        pushChannelInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        pushChannelInfo.setIs_delete(Const.NOT_DELETE);
        pushChannelMapper.updateByPrimaryKeySelective(pushChannelInfo);

        return null;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public String add(UserContext ctx, PushChannelInfo pushChannelInfo) throws Exception {
        pushChannelInfo.setOwner(ctx.getOwner());
        pushChannelInfo.setIs_delete(Const.NOT_DELETE);
        pushChannelInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
        pushChannelInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));

        PushChannelInfo oldPushChannelInfo = new PushChannelInfo();
        oldPushChannelInfo.setChannel_code(pushChannelInfo.getChannel_code());
        oldPushChannelInfo.setIs_delete(Const.NOT_DELETE);
        int count = pushChannelMapper.selectCount(oldPushChannelInfo);
        if(count>0){
            return "通道编码已存在";
        }

        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, pushChannelInfo.getProduct_code(), pushChannelInfo.getDim_group(), Const.ATTR_ACTIONS_ADD);

        pushChannelMapper.insertSelective(pushChannelInfo);
        return null;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void delete(UserContext ctx, String[] ids) throws Exception {
        zdhPermissionService.checkAttrPermissionByIds(ctx, pushChannelMapper, pushChannelMapper.getTable(), ids, Const.ATTR_ACTIONS_DEL);

        pushChannelMapper.deleteLogicByIds("push_channel_info",ids, new Timestamp(System.currentTimeMillis()));
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public PushChannelInfo updateStatus(UserContext ctx, String id, String status) throws Exception {

        PushChannelInfo oldPushChannelInfo = pushChannelMapper.selectByPrimaryKey(id);
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, oldPushChannelInfo.getProduct_code(), oldPushChannelInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);

        oldPushChannelInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        oldPushChannelInfo.setIs_delete(Const.NOT_DELETE);
        oldPushChannelInfo.setStatus(status);
        pushChannelMapper.updateByPrimaryKeySelective(oldPushChannelInfo);

        return oldPushChannelInfo;
    }

    @Override
    public Map<String, String> executeDetail(UserContext ctx, String id) throws Exception {
        PushChannelInfo pushChannelInfo = pushChannelMapper.selectByPrimaryKey(id);
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, pushChannelInfo.getProduct_code(), pushChannelInfo.getDim_group(), Const.ATTR_ACTIONS_ADD);

        //查询redis 获取转发策略
        String forward = (String)redisUtil.get("FORWARD_"+pushChannelInfo.getChannel_code());
        Map<String, String> forwardMap = new HashMap<>();
        forwardMap.put("product_code", pushChannelInfo.getProduct_code());
        forwardMap.put("channel_type", pushChannelInfo.getChannel_type());
        forwardMap.put("channel_code", forward);

        return forwardMap;
    }

    @Override
    public String executeUpdate(UserContext ctx, String id, String channel_code) throws Exception {
        PushChannelInfo pushChannelInfo = pushChannelMapper.selectByPrimaryKey(id);
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, pushChannelInfo.getProduct_code(), pushChannelInfo.getDim_group(), Const.ATTR_ACTIONS_ADD);

        if(pushChannelInfo.getChannel_code().equalsIgnoreCase(channel_code)){
            return "请勿选择当前渠道";
        }

        //查询redis 获取转发策略
        redisUtil.set("FORWARD_"+pushChannelInfo.getChannel_code(), channel_code);

        return null;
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
