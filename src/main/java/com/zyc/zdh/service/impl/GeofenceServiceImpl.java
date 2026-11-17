package com.zyc.zdh.service.impl;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.GeofenceTaskMapper;
import com.zyc.zdh.entity.GeofenceTask;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.UserAndGroupPermissionDimensionValueInfo;
import com.zyc.zdh.service.GeofenceService;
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
 * 地图围栏任务服务实现
 */
@Service
public class GeofenceServiceImpl implements GeofenceService {

    /**
     * 数据权限过滤:无权限时用于占位过滤的值(不存在的维度值,保证查询结果为空)
     */
    private static final String PERM_FILTER_NONE = "-1";

    @Autowired
    private GeofenceTaskMapper geofenceTaskMapper;

    @Autowired
    private ZdhPermissionService zdhPermissionService;

    @Override
    public PageResult<List<GeofenceTask>> geofence_list_by_page(UserContext ctx, String context, String product_code, String fence_type, String status, int limit, int offset) throws Exception {
        Example example = new Example(GeofenceTask.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        criteria.andIn("product_code", getPermissionByProduct(ctx));

        if (!StringUtils.isEmpty(product_code)) {
            criteria.andEqualTo("product_code", product_code);
        }
        if (!StringUtils.isEmpty(fence_type)) {
            criteria.andEqualTo("fence_type", fence_type);
        }
        if (!StringUtils.isEmpty(status)) {
            criteria.andEqualTo("status", status);
        }

        if (!StringUtils.isEmpty(context)) {
            Example.Criteria criteria2 = example.createCriteria();
            criteria2.orLike("task_name", getLikeCondition(context));
            example.and(criteria2);
        }
        example.setOrderByClause("id desc");
        RowBounds rowBounds = new RowBounds(offset, limit);
        int total = geofenceTaskMapper.selectCountByExample(example);
        List<GeofenceTask> list = geofenceTaskMapper.selectByExampleAndRowBounds(example, rowBounds);
        zdhPermissionService.dynamicAuth(ctx, list);

        PageResult<List<GeofenceTask>> pageResult = new PageResult<>();
        pageResult.setTotal(total);
        pageResult.setRows(list);

        return pageResult;
    }

    @Override
    public GeofenceTask geofence_detail(UserContext ctx, String id) throws Exception {
        GeofenceTask task = geofenceTaskMapper.selectByPrimaryKey(id);
        checkAttrPermissionByProduct(ctx, task.getProduct_code(), Const.ATTR_ACTIONS_SELECT);
        return task;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public GeofenceTask geofence_add(UserContext ctx, GeofenceTask task) throws Exception {
        task.setStatus("0"); // 默认启用
        task.setIs_delete(Const.NOT_DELETE);
        task.setOwner(ctx.getOwner());
        task.setCreate_time(new Timestamp(System.currentTimeMillis()));
        task.setUpdate_time(new Timestamp(System.currentTimeMillis()));

        checkAttrPermissionByProduct(ctx, task.getProduct_code(), Const.ATTR_ACTIONS_ADD);

        geofenceTaskMapper.insertSelective(task);
        return task;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public GeofenceTask geofence_update(UserContext ctx, GeofenceTask task) throws Exception {
        GeofenceTask old = geofenceTaskMapper.selectByPrimaryKey(task.getId());

        checkAttrPermissionByProduct(ctx, old.getProduct_code(), Const.ATTR_ACTIONS_EDIT);
        checkAttrPermissionByProduct(ctx, task.getProduct_code(), Const.ATTR_ACTIONS_EDIT);

        task.setCreate_time(old.getCreate_time());
        task.setOwner(old.getOwner());
        task.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        task.setIs_delete(Const.NOT_DELETE);
        geofenceTaskMapper.updateByPrimaryKeySelective(task);

        return task;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void geofence_delete(UserContext ctx, String[] ids) throws Exception {
        List<GeofenceTask> list = geofenceTaskMapper.selectObjectByIds(geofenceTaskMapper.getTable(), ids);
        Set<String> collect = list.stream().map(item -> item.getProduct_code()).collect(Collectors.toSet());
        for (String pc : collect) {
            checkAttrPermissionByProduct(ctx, pc, Const.ATTR_ACTIONS_DEL);
        }
        geofenceTaskMapper.deleteLogicByIds(geofenceTaskMapper.getTable(), ids, new Timestamp(System.currentTimeMillis()));
    }

    /**
     * 查询用户及用户组绑定的产品code集合(按BaseController.getPermissionByProduct原语义复刻)
     * @param ctx 用户上下文
     * @return
     * @throws Exception
     */
    private List<String> getPermissionByProduct(UserContext ctx) throws Exception {

        //根据账号,查询归属产品
        UserAndGroupPermissionDimensionValueInfo dim_permission = zdhPermissionService.get_dim_permission(ctx.getProductCode(), ctx.getOwner(), ctx.getUserGroup());

        List<String> dim_products = dim_permission.getDim_products();
        if (dim_products != null && dim_products.size() == 0) {
            dim_products.add(PERM_FILTER_NONE);
        }
        return dim_products;
    }

    /**
     * 通过指定产品校验是否有对应(增,删,改,查)权限(按BaseController.checkAttrPermissionByProduct原语义复刻)
     * @param ctx 用户上下文
     * @param product_code 产品code
     * @param actions 权限动作
     * @throws Exception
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
     * 返回 %conditon% 格式(按BaseController.getLikeCondition原语义复刻)
     * @param condition
     * @return
     */
    private String getLikeCondition(String condition) {
        return "%" + condition + "%";
    }
}
