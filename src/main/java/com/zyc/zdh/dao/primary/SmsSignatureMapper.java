package com.zyc.zdh.dao.primary;

import com.zyc.notscan.base.BaseSmsSignatureMapper;
import com.zyc.zdh.entity.SmsSignatureInfo;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 短信签名 Mapper
 */
public interface SmsSignatureMapper extends BaseSmsSignatureMapper<SmsSignatureInfo> {

    @Select({
            "<script>",
            "select",
            "*",
            "from sms_signature_info",
            "where signature_code = #{signature_code}",
            "and is_delete=0 limit 1",
            "</script>"
    })
    public SmsSignatureInfo selectBySignatureCode(@Param("signature_code") String signature_code);
}
