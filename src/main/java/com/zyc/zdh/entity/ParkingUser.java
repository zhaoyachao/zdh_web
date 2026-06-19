package com.zyc.zdh.entity;

import javax.persistence.Column;
import javax.persistence.Id;
import java.sql.Timestamp;

/**
 * 停车场用户实体类
 */
public class ParkingUser {

    @Id
    private String id;

    @Column(name = "user_name")
    private String user_name;  // 用户姓名

    @Column(name = "phone_number")
    private String phone_number;  // 手机号

    @Column(name = "plate_number")
    private String plate_number;  // 车牌号

    @Column(name = "address")
    private String address;  // 住址/房号

    @Column(name = "building_name")
    private String building_name;  // 关联的楼栋

    @Column(name = "parking_spot_id")
    private String parking_spot_id;  // 关联的车位ID

    @Column(name = "is_delete")
    private Integer is_delete;

    @Column(name = "create_time")
    private Timestamp create_time;

    @Column(name = "update_time")
    private Timestamp update_time;

    @Column(name = "remark")
    private String remark;

    @Column(name = "uid")
    private String uid;  // 外部用户ID（如微信openid等）

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUser_name() { return user_name; }
    public void setUser_name(String user_name) { this.user_name = user_name; }

    public String getPhone_number() { return phone_number; }
    public void setPhone_number(String phone_number) { this.phone_number = phone_number; }

    public String getPlate_number() { return plate_number; }
    public void setPlate_number(String plate_number) { this.plate_number = plate_number; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getBuilding_name() { return building_name; }
    public void setBuilding_name(String building_name) { this.building_name = building_name; }

    public String getParking_spot_id() { return parking_spot_id; }
    public void setParking_spot_id(String parking_spot_id) { this.parking_spot_id = parking_spot_id; }

    public Integer getIs_delete() { return is_delete; }
    public void setIs_delete(Integer is_delete) { this.is_delete = is_delete; }

    public Timestamp getCreate_time() { return create_time; }
    public void setCreate_time(Timestamp create_time) { this.create_time = create_time; }

    public Timestamp getUpdate_time() { return update_time; }
    public void setUpdate_time(Timestamp update_time) { this.update_time = update_time; }

    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }

    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }
}
