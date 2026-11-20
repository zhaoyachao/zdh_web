package com.zyc.zdh.dao.primary;

import com.zyc.notscan.base.BasePromptTemplateMapper;
import com.zyc.zdh.entity.PromptTemplateInfo;

/**
 * Prompt提示词模板mapper
 * 复杂过滤条件在service impl中通过tk.mybatis的Example实现
 */
public interface PromptTemplateMapper extends BasePromptTemplateMapper<PromptTemplateInfo> {

}
