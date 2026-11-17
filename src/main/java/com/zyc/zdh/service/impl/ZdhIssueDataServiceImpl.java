package com.zyc.zdh.service.impl;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.ApplyMapper;
import com.zyc.zdh.dao.primary.ApprovalEventMapper;
import com.zyc.zdh.dao.primary.IssueDataMapper;
import com.zyc.zdh.dao.primary.ResourceTreeMapper;
import com.zyc.zdh.entity.ApplyAlarmInfo;
import com.zyc.zdh.entity.ApplyInfo;
import com.zyc.zdh.entity.ApplyIssueInfo;
import com.zyc.zdh.entity.ApprovalEventInfo;
import com.zyc.zdh.entity.IssueDataInfo;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ResourceTreeInfo;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.job.EmailJob;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.service.JemailService;
import com.zyc.zdh.service.ProcessFlowService;
import com.zyc.zdh.service.ZdhIssueDataService;
import com.zyc.zdh.service.ZdhPermissionService;
import com.zyc.zdh.util.Const;
import com.zyc.zdh.util.LogUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * 数据仓库发布/申请业务服务实现
 */
@Service
public class ZdhIssueDataServiceImpl implements ZdhIssueDataService {

    @Autowired
    private IssueDataMapper issueDataMapper;
    @Autowired
    private ApplyMapper applyMapper;
    @Autowired
    private JemailService jemailService;
    @Autowired
    private ResourceTreeMapper resourceTreeMapper;
    @Autowired
    private ApprovalEventMapper approvalEventMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;
    @Autowired
    private ProcessFlowService processFlowService;

    @Override
    public IssueDataInfo dataWareHouseDetail(UserContext ctx, String id) throws Exception {
        IssueDataInfo idi = issueDataMapper.selectById(id);
        checkAttrPermissionByProduct(ctx, idi.getProduct_code(), Const.ATTR_ACTIONS_SELECT);
        return idi;
    }

    @Override
    public List<IssueDataInfo> dataWareHouseList2(UserContext ctx, String issue_context, String product_code) throws Exception {
        if (!StringUtils.isEmpty(issue_context)) {
            issue_context = getLikeCondition(issue_context);
        }
        Map<String, List<String>> dimMap = zdhPermissionService.dynamicPermissionByProductAndGroup(ctx);
        List<IssueDataInfo> list = issueDataMapper.selectByParams(issue_context, new String[]{}, product_code, dimMap.get("product_codes"));
        zdhPermissionService.dynamicAuth(ctx, list);
        return list;
    }

    @Override
    public List<IssueDataInfo> dataWareHouseList3(UserContext ctx, String issue_context, String product_code) throws Exception {
        if (!StringUtils.isEmpty(issue_context)) {
            issue_context = getLikeCondition(issue_context);
        }
        Map<String, List<String>> dimMap = zdhPermissionService.dynamicPermissionByProductAndGroup(ctx);
        List<IssueDataInfo> list = issueDataMapper.selectByOwner(issue_context, null, product_code, dimMap.get("product_codes"), dimMap.get("dim_groups"));
        zdhPermissionService.dynamicAuth(ctx, list);
        return list;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void dataWareHouseDel(UserContext ctx, String id) throws Exception {
        zdhPermissionService.checkAttrPermissionByIds(ctx, issueDataMapper, issueDataMapper.getTable(), new String[]{id}, Const.ATTR_ACTIONS_DEL);
        issueDataMapper.deleteByPrimaryKey(id);
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public String issueDataAdd(UserContext ctx, IssueDataInfo issueDataInfo) throws Exception {
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, issueDataInfo.getProduct_code(), issueDataInfo.getDim_group(), Const.ATTR_ACTIONS_ADD);

        String owner = ctx.getOwner();
        String issue_id = SnowflakeIdWorker.getInstance().nextId() + "";
        issueDataInfo.setId(issue_id);
        issueDataInfo.setOwner(owner);
        issueDataInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
        issueDataInfo.setStatus(Const.STATUS_NOT_PUB);
        if (!issueDataInfo.getData_source_type_input().equalsIgnoreCase("jdbc") && !StringUtils.isEmpty(issueDataInfo.getData_sources_file_name_input())) {
            issueDataInfo.setData_sources_table_name_input(issueDataInfo.getData_sources_file_name_input());
            issueDataInfo.setData_sources_table_columns(issueDataInfo.getData_sources_file_columns());
        }

        issueDataMapper.insertSelective(issueDataInfo);
        //根据资源信息获取审批流

        Example example = new Example(ResourceTreeInfo.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("product_code", issueDataInfo.getProduct_code());
        criteria.andEqualTo("url", "issue_data_add");
        List<ResourceTreeInfo> resourceTreeInfos = resourceTreeMapper.selectByExample(example);
        if (resourceTreeInfos.size() != 1) {
            throw new Exception("无法找到对应事件配置,请检查权限管理-菜单配置是否正常");
        }

        //执行审批流程
        String event_code = resourceTreeInfos.get(0).getEvent_code();
        if (StringUtils.isEmpty(event_code)) {
            throw new Exception("无法找到对应事件配置,请检查权限管理-菜单配置是否包含事件信息");
        }
        //获取事件配置,校验是否跳过
        Example example1 = new Example(ApprovalEventInfo.class);
        Example.Criteria criteria1 = example1.createCriteria();
        criteria1.andEqualTo("event_code", event_code);
        List<ApprovalEventInfo> approvalEventInfos = approvalEventMapper.selectByExample(example1);
        if (approvalEventInfos != null && approvalEventInfos.size() > 0) {
            if (Arrays.asList(approvalEventInfos.get(0).getSkip_account().split(",")).contains(ctx.getOwner())) {
                //跳过审批
                issueDataInfo.setStatus(Const.STATUS_PUB);
                issueDataMapper.updateByPrimaryKeySelective(issueDataInfo);
                return "新增成功,且跳过审批";
            }
        }
        processFlowService.createProcess(ctx.getOwner(), ctx.getUserGroup(), issueDataInfo.getProduct_code(), event_code, "发布数据-" + issueDataInfo.getIssue_context(), issue_id, "");

        return "新增成功,等待审批";
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void issueDataUpdate(UserContext ctx, IssueDataInfo issueDataInfo) throws Exception {
        IssueDataInfo idi = issueDataMapper.selectByPrimaryKey(issueDataInfo);

        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, issueDataInfo.getProduct_code(), issueDataInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, idi.getProduct_code(), idi.getDim_group(), Const.ATTR_ACTIONS_EDIT);

        String owner = ctx.getOwner();
        issueDataInfo.setOwner(owner);
        issueDataInfo.setStatus(Const.STATUS_PUB);
        if (!issueDataInfo.getData_source_type_input().equalsIgnoreCase("jdbc") && !StringUtils.isEmpty(issueDataInfo.getData_sources_file_name_input())) {
            issueDataInfo.setData_sources_table_name_input(issueDataInfo.getData_sources_file_name_input());
            issueDataInfo.setData_sources_table_columns(issueDataInfo.getData_sources_file_columns());
        }

        IssueDataInfo issueDataInfo2 = issueDataMapper.selectById(issueDataInfo.getId());
        issueDataMapper.updateByPrimaryKeySelective(issueDataInfo);
        String line = Const.LINE_SEPARATOR;
        String change_message = "";
        if (!idi.getIssue_context().equalsIgnoreCase(issueDataInfo.getIssue_context())) {
            change_message = change_message + line + "数据源描述发生变动: 由\"" + idi.getIssue_context() + "\" 变更为\"" + issueDataInfo.getIssue_context() + "\"";
        }
        if (!idi.getData_sources_table_name_input().equalsIgnoreCase(issueDataInfo.getData_sources_table_name_input())) {
            change_message = change_message + line + "数据源表名发生变动: 由\"" + idi.getData_sources_table_name_input() + "\" 变更为\"" + issueDataInfo.getData_sources_table_name_input() + "\"";
        }
        if (!idi.getData_sources_file_name_input().equalsIgnoreCase(issueDataInfo.getData_sources_file_name_input())) {
            change_message = change_message + line + "数据源文件名发生变动: 由\"" + idi.getData_sources_file_name_input() + "\" 变更为\"" + issueDataInfo.getData_sources_file_name_input() + "\"";
        }
        if (!idi.getColumn_datas().equalsIgnoreCase(issueDataInfo.getColumn_datas())) {
            change_message = change_message + line + "数据源字段结构发生变动: 由\"" + idi.getColumn_datas() + "\" 变更为\"" + issueDataInfo.getColumn_datas() + "\"";
        }

        if (!change_message.equalsIgnoreCase("")) {
            // 查找下游用户,发送更新邮件
            send_email_downstream(issueDataInfo2, change_message);
        }
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void issueDataDelete(UserContext ctx, String[] ids) throws Exception {
        zdhPermissionService.checkAttrPermissionByIds(ctx, issueDataMapper, issueDataMapper.getTable(), ids, Const.ATTR_ACTIONS_DEL);
        issueDataMapper.deleteBatchByIds(ids);
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public ReturnInfo dataApplyAdd(UserContext ctx, String product_code, String dim_group, String issue_id) throws Exception {
        //根据发布id,获取数据信息,找到对应的管理者
        IssueDataInfo issueDataInfo = issueDataMapper.selectById(issue_id);
        String owner = issueDataInfo.getOwner();

        checkProductCode(product_code);
        checkParam(dim_group, "归属组");

        String current_owner = ctx.getOwner();

        if (product_code.equalsIgnoreCase(issueDataInfo.getProduct_code()) && dim_group.equalsIgnoreCase(issueDataInfo.getDim_group())) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "当前数据不用申请,即可使用", null);
        }

        if (!issueDataInfo.getProduct_code().equalsIgnoreCase(product_code)) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "申请数据产品code必须和发布数据一致", null);
        }

        checkPermissionByProductAndDimGroup(ctx, product_code, dim_group);

        //判断是否已经申请过
        Example example1 = new Example(ApplyInfo.class);
        Example.Criteria criteria1 = example1.createCriteria();
        criteria1.andEqualTo("product_code", product_code);
        criteria1.andEqualTo("dim_group", dim_group);
        criteria1.andEqualTo("issue_id", issue_id);
        criteria1.andIn("status", Arrays.asList(new String[]{Const.APPLY_STATUS_INIT, Const.APPLY_STATUS_SUCCESS}));
        List<ApplyInfo> applyInfos = applyMapper.selectByExample(example1);
        if (applyInfos != null && applyInfos.size() > 0) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "当前数据已申请完成/正在申请中,不可重复申请", null);
        }

        String id = SnowflakeIdWorker.getInstance().nextId() + "";
        //数据审批信息创建
        ApplyInfo applyInfo = new ApplyInfo();
        applyInfo.setProduct_code(issueDataInfo.getProduct_code());
        applyInfo.setDim_group(dim_group);
        applyInfo.setId(id);
        applyInfo.setIssue_id(issue_id);
        applyInfo.setApprove_id(owner);
        applyInfo.setApply_context(issueDataInfo.getData_sources_table_name_input());
        applyInfo.setOwner(current_owner);
        applyInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
        applyInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        applyInfo.setStatus(Const.APPLY_STATUS_INIT);

        applyMapper.insertSelective(applyInfo);

        //根据资源信息获取审批流
        Example example = new Example(ResourceTreeInfo.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("product_code", product_code);
        criteria.andEqualTo("url", "data_apply_add");
        List<ResourceTreeInfo> resourceTreeInfos = resourceTreeMapper.selectByExample(example);
        if (resourceTreeInfos.size() != 1) {
            throw new Exception("无法找到对应事件配置,请检查权限管理-菜单配置是否正常");
        }

        //执行审批流程
        String event_code = resourceTreeInfos.get(0).getEvent_code();
        if (StringUtils.isEmpty(event_code)) {
            throw new Exception("无法找到对应事件配置,请检查权限管理-菜单配置是否包含事件信息");
        }

        //获取事件配置,校验是否跳过
        Example example2 = new Example(ApprovalEventInfo.class);
        Example.Criteria criteria2 = example2.createCriteria();
        criteria2.andEqualTo("event_code", event_code);
        List<ApprovalEventInfo> approvalEventInfos = approvalEventMapper.selectByExample(example2);
        if (approvalEventInfos != null && approvalEventInfos.size() > 0) {
            if (Arrays.asList(approvalEventInfos.get(0).getSkip_account().split(",")).contains(ctx.getOwner())) {
                //跳过审批
                applyInfo.setStatus(Const.APPLY_STATUS_SUCCESS);
                applyMapper.updateByPrimaryKeySelective(applyInfo);
                return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "申请成功,且跳过审批", null);
            }
        }

        processFlowService.createProcess(ctx.getOwner(), ctx.getUserGroup(), product_code, event_code, "申请数据-" + applyInfo.getApply_context(), applyInfo.getId(), "");

        //EmailJob会自动加载通知信息
        return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "申请已发起", null);
    }

    @Override
    public List<ApplyInfo> dataApplyList(UserContext ctx, String product_code, String apply_context) throws Exception {
        if (!StringUtils.isEmpty(apply_context)) {
            apply_context = getLikeCondition(apply_context);
        }

        Map<String, List<String>> dimMap = zdhPermissionService.dynamicPermissionByProductAndGroup(ctx);

        return applyMapper.selectByParams(apply_context, null, null, null, product_code, dimMap.get("product_codes"));
    }

    @Override
    public List<ApplyIssueInfo> dataApplyList2(UserContext ctx, String apply_context, String product_code, String dim_group) throws Exception {
        if (!StringUtils.isEmpty(apply_context)) {
            apply_context = getLikeCondition(apply_context);
        }

        Map<String, List<String>> dimMap = zdhPermissionService.dynamicPermissionByProductAndGroup(ctx);
        return applyMapper.selectByParams3(apply_context, "1", null, null, product_code, dim_group, dimMap.get("product_codes"), dimMap.get("dim_groups"));
    }

    @Override
    public ApplyIssueInfo dataApplyList3(UserContext ctx, String id) throws Exception {
        return applyMapper.selectByParams4(id, "1", null, ctx.getOwner());
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void dataApplyCancel(UserContext ctx, String id) throws Exception {
        applyMapper.updateStatus(id, Const.STATUS_RECALL);
    }

    @Override
    public List<ApplyInfo> dataApproveList(UserContext ctx, String apply_context) throws Exception {
        if (!StringUtils.isEmpty(apply_context)) {
            apply_context = getLikeCondition(apply_context);
        }
        return applyMapper.selectByParams2(apply_context, ctx.getOwner(), null);
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void dataApprove(UserContext ctx, String id, String status) throws Exception {
        applyMapper.updateStatus(id, status);
        EmailJob.apply_notice();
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

    /**
     * 检查产品code是否为空,为空直接抛出异常
     */
    private boolean checkProductCode(String product_code) throws Exception {
        if (StringUtils.isEmpty(product_code)) {
            throw new Exception("产品code参数不可为空");
        }
        return true;
    }

    /**
     * 检查参数是否为空,为空直接抛出异常
     */
    private boolean checkParam(String param, String name) throws Exception {
        if (StringUtils.isEmpty(param)) {
            throw new Exception(name + "参数不可为空");
        }
        return true;
    }

    /**
     * 通过指定产品和用户组校验是否有对应权限
     */
    private void checkPermissionByProductAndDimGroup(UserContext ctx, String product_code, String dim_group) throws Exception {
        if (StringUtils.isEmpty(product_code)) {
            throw new Exception("产品code为空");
        }
        if (StringUtils.isEmpty(dim_group)) {
            throw new Exception("维度-归属组为空");
        }
        Map<String, List<String>> dims = zdhPermissionService.dynamicPermissionByProductAndGroup(ctx);
        if (!dims.get("product_codes").contains(product_code)) {
            throw new Exception("无产品权限,产品code: " + product_code);
        }
        if (!dims.get("dim_groups").contains(dim_group)) {
            throw new Exception("无归属组权限,归属组code: " + dim_group);
        }
    }

    /**
     * 通过指定产品校验是否有对应(增,删,改,查)权限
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
     * 查找下游申请用户,异步发送上游数据源变动通知邮件
     */
    private void send_email_downstream(IssueDataInfo issueDataInfo, String message) {

        new Thread(new Runnable() {
            @Override
            public void run() {

                try {
                    List<ApplyAlarmInfo> applyAlarmInfos = applyMapper.selectByIssueId(issueDataInfo.getId());

                    List<String> to = new ArrayList<>();
                    for (ApplyAlarmInfo applyAlarmInfo : applyAlarmInfos) {
                        if (!StringUtils.isEmpty(applyAlarmInfo.getEmail())) {
                            to.add(applyAlarmInfo.getEmail());
                        }
                    }
                    if (to.size() < 1) {
                        return;
                    }
                    String line = Const.LINE_SEPARATOR;
                    String table = issueDataInfo.getData_sources_table_name_input();
                    String subject = "上游数据源变动";
                    String context = "你申请的上游数据源【" + table + "】发生变动,请及时检查和此数据源相关的任务;" + line + message;
                    jemailService.sendEmail(to.toArray(new String[applyAlarmInfos.size()]), subject, context);
                } catch (Exception e) {
                    LogUtil.error(this.getClass(), "发布源变动,发送下游通知异常", e);
                }

            }
        }).start();

    }
}
