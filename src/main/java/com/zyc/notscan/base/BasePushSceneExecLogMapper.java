package com.zyc.notscan.base;

import com.zyc.notscan.BaseMapper;

public interface BasePushSceneExecLogMapper<T> extends BaseMapper<T> {
    @Override
    default String getTable(){
        return "push_scene_exec_log";
    }
}