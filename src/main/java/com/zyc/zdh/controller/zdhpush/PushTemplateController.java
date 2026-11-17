package com.zyc.zdh.controller.zdhpush;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.controller.BaseController;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.ProcessFlowInfo;
import com.zyc.zdh.entity.PushTemplateDraftInfo;
import com.zyc.zdh.entity.PushTemplateInfo;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.pushx.entity.WechatTemplate;
import com.zyc.zdh.service.PushTemplateService;
import com.zyc.zdh.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;
import java.util.Map;

/**
 * push模板配置服务
 * 负责会话信息构建与请求转发, 数据权限校验与业务逻辑下沉至PushTemplateService
 */
@Controller
public class PushTemplateController extends BaseController {

    @Autowired
    private PushTemplateService pushTemplateService;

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
            List<PushTemplateInfo> pushTemplateInfos = pushTemplateService.selectByParams(userContext(), context, product_code, dim_group);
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
            PageResult<List<PushTemplateInfo>> pageResult = pushTemplateService.selectByParamsByPage(userContext(), context, product_code, dim_group, limit, offset);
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
            PushTemplateInfo pushTemplateInfo = pushTemplateService.selectById(userContext(), id);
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
    public ReturnInfo<PushTemplateInfo> push_template_update(PushTemplateInfo pushTemplateInfo) {
        try {
            return pushTemplateService.update(userContext(), pushTemplateInfo);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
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
    public ReturnInfo<PushTemplateInfo> push_template_add(PushTemplateInfo pushTemplateInfo) {
        try {
            return pushTemplateService.add(userContext(), pushTemplateInfo);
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
    public ReturnInfo push_template_delete(String[] ids) {
        try {
            pushTemplateService.delete(userContext(), ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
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
            PushTemplateDraftInfo draft = pushTemplateService.draftDetail(source_id);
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
    public ReturnInfo<PushTemplateDraftInfo> push_template_draft_save(PushTemplateDraftInfo draftInfo) {
        try {
            return pushTemplateService.saveDraft(userContext(), draftInfo);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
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
    public ReturnInfo<PushTemplateDraftInfo> push_template_submit_approve(String source_id) {
        try {
            return pushTemplateService.submitApprove(userContext(), source_id);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "提交审批失败", e);
        }
    }

    /**
     * 模板审批回调接口（由审批流调用）
     * 审批通过：草稿内容覆盖到正式表，旧版禁用
     * 审批拒绝：草稿标记为审批失败
     * @param pfi 审批流程信息
     */
    public void push_template_approve_callback(ProcessFlowInfo pfi) {
        pushTemplateService.approveCallback(pfi);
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
            Map<String, Object> result = pushTemplateService.detailByDraft(draft_id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", result);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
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
    public ReturnInfo<PushTemplateInfo> push_template_add_version(String id) {
        try {
            PushTemplateInfo pushTemplateInfo = pushTemplateService.addVersion(userContext(), id);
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
            WechatTemplate template = pushTemplateService.selectWechatTemplate(userContext(), wechatofficialaccount_channel_pool, template_id, template_type);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", template);
        } catch (Exception e) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

}
