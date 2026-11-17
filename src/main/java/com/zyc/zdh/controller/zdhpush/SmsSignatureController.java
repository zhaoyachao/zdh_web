package com.zyc.zdh.controller.zdhpush;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.annotation.White;
import com.zyc.zdh.controller.BaseController;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.entity.SmsSignatureInfo;
import com.zyc.zdh.service.SmsSignatureService;
import com.zyc.zdh.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 短信签名管理服务
 * 负责会话信息构建与请求转发, 数据权限校验与业务逻辑下沉至SmsSignatureService
 */
@Controller
public class SmsSignatureController extends BaseController {

    @Autowired
    private SmsSignatureService smsSignatureService;

    /**
     * 短信签名列表首页
     */
    @RequestMapping(value = "/sms_signature_index", method = RequestMethod.GET)
    public String sms_signature_index() {
        return "push/sms_signature_index";
    }

    /**
     * 短信签名新增/编辑首页
     */
    @RequestMapping(value = "/sms_signature_add_index", method = RequestMethod.GET)
    public String sms_signature_add_index() {
        return "push/sms_signature_add_index";
    }

    /**
     * 短信签名列表
     */
    @SentinelResource(value = "sms_signature_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/sms_signature_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<SmsSignatureInfo>> sms_signature_list(String context, String product_code, String dim_group, String report_status) {
        try {
            List<SmsSignatureInfo> list = smsSignatureService.selectByParams(userContext(), context, product_code, dim_group, report_status);
            return ReturnInfo.buildSuccess(list);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("短信签名列表查询失败", e);
        }
    }

    /**
     * 短信签名分页列表
     */
    @SentinelResource(value = "sms_signature_list_by_page", blockHandler = "handleReturn")
    @RequestMapping(value = "/sms_signature_list_by_page", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PageResult<List<SmsSignatureInfo>>> sms_signature_list_by_page(String context, String product_code, String dim_group, String report_status, int limit, int offset) {
        try {
            PageResult<List<SmsSignatureInfo>> pageResult = smsSignatureService.selectByParamsByPage(userContext(), context, product_code, dim_group, report_status, limit, offset);
            return ReturnInfo.buildSuccess(pageResult);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("短信签名分页查询失败", e);
        }
    }

    /**
     * 短信签名明细
     */
    @SentinelResource(value = "sms_signature_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/sms_signature_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<SmsSignatureInfo> sms_signature_detail(String id) {
        try {
            SmsSignatureInfo info = smsSignatureService.selectById(userContext(), id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", info);
        } catch (Exception e) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 短信签名新增
     */
    @SentinelResource(value = "sms_signature_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/sms_signature_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<SmsSignatureInfo> sms_signature_add(SmsSignatureInfo smsSignatureInfo) {
        try {
            smsSignatureInfo = smsSignatureService.add(userContext(), smsSignatureInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "新增成功", smsSignatureInfo);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "新增失败", e);
        }
    }

    /**
     * 短信签名更新
     */
    @SentinelResource(value = "sms_signature_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/sms_signature_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<SmsSignatureInfo> sms_signature_update(SmsSignatureInfo smsSignatureInfo) {
        try {
            smsSignatureInfo = smsSignatureService.update(userContext(), smsSignatureInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", smsSignatureInfo);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }

    /**
     * 短信签名删除
     */
    @SentinelResource(value = "sms_signature_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/sms_signature_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo sms_signature_delete(String[] ids) {
        try {
            smsSignatureService.delete(userContext(), ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e.getMessage());
        }
    }

    /**
     * 短信签名报备（提交报备给通道商）
     */
    @SentinelResource(value = "sms_signature_report", blockHandler = "handleReturn")
    @RequestMapping(value = "/sms_signature_report", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo sms_signature_report(String id) {
        try {
            return smsSignatureService.report(userContext(), id);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "报备失败", e);
        }
    }

    /**
     * 短信签名状态更新
     */
    @SentinelResource(value = "sms_signature_update_status", blockHandler = "handleReturn")
    @RequestMapping(value = "/sms_signature_update_status", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo sms_signature_update_status(String id, String status) {
        try {
            smsSignatureService.updateStatus(userContext(), id, status);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }

    /**
     * 下载模板
     * @param response
     */
    @RequestMapping(value = "/sms_auth_document_download", method = RequestMethod.GET, produces = "text/html;charset=UTF-8")
    @ResponseBody
    @White
    public void download_file(HttpServletResponse response) {
        smsSignatureService.downloadAuthDocument(response);
    }
}
