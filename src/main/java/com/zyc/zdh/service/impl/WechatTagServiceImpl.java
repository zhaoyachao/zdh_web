package com.zyc.zdh.service.impl;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.WechatTagMapper;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.entity.UserAndGroupPermissionDimensionValueInfo;
import com.zyc.zdh.entity.WechatTagInfo;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.pushx.PushxWechatTagService;
import com.zyc.zdh.pushx.entity.WechatTagResponse;
import com.zyc.zdh.service.WechatTagService;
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
 * 微信标签信息表业务服务实现
 */
@Service
public class WechatTagServiceImpl implements WechatTagService {

    /** 数据权限过滤:无权限时用于占位过滤的值(不存在的维度值,保证查询结果为空) */
    private static final String PERM_FILTER_NONE = "-1";

    @Autowired
    private WechatTagMapper wechatTagMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;
    @Autowired
    private PushxWechatTagService pushxWechatTagService;

    @Override
    public List<WechatTagInfo> selectByParams(UserContext ctx, String context, String product_code) throws Exception {
        Example example=new Example(WechatTagInfo.class);
        Example.Criteria criteria=example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        dynamicPermissionByProduct(ctx, criteria);

        if(!StringUtils.isEmpty(product_code)){
            criteria.andEqualTo("product_code", product_code);
        }
        Example.Criteria criteria2=example.createCriteria();
        if(!StringUtils.isEmpty(context)){
            criteria2.orLike("tname", getLikeCondition(context));
            example.and(criteria2);
        }
        example.setOrderByClause("id desc");
        List<WechatTagInfo> wechatTagInfos = wechatTagMapper.selectByExample(example);
        zdhPermissionService.dynamicAuth(ctx, wechatTagInfos);

        return wechatTagInfos;
    }

    @Override
    public PageResult<List<WechatTagInfo>> selectByParamsByPage(UserContext ctx, String context, String product_code, String wechat_channel, int limit, int offset) throws Exception {
        Example example=new Example(WechatTagInfo.class);
        Example.Criteria criteria=example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);

        dynamicPermissionByProduct(ctx, criteria);

        if(!StringUtils.isEmpty(product_code)){
            criteria.andEqualTo("product_code", product_code);
        }

        if(!StringUtils.isEmpty(wechat_channel)){
            criteria.andEqualTo("wechat_app", wechat_channel);
        }

        Example.Criteria criteria2=example.createCriteria();
        if(!StringUtils.isEmpty(context)){
            criteria2.orLike("tname", getLikeCondition(context));
            example.and(criteria2);
        }
        example.setOrderByClause("id desc");
        RowBounds rowBounds=new RowBounds(offset,limit);
        int total = wechatTagMapper.selectCountByExample(example);

        List<WechatTagInfo> wechatTagInfos = wechatTagMapper.selectByExampleAndRowBounds(example, rowBounds);
        zdhPermissionService.dynamicAuth(ctx, wechatTagInfos);

        PageResult<List<WechatTagInfo>> pageResult=new PageResult<>();
        pageResult.setTotal(total);
        pageResult.setRows(wechatTagInfos);

        return pageResult;
    }

    @Override
    public WechatTagInfo selectById(UserContext ctx, String id) throws Exception {
        WechatTagInfo wechatTagInfo = wechatTagMapper.selectByPrimaryKey(id);
        checkAttrPermissionByProduct(ctx,  wechatTagInfo.getProduct_code(), Const.ATTR_ACTIONS_SELECT);
        return wechatTagInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public WechatTagInfo update(UserContext ctx, WechatTagInfo wechatTagInfo) throws Exception {

        WechatTagInfo oldWechatTagInfo = wechatTagMapper.selectByPrimaryKey(wechatTagInfo.getId());

        checkAttrPermissionByProduct(ctx, wechatTagInfo.getProduct_code(), Const.ATTR_ACTIONS_EDIT);
        checkAttrPermissionByProduct(ctx, oldWechatTagInfo.getProduct_code(), Const.ATTR_ACTIONS_EDIT);

        wechatTagInfo.setCreate_time(oldWechatTagInfo.getCreate_time());
        wechatTagInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        wechatTagInfo.setIs_delete(Const.NOT_DELETE);
        wechatTagMapper.updateByPrimaryKeySelective(wechatTagInfo);

        return wechatTagInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public WechatTagInfo add(UserContext ctx, WechatTagInfo wechatTagInfo) throws Exception {
        wechatTagInfo.setId(SnowflakeIdWorker.getInstance().nextId()+"");
        wechatTagInfo.setOwner(ctx.getOwner());
        wechatTagInfo.setTid(null);
        wechatTagInfo.setIs_delete(Const.NOT_DELETE);
        wechatTagInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
        wechatTagInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));

        checkAttrPermissionByProduct(ctx, wechatTagInfo.getProduct_code(), Const.ATTR_ACTIONS_ADD);
        wechatTagMapper.insertSelective(wechatTagInfo);
        return wechatTagInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void delete(UserContext ctx, String[] ids) throws Exception {
        zdhPermissionService.checkAttrPermissionByIds(ctx, wechatTagMapper, wechatTagMapper.getTable(), ids, Const.ATTR_ACTIONS_DEL);
        wechatTagMapper.deleteLogicByIds(wechatTagMapper.getTable(),ids, new Timestamp(System.currentTimeMillis()));
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public ReturnInfo cloudEdit(UserContext ctx, String id) throws Exception {
        WechatTagInfo wechatTagInfo = wechatTagMapper.selectByPrimaryKey(id);
        checkAttrPermissionByProduct(ctx,  wechatTagInfo.getProduct_code(), Const.ATTR_ACTIONS_EDIT);

        //调用pushx创建标签
        WechatTagResponse response = null;
        if(StringUtils.isEmpty(wechatTagInfo.getTid())){
            response = pushxWechatTagService.createTag(wechatTagInfo);
        }else{
            response = pushxWechatTagService.updateTag(wechatTagInfo);
        }

        wechatTagInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        if(response == null){
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "调用pushx异常", null);
        }

        if(response.isSuccess()){
            if(response.getData() != null && response.getData().getTag() != null){
                wechatTagInfo.setTid(String.valueOf(response.getData().getTag().getId()));
            }
        }else{
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "同步失败", response.getMsg());
        }
        //成功更新状态
        wechatTagMapper.updateByPrimaryKeySelective(wechatTagInfo);

        return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "同步成功", null);
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public ReturnInfo cloudDelete(UserContext ctx, String id) throws Exception {
        WechatTagInfo wechatTagInfo = wechatTagMapper.selectByPrimaryKey(id);
        checkAttrPermissionByProduct(ctx,  wechatTagInfo.getProduct_code(), Const.ATTR_ACTIONS_EDIT);

        //调用pushx创建标签
        WechatTagResponse response = pushxWechatTagService.deleteTag(wechatTagInfo);
        wechatTagInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        if(response == null){
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "调用pushx异常", null);
        }

        if(response.isSuccess()){
            wechatTagInfo.setTid("");
        }else{
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "同步失败", response.getMsg());
        }
        //成功更新状态
        wechatTagMapper.updateByPrimaryKeySelective(wechatTagInfo);

        return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "同步成功", null);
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
}
