package com.zyc.zdh.service.impl;

import com.zyc.notscan.ExampleBuilder;
import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.WechatMapper;
import com.zyc.zdh.dao.primary.WechatSignalEnumMapper;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.UserAndGroupPermissionDimensionValueInfo;
import com.zyc.zdh.entity.WechatInfo;
import com.zyc.zdh.entity.WechatSignalEnum;
import com.zyc.zdh.service.WechatSignalEnumService;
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
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 信令枚举管理业务服务实现
 */
@Service
public class WechatSignalEnumServiceImpl implements WechatSignalEnumService {

    /** 数据权限过滤:无权限时用于占位过滤的值(不存在的维度值,保证查询结果为空) */
    private static final String PERM_FILTER_NONE = "-1";

    @Autowired
    private WechatMapper wechatMapper;
    @Autowired
    private WechatSignalEnumMapper wechatSignalEnumMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;

    @Override
    public PageResult<List<WechatSignalEnum>> selectByParamsByPage(UserContext ctx, String context, String product_code, String wechat_channel, int limit, int offset) throws Exception {
        Example example=new Example(WechatSignalEnum.class);
        Example.Criteria criteria=example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        criteria.andIn("wechat_channel", zdhPermissionService.getWechatChannelList(ctx));

        if(!StringUtils.isEmpty(product_code)){
            criteria.andEqualTo("product_code", product_code);
        }
        if(!StringUtils.isEmpty(wechat_channel)){
            criteria.andEqualTo("wechat_channel", wechat_channel);
        }

        Example.Criteria criteria2=example.createCriteria();
        if(!StringUtils.isEmpty(context)){
            criteria2.orLike("signal_code", getLikeCondition(context));
            criteria2.orLike("signal_name", getLikeCondition(context));
            example.and(criteria2);
        }
        example.setOrderByClause("id desc");
        RowBounds rowBounds=new RowBounds(offset,limit);
        int total = wechatSignalEnumMapper.selectCountByExample(example);

        List<WechatSignalEnum> list = wechatSignalEnumMapper.selectByExampleAndRowBounds(example, rowBounds);
        zdhPermissionService.dynamicAuth(ctx, list);

        PageResult<List<WechatSignalEnum>> pageResult=new PageResult<>();
        pageResult.setTotal(total);
        pageResult.setRows(list);

        return pageResult;
    }

    @Override
    public WechatSignalEnum selectById(UserContext ctx, String id) throws Exception {
        WechatSignalEnum wechatSignalEnum = wechatSignalEnumMapper.selectByPrimaryKey(id);
        zdhPermissionService.checkAttrPermissionByProduct(ctx, wechatSignalEnum.getProduct_code(), Const.ATTR_ACTIONS_SELECT);
        return wechatSignalEnum;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public WechatSignalEnum add(UserContext ctx, WechatSignalEnum wechatSignalEnum) throws Exception {
        wechatSignalEnum.setIs_delete(Const.NOT_DELETE);
        wechatSignalEnum.setOwner(ctx.getOwner());
        wechatSignalEnum.setCreate_time(new Timestamp(System.currentTimeMillis()));
        wechatSignalEnum.setUpdate_time(new Timestamp(System.currentTimeMillis()));

        zdhPermissionService.checkAttrPermissionByProduct(ctx, wechatSignalEnum.getProduct_code(), Const.ATTR_ACTIONS_ADD);

        wechatSignalEnumMapper.insertSelective(wechatSignalEnum);
        return wechatSignalEnum;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public WechatSignalEnum update(UserContext ctx, WechatSignalEnum wechatSignalEnum) throws Exception {
        WechatSignalEnum old = wechatSignalEnumMapper.selectByPrimaryKey(wechatSignalEnum.getId());

        zdhPermissionService.checkAttrPermissionByProduct(ctx, old.getProduct_code(), Const.ATTR_ACTIONS_EDIT);
        zdhPermissionService.checkAttrPermissionByProduct(ctx, wechatSignalEnum.getProduct_code(), Const.ATTR_ACTIONS_EDIT);

        wechatSignalEnum.setCreate_time(old.getCreate_time());
        wechatSignalEnum.setOwner(old.getOwner());
        wechatSignalEnum.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        wechatSignalEnum.setIs_delete(Const.NOT_DELETE);
        wechatSignalEnumMapper.updateByPrimaryKeySelective(wechatSignalEnum);

        return wechatSignalEnum;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void delete(UserContext ctx, String[] ids) throws Exception {
        List<WechatSignalEnum> list = wechatSignalEnumMapper.selectObjectByIds(wechatSignalEnumMapper.getTable(), ids);
        Set<String> collect = list.stream().map(item -> item.getProduct_code()).collect(Collectors.toSet());
        for (String pc : collect){
            zdhPermissionService.checkAttrPermissionByProduct(ctx, pc, Const.ATTR_ACTIONS_DEL);
        }
        wechatSignalEnumMapper.deleteLogicByIds(wechatSignalEnumMapper.getTable(), ids, new Timestamp(System.currentTimeMillis()));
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
