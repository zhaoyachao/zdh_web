package com.zyc.notscan.base;

import com.zyc.notscan.BaseMapper;

/**
 * BPMN 流程定义 BaseMapper
 */
public interface BaseBpmDefinitionMapper<T> extends BaseMapper<T> {
    @Override
    default String getTable(){
        return "bpm_definition_info";
    }
}
