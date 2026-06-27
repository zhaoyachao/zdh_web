package com.zyc.notscan.base;

import com.zyc.notscan.BaseMapper;

public interface BaseGeofenceTaskMapper<T> extends BaseMapper<T> {
    @Override
    default String getTable(){
        return "geofence_task";
    }
}
