package com.zyc.notscan.base;

import com.zyc.notscan.BaseMapper;

/**
 * BPMN 节点配置 BaseMapper
 */
public interface BaseBpmNodeConfigMapper<T> extends BaseMapper<T> {
    @Override
    default String getTable(){
        return "bpm_node_config_info";
    }
}
