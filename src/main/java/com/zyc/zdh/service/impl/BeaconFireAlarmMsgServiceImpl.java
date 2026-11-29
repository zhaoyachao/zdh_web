package com.zyc.zdh.service.impl;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.BeaconFireAlarmMsgMapper;
import com.zyc.zdh.entity.BeaconFireAlarmMsgInfo;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.service.BaseService;
import com.zyc.zdh.service.BeaconFireAlarmMsgService;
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
 * 烽火台告警信息服务实现
 */
@Service
public class BeaconFireAlarmMsgServiceImpl extends BaseService implements BeaconFireAlarmMsgService {

    @Autowired
    private BeaconFireAlarmMsgMapper beaconFireAlarmMsgMapper;

    @Autowired
    private ZdhPermissionService zdhPermissionService;

    @Override
    public PageResult<List<BeaconFireAlarmMsgInfo>> beacon_fire_alarm_msg_list(UserContext ctx, String context, String product_code, String dim_group, int limit, int offset) throws Exception {
        Example example = new Example(BeaconFireAlarmMsgInfo.class);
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
            criteria2.orLike("alarm_msg", getLikeCondition(context));
            example.and(criteria2);
        }
        example.setOrderByClause("id desc");
        RowBounds rowBounds = new RowBounds(offset, limit);
        int total = beaconFireAlarmMsgMapper.selectCountByExample(example);

        List<BeaconFireAlarmMsgInfo> beaconFireAlarmMsgInfos = beaconFireAlarmMsgMapper.selectByExampleAndRowBounds(example, rowBounds);
        zdhPermissionService.dynamicAuth(ctx, beaconFireAlarmMsgInfos);

        PageResult<List<BeaconFireAlarmMsgInfo>> pageResult = new PageResult<>();
        pageResult.setTotal(total);
        pageResult.setRows(beaconFireAlarmMsgInfos);

        return pageResult;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void beacon_fire_alarm_msg_delete(UserContext ctx, String[] ids) throws Exception {
        zdhPermissionService.checkAttrPermissionByIds(ctx, beaconFireAlarmMsgMapper, beaconFireAlarmMsgMapper.getTable(), ids, Const.ATTR_ACTIONS_DEL);
        beaconFireAlarmMsgMapper.deleteLogicByIds(beaconFireAlarmMsgMapper.getTable(), ids, new Timestamp(System.currentTimeMillis()));
    }
}
