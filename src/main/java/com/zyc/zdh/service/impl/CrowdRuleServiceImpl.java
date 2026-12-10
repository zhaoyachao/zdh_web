package com.zyc.zdh.service.impl;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.CrowdRuleMapper;
import com.zyc.zdh.entity.CrowdRuleInfo;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.service.BaseService;
import com.zyc.zdh.service.CrowdRuleService;
import com.zyc.zdh.service.ZdhPermissionService;
import com.zyc.zdh.util.Const;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;

import java.sql.Timestamp;
import java.util.List;

/**
 * 智能营销-客群规则业务服务实现
 */
@Service
public class CrowdRuleServiceImpl extends BaseService implements CrowdRuleService {

    @Autowired
    private CrowdRuleMapper crowdRuleMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;

    @Override
    public List<CrowdRuleInfo> selectByParams(UserContext ctx, String rule_context, String product_code) throws Exception {
        Example example=new Example(CrowdRuleInfo.class);
        Example.Criteria criteria=example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        if(!StringUtils.isEmpty(product_code)){
            criteria.andEqualTo("product_code", product_code);
        }
        Example.Criteria criteria2=example.createCriteria();
        if(!StringUtils.isEmpty(rule_context)){
            criteria2.orLike("rule_context", getLikeCondition(rule_context));
            criteria2.orLike("rule_json", getLikeCondition(rule_context));
            example.and(criteria2);
        }

        List<CrowdRuleInfo> crowdRuleInfos = crowdRuleMapper.selectByExample(example);
        zdhPermissionService.dynamicAuth(ctx, crowdRuleInfos);

        return crowdRuleInfos;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public CrowdRuleInfo update(UserContext ctx, CrowdRuleInfo crowdRuleInfo) throws Exception {

        CrowdRuleInfo oldCrowdRuleInfo = crowdRuleMapper.selectByPrimaryKey(crowdRuleInfo.getId());

//            checkPermissionByProductAndDimGroup(ctx, crowdRuleInfo.getProduct_code(), crowdRuleInfo.getDim_group());
//            checkPermissionByProductAndDimGroup(ctx, oldCrowdRuleInfo.getProduct_code(), oldCrowdRuleInfo.getDim_group());

        //crowdRuleInfo.setRule_json(jsonArray.toJSONString());
        crowdRuleInfo.setOwner(oldCrowdRuleInfo.getOwner());
        crowdRuleInfo.setCreate_time(oldCrowdRuleInfo.getCreate_time());
        crowdRuleInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        crowdRuleInfo.setIs_delete(Const.NOT_DELETE);
        crowdRuleMapper.updateByPrimaryKeySelective(crowdRuleInfo);

        return crowdRuleInfo;
    }


    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void add(UserContext ctx, CrowdRuleInfo crowdRuleInfo) throws Exception {

        crowdRuleInfo.setId(SnowflakeIdWorker.getInstance().nextId()+"");
        crowdRuleInfo.setOwner(ctx.getOwner());
        crowdRuleInfo.setIs_delete(Const.NOT_DELETE);
        crowdRuleInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
        crowdRuleInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        //checkPermissionByProductAndDimGroup(ctx, crowdRuleInfo.getProduct_code(), crowdRuleInfo.getDim_group());

        crowdRuleMapper.insertSelective(crowdRuleInfo);
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void delete(UserContext ctx, String[] ids) throws Exception {
        zdhPermissionService.checkAttrPermissionByIds(ctx, crowdRuleMapper, crowdRuleMapper.getTable(), ids, Const.ATTR_ACTIONS_DEL);
        crowdRuleMapper.deleteLogicByIds(crowdRuleMapper.getTable(),ids, new Timestamp(System.currentTimeMillis()));
    }
}
