package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.PromptTemplateInfo;

import java.util.List;

/**
 * Prompt提示词管理业务服务
 * 负责提示词模板增删改查、标签字典管理、模板与标签绑定关系维护
 * 数据权限校验与业务逻辑在本服务实现, 用户账号及相关信息通过UserContext传入
 */
public interface PromptService {

    /**
     * 新增提示词(含数据权限校验与编码唯一性校验)
     * @param ctx 用户上下文
     * @param promptTemplateInfo 提示词信息
     * @return 新增后的提示词信息(含主键id)
     */
    PromptTemplateInfo addPrompt(UserContext ctx, PromptTemplateInfo promptTemplateInfo) throws Exception;

    /**
     * 更新提示词(含数据权限校验, 版本号自动+1)
     * @param ctx 用户上下文
     * @param promptTemplateInfo 提示词信息
     * @return
     */
    int updatePrompt(UserContext ctx, PromptTemplateInfo promptTemplateInfo) throws Exception;

    /**
     * 批量删除提示词(含数据权限校验, 逻辑删除, 同步逻辑删除绑定关系)
     * @param ctx 用户上下文
     * @param ids id数组
     * @return
     */
    int deletePrompts(UserContext ctx, String[] ids) throws Exception;

    /**
     * 根据id查询提示词明细(含数据权限校验)
     * @param ctx 用户上下文
     * @param id 主键ID
     * @return
     */
    PromptTemplateInfo detailPrompt(UserContext ctx, String id) throws Exception;

    /**
     * 根据条件分页查询提示词(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param prompt_name 提示词名称关键字
     * @param scene 场景
     * @param status 状态
     * @param tag_id 标签id
     * @param limit 分页大小
     * @param offset 偏移量
     * @return
     */
    PageResult<List<PromptTemplateInfo>> listPromptByPage(UserContext ctx, String prompt_name, String scene,
                                                          String status, String tag_id,
                                                          Integer limit, Integer offset) throws Exception;

    /**
     * 根据编码查询启用状态且未删除的提示词(供调度系统取用)
     * @param ctx 用户上下文
     * @param prompt_code 提示词编码
     * @return 查不到返回null
     */
    PromptTemplateInfo selectByCode(UserContext ctx, String prompt_code) throws Exception;
}
