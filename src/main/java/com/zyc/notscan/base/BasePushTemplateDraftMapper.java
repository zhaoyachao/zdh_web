package com.zyc.notscan.base;

import com.zyc.notscan.BaseMapper;

public interface BasePushTemplateDraftMapper<T> extends BaseMapper<T> {
    @Override
    default String getTable(){
        return "push_template_draft_info";
    }
}
