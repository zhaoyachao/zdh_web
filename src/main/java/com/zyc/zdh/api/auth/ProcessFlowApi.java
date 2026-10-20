package com.zyc.zdh.api.auth;

import com.zyc.zdh.annotation.AuthWhite;
import com.zyc.zdh.api.ApiAuth;
import com.zyc.zdh.dao.primary.BpmDefinitionMapper;
import com.zyc.zdh.dao.primary.PermissionMapper;
import com.zyc.zdh.dao.primary.ProcessFlowMapper;
import com.zyc.zdh.entity.*;
import com.zyc.zdh.service.BpmRuntimeService;
import com.zyc.zdh.service.ProcessFlowService;
import com.zyc.zdh.util.Const;
import com.zyc.zdh.util.JsonUtil;
import com.zyc.zdh.util.LogUtil;
import org.apache.commons.lang3.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * api审批流服务
 * 需要在header中有product_code, ak, request_time, sign 认证参数
 * 调用方需使用 application/x‑www‑form‑urlencoded 方式请求
 * @author zyc-admin
 * @date 2022年6月11日
 * @Description: api包下的服务 不需要通过shiro验证拦截，需要自定义的token验证, 通过此api 提供外部平台权限验证
 */
@Controller("processFlowApi")
@RequestMapping("auth/api")
public class ProcessFlowApi extends ApiAuth {

    @Autowired
    private PermissionMapper permissionMapper;
    @Autowired
    private BpmDefinitionMapper bpmDefinitionMapper;
    @Autowired
    private ProcessFlowMapper processFlowMapper;
    @Autowired
    private BpmRuntimeService bpmRuntimeService;
    @Autowired
    private ProcessFlowService processFlowService;


    /**
     * 测试流程审批回调
     * 外部系统调用审批流,可自实现回调接口
     * @param processFlowInfo
     * @param request
     * @return
     */
    @RequestMapping(value = "call_back_test", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo call_back_test(@RequestBody ProcessFlowInfo processFlowInfo, HttpServletRequest request) {
        try{
            System.out.println(JsonUtil.formatJsonString(request.getParameterMap()));
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "审批流回调成功", processFlowInfo);
        }catch (Exception e){
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "审批流回调失败", e.getMessage());
        }
    }

    /**
     * 创建审批流
     * @param product_code 产品code
     * @param user_account 用户账号
     * @param event_code  审批事件
     * @param event_context  审批事件内容
     * @param event_id  审批事件ID
     * @param param  参数 json格式字符串
     * @return
     */
    @RequestMapping(value = "create_process_by_user", method = RequestMethod.GET, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo create_process(String product_code, String user_account, String event_code, String event_context, String event_id, String param) {

        try{
            //校验账号是否有效
            PermissionUserInfo pui=new PermissionUserInfo();
            pui.setUser_account(user_account);
            pui.setProduct_code(product_code);
            pui=permissionMapper.selectOne(pui);
            if(pui == null){
                throw new Exception("user_account无效,请检查user_account是否正确,若无user_account可在权限管理->用户配置模块增加用户信息");
            }
            if(StringUtils.isEmpty(pui.getUser_group())){
                throw new Exception("无法找到用户对应的组信息,请检查权限管理->用户配置模块中,用户组信息是否未配置");
            }

            String flow_id = processFlowService.createProcessExternal(user_account,pui.getUser_group(),event_code, event_context, event_id, product_code, "");
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "创建审批流成功,返回审批流ID", flow_id);
        }catch (Exception e){
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "创建审批流失败", e.getMessage());
        }
    }


    /**
     * 创建审批流(指定审批流code)
     * @param product_code 产品code
     * @param user_account 用户账号
     * @param flow_code  审批流code
     * @param event_context  审批事件内容
     * @param event_id  审批事件ID
     * @param param  参数 json格式字符串
     * @return
     */
    @RequestMapping(value = "create_process_by_flowcode", method = RequestMethod.GET, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo create_process_by_flowcode(String product_code, String user_account, String flow_code,String event_context,String event_id,String param) {

        try{
            //检查flow_code 是否合法
            BpmDefinitionInfo deployedDefinitionByFlowCode = bpmRuntimeService.findDeployedDefinitionByFlowCode(flow_code, product_code);

            if(deployedDefinitionByFlowCode == null){
                throw new Exception("flow_code无效,请检查flow_code是否正确");
            }

            //校验账号是否有效
            PermissionUserInfo pui=new PermissionUserInfo();
            pui.setUser_account(user_account);
            pui.setProduct_code(product_code);
            pui=permissionMapper.selectOne(pui);
            if(pui == null){
                throw new Exception("user_account无效,请检查user_account是否正确,若无user_account可在权限管理->用户配置模块增加用户信息");
            }
            if(StringUtils.isEmpty(pui.getUser_group())){
                throw new Exception("无法找到用户对应的组信息,请检查权限管理->用户配置模块中,用户组信息是否未配置");
            }

            String flow_id = processFlowService.createProcessExternalByFlowCode(user_account,pui.getUser_group(),flow_code, event_context, event_id, product_code, param);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "创建审批流成功,返回审批流ID", flow_id);
        }catch (Exception e){
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "创建审批流失败", e.getMessage());
        }
    }


    /**
     * 获取审批流信息
     * @param product_code 产品code
     * @param user_account 用户账号
     * @param flow_id 审批流ID
     * @return
     */
    @RequestMapping(value = "process_detail_by_flow_id", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo process_detail_by_flow_id(String product_code, String user_account,String flow_id) {
        try {
            List<ProcessFlowInfo> pfis = processFlowService.getProcessDetail(flow_id, user_account);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "获取流程进度", pfis);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "获取流程进度", e);
        }

    }

    /**
     * 审批流-操作,审批,不通过,撤销
     * @param product_code 产品code
     * @param id 流程ID
     * @param status 状态 0:未审批,1:审批完成,2:不通过,3:撤销
     * @return
     */
    @RequestMapping(value = "process_approve", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo process_approve(String product_code, String id, String status, String action, String action_code, String comment) {
        try {
            // app端登录会话场景,校验当前用户为该流程当前节点的审批人,防止越权审批
            User sessionUser = (User) SecurityUtils.getSubject().getPrincipal();
            if(sessionUser != null && !StringUtils.isEmpty(sessionUser.getUserName())){
                ProcessFlowInfo approveInfo = processFlowMapper.selectByPrimaryKey(id);
                if(approveInfo == null){
                    return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "流程不存在", null);
                }
                boolean isAuditor = approveInfo.getAuditor_id() != null && Arrays.asList(approveInfo.getAuditor_id().split(",")).contains(sessionUser.getUserName());
                boolean isAgent = sessionUser.getUserName().equals(approveInfo.getAgent_user());
                if(!isAuditor && !isAgent){
                    return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "无权审批该流程", null);
                }
            }

            ProcessFlowInfo pfi1 = processFlowService.approveProcess(id, status, action, action_code, comment);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "审批", pfi1);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "审批失败", e);
        }
    }

    @RequestMapping(value = "process_approve_by_flowid_event", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo process_approve_by_flowid_event(String product_code, String flow_id, String event_code, String status, String comment) {
        try {
            ProcessFlowInfo pfi1 = processFlowService.approveProcessByFlowIdAndEvent(flow_id, event_code, status, comment);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "审批", pfi1);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "审批失败", e);
        }
    }

    /**
     * 审批流-撤销
     * @param product_code 产品code
     * @param id 流程ID
     * @param comment 意见
     * @return
     */
    @RequestMapping(value = "process_revoke", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo process_revoke(String product_code, String id, String comment) {
        try {

            processFlowService.revokeProcess(id, Const.STATUS_RECALL);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "审批", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "审批失败", e);
        }
    }

    /**
     * app端-获取我的审批列表
     * @param product_code 产品code
     * @param user_account 用户账号
     * @param list_type 列表类型 audit:待我审批(默认), owner:我发起的
     * @param status 状态(0:未审批,1:审批完成,2:审批不通过,3:撤销申请,4:待审批),可选
     * @param context 关键字,可选
     * @param limit 每页条数,默认20
     * @param offset 偏移量,默认0
     * @return
     */
    @RequestMapping(value = "my_process_list", method = RequestMethod.GET, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo my_process_list(String product_code, String user_account, String list_type, String status, String context, Integer limit, Integer offset) {
        try{
            // app端登录会话场景,强制使用当前登录用户,防止越权查询他人审批
            User sessionUser = (User) SecurityUtils.getSubject().getPrincipal();
            if(sessionUser != null && !StringUtils.isEmpty(sessionUser.getUserName())){
                user_account = sessionUser.getUserName();
            }
            if(StringUtils.isEmpty(user_account)){
                throw new Exception("user_account为空");
            }
            //校验账号是否有效
            PermissionUserInfo pui=new PermissionUserInfo();
            pui.setUser_account(user_account);
            pui.setProduct_code(product_code);
            pui=permissionMapper.selectOne(pui);
            if(pui == null){
                throw new Exception("user_account无效,请检查user_account是否正确,若无user_account可在权限管理->用户配置模块增加用户信息");
            }

            if(limit == null || limit <= 0){
                limit = 20;
            }
            if(offset == null || offset < 0){
                offset = 0;
            }

            PageResult<List<ProcessFlowInfo>> pageResult = null;
            if("owner".equals(list_type)){
                pageResult = processFlowService.listByOwnerByPage(user_account, context, limit, offset);
            }else{
                pageResult = processFlowService.listByAuditorByPage(null, user_account, context, limit, offset);
            }
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "获取我的审批列表成功", pageResult);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "获取我的审批列表失败", e.getMessage());
        }
    }

    /**
     * app端-我的审批页面,返回适配移动端的html
     * 视图渲染:/WEB-INF/zdh/app/my_process_page.html
     * 认证参数(product_code,ak,request_time,sign)与user_account由app端在页面URL query中携带,
     * 页面内的数据请求(my_process_list/process_approve)会自动携带相同认证参数;
     * 也可由app端webview拦截请求统一注入认证header
     * @param product_code 产品code
     * @return
     */
    @RequestMapping(value = "my_process_page", method = RequestMethod.GET)
    @AuthWhite
    public String my_process_page(String product_code) {

        return "app/my_process_page";
    }

    /**
     * app端获取当前登录用户信息
     * 需移动端登录会话(webview cookie),无会话且无有效AK/SK时认证失败
     * @return
     */
    @RequestMapping(value = "app_user_info", method = RequestMethod.GET, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo app_user_info() {
        try {
            User sessionUser = (User) SecurityUtils.getSubject().getPrincipal();
            if(sessionUser == null || StringUtils.isEmpty(sessionUser.getUserName())){
                return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "未登录或会话已过期", null);
            }
            Map<String, Object> result = new HashMap<>();
            result.put("user_name", sessionUser.getUserName());
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "获取当前用户成功", result);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "获取当前用户失败", e.getMessage());
        }
    }

    /**
     * 移动端审批详情:返回表单设计配置+发起参数+流程节点进度
     * 发起人或审批人可查看
     * @param flow_id 流程ID
     * @param user_account 用户账号
     * @return {form_config:表单配置json, param:发起参数json, rows:流程节点列表}
     */
    @RequestMapping(value = "process_mobile_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<Map<String, Object>> process_mobile_detail(String flow_id, String user_account) {
        try {
            // app端登录会话场景,强制使用当前登录用户,防止越权查看他人流程
            User sessionUser = (User) SecurityUtils.getSubject().getPrincipal();
            if(sessionUser != null && !StringUtils.isEmpty(sessionUser.getUserName())){
                user_account = sessionUser.getUserName();
            }
            if (StringUtils.isEmpty(flow_id) || StringUtils.isEmpty(user_account)) {
                return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "flow_id和user_account不能为空", null);
            }
            List<ProcessFlowInfo> rows = processFlowMapper.selectByFlowId2(flow_id);
            if (rows == null || rows.isEmpty()) {
                return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "流程不存在或无权查看", null);
            }
            // 权限校验:发起人或审批人
            boolean allowed = false;
            for (ProcessFlowInfo row : rows) {
                if (user_account.equals(row.getOwner())
                        || (row.getAuditor_id() != null && Arrays.asList(row.getAuditor_id().split(",")).contains(user_account))) {
                    allowed = true;
                    break;
                }
            }
            if (!allowed) {
                return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "无权查看该流程详情", null);
            }
            Map<String, Object> result = new HashMap<>();
            // 表单设计配置
            String form_config = "";
            ProcessFlowInfo first = rows.get(0);
            if (!StringUtils.isEmpty(first.getDefinition_id())) {
                BpmDefinitionInfo definition = bpmDefinitionMapper.selectByPrimaryKey(first.getDefinition_id());
                if (definition != null && !StringUtils.isEmpty(definition.getMobile_form_config())) {
                    form_config = definition.getMobile_form_config();
                }
            }
            result.put("form_config", form_config);
            result.put("param", first.getParam());
            result.put("rows", rows);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "获取审批详情成功", result);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "获取审批详情失败", e);
        }
    }

}
