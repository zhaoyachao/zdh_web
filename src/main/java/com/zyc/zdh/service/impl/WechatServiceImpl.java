package com.zyc.zdh.service.impl;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.WechatMapper;
import com.zyc.zdh.dao.primary.WechatSubscriptionMapper;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.entity.UserAndGroupPermissionDimensionValueInfo;
import com.zyc.zdh.entity.WechatInfo;
import com.zyc.zdh.entity.WechatSubscriptionInfo;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.pushx.PushxWechatAuthService;
import com.zyc.zdh.pushx.PushxWechatFollowService;
import com.zyc.zdh.pushx.entity.WechatAuthGetResponse;
import com.zyc.zdh.pushx.entity.WechatFollowAddResponse;
import com.zyc.zdh.service.WechatService;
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

/**
 * 微信信息表业务服务实现
 */
@Service
public class WechatServiceImpl implements WechatService {

    /** 数据权限过滤:无权限时用于占位过滤的值(不存在的维度值,保证查询结果为空) */
    private static final String PERM_FILTER_NONE = "-1";

    @Autowired
    private WechatMapper wechatMapper;
    @Autowired
    private WechatSubscriptionMapper wechatSubscriptionMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;
    @Autowired
    private PushxWechatFollowService pushxWechatFollowService;
    @Autowired
    private PushxWechatAuthService pushxWechatAuthService;

    @Override
    public List<WechatInfo> selectByParams(UserContext ctx, String context, String product_code) throws Exception {
        Example example=new Example(WechatInfo.class);
        Example.Criteria criteria=example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        zdhPermissionService.dynamicPermissionByProduct(ctx, criteria);

        if(!StringUtils.isEmpty(product_code)){
            criteria.andEqualTo("product_code", product_code);
        }

        Example.Criteria criteria2=example.createCriteria();
        if(!StringUtils.isEmpty(context)){
            criteria2.orLike("context", getLikeCondition(context));
            example.and(criteria2);
        }
        example.setOrderByClause("id desc");
        List<WechatInfo> wechatInfos = wechatMapper.selectByExample(example);
        zdhPermissionService.dynamicAuth(ctx, wechatInfos);

        return wechatInfos;
    }

    @Override
    public PageResult<List<WechatInfo>> selectByParamsByPage(UserContext ctx, String context, String product_code, int limit, int offset) throws Exception {
        Example example=new Example(WechatInfo.class);
        Example.Criteria criteria=example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);

        zdhPermissionService.dynamicPermissionByProduct(ctx, criteria);

        if(!StringUtils.isEmpty(product_code)){
            criteria.andEqualTo("product_code", product_code);
        }


        Example.Criteria criteria2=example.createCriteria();
        if(!StringUtils.isEmpty(context)){
            criteria2.orLike("context", getLikeCondition(context));
            example.and(criteria2);
        }
        example.setOrderByClause("id desc");
        RowBounds rowBounds=new RowBounds(offset,limit);
        int total = wechatMapper.selectCountByExample(example);

        List<WechatInfo> wechatInfos = wechatMapper.selectByExampleAndRowBounds(example, rowBounds);
        zdhPermissionService.dynamicAuth(ctx, wechatInfos);

        PageResult<List<WechatInfo>> pageResult=new PageResult<>();
        pageResult.setTotal(total);
        pageResult.setRows(wechatInfos);

        return pageResult;
    }

    @Override
    public WechatInfo selectById(UserContext ctx, String id) throws Exception {
        WechatInfo wechatInfo = wechatMapper.selectByPrimaryKey(id);
        zdhPermissionService.checkAttrPermissionByProduct(ctx, wechatInfo.getProduct_code(), Const.ATTR_ACTIONS_SELECT);
        return wechatInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public ReturnInfo update(UserContext ctx, WechatInfo wechatInfo) throws Exception {

        WechatInfo oldWechatInfo = wechatMapper.selectByPrimaryKey(wechatInfo.getId());

        zdhPermissionService.checkAttrPermissionByProduct(ctx, wechatInfo.getProduct_code(), Const.ATTR_ACTIONS_EDIT);
        zdhPermissionService.checkAttrPermissionByProduct(ctx, oldWechatInfo.getProduct_code(), Const.ATTR_ACTIONS_EDIT);

        //检查wechat_channel 是否存在
        if(checkWechatChannel(wechatInfo.getWechat_channel(), oldWechatInfo.getId())){
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "微信服务号已经存在", null);
        }

        wechatInfo.setCreate_time(oldWechatInfo.getCreate_time());
        wechatInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        wechatInfo.setIs_delete(Const.NOT_DELETE);
        wechatMapper.updateByPrimaryKeySelective(wechatInfo);

        return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", wechatInfo);
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public ReturnInfo add(UserContext ctx, WechatInfo wechatInfo) throws Exception {
        wechatInfo.setId(SnowflakeIdWorker.getInstance().nextId()+"");
        wechatInfo.setOwner(ctx.getOwner());
        wechatInfo.setIs_delete(Const.NOT_DELETE);
        wechatInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
        wechatInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));

        zdhPermissionService.checkAttrPermissionByProduct(ctx, wechatInfo.getProduct_code(), Const.ATTR_ACTIONS_ADD);

        //检查wechat_channel 是否存在
        if(checkWechatChannel(wechatInfo.getWechat_channel(), null)){
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "微信服务号已经存在", null);
        }

        wechatMapper.insertSelective(wechatInfo);
        return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "新增成功", wechatInfo);
    }

    /***
     * 检查服务号是否存在
     */
    private boolean checkWechatChannel(String wechat_channel, String id) {
        Example example = new Example(WechatInfo.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("wechat_channel", wechat_channel);
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        if(!StringUtils.isEmpty(id)){
            criteria.andNotEqualTo("id", id);
        }
        int count = wechatMapper.selectCountByExample(example);
        if (count > 0) {
            return true;
        }
        return false;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void delete(UserContext ctx, String[] ids) throws Exception {
        wechatMapper.deleteLogicByIds(wechatMapper.getTable(),ids, new Timestamp(System.currentTimeMillis()));
    }

    @Override
    public ReturnInfo refresh(UserContext ctx, String id) throws Exception {
        WechatInfo wechatInfo = wechatMapper.selectByPrimaryKey(id);
        zdhPermissionService.checkAttrPermissionByProduct(ctx, wechatInfo.getProduct_code(), Const.ATTR_ACTIONS_ADD);
        //同步粉丝数据-获取当前表中最后一个粉丝
        Example example=new Example(WechatSubscriptionInfo.class);
        Example.Criteria criteria=example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        criteria.andEqualTo("wechat_channel", wechatInfo.getWechat_channel());
        example.setOrderByClause("id desc");
        RowBounds rowBounds=new RowBounds(0,1);

        List<WechatSubscriptionInfo> wechatSubscriptionInfos = wechatSubscriptionMapper.selectByExampleAndRowBounds(example, rowBounds);
        if(wechatSubscriptionInfos != null && wechatSubscriptionInfos.size()>0){
            WechatSubscriptionInfo wechatSubscriptionInfo = wechatSubscriptionInfos.get(0);
            WechatFollowAddResponse response = pushxWechatFollowService.add(wechatInfo.getWechat_channel(), wechatSubscriptionInfo.getOpenid());
            if(!response.isSuccess()){
                return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "同步失败", response.getMsg());
            }
        }else{
            WechatFollowAddResponse response = pushxWechatFollowService.add(wechatInfo.getWechat_channel(), "");
            if(!response.isSuccess()){
                return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "同步失败", response.getMsg());
            }
        }

        return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "同步成功", null);
    }

    @Override
    public ReturnInfo genAuthUrl(UserContext ctx, String id) throws Exception {
        WechatInfo wechatInfo = wechatMapper.selectByPrimaryKey(id);
        zdhPermissionService.checkAttrPermissionByProduct(ctx, wechatInfo.getProduct_code(), Const.ATTR_ACTIONS_ADD);

        WechatAuthGetResponse response = pushxWechatAuthService.genAuthUrl(wechatInfo.getWechat_channel());
        if(!response.isSuccess()){
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "授权链接生成失败", response.getMsg());
        }

        return ReturnInfo.buildSuccess(response.getData());
    }

    @Override
    public ReturnInfo genCallbackUrl(UserContext ctx, String id) throws Exception {
        WechatInfo wechatInfo = wechatMapper.selectByPrimaryKey(id);
        zdhPermissionService.checkAttrPermissionByProduct(ctx, wechatInfo.getProduct_code(), Const.ATTR_ACTIONS_ADD);

        String callbackUrl = pushxWechatAuthService.genCallbackUrl(wechatInfo.getWechat_channel());
        return ReturnInfo.buildSuccess(callbackUrl);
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
