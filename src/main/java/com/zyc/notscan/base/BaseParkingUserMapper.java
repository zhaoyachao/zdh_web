package com.zyc.notscan.base;

import com.zyc.notscan.BaseMapper;

public interface BaseParkingUserMapper<T> extends BaseMapper<T> {
    @Override
    default String getTable(){
        return "parking_user";
    }
}