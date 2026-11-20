package com.zyc.notscan.base;

import com.zyc.notscan.BaseMapper;

public interface BasePromptTagMapper<T> extends BaseMapper<T> {
    @Override
    default String getTable(){
        return "prompt_tag_info";
    }
}
