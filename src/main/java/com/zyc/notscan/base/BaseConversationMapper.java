package com.zyc.notscan.base;

public interface BaseConversationMapper<T> extends com.zyc.notscan.BaseMapper<T> {
    @Override
    default String getTable(){
        return "cloud_conversation_info";
    }
}
