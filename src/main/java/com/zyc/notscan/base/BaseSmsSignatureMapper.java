package com.zyc.notscan.base;

import com.zyc.notscan.BaseMapper;

/**
 * 短信签名 BaseMapper
 */
public interface BaseSmsSignatureMapper<T> extends BaseMapper<T> {
    @Override
    default String getTable(){
        return "sms_signature_info";
    }
}
