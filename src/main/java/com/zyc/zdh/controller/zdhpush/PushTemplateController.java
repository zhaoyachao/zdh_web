package com.zyc.zdh.controller.zdhpush;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.google.common.collect.Lists;
import com.zyc.notscan.ExampleBuilder;
import com.zyc.zdh.controller.BaseController;
import com.zyc.zdh.dao.primary.PushChannelPoolMapper;
import com.zyc.zdh.dao.primary.PushTemplateDraftMapper;
import com.zyc.zdh.dao.primary.PushTemplateMapper;
import com.zyc.zdh.dao.primary.SmsSignatureMapper;
import com.zyc.zdh.entity.*;
import com.zyc.zdh.pushx.PushxSmsTemplateService;
import com.zyc.zdh.pushx.PushxWechatTemplateService;
import com.zyc.zdh.pushx.entity.SmsTemplateResponse;
import com.zyc.zdh.pushx.entity.WechatTemplate;
import com.zyc.zdh.pushx.entity.WechatTemplateResponse;
import com.zyc.zdh.service.ProcessFlowService;
import com.zyc.zdh.service.ZdhPermissionService;
import com.zyc.zdh.util.Const;
import com.zyc.zdh.util.JsonUtil;
import com.zyc.zdh.util.LogUtil;
import com.zyc.zdh.util.MD5;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.session.RowBounds;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import tk.mybatis.mapper.entity.Example;

import java.sql.Timestamp;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * push模板配置服务
 */
@Controller
public class PushTemplateController extends BaseController {

    @Autowired
    private PushTemplateMapper pushTemplateMapper;
    @Autowired
    private PushTemplateDraftMapper pushTemplateDraftMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;
    @Autowired
    private PushChannelPoolMapper pushChannelPoolMapper;
    @Autowired
    private PushxWechatTemplateService pushxWechatTemplateService;
    @Autowired
    private ProcessFlowService processFlowService;
    @Autowired
    private PushxSmsTemplateService pushxSmsTemplateService;
    @Autowired
    private SmsSignatureMapper smsSignatureMapper;

    /**
     * push模板配置列表首页
     * @return
     */
    @RequestMapping(value = "/push_template_index", method = RequestMethod.GET)
    public String push_template_index() {

        return "push/push_template_index";
    }

    /**
     * push模板草稿首页
     * @return
     */
    @RequestMapping(value = "/push_template_draft_index", method = RequestMethod.GET)
    public String push_template_draft_index() {

        return "push/push_template_draft_index";
    }


    /**
     * push模板配置列表
     * @param context 关键字
     * @param product_code 产品
     * @param dim_group 归属组
     * @return
     */
    @SentinelResource(value = "push_template_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_template_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<PushTemplateInfo>> push_template_list(String context, String product_code, String dim_group) {
        try{
            Example example=new Example(PushTemplateInfo.class);
            Example.Criteria criteria=example.createCriteria();
            criteria.andEqualTo("is_delete", Const.NOT_DELETE);
            criteria.andNotEqualTo("status", Const.TEMPLATE_STATUS_UNENABLE);
            dynamicPermissionByProductAndGroup(zdhPermissionService, criteria);

            if(!StringUtils.isEmpty(product_code)){
                criteria.andEqualTo("product_code", product_code);
            }
            if(!StringUtils.isEmpty(dim_group)){
                criteria.andEqualTo("dim_group", dim_group);
            }
            Example.Criteria criteria2=example.createCriteria();
            if(!StringUtils.isEmpty(context)){
                criteria2.orLike("template_name", getLikeCondition(context));
                criteria2.orLike("config", getLikeCondition(context));
                example.and(criteria2);
            }
            example.setOrderByClause("id desc");
            List<PushTemplateInfo> pushTemplateInfos = pushTemplateMapper.selectByExample(example);
            dynamicAuth(zdhPermissionService, pushTemplateInfos);

            // 填充草稿审批状态

            return ReturnInfo.buildSuccess(pushTemplateInfos);
        }catch(Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("push模板配置列表查询失败", e);
        }

    }


    /**
     * push模板配置分页列表
     * @param context 关键字
     * @param product_code 产品code
     * @param dim_group 归属组code
     * @param limit 分页大小
     * @param offset 分页下标
     * @return
     */
    @SentinelResource(value = "push_template_list_by_page", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_template_list_by_page", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PageResult<List<PushTemplateInfo>>> push_template_list_by_page(String context,String product_code, String dim_group, int limit, int offset) {
        try{
            Example example=new Example(PushTemplateInfo.class);
            Example.Criteria criteria=example.createCriteria();
            criteria.andEqualTo("is_delete", Const.NOT_DELETE);

            dynamicPermissionByProductAndGroup(zdhPermissionService, criteria);

            if(!StringUtils.isEmpty(product_code)){
                criteria.andEqualTo("product_code", product_code);
            }
            if(!StringUtils.isEmpty(dim_group)){
                criteria.andEqualTo("dim_group", dim_group);
            }

            Example.Criteria criteria2=example.createCriteria();
            if(!StringUtils.isEmpty(context)){
                criteria2.orLike("template_name", getLikeCondition(context));
                criteria2.orLike("config", getLikeCondition(context));
                example.and(criteria2);
            }
            example.setOrderByClause("id desc");
            RowBounds rowBounds=new RowBounds(offset,limit);
            int total = pushTemplateMapper.selectCountByExample(example);

            List<PushTemplateInfo> pushTemplateInfos = pushTemplateMapper.selectByExampleAndRowBounds(example, rowBounds);
            dynamicAuth(zdhPermissionService, pushTemplateInfos);

            // 填充草稿审批状态
            fillDraftStatus(pushTemplateInfos);

            PageResult<List<PushTemplateInfo>> pageResult=new PageResult<>();
            pageResult.setTotal(total);
            pageResult.setRows(pushTemplateInfos);

            return ReturnInfo.buildSuccess(pageResult);
        }catch(Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("push模板配置列表分页查询失败", e);
        }

    }

    /**
     * push模板配置新增首页
     * @return
     */
    @RequestMapping(value = "/push_template_add_index", method = RequestMethod.GET)
    public String push_template_add_index() {

        return "push/push_template_add_index";
    }

    /**
     * xx明细
     * @param id 主键ID
     * @return
     */
    @SentinelResource(value = "push_template_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_template_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PushTemplateInfo> push_template_detail(String id) {
        try {
            PushTemplateInfo pushTemplateInfo = pushTemplateMapper.selectByPrimaryKey(id);
            checkPermissionByProductAndDimGroup(zdhPermissionService, pushTemplateInfo.getProduct_code(), pushTemplateInfo.getDim_group());
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", pushTemplateInfo);
        } catch (Exception e) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * push模板配置更新
     * @param pushTemplateInfo
     * @return
     */
    @SentinelResource(value = "push_template_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_template_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    @Transactional(propagation= Propagation.NESTED)
    public ReturnInfo<PushTemplateInfo> push_template_update(PushTemplateInfo pushTemplateInfo) {
        try {

            Example build = ExampleBuilder.forEntity(PushTemplateInfo.class)
                    .andNotEqualTo("id", pushTemplateInfo.getId())
                    .andEqualTo("template_id", pushTemplateInfo.getTemplate_id())
                    .andEqualTo("is_delete", Const.NOT_DELETE)
                    .build();
            if (pushTemplateMapper.selectCountByExample(build) > 0) {
                return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "当前模板ID已存在", null);
            }

            PushTemplateInfo oldPushTemplateInfo = pushTemplateMapper.selectByPrimaryKey(pushTemplateInfo.getId());

            checkAttrPermissionByProductAndDimGroup(zdhPermissionService, pushTemplateInfo.getProduct_code(), pushTemplateInfo.getDim_group(), getAttrEdit());
            checkAttrPermissionByProductAndDimGroup(zdhPermissionService, oldPushTemplateInfo.getProduct_code(), oldPushTemplateInfo.getDim_group(), getAttrEdit());

            pushTemplateInfo.setCreate_time(oldPushTemplateInfo.getCreate_time());
            pushTemplateInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
            pushTemplateInfo.setIs_delete(Const.NOT_DELETE);
            pushTemplateMapper.updateByPrimaryKeySelective(pushTemplateInfo);

            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", pushTemplateInfo);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }


    /**
     * push模板配置新增
     * @param pushTemplateInfo
     * @return
     */
    @SentinelResource(value = "push_template_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_template_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    @Transactional(propagation= Propagation.NESTED)
    public ReturnInfo<PushTemplateInfo> push_template_add(PushTemplateInfo pushTemplateInfo) {
        try {
            pushTemplateInfo.setOwner(getOwner());
            pushTemplateInfo.setIs_delete(Const.NOT_DELETE);
            pushTemplateInfo.setToken(MD5.getMD5(UUID.randomUUID().toString().replace("-", "")));
            pushTemplateInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
            pushTemplateInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));

            //校验模板id 是否重复
            Example build = ExampleBuilder.forEntity(PushTemplateInfo.class)
                    .andEqualTo("template_id", pushTemplateInfo.getTemplate_id())
                    .andEqualTo("is_delete", Const.NOT_DELETE)
                    .build();
            if (pushTemplateMapper.selectCountByExample(build) > 0) {
                return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "当前模板ID已存在", null);
            }

            checkAttrPermissionByProductAndDimGroup(zdhPermissionService, pushTemplateInfo.getProduct_code(), pushTemplateInfo.getDim_group(), getAttrAdd());
            pushTemplateMapper.insertSelective(pushTemplateInfo);
            PushTemplateDraftInfo pushTemplateDraftInfo = JsonUtil.toJavaBean(JsonUtil.formatJsonString(pushTemplateInfo), PushTemplateDraftInfo.class);
            pushTemplateDraftInfo.setSource_id(pushTemplateDraftInfo.getId());
            pushTemplateDraftInfo.setId(null);
            push_template_draft_save(pushTemplateDraftInfo);

            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "新增成功", pushTemplateInfo);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "新增失败", e);
        }
    }

    /**
     * push模板配置删除
     * @param ids
     * @return
     */
    @SentinelResource(value = "push_template_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_template_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    @Transactional(propagation= Propagation.NESTED)
    public ReturnInfo push_template_delete(String[] ids) {
        try {
            checkPermissionByProductAndDimGroup(zdhPermissionService, pushTemplateMapper, pushTemplateMapper.getTable(), ids);
            pushTemplateMapper.deleteLogicByIds(pushTemplateMapper.getTable(),ids, new Timestamp(System.currentTimeMillis()));
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e.getMessage());
        }
    }

    /**
     * 查询模板的草稿信息
     * @param source_id 正式表记录id
     * @return
     */
    @SentinelResource(value = "push_template_draft_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_template_draft_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PushTemplateDraftInfo> push_template_draft_detail(String source_id) {
        try {
            PushTemplateDraftInfo draft = findActiveDraft(source_id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", draft);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询草稿失败", e);
        }
    }

    /**
     * 保存模板草稿（编辑已生效模板时，保存到草稿表）
     * @param draftInfo 草稿信息
     * @return
     */
    @SentinelResource(value = "push_template_draft_save", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_template_draft_save", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    @Transactional(propagation = Propagation.NESTED)
    public ReturnInfo<PushTemplateDraftInfo> push_template_draft_save(PushTemplateDraftInfo draftInfo) {
        try {
            PushTemplateInfo sourceInfo = pushTemplateMapper.selectByPrimaryKey(draftInfo.getSource_id());
            checkAttrPermissionByProductAndDimGroup(zdhPermissionService, sourceInfo.getProduct_code(), sourceInfo.getDim_group(), getAttrEdit());

            // 查找是否已有同source_id的活跃草稿
            PushTemplateDraftInfo existDraft = findActiveDraft(draftInfo.getSource_id());

            if (existDraft != null) {
                // 审批中不允许覆盖
                if ("2".equals(existDraft.getStatus())) {
                    return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "当前草稿正在审批中，不可修改", null);
                }
                // 更新已有草稿（编辑中或审批失败的均可覆盖）
                draftInfo.setId(existDraft.getId());
                draftInfo.setCreate_time(existDraft.getCreate_time());
                draftInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
                draftInfo.setIs_delete(Const.NOT_DELETE);
                draftInfo.setStatus("0"); // 编辑中
                pushTemplateDraftMapper.updateByPrimaryKeySelective(draftInfo);
            } else {
                // 新建草稿
                draftInfo.setOwner(getOwner());
                draftInfo.setIs_delete(Const.NOT_DELETE);
                draftInfo.setStatus("0"); // 编辑中
                draftInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
                draftInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
                pushTemplateDraftMapper.insertSelective(draftInfo);
            }
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "草稿保存成功", draftInfo);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "草稿保存失败", e);
        }
    }

    /**
     * 提交模板审批（将草稿状态改为审批中，创建审批流）
     * @param source_id 正式表记录id
     * @return
     */
    @SentinelResource(value = "push_template_submit_approve", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_template_submit_approve", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    @Transactional(propagation = Propagation.NESTED)
    public ReturnInfo<PushTemplateDraftInfo> push_template_submit_approve(String source_id) {
        try {
            PushTemplateInfo sourceInfo = pushTemplateMapper.selectByPrimaryKey(source_id);
            checkAttrPermissionByProductAndDimGroup(zdhPermissionService, sourceInfo.getProduct_code(), sourceInfo.getDim_group(), getAttrEdit());

            PushTemplateDraftInfo draft = findActiveDraft(source_id);
            if (draft == null) {
                return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "未找到草稿，请先保存草稿", null);
            }

            if (!"0".equals(draft.getStatus()) && !"3".equals(draft.getStatus())) {
                return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "当前草稿状态不允许提交审批", null);
            }

            Map<String, Object> params = new HashMap<String, Object>();
            params.put("is_sms_template", "false");
            if(Lists.newArrayList(draft.getPush_server().split(",")).contains("sms")){
                params.put("is_sms_template", "true");

                //判断是否内容发生变动,无变动则不提交到通道审批
                Map<String, Object> oldSms = (Map<String, Object>)sourceInfo.getConfigMap().getOrDefault("sms", new HashMap<String, Object>());
                Map<String, Object> sms = (Map<String, Object>)draft.getConfigMap().getOrDefault("sms", new HashMap<String, Object>());
                if(!oldSms.getOrDefault("content", "").toString().equals(sms.getOrDefault("content", "").toString())){
                    Map<String, Object> templateMap = new HashMap<>();
                    //解析通道池,提交到通道审批
                    String channel_pool = sms.getOrDefault("channel_pool", "").toString();
                    if(!StringUtils.isEmpty(channel_pool)){
                        PushChannelPoolInfo pushChannelPoolInfo = pushChannelPoolMapper.selectByPoolCode(channel_pool);
                        PushChannelPoolInfo.PoolConfig poolConfig = JsonUtil.toJavaBean(pushChannelPoolInfo.getPool_config(), PushChannelPoolInfo.PoolConfig.class);
                        if(poolConfig.getSms_config() != null && poolConfig.getSms_config().size() > 0){
                            for (String channel_code : poolConfig.getSms_config()){
                                String sign_name = sms.getOrDefault("sign_name", "").toString();
                                //根据sign_code 查询 签名在通道的签名code
                                SmsSignatureInfo smsSignatureInfo = smsSignatureMapper.selectBySignatureCode(sign_name);
                                if(smsSignatureInfo != null){
                                    Map<String, Object> reportMap = JsonUtil.toJavaMap(smsSignatureInfo.getReport_msg());
                                    if(reportMap.containsKey(channel_code) && ((Map<String, Object>)reportMap.get(channel_code)).get("sign_code") != null){
                                        String sign_code = ((Map<String, Object>)reportMap.get(channel_code)).get("sign_code").toString();
                                        SmsTemplateResponse response = pushxSmsTemplateService.createTemplate(channel_code, sign_code, draft.getTemplate_name(), sms.getOrDefault("content", "").toString(), "");
                                        if(response!=null && response.isSuccess()){
                                            Map<String, Object> responseData = new HashMap<>();
                                            responseData.put("template_id", response.getData().getTemplate_id());
                                            responseData.put("status", "auditing");
                                            templateMap.put(channel_code, responseData);
                                        }
                                    }
                                }
                            }
                        }
                    }
                    if(templateMap.isEmpty()){
                        return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "所有通道均提交失败", null);
                    }
                    draft.setTemplate_config(JsonUtil.formatJsonString(templateMap));
                }else{
                    //内容无变动, 继续使用旧模版id
                    draft.setTemplate_config(sourceInfo.getTemplate_config());
                }
            }

            params.put("template_name", draft.getTemplate_name());
            params.put("push_server", draft.getPush_server());

            String flowId = processFlowService.createProcess(getUser().getUserName(), getUserGroup(), draft.getProduct_code(), EventCode.PUSH_TEMPLATE_APPROVE.getCode(), "消息模版审批-" + draft.getTemplate_id(), draft.getId(), JsonUtil.formatJsonString(params));
            // 更新草稿状态为审批中
            draft.setStatus("2");
            draft.setUpdate_time(new Timestamp(System.currentTimeMillis()));
            draft.setFlow_id(flowId);
            pushTemplateDraftMapper.updateByPrimaryKeySelective(draft);

            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "提交审批成功", draft);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "提交审批失败", e);
        }
    }

    /**
     * 查找某个模板的活跃草稿（每个模板同一时间只保留一条活跃草稿）
     * 活跃草稿：status=0(编辑中), 2(审批中), 3(审批失败)，且未删除
     * 按更新时间倒序取最新一条
     * @param source_id 正式表记录id
     * @return 活跃草稿，没有则返回null
     */
    private PushTemplateDraftInfo findActiveDraft(String source_id) {
        Example example = new Example(PushTemplateDraftInfo.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("source_id", source_id);
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        // 只查活跃状态：0=编辑中, 2=审批中, 3=审批失败

        example.setOrderByClause("update_time desc");
        RowBounds rowBounds = new RowBounds(0, 1);
        List<PushTemplateDraftInfo> drafts = pushTemplateDraftMapper.selectByExampleAndRowBounds(example, rowBounds);
        if(drafts != null && !drafts.isEmpty() && Lists.newArrayList("0", "2", "3").contains(drafts.get(0).getStatus())){
            return drafts.get(0);
        }
        return null;
    }

    /**
     * 模板审批回调接口（由审批流调用）
     * 审批通过：草稿内容覆盖到正式表，旧版禁用
     * 审批拒绝：草稿标记为审批失败
     * @param pfi 审批流程信息
     */
    public void push_template_approve_callback(ProcessFlowInfo pfi) {
        try {
            String eventId = pfi.getEvent_id();
            PushTemplateDraftInfo draft = pushTemplateDraftMapper.selectByPrimaryKey(eventId);
            if (draft == null) {
                LogUtil.error(this.getClass(), new Exception("审批回调: 未找到草稿, event_id=" + eventId));
                return;
            }
            PushTemplateInfo sourceInfo = pushTemplateMapper.selectByPrimaryKey(draft.getSource_id());
            if (Const.STATUS_SUCCESS.equalsIgnoreCase(pfi.getStatus())) {
                // 审批通过：将草稿内容覆盖到正式表
                if (sourceInfo != null) {
                    sourceInfo.setTemplate_name(draft.getTemplate_name());
                    sourceInfo.setPush_msg_type(draft.getPush_msg_type());
                    sourceInfo.setPush_server(draft.getPush_server());
                    sourceInfo.setConfig(draft.getConfig());
                    sourceInfo.setUpdate_context(draft.getUpdate_context());
                    sourceInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
                    sourceInfo.setStatus(Const.TEMPLATE_STATUS_SUCCESS);
                    sourceInfo.setTemplate_config(draft.getTemplate_config());
                    if(StringUtils.isEmpty(sourceInfo.getToken())){
                        sourceInfo.setToken(UUID.randomUUID().toString().replace("-", ""));
                    }
                    pushTemplateMapper.updateByPrimaryKeySelective(sourceInfo);
                }
                // 删除草稿
                draft.setIs_delete(Const.DELETE);
                draft.setStatus(Const.TEMPLATE_STATUS_SUCCESS);
                draft.setUpdate_time(new Timestamp(System.currentTimeMillis()));
                pushTemplateDraftMapper.updateByPrimaryKeySelective(draft);
                LogUtil.info(this.getClass(), "模板审批通过, 草稿已生效: source_id=" + draft.getSource_id());
            } else {
                // 审批拒绝：草稿标记为审批失败
                if(!sourceInfo.getStatus().equals(Const.TEMPLATE_STATUS_SUCCESS)){
                    sourceInfo.setStatus(Const.TEMPLATE_STATUS_FAIL);
                    sourceInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
                    pushTemplateMapper.updateByPrimaryKeySelective(sourceInfo);
                }
                draft.setStatus(Const.TEMPLATE_STATUS_FAIL);
                draft.setUpdate_time(new Timestamp(System.currentTimeMillis()));
                pushTemplateDraftMapper.updateByPrimaryKeySelective(draft);
                LogUtil.info(this.getClass(), "模板审批拒绝: draft_id=" + draft.getId());
            }
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
        }
    }

    /**
     * 根据草稿ID查询模版详情（审批详情页使用）
     * @param draft_id 草稿ID
     * @return 返回草稿信息和原始模板信息
     */
    @SentinelResource(value = "push_template_detail_by_draft", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_template_detail_by_draft", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<Map<String, Object>> push_template_detail_by_draft(String draft_id) {
        try {
            Map<String, Object> result = new HashMap<>();
            PushTemplateDraftInfo draft = pushTemplateDraftMapper.selectByPrimaryKey(draft_id);
            if (draft != null) {
                result.put("draft", draft);
                if (!StringUtils.isEmpty(draft.getSource_id())) {
                    PushTemplateInfo source = pushTemplateMapper.selectByPrimaryKey(draft.getSource_id());
                    result.put("source", source);
                }
            }
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", result);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 填充模板列表中的草稿审批状态
     * @param pushTemplateInfos 模板列表
     */
    private void fillDraftStatus(List<PushTemplateInfo> pushTemplateInfos) {
        if (pushTemplateInfos == null || pushTemplateInfos.isEmpty()) {
            return;
        }
        for (PushTemplateInfo info : pushTemplateInfos) {
            try {
                PushTemplateDraftInfo draft = findActiveDraft(info.getId());
                if (draft != null) {
                    info.set_draft_status(draft.getStatus());
                }
            } catch (Exception e) {
                // 查询草稿失败不影响列表展示
            }
        }
    }

    /**
     * push模板配置新增版本
     * @param id
     * @return
     */
    @SentinelResource(value = "push_template_add_version", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_template_add_version", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    @Transactional(propagation= Propagation.NESTED)
    public ReturnInfo<PushTemplateInfo> push_template_add_version(String id) {
        try {
            PushTemplateInfo pushTemplateInfo = pushTemplateMapper.selectByPrimaryKey(id);

            checkAttrPermissionByProductAndDimGroup(zdhPermissionService, pushTemplateInfo.getProduct_code(), pushTemplateInfo.getDim_group(), getAttrAdd());

            pushTemplateInfo.setId(null);
            pushTemplateInfo.setTemplate_id(pushTemplateInfo.getTemplate_id()+"_新版本");
            pushTemplateInfo.setStatus(Const.TEMPLATE_STATUS_INIT);
            pushTemplateInfo.setIs_delete(Const.NOT_DELETE);
            pushTemplateInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
            pushTemplateInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));

            pushTemplateMapper.insertSelective(pushTemplateInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "新增成功", pushTemplateInfo);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "新增失败", e);
        }
    }


    /**
     * 获取公众号模板
     * @param wechatofficialaccount_channel_pool 通道池
     * @param template_id 微信公众号模板
     * @param template_type 模板类型，1:普通模板,2:订阅模板,3:微信小程序模板,4:百度小程序模板,5:抖音小程序模板,6:支付宝小程序
     * @return
     */
    @SentinelResource(value = "push_template_wechattemplate_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_template_wechattemplate_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<WechatTemplate> push_template_wechattemplate_detail(String wechatofficialaccount_channel_pool, String template_id, String template_type) {
        try {

            PushChannelPoolInfo pushChannelPoolInfo = new PushChannelPoolInfo();
            pushChannelPoolInfo.setPool_code(wechatofficialaccount_channel_pool);
            pushChannelPoolInfo.setIs_delete(Const.NOT_DELETE);
            pushChannelPoolInfo = pushChannelPoolMapper.selectOne(pushChannelPoolInfo);

            checkAttrPermissionByProductAndDimGroup(zdhPermissionService, pushChannelPoolInfo.getProduct_code(), pushChannelPoolInfo.getDim_group(), getAttrSelect());

            if(template_type.equals("1") || template_type.equals("2")) {
                WechatTemplate template = getWechatTemplate(pushChannelPoolInfo, template_id, template_type);
                return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", template);
            }else if(template_type.equals("3") || template_type.equals("4") || template_type.equals("5")){
                WechatTemplate template = getWechatMiniprogramTemplate(pushChannelPoolInfo, template_id, template_type);
                return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", template);
            }else if(template_type.equalsIgnoreCase("6")){
                WechatTemplate template = getAlipayMiniprogramTemplate(pushChannelPoolInfo, template_id, template_type);
                return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", template);
            }

            throw new Exception("模板类型错误");
        } catch (Exception e) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    private WechatTemplate getWechatTemplate(PushChannelPoolInfo pushChannelPoolInfo, String template_id, String template_type) throws Exception {

        //获取通道
        Map<String, Object> stringObjectMap = JsonUtil.toJavaMap(pushChannelPoolInfo.getPool_config());

        if(!stringObjectMap.containsKey("wechatofficialaccount_config")){
            throw new Exception("通道池无微信公众号模板配置");
        }
        List<String> wechat = (List<String>)stringObjectMap.get("wechatofficialaccount_config");
        String wechat_channel = wechat.get(0);

        //调用pushx获取微信模板信息
        WechatTemplateResponse wechatTemplateResponse = pushxWechatTemplateService.getWechatTemplate(wechat_channel, template_id, template_type);
        List<WechatTemplate> data = wechatTemplateResponse.getData();

        if(data == null || (data.size() == 0)){
            throw new Exception("未找到模板信息");
        }
        WechatTemplate template = data.get(0);
        return template;
    }

    private WechatTemplate getWechatMiniprogramTemplate(PushChannelPoolInfo pushChannelPoolInfo, String template_id, String template_type) throws Exception {
        //获取通道
        Map<String, Object> stringObjectMap = JsonUtil.toJavaMap(pushChannelPoolInfo.getPool_config());

        if(!stringObjectMap.containsKey("miniprogramwechat_config")){
            throw new Exception("通道池无微信公众号模板配置");
        }
        List<String> wechat = (List<String>)stringObjectMap.get("miniprogramwechat_config");
        String wechat_channel = wechat.get(0);

        //调用pushx获取微信模板信息
        WechatTemplateResponse wechatTemplateResponse = pushxWechatTemplateService.getWechatMiniprogramTemplate(wechat_channel, template_id, template_type);
        List<WechatTemplate> data = wechatTemplateResponse.getData();

        if(data == null || (data.size() == 0)){
            throw new Exception("未找到模板信息");
        }
        WechatTemplate template = data.get(0);
        return template;
    }

    private WechatTemplate getAlipayMiniprogramTemplate(PushChannelPoolInfo pushChannelPoolInfo, String template_id, String template_type) throws Exception {
        //获取通道
        String wechat_channel = "ali";

        //调用pushx获取微信模板信息
        WechatTemplateResponse wechatTemplateResponse = pushxWechatTemplateService.getAlipayMiniprogramTemplate(wechat_channel, template_id, template_type);
        List<WechatTemplate> data = wechatTemplateResponse.getData();

        if(data == null || (data.size() == 0)){
            throw new Exception("未找到模板信息");
        }
        WechatTemplate template = data.get(0);
        return template;
    }

}
