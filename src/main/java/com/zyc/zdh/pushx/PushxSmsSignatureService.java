package com.zyc.zdh.pushx;

import com.zyc.zdh.entity.SmsSignatureInfo;
import com.zyc.zdh.pushx.entity.SmsSignatureResponse;

/**
 * 短信签名通道商服务接口(联麓)
 */
public interface PushxSmsSignatureService {

    /**
     * 创建签名(提交报备)
     * @param channel 通道标识
     * @param signatureName 签名名称
     * @param signatureSource 签名来源
     * @param signaturePurpose 签名用途(0:自用,1:他用)
     * @param materialsConfig 报备材料JSON
     * @return 通道商响应
     */
    SmsSignatureResponse createSign(String channel, String signatureName, String signatureSource,
                                    String signaturePurpose, String materialsConfig, SmsSignatureInfo info);

    /**
     * 删除签名
     * @param channel 通道标识
     * @param signatureCode 签名编码(通道商返回的签名标识)
     * @return 通道商响应
     */
    SmsSignatureResponse deleteSign(String channel, String signatureCode);
}
