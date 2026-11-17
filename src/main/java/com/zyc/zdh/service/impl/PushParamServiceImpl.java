package com.zyc.zdh.service.impl;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.PushParamMapper;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.PushParamInfo;
import com.zyc.zdh.entity.UserAndGroupPermissionDimensionValueInfo;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.service.PushParamService;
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
 * 模版参数配置业务服务实现
 */
@Service
public class PushParamServiceImpl implements PushParamService {

    /** 数据权限过滤:无权限时用于占位过滤的值(不存在的维度值,保证查询结果为空) */
    private static final String PERM_FILTER_NONE = "-1";

    @Autowired
    private PushParamMapper pushParamMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;

    @Override
    public List<PushParamInfo> list(UserContext ctx, String context, String product_code) throws Exception {
        Example example = new Example(PushParamInfo.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        dynamicPermissionByProduct(ctx, criteria);

        if (!StringUtils.isEmpty(product_code)) {
            criteria.andEqualTo("product_code", product_code);
        }

        Example.Criteria criteria2 = example.createCriteria();
        if (!StringUtils.isEmpty(context)) {
            criteria2.orLike("param_code", getLikeCondition(context));
            criteria2.orLike("param_name", getLikeCondition(context));
            criteria2.orLike("param_value", getLikeCondition(context));
            example.and(criteria2);
        }
        example.setOrderByClause("id desc");
        List<PushParamInfo> pushParamInfos = pushParamMapper.selectByExample(example);
        zdhPermissionService.dynamicAuth(ctx, pushParamInfos);

        return pushParamInfos;
    }

    @Override
    public PageResult<List<PushParamInfo>> listByPage(UserContext ctx, String context, String product_code,
                                                      int limit, int offset) throws Exception {
        Example example = new Example(PushParamInfo.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        dynamicPermissionByProduct(ctx, criteria);

        if (!StringUtils.isEmpty(product_code)) {
            criteria.andEqualTo("product_code", product_code);
        }

        Example.Criteria criteria2 = example.createCriteria();
        if (!StringUtils.isEmpty(context)) {
            criteria2.orLike("param_code", getLikeCondition(context));
            criteria2.orLike("param_name", getLikeCondition(context));
            criteria2.orLike("param_value", getLikeCondition(context));
            example.and(criteria2);
        }
        example.setOrderByClause("id desc");
        RowBounds rowBounds = new RowBounds(offset, limit);
        int total = pushParamMapper.selectCountByExample(example);

        List<PushParamInfo> pushParamInfos = pushParamMapper.selectByExampleAndRowBounds(example, rowBounds);
        zdhPermissionService.dynamicAuth(ctx, pushParamInfos);

        PageResult<List<PushParamInfo>> pageResult = new PageResult<>();
        pageResult.setTotal(total);
        pageResult.setRows(pushParamInfos);

        return pageResult;
    }

    @Override
    public PushParamInfo detail(UserContext ctx, String id) throws Exception {
        PushParamInfo pushParamInfo = pushParamMapper.selectByPrimaryKey(id);
        checkAttrPermissionByProduct(ctx, pushParamInfo.getProduct_code(), Const.ATTR_ACTIONS_SELECT);
        return pushParamInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public String add(UserContext ctx, PushParamInfo pushParamInfo) throws Exception {
        pushParamInfo.setId(SnowflakeIdWorker.getInstance().nextId() + "");
        pushParamInfo.setOwner(ctx.getOwner());
        pushParamInfo.setIs_delete(Const.NOT_DELETE);
        pushParamInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
        pushParamInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));

        checkAttrPermissionByProduct(ctx, pushParamInfo.getProduct_code(), Const.ATTR_ACTIONS_ADD);

        // 检查param_code是否重复
        if (checkParamCode(pushParamInfo.getParam_code())) {
            return "参数编码[" + pushParamInfo.getParam_code() + "]已存在";
        }

        pushParamMapper.insertSelective(pushParamInfo);
        return null;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public String update(UserContext ctx, PushParamInfo pushParamInfo) throws Exception {
        PushParamInfo oldPushParamInfo = pushParamMapper.selectByPrimaryKey(pushParamInfo.getId());

        checkAttrPermissionByProduct(ctx, pushParamInfo.getProduct_code(), Const.ATTR_ACTIONS_EDIT);
        checkAttrPermissionByProduct(ctx, oldPushParamInfo.getProduct_code(), Const.ATTR_ACTIONS_EDIT);

        // 检查param_code是否重复(排除自身)
        if (checkParamCodeExcludeId(pushParamInfo.getParam_code(), pushParamInfo.getId())) {
            return "参数编码[" + pushParamInfo.getParam_code() + "]已存在";
        }

        pushParamInfo.setCreate_time(oldPushParamInfo.getCreate_time());
        pushParamInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        pushParamInfo.setIs_delete(Const.NOT_DELETE);
        pushParamMapper.updateByPrimaryKeySelective(pushParamInfo);

        return null;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void delete(UserContext ctx, String[] ids) throws Exception {
        zdhPermissionService.checkAttrPermissionByIds(ctx, pushParamMapper, pushParamMapper.getTable(), ids, Const.ATTR_ACTIONS_DEL);
        pushParamMapper.deleteLogicByIds(pushParamMapper.getTable(), ids, new Timestamp(System.currentTimeMillis()));
    }

    /**
     * 检查参数编码是否已存在
     */
    private boolean checkParamCode(String paramCode) {
        Example example = new Example(PushParamInfo.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("param_code", paramCode);
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        int count = pushParamMapper.selectCountByExample(example);
        return count > 0;
    }

    /**
     * 检查参数编码是否已存在(排除指定ID)
     */
    private boolean checkParamCodeExcludeId(String paramCode, String excludeId) {
        Example example = new Example(PushParamInfo.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("param_code", paramCode);
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        criteria.andNotEqualTo("id", excludeId);
        int count = pushParamMapper.selectCountByExample(example);
        return count > 0;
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
     * 通过归属产品控制数据权限(product_code in 可见产品集合)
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
        Map<String, Map<String, String>> dim_product_attrs = zdhPermissionService.get_dim_value_attr_by_user_account(ctx.getProductCode(), ctx.getOwner(), ctx.getUserGroup(), Const.PERMISSION_DIM_PRODUCT_CODE);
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
}
