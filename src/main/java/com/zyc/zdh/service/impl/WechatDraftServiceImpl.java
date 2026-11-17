package com.zyc.zdh.service.impl;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.WechatDraftMapper;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.UserAndGroupPermissionDimensionValueInfo;
import com.zyc.zdh.entity.WechatDraftInfo;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.pushx.PushxWechatDraftService;
import com.zyc.zdh.pushx.entity.WechatDraftResponse;
import com.zyc.zdh.service.WechatDraftService;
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
 * 微信草稿表业务服务实现
 */
@Service
public class WechatDraftServiceImpl implements WechatDraftService {

    /** 数据权限过滤:无权限时用于占位过滤的值(不存在的维度值,保证查询结果为空) */
    private static final String PERM_FILTER_NONE = "-1";

    @Autowired
    private WechatDraftMapper wechatDraftMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;
    @Autowired
    private PushxWechatDraftService pushxWechatDraftService;

    @Override
    public List<WechatDraftInfo> selectByParams(UserContext ctx, String context, String product_code) throws Exception {
        Example example=new Example(WechatDraftInfo.class);
        Example.Criteria criteria=example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        dynamicPermissionByProduct(ctx, criteria);

        if(!StringUtils.isEmpty(product_code)){
            criteria.andEqualTo("product_code", product_code);
        }
        Example.Criteria criteria2=example.createCriteria();
        if(!StringUtils.isEmpty(context)){
            criteria2.orLike("draft_name", getLikeCondition(context));
            criteria2.orLike("title", getLikeCondition(context));
            criteria2.orLike("content", getLikeCondition(context));
            example.and(criteria2);
        }
        example.setOrderByClause("id desc");
        List<WechatDraftInfo> wechatDraftInfos = wechatDraftMapper.selectByExample(example);
        zdhPermissionService.dynamicAuth(ctx, wechatDraftInfos);

        return wechatDraftInfos;
    }

    @Override
    public PageResult<List<WechatDraftInfo>> selectByParamsByPage(UserContext ctx, String context, String product_code, int limit, int offset) throws Exception {
        Example example=new Example(WechatDraftInfo.class);
        Example.Criteria criteria=example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);

        dynamicPermissionByProduct(ctx, criteria);

        if(!StringUtils.isEmpty(product_code)){
            criteria.andEqualTo("product_code", product_code);
        }

        Example.Criteria criteria2=example.createCriteria();
        if(!StringUtils.isEmpty(context)){
            criteria2.orLike("draft_name", getLikeCondition(context));
            criteria2.orLike("title", getLikeCondition(context));
            criteria2.orLike("content", getLikeCondition(context));
            example.and(criteria2);
        }
        example.setOrderByClause("id desc");
        RowBounds rowBounds=new RowBounds(offset,limit);
        int total = wechatDraftMapper.selectCountByExample(example);

        List<WechatDraftInfo> wechatDraftInfos = wechatDraftMapper.selectByExampleAndRowBounds(example, rowBounds);
        zdhPermissionService.dynamicAuth(ctx, wechatDraftInfos);

        PageResult<List<WechatDraftInfo>> pageResult=new PageResult<>();
        pageResult.setTotal(total);
        pageResult.setRows(wechatDraftInfos);

        return pageResult;
    }

    @Override
    public WechatDraftInfo selectById(UserContext ctx, String id) throws Exception {
        WechatDraftInfo wechatDraftInfo = wechatDraftMapper.selectByPrimaryKey(id);
        checkAttrPermissionByProduct(ctx, wechatDraftInfo.getProduct_code(), Const.ATTR_ACTIONS_SELECT);
        return wechatDraftInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public WechatDraftInfo update(UserContext ctx, WechatDraftInfo wechatDraftInfo) throws Exception {

        WechatDraftInfo oldWechatDraftInfo = wechatDraftMapper.selectByPrimaryKey(wechatDraftInfo.getId());

        checkAttrPermissionByProduct(ctx, wechatDraftInfo.getProduct_code(), Const.ATTR_ACTIONS_EDIT);
        checkAttrPermissionByProduct(ctx, oldWechatDraftInfo.getProduct_code(), Const.ATTR_ACTIONS_EDIT);


        wechatDraftInfo.setCreate_time(oldWechatDraftInfo.getCreate_time());
        wechatDraftInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        wechatDraftInfo.setIs_delete(Const.NOT_DELETE);

        wechatDraftMapper.updateByPrimaryKeySelective(wechatDraftInfo);
        //调用pushx上传草稿
        WechatDraftResponse wechatDraftResponse = pushxWechatDraftService.updateDraft(wechatDraftInfo);
        if(wechatDraftResponse.isSuccess()){
            return wechatDraftInfo;
        }
        throw new Exception(wechatDraftResponse.getMsg());
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public WechatDraftInfo add(UserContext ctx, WechatDraftInfo wechatDraftInfo) throws Exception {
        wechatDraftInfo.setId(SnowflakeIdWorker.getInstance().nextId()+"");
        wechatDraftInfo.setOwner(ctx.getOwner());
        wechatDraftInfo.setIs_delete(Const.NOT_DELETE);
        wechatDraftInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
        wechatDraftInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));

        checkAttrPermissionByProduct(ctx, wechatDraftInfo.getProduct_code(), Const.ATTR_ACTIONS_ADD);

        //调用pushx上传草稿
        WechatDraftResponse wechatDraftResponse = pushxWechatDraftService.addDraft(wechatDraftInfo);
        if(wechatDraftResponse.isSuccess()){
            wechatDraftInfo.setMedia_id(wechatDraftResponse.getData().getMedia_id());
            wechatDraftMapper.insertSelective(wechatDraftInfo);
            return wechatDraftInfo;
        }
        throw new Exception(wechatDraftResponse.getMsg());
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void delete(UserContext ctx, String[] ids) throws Exception {
        zdhPermissionService.checkAttrPermissionByIds(ctx, wechatDraftMapper, wechatDraftMapper.getTable(), ids, Const.ATTR_ACTIONS_DEL);
        List<WechatDraftInfo> wechatDraftInfos = wechatDraftMapper.selectObjectByIds(wechatDraftMapper.getTable(), ids);
        wechatDraftMapper.deleteLogicByIds(wechatDraftMapper.getTable(),ids, new Timestamp(System.currentTimeMillis()));
        for (WechatDraftInfo wechatDraftInfo:wechatDraftInfos){
            //调用pushx上传草稿
            WechatDraftResponse wechatDraftResponse = pushxWechatDraftService.deleteDraft(wechatDraftInfo);
            if(wechatDraftResponse.isSuccess()){
                continue;
            }
            throw new Exception(wechatDraftResponse.getMsg());
        }
    }

    /**
     * 通过归属产品控制数据权限
     * @param ctx 用户上下文
     * @param criteria 查询条件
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
     * 返回 %conditon% 格式
     * @param condition
     * @return
     */
    private String getLikeCondition(String condition){
        return "%"+condition+"%";
    }
}
