package com.zyc.zdh.service.impl;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.PushSceneMapper;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.PushSceneInfo;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.entity.UserAndGroupPermissionDimensionValueInfo;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.service.PushSceneService;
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
 * 场景推送业务服务实现
 */
@Service
public class PushSceneServiceImpl implements PushSceneService {

    /** 数据权限过滤:无权限时用于占位过滤的值(不存在的维度值,保证查询结果为空) */
    private static final String PERM_FILTER_NONE = "-1";

    @Autowired
    private PushSceneMapper pushSceneMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;

    @Override
    public List<PushSceneInfo> selectByParams(UserContext ctx, String context, String product_code, String scene_type) throws Exception {
        Example example = new Example(PushSceneInfo.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        dynamicPermissionByProduct(ctx, criteria);

        if (!StringUtils.isEmpty(product_code)) {
            criteria.andEqualTo("product_code", product_code);
        }
        if (!StringUtils.isEmpty(scene_type)) {
            criteria.andEqualTo("scene_type", scene_type);
        }

        Example.Criteria criteria2 = example.createCriteria();
        if (!StringUtils.isEmpty(context)) {
            criteria2.orLike("scene_code", getLikeCondition(context));
            criteria2.orLike("scene_name", getLikeCondition(context));
            criteria2.orLike("description", getLikeCondition(context));
            example.and(criteria2);
        }
        example.setOrderByClause("id desc");
        List<PushSceneInfo> pushSceneInfos = pushSceneMapper.selectByExample(example);
        zdhPermissionService.dynamicAuth(ctx, pushSceneInfos);

        return pushSceneInfos;
    }

    @Override
    public PageResult<List<PushSceneInfo>> selectByParamsByPage(UserContext ctx, String context, String product_code, String scene_type, int limit, int offset) throws Exception {
        Example example = new Example(PushSceneInfo.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        dynamicPermissionByProduct(ctx, criteria);

        if (!StringUtils.isEmpty(product_code)) {
            criteria.andEqualTo("product_code", product_code);
        }
        if (!StringUtils.isEmpty(scene_type)) {
            criteria.andEqualTo("scene_type", scene_type);
        }

        Example.Criteria criteria2 = example.createCriteria();
        if (!StringUtils.isEmpty(context)) {
            criteria2.orLike("scene_code", getLikeCondition(context));
            criteria2.orLike("scene_name", getLikeCondition(context));
            criteria2.orLike("description", getLikeCondition(context));
            example.and(criteria2);
        }
        example.setOrderByClause("id desc");
        RowBounds rowBounds = new RowBounds(offset, limit);
        int total = pushSceneMapper.selectCountByExample(example);

        List<PushSceneInfo> pushSceneInfos = pushSceneMapper.selectByExampleAndRowBounds(example, rowBounds);
        zdhPermissionService.dynamicAuth(ctx, pushSceneInfos);

        PageResult<List<PushSceneInfo>> pageResult = new PageResult<>();
        pageResult.setTotal(total);
        pageResult.setRows(pushSceneInfos);

        return pageResult;
    }

    @Override
    public PushSceneInfo selectById(UserContext ctx, String id) throws Exception {
        PushSceneInfo pushSceneInfo = pushSceneMapper.selectByPrimaryKey(id);
        checkAttrPermissionByProduct(ctx, pushSceneInfo.getProduct_code(), Const.ATTR_ACTIONS_SELECT);
        return pushSceneInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public ReturnInfo<PushSceneInfo> addScene(UserContext ctx, PushSceneInfo pushSceneInfo) throws Exception {
        pushSceneInfo.setId(SnowflakeIdWorker.getInstance().nextId() + "");
        pushSceneInfo.setOwner(ctx.getOwner());
        pushSceneInfo.setIs_delete(Const.NOT_DELETE);
        pushSceneInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
        pushSceneInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));

        if (StringUtils.isEmpty(pushSceneInfo.getStatus())) {
            pushSceneInfo.setStatus("0");
        }

        checkAttrPermissionByProduct(ctx, pushSceneInfo.getProduct_code(), Const.ATTR_ACTIONS_ADD);

        if (checkSceneCode(pushSceneInfo.getScene_code())) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "场景编码[" + pushSceneInfo.getScene_code() + "]已存在", null);
        }

        pushSceneMapper.insertSelective(pushSceneInfo);
        return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "新增成功", pushSceneInfo);
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public ReturnInfo<PushSceneInfo> updateScene(UserContext ctx, PushSceneInfo pushSceneInfo) throws Exception {
        PushSceneInfo oldPushSceneInfo = pushSceneMapper.selectByPrimaryKey(pushSceneInfo.getId());

        checkAttrPermissionByProduct(ctx, pushSceneInfo.getProduct_code(), Const.ATTR_ACTIONS_EDIT);
        checkAttrPermissionByProduct(ctx, oldPushSceneInfo.getProduct_code(), Const.ATTR_ACTIONS_EDIT);

        if (checkSceneCodeExcludeId(pushSceneInfo.getScene_code(), pushSceneInfo.getId())) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "场景编码[" + pushSceneInfo.getScene_code() + "]已存在", null);
        }

        pushSceneInfo.setCreate_time(oldPushSceneInfo.getCreate_time());
        pushSceneInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        pushSceneInfo.setNext_execute_time(Timestamp.valueOf("1970-01-01 00:00:00"));
        pushSceneInfo.setIs_delete(Const.NOT_DELETE);
        pushSceneMapper.updateByPrimaryKeySelective(pushSceneInfo);

        return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", pushSceneInfo);
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void deleteScenes(UserContext ctx, String[] ids) throws Exception {
        zdhPermissionService.checkAttrPermissionByIds(ctx, pushSceneMapper, pushSceneMapper.getTable(), ids, Const.ATTR_ACTIONS_DEL);
        pushSceneMapper.deleteLogicByIds(pushSceneMapper.getTable(), ids, new Timestamp(System.currentTimeMillis()));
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

    /**
     * 检查场景编码是否已存在
     */
    private boolean checkSceneCode(String sceneCode) {
        Example example = new Example(PushSceneInfo.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("scene_code", sceneCode);
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        int count = pushSceneMapper.selectCountByExample(example);
        return count > 0;
    }

    /**
     * 检查场景编码是否已存在(排除指定ID)
     */
    private boolean checkSceneCodeExcludeId(String sceneCode, String excludeId) {
        Example example = new Example(PushSceneInfo.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("scene_code", sceneCode);
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        criteria.andNotEqualTo("id", excludeId);
        int count = pushSceneMapper.selectCountByExample(example);
        return count > 0;
    }
}
