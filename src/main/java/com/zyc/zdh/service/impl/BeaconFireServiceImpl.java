package com.zyc.zdh.service.impl;

import com.google.common.collect.Lists;
import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.BeaconFireMapper;
import com.zyc.zdh.entity.BeaconFireInfo;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.QuartzJobInfo;
import com.zyc.zdh.job.JobModel;
import com.zyc.zdh.job.JobType;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.quartz.QuartzManager2;
import com.zyc.zdh.service.BeaconFireService;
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
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 烽火台信息服务实现
 */
@Service
public class BeaconFireServiceImpl implements BeaconFireService {

    /**
     * 数据权限过滤:无权限时用于占位过滤的值(不存在的维度值,保证查询结果为空)
     */
    private static final String PERM_FILTER_NONE = "-1";

    @Autowired
    private BeaconFireMapper beaconFireMapper;

    @Autowired
    private ZdhPermissionService zdhPermissionService;

    @Autowired
    private QuartzManager2 quartzManager2;

    @Override
    public PageResult<List<BeaconFireInfo>> beacon_fire_list(UserContext ctx, String context, String product_code, String dim_group, int limit, int offset) throws Exception {
        Example example = new Example(BeaconFireInfo.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);

        dynamicPermissionByProductAndGroup(ctx, criteria);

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
        RowBounds rowBounds = new RowBounds(offset, limit);
        int total = beaconFireMapper.selectCountByExample(example);

        List<BeaconFireInfo> beaconFireInfos = beaconFireMapper.selectByExampleAndRowBounds(example, rowBounds);
        zdhPermissionService.dynamicAuth(ctx, beaconFireInfos);

        PageResult<List<BeaconFireInfo>> pageResult = new PageResult<>();
        pageResult.setTotal(total);
        pageResult.setRows(beaconFireInfos);

        return pageResult;
    }

    @Override
    public BeaconFireInfo beacon_fire_detail(String id) throws Exception {
        return beaconFireMapper.selectByPrimaryKey(id);
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public BeaconFireInfo beacon_fire_update(UserContext ctx, BeaconFireInfo beaconFireInfo) throws Exception {

        BeaconFireInfo oldBeaconFireInfo = beaconFireMapper.selectByPrimaryKey(beaconFireInfo.getId());
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, beaconFireInfo.getProduct_code(), beaconFireInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, oldBeaconFireInfo.getProduct_code(), oldBeaconFireInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);

        beaconFireInfo.setCreate_time(oldBeaconFireInfo.getCreate_time());
        beaconFireInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        beaconFireInfo.setIs_delete(Const.NOT_DELETE);
        beaconFireMapper.updateByPrimaryKeySelective(beaconFireInfo);

        return beaconFireInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public BeaconFireInfo beacon_fire_add(UserContext ctx, BeaconFireInfo beaconFireInfo) throws Exception {
        beaconFireInfo.setId(SnowflakeIdWorker.getInstance().nextId() + "");
        beaconFireInfo.setOwner(ctx.getOwner());
        beaconFireInfo.setIs_delete(Const.NOT_DELETE);
        beaconFireInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
        beaconFireInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));

        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, beaconFireInfo.getProduct_code(), beaconFireInfo.getDim_group(), Const.ATTR_ACTIONS_ADD);

        beaconFireMapper.insertSelective(beaconFireInfo);
        return beaconFireInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void beacon_fire_delete(UserContext ctx, String[] ids) throws Exception {
        zdhPermissionService.checkAttrPermissionByIds(ctx, beaconFireMapper, beaconFireMapper.getTable(), ids, Const.ATTR_ACTIONS_DEL);
        beaconFireMapper.deleteLogicByIds(beaconFireMapper.getTable(), ids, new Timestamp(System.currentTimeMillis()));
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public BeaconFireInfo beacon_fire_status(String id, String status) throws Exception {
        BeaconFireInfo beaconFireInfo = new BeaconFireInfo();
        beaconFireInfo.setId(id);
        beaconFireInfo.setStatus(status);
        beaconFireMapper.updateByPrimaryKeySelective(beaconFireInfo);

        if (status.equalsIgnoreCase(Const.ON)) {
            BeaconFireInfo oldBeaconFireInfo = beaconFireMapper.selectByPrimaryKey(id);
            String expr = oldBeaconFireInfo.getExpr();
            QuartzJobInfo quartzJobInfo = quartzManager2.createQuartzJobInfo(JobType.BEACONFIRE.getCode(), JobModel.REPEAT.getValue(), new Date(), new Date(), "烽火台告警任务", expr, Const.PLAN_COUNT_UNLIMITED, "", "beaconfire");
            quartzJobInfo.setJob_id(beaconFireInfo.getId());
            quartzManager2.addBeaconFireTaskToQuartz(quartzJobInfo);
        } else {
            quartzManager2.deleteTask(beaconFireInfo.getId(), Const.BEACONFIRE_JOB_KEY_GROUP);
        }

        return beaconFireInfo;
    }

    /**
     * 动态增加数据权限控制(按BaseController.dynamicPermissionByProductAndGroup原语义复刻)
     * @param ctx 用户上下文
     * @param criteria 查询条件
     * @throws Exception
     */
    private void dynamicPermissionByProductAndGroup(UserContext ctx, Example.Criteria criteria) throws Exception {
        Map<String, List<String>> dimMap = zdhPermissionService.dynamicPermissionByProductAndGroup(ctx);
        criteria.andIn("dim_group", dimMap.getOrDefault("dim_groups", Lists.newArrayList(PERM_FILTER_NONE)));
        criteria.andIn("product_code", dimMap.getOrDefault("product_codes", Lists.newArrayList(PERM_FILTER_NONE)));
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
