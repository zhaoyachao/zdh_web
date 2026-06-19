package com.zyc.notscan.base;

import com.zyc.notscan.BaseMapper;

public interface BaseParkingSpotMapper<T> extends BaseMapper<T> {
    @Override
    default String getTable(){
        return "parking_spot";
    }
}