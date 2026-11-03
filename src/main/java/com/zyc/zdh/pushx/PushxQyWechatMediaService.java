package com.zyc.zdh.pushx;

import com.zyc.zdh.entity.WechatMediaInfo;
import com.zyc.zdh.pushx.entity.WechatMediaResponse;

/**
 * 企业微信应用号素材服务
 */
public interface PushxQyWechatMediaService {

    public WechatMediaResponse addQyWechatMedia(WechatMediaInfo wechatMediaInfo);

    public WechatMediaResponse deleteQyWechatMedia(WechatMediaInfo wechatMediaInfo);
}
