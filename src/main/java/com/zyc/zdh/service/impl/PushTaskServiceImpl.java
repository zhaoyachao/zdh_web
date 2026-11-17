package com.zyc.zdh.service.impl;

import com.google.common.collect.Lists;
import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.PushTaskMapper;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.PushTaskLog;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.service.PushTaskService;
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
 * 推送任务基础表业务服务实现
 */
@Service
public class PushTaskServiceImpl implements PushTaskService {

    /** 数据权限过滤:无权限时用于占位过滤的值(不存在的维度值,保证查询结果为空) */
    private static final String PERM_FILTER_NONE = "-1";

    @Autowired
    private PushTaskMapper pushTaskMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;

    @Override
    public List<PushTaskLog> selectByParams(UserContext ctx, String context, String product_code, String dim_group) throws Exception {
        Example example = new Example(PushTaskLog.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        dynamicPermissionByProductAndGroup(ctx, criteria);
        //dynamicPermissionByProduct(ctx, criteria);

        if (!StringUtils.isEmpty(product_code)) {
            criteria.andEqualTo("product_code", product_code);
        }
        if (!StringUtils.isEmpty(dim_group)) {
            criteria.andEqualTo("dim_group", dim_group);
        }
        Example.Criteria criteria2 = example.createCriteria();
        if (!StringUtils.isEmpty(context)) {
            criteria2.orLike("context", getLikeCondition(context));
            example.and(criteria2);
        }
        example.setOrderByClause("id desc");
        List<PushTaskLog> pushTaskLogs = pushTaskMapper.selectByExample(example);
        zdhPermissionService.dynamicAuth(ctx, pushTaskLogs);

        return pushTaskLogs;
    }

    @Override
    public PageResult<List<PushTaskLog>> selectByParamsByPage(UserContext ctx, String context, String product_code, String dim_group, int limit, int offset) throws Exception {
        Example example = new Example(PushTaskLog.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);

        dynamicPermissionByProductAndGroup(ctx, criteria);
        //dynamicPermissionByProduct(ctx, criteria);

        if (!StringUtils.isEmpty(product_code)) {
            criteria.andEqualTo("product_code", product_code);
        }
        if (!StringUtils.isEmpty(dim_group)) {
            criteria.andEqualTo("dim_group", dim_group);
        }

        Example.Criteria criteria2 = example.createCriteria();
        if (!StringUtils.isEmpty(context)) {
            criteria2.orLike("request_id", getLikeCondition(context));
            criteria2.orLike("message_id", getLikeCondition(context));
            criteria2.orLike("content", getLikeCondition(context));
            criteria2.orLike("template_id", getLikeCondition(context));
            criteria2.orLike("channel_acc", getLikeCondition(context));
            criteria2.orLike("acc", getLikeCondition(context));
            example.and(criteria2);
        }

        example.setOrderByClause("id desc");
        RowBounds rowBounds = new RowBounds(offset, limit);
        int total = pushTaskMapper.selectCountByExample(example);

        List<PushTaskLog> pushTaskLogs = pushTaskMapper.selectByExampleAndRowBounds(example, rowBounds);
        zdhPermissionService.dynamicAuth(ctx, pushTaskLogs);

        PageResult<List<PushTaskLog>> pageResult = new PageResult<>();
        pageResult.setTotal(total);
        pageResult.setRows(pushTaskLogs);

        return pageResult;
    }

    @Override
    public PushTaskLog selectById(UserContext ctx, String id) throws Exception {
        PushTaskLog pushTaskLog = pushTaskMapper.selectByPrimaryKey(id);
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, pushTaskLog.getProduct_code(), pushTaskLog.getDim_group(), Const.ATTR_ACTIONS_SELECT);
        //checkAttrPermissionByProduct(ctx, pushTaskLog.getProduct_code(), Const.ATTR_ACTIONS_SELECT);
        return pushTaskLog;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public PushTaskLog update(UserContext ctx, PushTaskLog pushTaskLog) throws Exception {

        PushTaskLog oldPushTaskLog = pushTaskMapper.selectByPrimaryKey(pushTaskLog.getId());

        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, pushTaskLog.getProduct_code(), pushTaskLog.getDim_group(), Const.ATTR_ACTIONS_EDIT);
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, oldPushTaskLog.getProduct_code(), oldPushTaskLog.getDim_group(), Const.ATTR_ACTIONS_EDIT);
        //checkAttrPermissionByProduct(ctx, pushTaskLog.getProduct_code(), Const.ATTR_ACTIONS_EDIT);
        //checkAttrPermissionByProduct(ctx, oldPushTaskLog.getProduct_code(), Const.ATTR_ACTIONS_EDIT);


        pushTaskLog.setCreate_time(oldPushTaskLog.getCreate_time());
        pushTaskLog.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        pushTaskLog.setIs_delete(Const.NOT_DELETE);
        pushTaskMapper.updateByPrimaryKeySelective(pushTaskLog);

        return pushTaskLog;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public PushTaskLog add(UserContext ctx, PushTaskLog pushTaskLog) throws Exception {
        pushTaskLog.setId(SnowflakeIdWorker.getInstance().nextId() + "");
        //pushTaskLog.setOwner(ctx.getOwner());
        pushTaskLog.setIs_delete(Const.NOT_DELETE);
        pushTaskLog.setCreate_time(new Timestamp(System.currentTimeMillis()));
        pushTaskLog.setUpdate_time(new Timestamp(System.currentTimeMillis()));

        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, pushTaskLog.getProduct_code(), pushTaskLog.getDim_group(), Const.ATTR_ACTIONS_ADD);
        //checkAttrPermissionByProduct(ctx, pushTaskLog.getProduct_code(), Const.ATTR_ACTIONS_ADD);
        pushTaskMapper.insertSelective(pushTaskLog);
        return pushTaskLog;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void delete(UserContext ctx, String[] ids) throws Exception {
        zdhPermissionService.checkAttrPermissionByIds(ctx, pushTaskMapper, pushTaskMapper.getTable(), ids, Const.ATTR_ACTIONS_DEL);
        pushTaskMapper.deleteLogicByIds(pushTaskMapper.getTable(), ids, new Timestamp(System.currentTimeMillis()));
    }

    /**
     * 通过归属产品+归属组双重控制数据权限
     * @param ctx 用户上下文
     * @param criteria 查询条件
     */
    private void dynamicPermissionByProductAndGroup(UserContext ctx, Example.Criteria criteria) throws Exception {
        Map<String, List<String>> dimMap = zdhPermissionService.dynamicPermissionByProductAndGroup(ctx);
        criteria.andIn("dim_group", dimMap.getOrDefault("dim_groups", Lists.newArrayList(PERM_FILTER_NONE)));
        criteria.andIn("product_code", dimMap.getOrDefault("product_codes", Lists.newArrayList(PERM_FILTER_NONE)));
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
