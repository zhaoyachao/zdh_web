package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.ProcessFlowInfo;
import com.zyc.zdh.entity.PushTemplateDraftInfo;
import com.zyc.zdh.entity.PushTemplateInfo;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.pushx.entity.WechatTemplate;

import java.util.List;
import java.util.Map;

/**
 * push模板配置业务服务
 * 负责数据权限校验、模板列表/明细查询、模板新增/更新/删除、草稿保存与审批提交、审批回调、通道模板查询
 * 用户账号及相关信息通过UserContext传入
 */
public interface PushTemplateService {

    /**
     * push模板配置列表(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param context 关键字
     * @param product_code 产品code
     * @param dim_group 归属组code
     * @return
     */
    List<PushTemplateInfo> selectByParams(UserContext ctx, String context, String product_code, String dim_group) throws Exception;

    /**
     * push模板配置分页列表(含数据权限过滤, 动态权限与草稿审批状态填充)
     * @param ctx 用户上下文
     * @param context 关键字
     * @param product_code 产品code
     * @param dim_group 归属组code
     * @param limit 分页大小
     * @param offset 分页下标
     * @return
     */
    PageResult<List<PushTemplateInfo>> selectByParamsByPage(UserContext ctx, String context, String product_code, String dim_group, int limit, int offset) throws Exception;

    /**
     * push模板配置明细(含数据权限校验)
     * @param ctx 用户上下文
     * @param id 主键ID
     * @return
     */
    PushTemplateInfo selectById(UserContext ctx, String id) throws Exception;

    /**
     * push模板配置更新(含数据权限校验与模板id查重)
     * 模板id已存在时返回失败ReturnInfo
     * @param ctx 用户上下文
     * @param pushTemplateInfo 模板信息
     * @return
     */
    ReturnInfo<PushTemplateInfo> update(UserContext ctx, PushTemplateInfo pushTemplateInfo) throws Exception;

    /**
     * push模板配置新增(含数据权限校验与模板id查重), 并同步保存草稿
     * 模板id已存在时返回失败ReturnInfo
     * @param ctx 用户上下文
     * @param pushTemplateInfo 模板信息
     * @return
     */
    ReturnInfo<PushTemplateInfo> add(UserContext ctx, PushTemplateInfo pushTemplateInfo) throws Exception;

    /**
     * push模板配置删除(含数据权限校验, 逻辑删除)
     * @param ctx 用户上下文
     * @param ids id数组
     */
    void delete(UserContext ctx, String[] ids) throws Exception;

    /**
     * 查询模板的草稿信息
     * @param source_id 正式表记录id
     * @return
     */
    PushTemplateDraftInfo draftDetail(String source_id) throws Exception;

    /**
     * 保存模板草稿(编辑已生效模板时, 保存到草稿表)(含数据权限校验)
     * 草稿审批中时返回失败ReturnInfo
     * @param ctx 用户上下文
     * @param draftInfo 草稿信息
     * @return
     */
    ReturnInfo<PushTemplateDraftInfo> saveDraft(UserContext ctx, PushTemplateDraftInfo draftInfo) throws Exception;

    /**
     * 提交模板审批(将草稿状态改为审批中, 短信模板提交通道审批, 创建审批流)(含数据权限校验)
     * @param ctx 用户上下文
     * @param source_id 正式表记录id
     * @return
     */
    ReturnInfo<PushTemplateDraftInfo> submitApprove(UserContext ctx, String source_id) throws Exception;

    /**
     * 模板审批回调(由审批流调用)
     * 审批通过: 草稿内容覆盖到正式表; 审批拒绝: 草稿标记为审批失败
     * @param pfi 审批流程信息
     */
    void approveCallback(ProcessFlowInfo pfi);

    /**
     * 根据草稿ID查询模版详情(审批详情页使用)
     * @param draft_id 草稿ID
     * @return 草稿信息和原始模板信息
     */
    Map<String, Object> detailByDraft(String draft_id) throws Exception;

    /**
     * push模板配置新增版本(含数据权限校验)
     * @param ctx 用户上下文
     * @param id 正式表记录id
     * @return
     */
    PushTemplateInfo addVersion(UserContext ctx, String id) throws Exception;

    /**
     * 获取公众号模板(含数据权限校验)
     * @param ctx 用户上下文
     * @param wechatofficialaccount_channel_pool 通道池
     * @param template_id 微信公众号模板
     * @param template_type 模板类型, 1:普通模板,2:订阅模板,3:微信小程序模板,4:百度小程序模板,5:抖音小程序模板,6:支付宝小程序
     * @return
     */
    WechatTemplate selectWechatTemplate(UserContext ctx, String wechatofficialaccount_channel_pool, String template_id, String template_type) throws Exception;
}
