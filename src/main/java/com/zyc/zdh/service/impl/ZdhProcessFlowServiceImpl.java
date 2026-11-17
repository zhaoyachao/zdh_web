package com.zyc.zdh.service.impl;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.ApplyMapper;
import com.zyc.zdh.dao.primary.IssueDataMapper;
import com.zyc.zdh.dao.primary.PermissionApplyMapper;
import com.zyc.zdh.entity.ApplyInfo;
import com.zyc.zdh.entity.IssueDataInfo;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.PermissionApplyInfo;
import com.zyc.zdh.entity.ProcessFlowInfo;
import com.zyc.zdh.service.ProcessFlowService;
import com.zyc.zdh.service.ZdhProcessFlowService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 审批流补充服务实现
 */
@Service
public class ZdhProcessFlowServiceImpl implements ZdhProcessFlowService {

    @Autowired
    private ProcessFlowService processFlowService;

    @Autowired
    private IssueDataMapper issueDataMapper;

    @Autowired
    private ApplyMapper applyMapper;

    @Autowired
    private PermissionApplyMapper permissionApplyMapper;

    @Override
    public List<ProcessFlowInfo> listByAuditor(UserContext ctx, String status, String context) throws Exception {
        return processFlowService.listByAuditor(status, ctx.getOwner(), context);
    }

    @Override
    public PageResult<List<ProcessFlowInfo>> listByAuditorByPage(UserContext ctx, String status, String context, int limit, int offset) throws Exception {
        return processFlowService.listByAuditorByPage(status, ctx.getOwner(), context, limit, offset);
    }

    @Override
    public List<ProcessFlowInfo> listByOwner(UserContext ctx, String context) throws Exception {
        return processFlowService.listByOwner(ctx.getOwner(), context);
    }

    @Override
    public PageResult<List<ProcessFlowInfo>> listByOwnerByPage(UserContext ctx, String context, int limit, int offset) throws Exception {
        return processFlowService.listByOwnerByPage(ctx.getOwner(), context, limit, offset);
    }

    @Override
    public List<ProcessFlowInfo> getProcessDetail(UserContext ctx, String flow_id) throws Exception {
        return processFlowService.getProcessDetail(flow_id, ctx.getOwner());
    }

    @Override
    public Map<String, Object> getEventDetail(String event_code, String event_id) throws Exception {
        Map<String, Object> result = new HashMap<>();
        switch (event_code) {
            case "data_pub":
                IssueDataInfo issueData = issueDataMapper.selectByPrimaryKey(event_id);
                if (issueData != null) {
                    result.put("issueData", issueData);
                }
                break;
            case "data_apply":
                ApplyInfo applyInfo = applyMapper.selectByPrimaryKey(event_id);
                if (applyInfo != null) {
                    result.put("applyInfo", applyInfo);
                    // 同时查询关联的数据发布信息
                    if (StringUtils.isNotEmpty(applyInfo.getIssue_id())) {
                        IssueDataInfo relIssue = issueDataMapper.selectByPrimaryKey(applyInfo.getIssue_id());
                        if (relIssue != null) {
                            result.put("issueData", relIssue);
                        }
                    }
                }
                break;
            case "permission_apply":
                PermissionApplyInfo permApply = permissionApplyMapper.selectByPrimaryKey(event_id);
                if (permApply != null) {
                    result.put("permApply", permApply);
                }
                break;
            default:
                break;
        }
        return result;
    }
}
