package com.zyc.zdh.service.impl;

import com.google.common.collect.Lists;
import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.BeaconFireAlarmGroupMapper;
import com.zyc.zdh.entity.BeaconFireAlarmGroupInfo;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.service.BeaconFireAlarmGroupService;
import com.zyc.zdh.service.ZdhPermissionService;
import com.zyc.zdh.util.Const;
import com.zyc.zdh.util.JsonUtil;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.session.RowBounds;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;

import java.sql.Timestamp;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 烽火台告警组信息服务实现
 */
@Service
public class BeaconFireAlarmGroupServiceImpl implements BeaconFireAlarmGroupService {

    /**
     * 数据权限过滤:无权限时用于占位过滤的值(不存在的维度值,保证查询结果为空)
     */
    private static final String PERM_FILTER_NONE = "-1";

    @Autowired
    private BeaconFireAlarmGroupMapper beaconFireAlarmGroupMapper;

    @Autowired
    private ZdhPermissionService zdhPermissionService;

    @Override
    public PageResult<List<BeaconFireAlarmGroupInfo>> beacon_fire_alarm_group_list(UserContext ctx, String context, String product_code, String dim_group, int limit, int offset) throws Exception {
        Example example = new Example(BeaconFireAlarmGroupInfo.class);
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
        int total = beaconFireAlarmGroupMapper.selectCountByExample(example);

        List<BeaconFireAlarmGroupInfo> beaconFireAlarmGroupInfos = beaconFireAlarmGroupMapper.selectByExampleAndRowBounds(example, rowBounds);
        zdhPermissionService.dynamicAuth(ctx, beaconFireAlarmGroupInfos);

        PageResult<List<BeaconFireAlarmGroupInfo>> pageResult = new PageResult<>();
        pageResult.setTotal(total);
        pageResult.setRows(beaconFireAlarmGroupInfos);

        return pageResult;
    }

    @Override
    public BeaconFireAlarmGroupInfo beacon_fire_alarm_group_detail(String id) throws Exception {
        return beaconFireAlarmGroupMapper.selectByPrimaryKey(id);
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public BeaconFireAlarmGroupInfo beacon_fire_alarm_group_update(UserContext ctx, BeaconFireAlarmGroupInfo beaconFireAlarmGroupInfo, String[] phone, String[] sms, String[] email) throws Exception {

        BeaconFireAlarmGroupInfo oldBeaconFireAlarmGroupInfo = beaconFireAlarmGroupMapper.selectByPrimaryKey(beaconFireAlarmGroupInfo.getId());
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, beaconFireAlarmGroupInfo.getProduct_code(), beaconFireAlarmGroupInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, oldBeaconFireAlarmGroupInfo.getProduct_code(), oldBeaconFireAlarmGroupInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);

        Map<String, String> tmp = new HashMap<>();
        tmp.put("phone", StringUtils.join(phone, ","));
        tmp.put("sms", StringUtils.join(sms, ","));
        tmp.put("email", StringUtils.join(email, ","));

        beaconFireAlarmGroupInfo.setAlarm_config(JsonUtil.formatJsonString(tmp));

        beaconFireAlarmGroupInfo.setCreate_time(oldBeaconFireAlarmGroupInfo.getCreate_time());
        beaconFireAlarmGroupInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        beaconFireAlarmGroupInfo.setIs_delete(Const.NOT_DELETE);
        beaconFireAlarmGroupMapper.updateByPrimaryKeySelective(beaconFireAlarmGroupInfo);

        return beaconFireAlarmGroupInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public BeaconFireAlarmGroupInfo beacon_fire_alarm_group_add(UserContext ctx, BeaconFireAlarmGroupInfo beaconFireAlarmGroupInfo, String[] phone, String[] sms, String[] email) throws Exception {

        Map<String, String> tmp = new HashMap<>();
        tmp.put("phone", StringUtils.join(phone, ","));
        tmp.put("sms", StringUtils.join(sms, ","));
        tmp.put("email", StringUtils.join(email, ","));

        beaconFireAlarmGroupInfo.setAlarm_config(JsonUtil.formatJsonString(tmp));
        beaconFireAlarmGroupInfo.setId(SnowflakeIdWorker.getInstance().nextId() + "");
        beaconFireAlarmGroupInfo.setOwner(ctx.getOwner());
        beaconFireAlarmGroupInfo.setIs_delete(Const.NOT_DELETE);
        beaconFireAlarmGroupInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
        beaconFireAlarmGroupInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, beaconFireAlarmGroupInfo.getProduct_code(), beaconFireAlarmGroupInfo.getDim_group(), Const.ATTR_ACTIONS_ADD);
        beaconFireAlarmGroupMapper.insertSelective(beaconFireAlarmGroupInfo);
        return beaconFireAlarmGroupInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void beacon_fire_alarm_group_delete(UserContext ctx, String[] ids) throws Exception {
        zdhPermissionService.checkAttrPermissionByIds(ctx, beaconFireAlarmGroupMapper, beaconFireAlarmGroupMapper.getTable(), ids, Const.ATTR_ACTIONS_DEL);
        beaconFireAlarmGroupMapper.deleteLogicByIds(beaconFireAlarmGroupMapper.getTable(), ids, new Timestamp(System.currentTimeMillis()));
    }

    @Override
    public List<BeaconFireAlarmGroupInfo> beacon_fire_alarm_group_list_by_owner(UserContext ctx, String product_code, String dim_group) throws Exception {
        Example example = new Example(BeaconFireAlarmGroupInfo.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);

        dynamicPermissionByProductAndGroup(ctx, criteria);

        //criteria.andEqualTo("product_code", product_code);
        //criteria.andEqualTo("dim_group", dim_group);

        List<BeaconFireAlarmGroupInfo> beaconFireAlarmGroupInfos = beaconFireAlarmGroupMapper.selectByExample(example);

        return beaconFireAlarmGroupInfos;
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
