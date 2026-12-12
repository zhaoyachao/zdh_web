package com.zyc.notscan.base;

import com.zyc.notscan.BaseMapper;

public interface BaseRiskLogMapper<T> extends BaseMapper<T> {
    @Override
    default String getTable(){
        return "risk_log";
    }
}