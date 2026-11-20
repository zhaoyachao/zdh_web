package com.zyc.notscan.base;

import com.zyc.notscan.BaseMapper;

public interface BasePromptTemplateTagRelMapper<T> extends BaseMapper<T> {
    @Override
    default String getTable(){
        return "prompt_template_tag_rel";
    }
}
