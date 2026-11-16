package com.zyc.notscan.base;

public interface BaseConversationMessageMapper<T> extends com.zyc.notscan.BaseMapper<T> {
    @Override
    default String getTable(){
        return "cloud_conversation_message";
    }
}
