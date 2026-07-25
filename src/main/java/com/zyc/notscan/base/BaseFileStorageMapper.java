package com.zyc.notscan.base;

import com.zyc.notscan.BaseMapper;

public interface BaseFileStorageMapper<T> extends BaseMapper<T> {
    @Override
    default String getTable(){
        return "file_storage_info";
    }
}
