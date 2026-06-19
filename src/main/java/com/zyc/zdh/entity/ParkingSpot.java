package com.zyc.zdh.entity;

import javax.persistence.Column;
import javax.persistence.Id;
import java.sql.Timestamp;

/**
 * 停车位实体类
 */
public class ParkingSpot {

    @Id
    private String id;

    @Column(name = "spot_code")
    private String spot_code;  // 车位编号

    @Column(name = "spot_name")
    private String spot_name;  // 车位名称

    @Column(name = "building_name")
    private String building_name;  // 所属楼栋名称

    @Column(name = "floor")
    private String floor;  // 楼层

    @Column(name = "area")
    private String area;  // 区域/位置描述

    @Column(name = "position_x")
    private Integer position_x;  // X坐标（用于可视化）

    @Column(name = "position_y")
    private Integer position_y;  // Y坐标（用于可视化）

    @Column(name = "width")
    private Integer width;  // 车位宽度

    @Column(name = "height")
    private Integer height;  // 车位高度

    @Column(name = "status")
    private String status;  // 状态：0-空闲, 1-占用, 2-维护中, 3-已预订

    @Column(name = "owner_id")
    private String owner_id;  // 占用者ID（关联ParkingUser）

    @Column(name = "plate_number")
    private String plate_number;  // 车牌号

    @Column(name = "is_delete")
    private Integer is_delete;  // 删除标志

    @Column(name = "create_time")
    private Timestamp create_time;

    @Column(name = "update_time")
    private Timestamp update_time;

    @Column(name = "remark")
    private String remark;  // 备注

    @Column(name = "component_type")
    private String component_type;  // 组件类型：parking_spot, building, park, road, entrance, facility, label

    @Column(name = "spot_type")
    private String spot_type;  // 车位类型：charging(充电桩), 空(普通)

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getSpot_code() { return spot_code; }
    public void setSpot_code(String spot_code) { this.spot_code = spot_code; }

    public String getSpot_name() { return spot_name; }
    public void setSpot_name(String spot_name) { this.spot_name = spot_name; }

    public String getBuilding_name() { return building_name; }
    public void setBuilding_name(String building_name) { this.building_name = building_name; }

    public String getFloor() { return floor; }
    public void setFloor(String floor) { this.floor = floor; }

    public String getArea() { return area; }
    public void setArea(String area) { this.area = area; }

    public Integer getPosition_x() { return position_x; }
    public void setPosition_x(Integer position_x) { this.position_x = position_x; }

    public Integer getPosition_y() { return position_y; }
    public void setPosition_y(Integer position_y) { this.position_y = position_y; }

    public Integer getWidth() { return width; }
    public void setWidth(Integer width) { this.width = width; }

    public Integer getHeight() { return height; }
    public void setHeight(Integer height) { this.height = height; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getOwner_id() { return owner_id; }
    public void setOwner_id(String owner_id) { this.owner_id = owner_id; }

    public String getPlate_number() { return plate_number; }
    public void setPlate_number(String plate_number) { this.plate_number = plate_number; }

    public Integer getIs_delete() { return is_delete; }
    public void setIs_delete(Integer is_delete) { this.is_delete = is_delete; }

    public Timestamp getCreate_time() { return create_time; }
    public void setCreate_time(Timestamp create_time) { this.create_time = create_time; }

    public Timestamp getUpdate_time() { return update_time; }
    public void setUpdate_time(Timestamp update_time) { this.update_time = update_time; }

    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }

    public String getComponent_type() { return component_type; }
    public void setComponent_type(String component_type) { this.component_type = component_type; }

    public String getSpot_type() { return spot_type; }
    public void setSpot_type(String spot_type) { this.spot_type = spot_type; }
}
