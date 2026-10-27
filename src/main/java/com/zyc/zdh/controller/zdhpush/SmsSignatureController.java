package com.zyc.zdh.controller.zdhpush;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.annotation.White;
import com.zyc.zdh.controller.BaseController;
import com.zyc.zdh.dao.primary.SmsSignatureMapper;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.entity.SmsSignatureInfo;
import com.zyc.zdh.pushx.PushxSmsSignatureService;
import com.zyc.zdh.pushx.entity.SmsSignatureResponse;
import com.zyc.zdh.service.ZdhPermissionService;
import com.zyc.zdh.util.Const;
import com.zyc.zdh.util.JsonUtil;
import com.zyc.zdh.util.LogUtil;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.session.RowBounds;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import tk.mybatis.mapper.entity.Example;

import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.sql.Timestamp;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 短信签名管理服务
 */
@Controller
public class SmsSignatureController extends BaseController {

    @Autowired
    private SmsSignatureMapper smsSignatureMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;
    @Autowired
    private PushxSmsSignatureService pushxSmsSignatureService;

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
            Example example = new Example(SmsSignatureInfo.class);
            Example.Criteria criteria = example.createCriteria();
            criteria.andEqualTo("is_delete", Const.NOT_DELETE);
            dynamicPermissionByProductAndGroup(zdhPermissionService, criteria);

            if (!StringUtils.isEmpty(product_code)) {
                criteria.andEqualTo("product_code", product_code);
            }
            if (!StringUtils.isEmpty(dim_group)) {
                criteria.andEqualTo("dim_group", dim_group);
            }
            if (!StringUtils.isEmpty(report_status)) {
                criteria.andEqualTo("report_status", report_status);
            }

            Example.Criteria criteria2 = example.createCriteria();
            if (!StringUtils.isEmpty(context)) {
                criteria.orLike("signature_name", getLikeCondition(context));
                criteria.orLike("signature_code", getLikeCondition(context));
                criteria.orLike("report_channel_server", getLikeCondition(context));
                example.and(criteria2);
            }
            example.setOrderByClause("id desc");
            List<SmsSignatureInfo> list = smsSignatureMapper.selectByExample(example);
            dynamicAuth(zdhPermissionService, list);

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
            Example example = new Example(SmsSignatureInfo.class);
            Example.Criteria criteria = example.createCriteria();
            criteria.andEqualTo("is_delete", Const.NOT_DELETE);
            dynamicPermissionByProductAndGroup(zdhPermissionService, criteria);

            if (!StringUtils.isEmpty(product_code)) {
                criteria.andEqualTo("product_code", product_code);
            }
            if (!StringUtils.isEmpty(dim_group)) {
                criteria.andEqualTo("dim_group", dim_group);
            }
            if (!StringUtils.isEmpty(report_status)) {
                criteria.andEqualTo("report_status", report_status);
            }

            Example.Criteria criteria2 = example.createCriteria();
            if (!StringUtils.isEmpty(context)) {
                criteria.orLike("signature_name", getLikeCondition(context));
                criteria.orLike("signature_code", getLikeCondition(context));
                criteria.orLike("report_channel_server", getLikeCondition(context));
                example.and(criteria2);
            }
            example.setOrderByClause("id desc");
            RowBounds rowBounds = new RowBounds(offset, limit);
            int total = smsSignatureMapper.selectCountByExample(example);
            List<SmsSignatureInfo> list = smsSignatureMapper.selectByExampleAndRowBounds(example, rowBounds);
            dynamicAuth(zdhPermissionService, list);

            PageResult<List<SmsSignatureInfo>> pageResult = new PageResult<>();
            pageResult.setTotal(total);
            pageResult.setRows(list);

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
            SmsSignatureInfo info = smsSignatureMapper.selectByPrimaryKey(id);
            checkPermissionByProductAndDimGroup(zdhPermissionService, info.getProduct_code(), info.getDim_group());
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
    @Transactional(propagation = Propagation.NESTED)
    public ReturnInfo<SmsSignatureInfo> sms_signature_add(SmsSignatureInfo smsSignatureInfo) {
        try {
            smsSignatureInfo.setId(null);
            smsSignatureInfo.setOwner(getOwner());
            smsSignatureInfo.setIs_delete(Const.NOT_DELETE);
            smsSignatureInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
            smsSignatureInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));

            if (StringUtils.isEmpty(smsSignatureInfo.getReport_status())) {
                smsSignatureInfo.setReport_status("0");
            }
            if (StringUtils.isEmpty(smsSignatureInfo.getStatus())) {
                smsSignatureInfo.setStatus("0");
            }

            checkAttrPermissionByProductAndDimGroup(zdhPermissionService, smsSignatureInfo.getProduct_code(), smsSignatureInfo.getDim_group(), getAttrAdd());

            smsSignatureMapper.insertSelective(smsSignatureInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "新增成功", smsSignatureInfo);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "新增失败", e);
        }
    }

    /**
     * 短信签名更新
     */
    @SentinelResource(value = "sms_signature_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/sms_signature_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    @Transactional(propagation = Propagation.NESTED)
    public ReturnInfo<SmsSignatureInfo> sms_signature_update(SmsSignatureInfo smsSignatureInfo) {
        try {
            SmsSignatureInfo oldInfo = smsSignatureMapper.selectByPrimaryKey(smsSignatureInfo.getId());

            checkAttrPermissionByProductAndDimGroup(zdhPermissionService, smsSignatureInfo.getProduct_code(), smsSignatureInfo.getDim_group(), getAttrEdit());
            checkAttrPermissionByProductAndDimGroup(zdhPermissionService, oldInfo.getProduct_code(), oldInfo.getDim_group(), getAttrEdit());

            smsSignatureInfo.setCreate_time(oldInfo.getCreate_time());
            smsSignatureInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
            smsSignatureInfo.setIs_delete(Const.NOT_DELETE);
            smsSignatureMapper.updateByPrimaryKeySelective(smsSignatureInfo);

            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", smsSignatureInfo);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }

    /**
     * 短信签名删除
     */
    @SentinelResource(value = "sms_signature_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/sms_signature_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    @Transactional(propagation = Propagation.NESTED)
    public ReturnInfo sms_signature_delete(String[] ids) {
        try {
            checkPermissionByProductAndDimGroup(zdhPermissionService, smsSignatureMapper, smsSignatureMapper.getTable(), ids);

            smsSignatureMapper.deleteLogicByIds("sms_signature_info", ids, new Timestamp(System.currentTimeMillis()));
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e.getMessage());
        }
    }

    /**
     * 短信签名报备（提交报备给通道商）
     */
    @SentinelResource(value = "sms_signature_report", blockHandler = "handleReturn")
    @RequestMapping(value = "/sms_signature_report", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    @Transactional(propagation = Propagation.NESTED)
    public ReturnInfo sms_signature_report(String id) {
        try {
            SmsSignatureInfo info = smsSignatureMapper.selectByPrimaryKey(id);
            if (info == null) {
                return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "签名不存在", null);
            }

            checkAttrPermissionByProductAndDimGroup(zdhPermissionService, info.getProduct_code(), info.getDim_group(), getAttrEdit());

            // 检查报备材料是否完整
            if (StringUtils.isEmpty(info.getMaterials_config())) {
                return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "请先配置报备材料", null);
            }

            // 调用通道商API提交报备
            String channelCode = info.getChannel_codes();
            if (StringUtils.isEmpty(channelCode)) {
                return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "请先关联通道", null);
            }

            Map<String, Object> reportMap = JsonUtil.toJavaMap(info.getReport_msg());
            // 遍历所有关联通道逐个报备
            String[] channels = channelCode.split(",");
            int successCount = 0;
            int failCount = 0;
            StringBuilder reportMsgBuilder = new StringBuilder();

            for (String channel : channels) {
                if (StringUtils.isEmpty(channel.trim())) {
                    continue;
                }
                if(info.getReport_msg_map().containsKey(channel.trim())){
                    continue;
                }

                SmsSignatureResponse response = pushxSmsSignatureService.createSign(
                        channel.trim(),
                        info.getSignature_name(),
                        info.getSignature_source(),
                        info.getSignature_purpose(),
                        info.getMaterials_config(),
                        info
                );

                if (response != null && response.isSuccess()) {
                    successCount++;
                    Map<String, Object> signMap = new HashMap<String, Object>();
                    signMap.put("status", "running");
                    signMap.put("sign_code", response.getData().getSignature_code());
                    signMap.put("msg", "success");
                    reportMap.put(channel, signMap);
                } else {
                    failCount++;
                    String thirdMsg = response != null && response.getThird_party_message() != null
                            ? response.getThird_party_message().toString() : response.getMsg();
                    Map<String, Object> signMap = new HashMap<String, Object>();
                    signMap.put("status", response.getCode());
                    signMap.put("sign_code", "");
                    signMap.put("msg", thirdMsg);
                    reportMap.put(channel, signMap);
                }
            }

            info.setReport_time(new Timestamp(System.currentTimeMillis()));
            info.setUpdate_time(new Timestamp(System.currentTimeMillis()));
            info.setReport_msg(JsonUtil.formatJsonString(reportMap));

            if (failCount == channels.length) {
                // 所有通道都失败
                info.setReport_status("3");
                smsSignatureMapper.updateByPrimaryKeySelective(info);
                return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "报备失败: " + reportMsgBuilder.toString(), null);
            } else {
                // 至少一个通道报备成功或处理中
                info.setReport_status("1");
                smsSignatureMapper.updateByPrimaryKeySelective(info);
                return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "已提交报备(" + successCount + "个成功," + failCount + "个失败)", null);
            }
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "报备失败", e);
        }
    }

    /**
     * 短信签名状态更新
     */
    @SentinelResource(value = "sms_signature_update_status", blockHandler = "handleReturn")
    @RequestMapping(value = "/sms_signature_update_status", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    @Transactional(propagation = Propagation.NESTED)
    public ReturnInfo sms_signature_update_status(String id, String status) {
        try {
            SmsSignatureInfo oldInfo = smsSignatureMapper.selectByPrimaryKey(id);
            checkAttrPermissionByProductAndDimGroup(zdhPermissionService, oldInfo.getProduct_code(), oldInfo.getDim_group(), getAttrEdit());

            oldInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
            oldInfo.setStatus(status);
            smsSignatureMapper.updateByPrimaryKeySelective(oldInfo);

            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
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

        String fileName = "授权书.docx";

        Resource resource = new ClassPathResource(fileName);

        File path = null;
        response.setHeader("content-type", "text/html;charset=UTF-8");
        response.setContentType("text/html;charset=UTF-8");
        try {
            response.setHeader("Content-Disposition", "attachment;filename=" + java.net.URLEncoder.encode(fileName, Const.UTF_8));
        } catch (UnsupportedEncodingException e2) {
            e2.printStackTrace();
        }
        byte[] buff = new byte[]{(byte) 0xEF, (byte) 0xBB, (byte) 0xBF};
        BufferedInputStream bis = null;
        OutputStream os = null;
        try {
            //本地文件
            path = resource.getFile();
            os = response.getOutputStream();
            bis = new BufferedInputStream(new FileInputStream(path));
            int i = bis.read(buff);
            while (i != -1) {
                os.write(buff, 0, buff.length);
                os.flush();
                i = bis.read(buff);
            }

        } catch (FileNotFoundException e) {
            LogUtil.error(this.getClass(), e);
        } catch (IOException e) {
            LogUtil.error(this.getClass(), e);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
        } finally {
            if (bis != null) {
                try {
                    bis.close();
                } catch (IOException e) {
                    LogUtil.error(this.getClass(), e);
                }
            }
        }
    }
}
