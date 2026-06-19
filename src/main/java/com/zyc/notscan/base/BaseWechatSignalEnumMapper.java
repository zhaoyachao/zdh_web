package com.zyc.notscan.base;

import com.zyc.notscan.BaseMapper;

public interface BaseWechatSignalEnumMapper<T> extends BaseMapper<T> {
    @Override
    default String getTable(){
        return "wechat_signal_enum";
    }
}
