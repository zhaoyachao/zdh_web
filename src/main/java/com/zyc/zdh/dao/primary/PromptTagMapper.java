package com.zyc.zdh.dao.primary;

import com.zyc.notscan.base.BasePromptTagMapper;
import com.zyc.zdh.entity.PromptTagInfo;

/**
 * Prompt提示词标签mapper
 * 复杂过滤条件在service impl中通过tk.mybatis的Example实现
 */
public interface PromptTagMapper extends BasePromptTagMapper<PromptTagInfo> {

}
