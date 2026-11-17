package com.zyc.zdh.service.impl;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.PushSceneExecLogMapper;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.PushSceneExecLog;
import com.zyc.zdh.entity.UserAndGroupPermissionDimensionValueInfo;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.service.PushSceneExecLogService;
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
 * 场景推送配置表业务服务实现
 */
@Service
public class PushSceneExecLogServiceImpl implements PushSceneExecLogService {

    /** 数据权限过滤:无权限时用于占位过滤的值(不存在的维度值,保证查询结果为空) */
    private static final String PERM_FILTER_NONE = "-1";

    @Autowired
    private PushSceneExecLogMapper pushSceneExecLogMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;

    @Override
    public List<PushSceneExecLog> selectByParams(UserContext ctx, String context, String product_code) throws Exception {
        Example example = new Example(PushSceneExecLog.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        //zdhPermissionService.dynamicPermissionByProductAndGroup(ctx, criteria);
        dynamicPermissionByProduct(ctx, criteria);

        if (!StringUtils.isEmpty(product_code)) {
            criteria.andEqualTo("product_code", product_code);
        }

        Example.Criteria criteria2 = example.createCriteria();
        if (!StringUtils.isEmpty(context)) {
            criteria2.orLike("context", getLikeCondition(context));
            example.and(criteria2);
        }
        example.setOrderByClause("id desc");
        List<PushSceneExecLog> pushSceneExecLogs = pushSceneExecLogMapper.selectByExample(example);
        zdhPermissionService.dynamicAuth(ctx, pushSceneExecLogs);

        return pushSceneExecLogs;
    }

    @Override
    public PageResult<List<PushSceneExecLog>> selectByParamsByPage(UserContext ctx, String context, String product_code, int limit, int offset) throws Exception {
        Example example = new Example(PushSceneExecLog.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);

        //zdhPermissionService.dynamicPermissionByProductAndGroup(ctx, criteria);
        dynamicPermissionByProduct(ctx, criteria);

        if (!StringUtils.isEmpty(product_code)) {
            criteria.andEqualTo("product_code", product_code);
        }

        Example.Criteria criteria2 = example.createCriteria();
        if (!StringUtils.isEmpty(context)) {
            criteria2.orLike("context", getLikeCondition(context));
            example.and(criteria2);
        }
        example.setOrderByClause("id desc");
        RowBounds rowBounds = new RowBounds(offset, limit);
        int total = pushSceneExecLogMapper.selectCountByExample(example);

        List<PushSceneExecLog> pushSceneExecLogs = pushSceneExecLogMapper.selectByExampleAndRowBounds(example, rowBounds);
        zdhPermissionService.dynamicAuth(ctx, pushSceneExecLogs);

        PageResult<List<PushSceneExecLog>> pageResult = new PageResult<>();
        pageResult.setTotal(total);
        pageResult.setRows(pushSceneExecLogs);

        return pageResult;
    }

    @Override
    public PushSceneExecLog selectById(UserContext ctx, String id) throws Exception {
        PushSceneExecLog pushSceneExecLog = pushSceneExecLogMapper.selectByPrimaryKey(id);
        //zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, pushSceneExecLog.getProduct_code(), pushSceneExecLog.getDim_group(), Const.ATTR_ACTIONS_SELECT);
        checkAttrPermissionByProduct(ctx, pushSceneExecLog.getProduct_code(), Const.ATTR_ACTIONS_SELECT);
        return pushSceneExecLog;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public PushSceneExecLog update(UserContext ctx, PushSceneExecLog pushSceneExecLog) throws Exception {

        PushSceneExecLog oldPushSceneExecLog = pushSceneExecLogMapper.selectByPrimaryKey(pushSceneExecLog.getId());

        //zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, pushSceneExecLog.getProduct_code(), pushSceneExecLog.getDim_group(), Const.ATTR_ACTIONS_EDIT);
        //zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, oldPushSceneExecLog.getProduct_code(), oldPushSceneExecLog.getDim_group(), Const.ATTR_ACTIONS_EDIT);
        checkAttrPermissionByProduct(ctx, pushSceneExecLog.getProduct_code(), Const.ATTR_ACTIONS_EDIT);
        checkAttrPermissionByProduct(ctx, oldPushSceneExecLog.getProduct_code(), Const.ATTR_ACTIONS_EDIT);


        pushSceneExecLog.setCreate_time(oldPushSceneExecLog.getCreate_time());
        pushSceneExecLog.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        pushSceneExecLog.setIs_delete(Const.NOT_DELETE);
        pushSceneExecLogMapper.updateByPrimaryKeySelective(pushSceneExecLog);

        return pushSceneExecLog;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public PushSceneExecLog add(UserContext ctx, PushSceneExecLog pushSceneExecLog) throws Exception {
        pushSceneExecLog.setId(SnowflakeIdWorker.getInstance().nextId() + "");
        pushSceneExecLog.setOwner(ctx.getOwner());
        pushSceneExecLog.setIs_delete(Const.NOT_DELETE);
        pushSceneExecLog.setCreate_time(new Timestamp(System.currentTimeMillis()));
        pushSceneExecLog.setUpdate_time(new Timestamp(System.currentTimeMillis()));

        //zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, pushSceneExecLog.getProduct_code(), pushSceneExecLog.getDim_group(), Const.ATTR_ACTIONS_ADD);
        checkAttrPermissionByProduct(ctx, pushSceneExecLog.getProduct_code(), Const.ATTR_ACTIONS_ADD);
        pushSceneExecLogMapper.insertSelective(pushSceneExecLog);
        return pushSceneExecLog;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void delete(UserContext ctx, String[] ids) throws Exception {
        zdhPermissionService.checkAttrPermissionByIds(ctx, pushSceneExecLogMapper, pushSceneExecLogMapper.getTable(), ids, Const.ATTR_ACTIONS_DEL);
        pushSceneExecLogMapper.deleteLogicByIds(pushSceneExecLogMapper.getTable(), ids, new Timestamp(System.currentTimeMillis()));
    }

    /**
     * 通过归属产品控制数据权限
     * @param ctx 用户上下文
     * @param criteria 查询条件
     */
    private void dynamicPermissionByProduct(UserContext ctx, Example.Criteria criteria) throws Exception {

        //根据账号,查询归属产品
        UserAndGroupPermissionDimensionValueInfo dim_permission = zdhPermissionService.get_dim_permission(ctx.getProductCode(), ctx.getOwner(), ctx.getUserGroup());

        List<String> dim_products = dim_permission.getDim_products();
        if (dim_products != null && dim_products.size() == 0) {
            dim_products.add(PERM_FILTER_NONE);
        }
        criteria.andIn("product_code", dim_products);
    }

    /**
     * 通过指定产品校验是否有对应(增,删,改,查)权限
     * @param ctx 用户上下文
     * @param product_code 产品code
     * @param actions 权限动作
     */
    private void checkAttrPermissionByProduct(UserContext ctx, String product_code, String[] actions) throws Exception {
        if (StringUtils.isEmpty(product_code)) {
            throw new Exception("产品code为空");
        }
        Map<String, List<String>> dims = zdhPermissionService.dynamicPermissionByProductAndGroup(ctx);
        if (!dims.get("product_codes").contains(product_code)) {
            throw new Exception("无产品权限,产品code: " + product_code);
        }


        //检查是否有维度对应自定义权限(增,删,改,审批等)
        Map<String, Map<String, String>> dim_product_attrs = zdhPermissionService.get_dim_value_attr_by_user_account(ctx.getProductCode(), ctx.getOwner(), ctx.getUserGroup(), "dim_product");
        for (String action : actions) {
            if (action.equalsIgnoreCase("select")) {
                continue;
            }
            if (!dim_product_attrs.containsKey(product_code)) {
                throw new Exception("无归属产品权限,归属产品code: " + product_code);
            }
            if (!dim_product_attrs.get(product_code).containsKey(action) || !dim_product_attrs.get(product_code).get(action).equalsIgnoreCase("true")) {
                throw new Exception("归属产品code: " + product_code + ", 无" + action + "权限");
            }
        }

    }

    /**
     * 返回 %conditon% 格式
     * @param condition
     * @return
     */
    private String getLikeCondition(String condition) {
        return "%" + condition + "%";
    }
}
