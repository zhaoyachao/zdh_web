package com.zyc.notscan.base;

public interface BaseKnowledgeBaseMapper<T> extends com.zyc.notscan.BaseMapper<T> {
    @Override
    default String getTable(){
        return "knowledge_base_info";
    }
}
