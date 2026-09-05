package com.zyc.zdh.dao.primary;

import com.zyc.notscan.base.BaseParkingUserMapper;
import com.zyc.zdh.entity.ParkingUser;
import org.apache.ibatis.annotations.Select;

/**
 * 停车场用户Mapper接口
 */
public interface ParkingUserMapper extends BaseParkingUserMapper<ParkingUser> {

    @Select("SELECT * FROM parking_user WHERE uid = #{uid} AND is_delete = 0 LIMIT 1")
    ParkingUser selectByUid(String uid);

    @Select("SELECT * FROM parking_user WHERE phone_number = #{phone} AND is_delete = 0 LIMIT 1")
    ParkingUser selectByPhone(String phone);
}
