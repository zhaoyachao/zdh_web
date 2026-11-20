package com.zyc.zdh.dao.primary;

import com.zyc.notscan.base.BasePromptTemplateTagRelMapper;
import com.zyc.zdh.entity.PromptTemplateTagRel;

/**
 * Prompt提示词模板与标签绑定关系mapper
 * 复杂过滤条件在service impl中通过tk.mybatis的Example实现
 */
public interface PromptTemplateTagRelMapper extends BasePromptTemplateTagRelMapper<PromptTemplateTagRel> {

}
