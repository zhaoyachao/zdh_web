package com.zyc.zdh.service.impl;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.ApprovalAuditorFlowMapper;
import com.zyc.zdh.dao.primary.ApprovalAuditorMapper;
import com.zyc.zdh.dao.primary.ApprovalConfigMapper;
import com.zyc.zdh.dao.primary.ApprovalEventMapper;
import com.zyc.zdh.entity.*;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.service.BaseService;
import com.zyc.zdh.service.ZdhApprovalService;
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
 * 审批流业务服务实现
 */
@Service
public class ZdhApprovalServiceImpl extends BaseService implements ZdhApprovalService {

    @Autowired
    private ApprovalConfigMapper approvalConfigMapper;

    @Autowired
    private ApprovalAuditorMapper approvalAuditorMapper;

    @Autowired
    private ApprovalEventMapper approvalEventMapper;

    @Autowired
    private ApprovalAuditorFlowMapper approvalAuditorFlowMapper;

    @Autowired
    private ZdhPermissionService zdhPermissionService;

    @Override
    public List<ApprovalConfigInfo> selectConfigList(UserContext ctx, String product_code, String approval_context) throws Exception {
        //checkPermissionByOwner(product_code);
        Example example = new Example(ApprovalConfigInfo.class);
        Example.Criteria criteria = example.createCriteria();
        //动态增加数据权限控制
        zdhPermissionService.dynamicPermissionByProduct(ctx, criteria);

        if(!StringUtils.isEmpty(product_code)){
            criteria.andEqualTo("product_code", product_code);
        }

        if(!StringUtils.isEmpty(approval_context)){
            criteria.orLike("code", getLikeCondition(approval_context));
            criteria.orLike("code_name", getLikeCondition(approval_context));
            criteria.orLike("id", getLikeCondition(approval_context));
        }
        List<ApprovalConfigInfo> approvalConfigInfos = approvalConfigMapper.selectByExample(example);
        zdhPermissionService.dynamicAuth(ctx, approvalConfigInfos);

        return approvalConfigInfos;
    }

    @Override
    public ApprovalConfigInfo selectConfigById(UserContext ctx, String id) throws Exception {
        ApprovalConfigInfo approvalConfigInfo = approvalConfigMapper.selectByPrimaryKey(id);
        zdhPermissionService.checkAttrPermissionByProduct(ctx, approvalConfigInfo.getProduct_code(), Const.ATTR_ACTIONS_SELECT);
        return approvalConfigInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void addConfig(UserContext ctx, ApprovalConfigInfo approvalConfigInfo) throws Exception {
        List<ApprovalConfigInfo> approvalConfigInfos = approvalConfigMapper.select(approvalConfigInfo);
        if(approvalConfigInfos != null && approvalConfigInfos.size() > 0){
            throw new Exception("审批节点以存在");
        }
        approvalConfigInfo.setEmployee_id(ctx.getOwner());
        approvalConfigInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));

        zdhPermissionService.checkAttrPermissionByProduct(ctx, approvalConfigInfo.getProduct_code(), Const.ATTR_ACTIONS_ADD);

        approvalConfigMapper.insertSelective(approvalConfigInfo);
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void updateConfig(UserContext ctx, ApprovalConfigInfo approvalConfigInfo) throws Exception {
        ApprovalConfigInfo oldApprovalConfigInfo = approvalConfigMapper.selectByPrimaryKey(approvalConfigInfo.getId());

        zdhPermissionService.checkAttrPermissionByProduct(ctx, approvalConfigInfo.getProduct_code(), Const.ATTR_ACTIONS_EDIT);
        zdhPermissionService.checkAttrPermissionByProduct(ctx, oldApprovalConfigInfo.getProduct_code(), Const.ATTR_ACTIONS_EDIT);

        approvalConfigInfo.setEmployee_id(ctx.getOwner());
        approvalConfigInfo.setCreate_time(oldApprovalConfigInfo.getCreate_time());
        approvalConfigMapper.updateByPrimaryKeySelective(approvalConfigInfo);
    }

    @Override
    public List<ApprovalAuditorInfo> selectAuditorList(String approval_context, String auditor_id) throws Exception {
        if(!StringUtils.isEmpty(approval_context)){
            approval_context = getLikeCondition(approval_context);
        }
        return approvalAuditorMapper.selectByContext(approval_context, auditor_id);
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void addAuditor(UserContext ctx, ApprovalAuditorInfo approvalAuditorInfo) throws Exception {
        zdhPermissionService.checkAttrPermissionByProduct(ctx, approvalAuditorInfo.getProduct_code(), Const.ATTR_ACTIONS_ADD);

        List<ApprovalAuditorInfo> approvalAuditorInfos = approvalAuditorMapper.select(approvalAuditorInfo);
        if(approvalAuditorInfos != null && approvalAuditorInfos.size() > 0){
            throw new Exception("审批节点以存在");
        }
        approvalAuditorInfo.setId(SnowflakeIdWorker.getInstance().nextId() + "");
        approvalAuditorInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
        approvalAuditorMapper.insertSelective(approvalAuditorInfo);
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void deleteAuditors(UserContext ctx, String[] ids) throws Exception {
        zdhPermissionService.checkAttrPermissionByIds(ctx, approvalAuditorMapper, approvalAuditorMapper.getTable(), ids, Const.ATTR_ACTIONS_DEL);
        approvalAuditorMapper.deleteByPrimaryKeys(ids);
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void updateAuditor(UserContext ctx, ApprovalAuditorInfo approvalAuditorInfo) throws Exception {
        ApprovalAuditorInfo old = approvalAuditorMapper.selectByPrimaryKey(approvalAuditorInfo.getId());

        zdhPermissionService.checkAttrPermissionByProduct(ctx, approvalAuditorInfo.getProduct_code(), Const.ATTR_ACTIONS_EDIT);
        zdhPermissionService.checkAttrPermissionByProduct(ctx, old.getProduct_code(), Const.ATTR_ACTIONS_EDIT);

        approvalAuditorInfo.setCreate_time(old.getCreate_time());
        approvalAuditorMapper.updateByPrimaryKeySelective(approvalAuditorInfo);
    }

    @Override
    public ApprovalAuditorInfo selectAuditorById(UserContext ctx, String id) throws Exception {
        ApprovalAuditorInfo approvalAuditorInfo = approvalAuditorMapper.selectById(id);
        zdhPermissionService.checkAttrPermissionByProduct(ctx, approvalAuditorInfo.getProduct_code(), Const.ATTR_ACTIONS_SELECT);
        return approvalAuditorInfo;
    }

    @Override
    public PageResult<List<ApprovalAuditorFlowInfo>> selectAuditorFlowList(UserContext ctx, String flow_context, int limit, int offset, String product_code) throws Exception {
        Example example = new Example(ApprovalAuditorFlowInfo.class);
        Example.Criteria criteria = example.createCriteria();

        zdhPermissionService.dynamicPermissionByProductAndDimGroup(ctx, criteria);

        if(!StringUtils.isEmpty(product_code)){
            criteria.andEqualTo("product_code", product_code);
        }

        if(!StringUtils.isEmpty(flow_context)){
            flow_context = getLikeCondition(flow_context);
            criteria.andLike("flow_context", flow_context);
        }

        example.setOrderByClause("id desc");
        RowBounds rowBounds = new RowBounds(offset, limit);
        int total = approvalAuditorFlowMapper.selectCountByExample(example);

        List<ApprovalAuditorFlowInfo> approvalAuditorFlowInfos = approvalAuditorFlowMapper.selectByExampleAndRowBounds(example, rowBounds);

        PageResult<List<ApprovalAuditorFlowInfo>> pageResult = new PageResult<>();
        pageResult.setTotal(total);
        pageResult.setRows(approvalAuditorFlowInfos);

        return pageResult;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void addAuditorFlow(UserContext ctx, ApprovalAuditorFlowInfo approvalAuditorFlowInfo) throws Exception {
        zdhPermissionService.checkAttrPermissionByProduct(ctx, approvalAuditorFlowInfo.getProduct_code(), Const.ATTR_ACTIONS_ADD);

        List<ApprovalAuditorFlowInfo> approvalAuditorFlowInfos = approvalAuditorFlowMapper.select(approvalAuditorFlowInfo);
        if(approvalAuditorFlowInfos != null && approvalAuditorFlowInfos.size() > 0){
            throw new Exception("审批节点以存在");
        }
        approvalAuditorFlowInfo.setOwner(ctx.getOwner());
        approvalAuditorFlowInfo.setIs_delete(Const.NOT_DELETE);
        approvalAuditorFlowInfo.setId(SnowflakeIdWorker.getInstance().nextId() + "");
        approvalAuditorFlowInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
        approvalAuditorFlowInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        approvalAuditorFlowMapper.insertSelective(approvalAuditorFlowInfo);
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void deleteAuditorFlows(UserContext ctx, String[] ids) throws Exception {
        zdhPermissionService.checkAttrPermissionByIds(ctx, approvalAuditorFlowMapper, approvalAuditorFlowMapper.getTable(), ids, Const.ATTR_ACTIONS_DEL);
        approvalAuditorFlowMapper.deleteLogicByIds("approval_auditor_flow_info", ids, new Timestamp(System.currentTimeMillis()));
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void updateAuditorFlow(UserContext ctx, ApprovalAuditorFlowInfo approvalAuditorFlowInfo) throws Exception {
        ApprovalAuditorFlowInfo old = approvalAuditorFlowMapper.selectByPrimaryKey(approvalAuditorFlowInfo.getId());

        zdhPermissionService.checkAttrPermissionByProduct(ctx, approvalAuditorFlowInfo.getProduct_code(), Const.ATTR_ACTIONS_EDIT);
        zdhPermissionService.checkAttrPermissionByProduct(ctx, old.getProduct_code(), Const.ATTR_ACTIONS_EDIT);

        approvalAuditorFlowInfo.setCreate_time(old.getCreate_time());
        approvalAuditorFlowInfo.setOwner(old.getOwner());
        approvalAuditorFlowInfo.setIs_delete(Const.NOT_DELETE);
        approvalAuditorFlowInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        approvalAuditorFlowMapper.updateByPrimaryKeySelective(approvalAuditorFlowInfo);
    }

    @Override
    public ApprovalAuditorFlowInfo selectAuditorFlowById(UserContext ctx, String id) throws Exception {
        ApprovalAuditorFlowInfo approvalAuditorFlowInfo = approvalAuditorFlowMapper.selectByPrimaryKey(id);
        zdhPermissionService.checkAttrPermissionByProduct(ctx, approvalAuditorFlowInfo.getProduct_code(), Const.ATTR_ACTIONS_SELECT);
        return approvalAuditorFlowInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void addEvent(UserContext ctx, ApprovalEventInfo approvalEventInfo) throws Exception {
        zdhPermissionService.checkAttrPermissionByProduct(ctx, approvalEventInfo.getProduct_code(), Const.ATTR_ACTIONS_ADD);

        List<ApprovalEventInfo> approvalEventInfos = approvalEventMapper.select(approvalEventInfo);
        if(approvalEventInfos != null && approvalEventInfos.size() > 0){
            throw new Exception("审批事件已存在");
        }
        approvalEventInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
        approvalEventInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        approvalEventMapper.insertSelective(approvalEventInfo);
    }

    @Override
    public ApprovalEventInfo selectEventById(UserContext ctx, String id) throws Exception {
        ApprovalEventInfo approvalEventInfo = approvalEventMapper.selectById(id);
        zdhPermissionService.checkAttrPermissionByProduct(ctx, approvalEventInfo.getProduct_code(), Const.ATTR_ACTIONS_SELECT);
        return approvalEventInfo;
    }

    @Override
    public List<ApprovalEventInfo> selectEventList(UserContext ctx, String product_code, String event_context) throws Exception {
        List<String> product_codes = zdhPermissionService.get_dim_permission(ctx.getProductCode(), ctx.getOwner(), ctx.getUserGroup()).getDim_products();
        //checkPermissionByOwner(product_code);
        if(!StringUtils.isEmpty(event_context)){
            event_context = getLikeCondition(event_context);
        }
        List<ApprovalEventInfo> approvalEventInfos = approvalEventMapper.selectByContext(event_context, product_codes);
        zdhPermissionService.dynamicAuth(ctx, approvalEventInfos);

        return approvalEventInfos;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void updateEvent(UserContext ctx, ApprovalEventInfo approvalEventInfo) throws Exception {
        ApprovalEventInfo old = approvalEventMapper.selectByPrimaryKey(approvalEventInfo.getId());

        zdhPermissionService.checkAttrPermissionByProduct(ctx, approvalEventInfo.getProduct_code(), Const.ATTR_ACTIONS_EDIT);
        zdhPermissionService.checkAttrPermissionByProduct(ctx, old.getProduct_code(), Const.ATTR_ACTIONS_EDIT);

        approvalEventInfo.setCreate_time(old.getCreate_time());
        approvalEventInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        approvalEventMapper.updateByPrimaryKeySelective(approvalEventInfo);
    }
}
