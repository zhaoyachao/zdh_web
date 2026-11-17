package com.zyc.zdh.service.impl;

import com.google.common.collect.Lists;
import com.zyc.notscan.BaseMapper;
import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.SmsSignatureMapper;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.entity.SmsSignatureInfo;
import com.zyc.zdh.pushx.PushxSmsSignatureService;
import com.zyc.zdh.pushx.entity.SmsSignatureResponse;
import com.zyc.zdh.service.SmsSignatureService;
import com.zyc.zdh.service.ZdhPermissionService;
import com.zyc.zdh.util.Const;
import com.zyc.zdh.util.JsonUtil;
import com.zyc.zdh.util.LogUtil;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.session.RowBounds;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;

import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.sql.Timestamp;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 短信签名管理业务服务实现
 */
@Service
public class SmsSignatureServiceImpl implements SmsSignatureService {

    /** 数据权限过滤:无权限时用于占位过滤的值(不存在的维度值,保证查询结果为空) */
    private static final String PERM_FILTER_NONE = "-1";

    @Autowired
    private SmsSignatureMapper smsSignatureMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;
    @Autowired
    private PushxSmsSignatureService pushxSmsSignatureService;

    @Override
    public List<SmsSignatureInfo> selectByParams(UserContext ctx, String context, String product_code, String dim_group, String report_status) throws Exception {
        Example example = new Example(SmsSignatureInfo.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        dynamicPermissionByProductAndGroup(ctx, criteria);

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
        zdhPermissionService.dynamicAuth(ctx, list);

        return list;
    }

    @Override
    public PageResult<List<SmsSignatureInfo>> selectByParamsByPage(UserContext ctx, String context, String product_code, String dim_group, String report_status, int limit, int offset) throws Exception {
        Example example = new Example(SmsSignatureInfo.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        dynamicPermissionByProductAndGroup(ctx, criteria);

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
        zdhPermissionService.dynamicAuth(ctx, list);

        PageResult<List<SmsSignatureInfo>> pageResult = new PageResult<>();
        pageResult.setTotal(total);
        pageResult.setRows(list);

        return pageResult;
    }

    @Override
    public SmsSignatureInfo selectById(UserContext ctx, String id) throws Exception {
        SmsSignatureInfo info = smsSignatureMapper.selectByPrimaryKey(id);
        checkPermissionByProductAndDimGroup(ctx, info.getProduct_code(), info.getDim_group());
        return info;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public SmsSignatureInfo add(UserContext ctx, SmsSignatureInfo smsSignatureInfo) throws Exception {
        smsSignatureInfo.setId(null);
        smsSignatureInfo.setOwner(ctx.getOwner());
        smsSignatureInfo.setIs_delete(Const.NOT_DELETE);
        smsSignatureInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
        smsSignatureInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));

        if (StringUtils.isEmpty(smsSignatureInfo.getReport_status())) {
            smsSignatureInfo.setReport_status("0");
        }
        if (StringUtils.isEmpty(smsSignatureInfo.getStatus())) {
            smsSignatureInfo.setStatus("0");
        }

        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, smsSignatureInfo.getProduct_code(), smsSignatureInfo.getDim_group(), Const.ATTR_ACTIONS_ADD);

        smsSignatureMapper.insertSelective(smsSignatureInfo);
        return smsSignatureInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public SmsSignatureInfo update(UserContext ctx, SmsSignatureInfo smsSignatureInfo) throws Exception {
        SmsSignatureInfo oldInfo = smsSignatureMapper.selectByPrimaryKey(smsSignatureInfo.getId());

        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, smsSignatureInfo.getProduct_code(), smsSignatureInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, oldInfo.getProduct_code(), oldInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);

        smsSignatureInfo.setCreate_time(oldInfo.getCreate_time());
        smsSignatureInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        smsSignatureInfo.setIs_delete(Const.NOT_DELETE);
        smsSignatureMapper.updateByPrimaryKeySelective(smsSignatureInfo);

        return smsSignatureInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void delete(UserContext ctx, String[] ids) throws Exception {
        checkPermissionByProductAndDimGroup(ctx, smsSignatureMapper, smsSignatureMapper.getTable(), ids);

        smsSignatureMapper.deleteLogicByIds("sms_signature_info", ids, new Timestamp(System.currentTimeMillis()));
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public ReturnInfo report(UserContext ctx, String id) throws Exception {
        SmsSignatureInfo info = smsSignatureMapper.selectByPrimaryKey(id);
        if (info == null) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "签名不存在", null);
        }

        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, info.getProduct_code(), info.getDim_group(), Const.ATTR_ACTIONS_EDIT);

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
            if (info.getReport_msg_map().containsKey(channel.trim())) {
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
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void updateStatus(UserContext ctx, String id, String status) throws Exception {
        SmsSignatureInfo oldInfo = smsSignatureMapper.selectByPrimaryKey(id);
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, oldInfo.getProduct_code(), oldInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);

        oldInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        oldInfo.setStatus(status);
        smsSignatureMapper.updateByPrimaryKeySelective(oldInfo);
    }

    @Override
    public void downloadAuthDocument(HttpServletResponse response) {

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

    /**
     * 通过归属产品+归属组双重控制数据权限
     * @param ctx 用户上下文
     * @param criteria 查询条件
     */
    private void dynamicPermissionByProductAndGroup(UserContext ctx, Example.Criteria criteria) throws Exception {
        Map<String, List<String>> dimMap = zdhPermissionService.dynamicPermissionByProductAndGroup(ctx);
        criteria.andIn("dim_group", dimMap.getOrDefault("dim_groups", Lists.newArrayList(PERM_FILTER_NONE)));
        criteria.andIn("product_code", dimMap.getOrDefault("product_codes", Lists.newArrayList(PERM_FILTER_NONE)));
    }

    /**
     * 通过指定产品和用户组校验是否有对应权限
     * @param ctx 用户上下文
     * @param product_code 产品code
     * @param dim_group 维度-归属组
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
     * 通过主键查询信息,并验证是否有产品和用户组权限
     * 当前数据中不包含产品,用户组字段时,不校验权限
     * @param ctx 用户上下文
     * @param baseMapper 数据mapper
     * @param table 表名
     * @param ids 主键集合
     */
    private void checkPermissionByProductAndDimGroup(UserContext ctx, BaseMapper baseMapper, String table, String[] ids) throws Exception {
        Map<String, List<String>> dims = zdhPermissionService.dynamicPermissionByProductAndGroup(ctx);
        List<Map<String, Object>> list = baseMapper.selectListMapByIds(table, ids);
        if (list == null || list.size() == 0) {
            throw new Exception("权限验证,未找到相关数据信息");
        }
        for (Map<String, Object> objectMap : list) {
            if (objectMap.containsKey("product_code")) {
                String product_code = objectMap.getOrDefault("product_code", "").toString();
                if (!dims.get("product_codes").contains(product_code)) {
                    throw new Exception("无产品权限,产品code: " + product_code);
                }
            }
            if (objectMap.containsKey("dim_group")) {
                String dim_group = objectMap.getOrDefault("dim_group", "").toString();
                if (!dims.get("dim_groups").contains(dim_group)) {
                    throw new Exception("无归属组权限,归属组code: " + dim_group);
                }
            }
        }
    }

    /**
     * 返回 %conditon% 格式
     * @param condition
     * @return
     */
    private String getLikeCondition(String condition) {
        return "%" + condition + "%";
    }
}
