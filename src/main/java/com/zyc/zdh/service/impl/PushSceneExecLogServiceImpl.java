package com.zyc.zdh.service.impl;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.PushSceneExecLogMapper;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.PushSceneExecLog;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.service.BaseService;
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

/**
 * 场景推送配置表业务服务实现
 */
@Service
public class PushSceneExecLogServiceImpl extends BaseService implements PushSceneExecLogService {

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
        zdhPermissionService.dynamicPermissionByProduct(ctx, criteria);

        if (!StringUtils.isEmpty(product_code)) {
            criteria.andEqualTo("product_code", product_code);
        }

        Example.Criteria criteria2 = example.createCriteria();
        if (!StringUtils.isEmpty(context)) {
            criteria2.orLike("scene_code", getLikeCondition(context));
            criteria2.orLike("scene_name", getLikeCondition(context));
            criteria2.orLike("scene_config", getLikeCondition(context));
            criteria2.orLike("description", getLikeCondition(context));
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
        zdhPermissionService.dynamicPermissionByProduct(ctx, criteria);

        if (!StringUtils.isEmpty(product_code)) {
            criteria.andEqualTo("product_code", product_code);
        }

        Example.Criteria criteria2 = example.createCriteria();
        if (!StringUtils.isEmpty(context)) {
            criteria2.orLike("scene_code", getLikeCondition(context));
            criteria2.orLike("scene_name", getLikeCondition(context));
            criteria2.orLike("scene_config", getLikeCondition(context));
            criteria2.orLike("description", getLikeCondition(context));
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
        zdhPermissionService.checkAttrPermissionByProduct(ctx, pushSceneExecLog.getProduct_code(), Const.ATTR_ACTIONS_SELECT);
        return pushSceneExecLog;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public PushSceneExecLog update(UserContext ctx, PushSceneExecLog pushSceneExecLog) throws Exception {

        PushSceneExecLog oldPushSceneExecLog = pushSceneExecLogMapper.selectByPrimaryKey(pushSceneExecLog.getId());

        //zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, pushSceneExecLog.getProduct_code(), pushSceneExecLog.getDim_group(), Const.ATTR_ACTIONS_EDIT);
        //zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, oldPushSceneExecLog.getProduct_code(), oldPushSceneExecLog.getDim_group(), Const.ATTR_ACTIONS_EDIT);
        zdhPermissionService.checkAttrPermissionByProduct(ctx, pushSceneExecLog.getProduct_code(), Const.ATTR_ACTIONS_EDIT);
        zdhPermissionService.checkAttrPermissionByProduct(ctx, oldPushSceneExecLog.getProduct_code(), Const.ATTR_ACTIONS_EDIT);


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
        zdhPermissionService.checkAttrPermissionByProduct(ctx, pushSceneExecLog.getProduct_code(), Const.ATTR_ACTIONS_ADD);
        pushSceneExecLogMapper.insertSelective(pushSceneExecLog);
        return pushSceneExecLog;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void delete(UserContext ctx, String[] ids) throws Exception {
        zdhPermissionService.checkAttrPermissionByIds(ctx, pushSceneExecLogMapper, pushSceneExecLogMapper.getTable(), ids, Const.ATTR_ACTIONS_DEL);
        pushSceneExecLogMapper.deleteLogicByIds(pushSceneExecLogMapper.getTable(), ids, new Timestamp(System.currentTimeMillis()));
    }
}
