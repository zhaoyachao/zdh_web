package com.zyc.notscan.base;

public interface BaseKnowledgeFileMapper<T> extends com.zyc.notscan.BaseMapper<T> {
    @Override
    default String getTable(){
        return "knowledge_file_info";
    }
}
