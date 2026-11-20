package com.zyc.zdh.service.impl;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.ApprovalAuditorFlowMapper;
import com.zyc.zdh.dao.primary.ApprovalAuditorMapper;
import com.zyc.zdh.dao.primary.ApprovalConfigMapper;
import com.zyc.zdh.dao.primary.ApprovalEventMapper;
import com.zyc.zdh.entity.ApprovalAuditorFlowInfo;
import com.zyc.zdh.entity.ApprovalAuditorInfo;
import com.zyc.zdh.entity.ApprovalConfigInfo;
import com.zyc.zdh.entity.ApprovalEventInfo;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.UserAndGroupPermissionDimensionValueInfo;
import com.zyc.zdh.job.SnowflakeIdWorker;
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
import java.util.Map;

/**
 * 审批流业务服务实现
 */
@Service
public class ZdhApprovalServiceImpl implements ZdhApprovalService {

    /** 数据权限过滤:无权限时用于占位过滤的值(不存在的维度值,保证查询结果为空) */
    private static final String PERM_FILTER_NONE = "-1";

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

        dynamicPermissionByProductAndFilterProduct(ctx, criteria, product_code);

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
        checkAttrPermissionByProduct(ctx, approvalConfigInfo.getProduct_code(), Const.ATTR_ACTIONS_SELECT);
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

        checkAttrPermissionByProduct(ctx, approvalConfigInfo.getProduct_code(), Const.ATTR_ACTIONS_ADD);

        approvalConfigMapper.insertSelective(approvalConfigInfo);
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void updateConfig(UserContext ctx, ApprovalConfigInfo approvalConfigInfo) throws Exception {
        ApprovalConfigInfo oldApprovalConfigInfo = approvalConfigMapper.selectByPrimaryKey(approvalConfigInfo.getId());

        checkAttrPermissionByProduct(ctx, approvalConfigInfo.getProduct_code(), Const.ATTR_ACTIONS_EDIT);
        checkAttrPermissionByProduct(ctx, oldApprovalConfigInfo.getProduct_code(), Const.ATTR_ACTIONS_EDIT);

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
        checkAttrPermissionByProduct(ctx, approvalAuditorInfo.getProduct_code(), Const.ATTR_ACTIONS_ADD);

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

        checkAttrPermissionByProduct(ctx, approvalAuditorInfo.getProduct_code(), Const.ATTR_ACTIONS_EDIT);
        checkAttrPermissionByProduct(ctx, old.getProduct_code(), Const.ATTR_ACTIONS_EDIT);

        approvalAuditorInfo.setCreate_time(old.getCreate_time());
        approvalAuditorMapper.updateByPrimaryKeySelective(approvalAuditorInfo);
    }

    @Override
    public ApprovalAuditorInfo selectAuditorById(UserContext ctx, String id) throws Exception {
        ApprovalAuditorInfo approvalAuditorInfo = approvalAuditorMapper.selectById(id);
        checkAttrPermissionByProduct(ctx, approvalAuditorInfo.getProduct_code(), Const.ATTR_ACTIONS_SELECT);
        return approvalAuditorInfo;
    }

    @Override
    public PageResult<List<ApprovalAuditorFlowInfo>> selectAuditorFlowList(UserContext ctx, String flow_context, int limit, int offset, String product_code) throws Exception {
        Example example = new Example(ApprovalAuditorFlowInfo.class);
        Example.Criteria criteria = example.createCriteria();

        dynamicPermissionByProductAndFilterProduct(ctx, criteria, product_code);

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
        checkPermissionByProduct(ctx, approvalAuditorFlowInfo.getProduct_code());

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

        checkAttrPermissionByProduct(ctx, approvalAuditorFlowInfo.getProduct_code(), Const.ATTR_ACTIONS_EDIT);
        checkAttrPermissionByProduct(ctx, old.getProduct_code(), Const.ATTR_ACTIONS_EDIT);

        approvalAuditorFlowInfo.setCreate_time(old.getCreate_time());
        approvalAuditorFlowInfo.setOwner(old.getOwner());
        approvalAuditorFlowInfo.setIs_delete(Const.NOT_DELETE);
        approvalAuditorFlowInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        approvalAuditorFlowMapper.updateByPrimaryKeySelective(approvalAuditorFlowInfo);
    }

    @Override
    public ApprovalAuditorFlowInfo selectAuditorFlowById(UserContext ctx, String id) throws Exception {
        ApprovalAuditorFlowInfo approvalAuditorFlowInfo = approvalAuditorFlowMapper.selectByPrimaryKey(id);
        checkAttrPermissionByProduct(ctx, approvalAuditorFlowInfo.getProduct_code(), Const.ATTR_ACTIONS_SELECT);
        return approvalAuditorFlowInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void addEvent(UserContext ctx, ApprovalEventInfo approvalEventInfo) throws Exception {
        checkAttrPermissionByProduct(ctx, approvalEventInfo.getProduct_code(), Const.ATTR_ACTIONS_ADD);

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
        checkAttrPermissionByProduct(ctx, approvalEventInfo.getProduct_code(), Const.ATTR_ACTIONS_SELECT);
        return approvalEventInfo;
    }

    @Override
    public List<ApprovalEventInfo> selectEventList(UserContext ctx, String product_code, String event_context) throws Exception {
        List<String> product_codes = getPermissionByProduct(ctx);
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

        checkAttrPermissionByProduct(ctx, approvalEventInfo.getProduct_code(), Const.ATTR_ACTIONS_EDIT);
        checkAttrPermissionByProduct(ctx, old.getProduct_code(), Const.ATTR_ACTIONS_EDIT);

        approvalEventInfo.setCreate_time(old.getCreate_time());
        approvalEventInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        approvalEventMapper.updateByPrimaryKeySelective(approvalEventInfo);
    }

    /**
     * 查询用户及用户组绑定的产品code集合
     * @param ctx 用户上下文
     * @return
     */
    private List<String> getPermissionByProduct(UserContext ctx) throws Exception {
        //根据账号,查询归属产品
        UserAndGroupPermissionDimensionValueInfo dim_permission = zdhPermissionService.get_dim_permission(
                ctx.getProductCode(), ctx.getOwner(), ctx.getUserGroup());

        List<String> dim_products = dim_permission.getDim_products();
        if(dim_products != null && dim_products.size() == 0){
            dim_products.add(PERM_FILTER_NONE);
        }
        return dim_products;
    }

    /**
     * 通过归属产品控制数据权限(查询条件过滤)
     * @param ctx 用户上下文
     * @param criteria 查询条件
     * @param product_code 产品code
     */
    private void dynamicPermissionByProductAndFilterProduct(UserContext ctx, Example.Criteria criteria, String product_code) throws Exception {
        //根据账号,查询归属产品
        UserAndGroupPermissionDimensionValueInfo dim_permission = zdhPermissionService.get_dim_permission(
                ctx.getProductCode(), ctx.getOwner(), ctx.getUserGroup());

        List<String> dim_products = dim_permission.getDim_products();
        if(dim_products != null && dim_products.size() == 0){
            dim_products.add(PERM_FILTER_NONE);
        }

        criteria.andIn("product_code", dim_products);

        if(!StringUtils.isEmpty(product_code)){
            criteria.andEqualTo("product_code", product_code);
        }
    }

    /**
     * 通过指定产品校验是否有对应(增,删,改,查)权限
     * @param ctx 用户上下文
     * @param product_code 产品code
     * @param actions 权限动作
     */
    private void checkAttrPermissionByProduct(UserContext ctx, String product_code, String[] actions) throws Exception {
        if(StringUtils.isEmpty(product_code)){
            throw new Exception("产品code为空");
        }
        Map<String, List<String>> dims = zdhPermissionService.dynamicPermissionByProductAndGroup(ctx);
        if(!dims.get("product_codes").contains(product_code)){
            throw new Exception("无产品权限,产品code: " + product_code);
        }

        //检查是否有维度对应自定义权限(增,删,改,审批等)
        Map<String, Map<String, String>> dim_product_attrs = zdhPermissionService.get_dim_value_attr_by_user_account(
                ctx.getProductCode(), ctx.getOwner(), ctx.getUserGroup(), "dim_product");
        for (String action : actions){
            if(action.equalsIgnoreCase(Const.ATTR_ACTION_SELECT)){
                continue;
            }
            if(!dim_product_attrs.containsKey(product_code)){
                throw new Exception("无归属产品权限,归属产品code: " + product_code);
            }
            if(!dim_product_attrs.get(product_code).containsKey(action) || !dim_product_attrs.get(product_code).get(action).equalsIgnoreCase("true")){
                throw new Exception("归属产品code: " + product_code + ", 无" + action + "权限");
            }
        }
    }

    /**
     * 通过产品校验权限
     * @param ctx 用户上下文
     * @param product_code 产品code
     */
    private void checkPermissionByProduct(UserContext ctx, String product_code) throws Exception {
        if(StringUtils.isEmpty(product_code)){
            throw new Exception("产品code为空");
        }
        Map<String, List<String>> dims = zdhPermissionService.dynamicPermissionByProductAndGroup(ctx);
        if(!dims.get("product_codes").contains(product_code)){
            throw new Exception("无产品权限,产品code: " + product_code);
        }
    }

    /**
     * 模糊查询条件, 返回 %condition% 格式
     */
    private String getLikeCondition(String condition) {
        if (StringUtils.isEmpty(condition)) {
            return condition;
        }
        return "%" + condition + "%";
    }
}
