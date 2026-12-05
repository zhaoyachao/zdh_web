package com.zyc.zdh.service.impl;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.PushTaskMapper;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.PushTaskLog;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.pushx.PushxService;
import com.zyc.zdh.pushx.entity.PushxBaseResponse;
import com.zyc.zdh.service.BaseService;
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

/**
 * 推送任务基础表业务服务实现
 */
@Service
public class PushTaskServiceImpl extends BaseService implements PushTaskService {

    @Autowired
    private PushTaskMapper pushTaskMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;
    @Autowired
    private PushxService pushxService;

    @Override
    public List<PushTaskLog> selectByParams(UserContext ctx, String context, String product_code, String dim_group) throws Exception {
        Example example = new Example(PushTaskLog.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        zdhPermissionService.dynamicPermissionByProductAndDimGroup(ctx, criteria);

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
        List<PushTaskLog> pushTaskLogs = pushTaskMapper.selectByExample(example);
        zdhPermissionService.dynamicAuth(ctx, pushTaskLogs);

        return pushTaskLogs;
    }

    @Override
    public PageResult<List<PushTaskLog>> selectByParamsByPage(UserContext ctx, String context, String product_code, String dim_group, int limit, int offset) throws Exception {
        Example example = new Example(PushTaskLog.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);

        zdhPermissionService.dynamicPermissionByProductAndDimGroup(ctx, criteria);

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
        return pushTaskLog;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public PushTaskLog update(UserContext ctx, PushTaskLog pushTaskLog) throws Exception {

        PushTaskLog oldPushTaskLog = pushTaskMapper.selectByPrimaryKey(pushTaskLog.getId());

        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, pushTaskLog.getProduct_code(), pushTaskLog.getDim_group(), Const.ATTR_ACTIONS_EDIT);
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, oldPushTaskLog.getProduct_code(), oldPushTaskLog.getDim_group(), Const.ATTR_ACTIONS_EDIT);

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
        pushTaskMapper.insertSelective(pushTaskLog);
        return pushTaskLog;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void delete(UserContext ctx, String[] ids) throws Exception {
        zdhPermissionService.checkAttrPermissionByIds(ctx, pushTaskMapper, pushTaskMapper.getTable(), ids, Const.ATTR_ACTIONS_DEL);
        pushTaskMapper.deleteLogicByIds(pushTaskMapper.getTable(), ids, new Timestamp(System.currentTimeMillis()));
    }

    @Override
    public void retryStrategy(UserContext ctx, String template_id, String acc, List<String> push_servers, Long start_time, Long end_time, String error_code, String third_code, Long request_id, Long message_id) throws Exception {
        zdhPermissionService.checkAdminPermission(ctx, ctx.getProductCode());
        //调用pushx重试策略接口
        PushxBaseResponse pushxBaseResponse = pushxService.retrySend(template_id, acc, push_servers, start_time, end_time, error_code, third_code, request_id, message_id);
        if (!pushxBaseResponse.isSuccess()) {
            throw new RuntimeException(pushxBaseResponse.getMsg());
        }
    }
}
