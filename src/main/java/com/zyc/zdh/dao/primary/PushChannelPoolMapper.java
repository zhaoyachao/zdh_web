package com.zyc.zdh.dao.primary;

import com.zyc.notscan.base.BasePushChannelPoolMapper;
import com.zyc.zdh.entity.PushChannelPoolInfo;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface PushChannelPoolMapper extends BasePushChannelPoolMapper<PushChannelPoolInfo> {


    @Select({
            "<script>",
            "select",
            "*",
            "from push_channel_pool_info",
            "where pool_code = #{pool_code}",
            "and is_delete=0 limit 1",
            "</script>"
    })
    public PushChannelPoolInfo selectByPoolCode(@Param("pool_code") String pool_code);

}