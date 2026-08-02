package com.zyc.zdh.entity;

import javax.persistence.Id;
import javax.persistence.Table;
import java.sql.Timestamp;

@Table(name = "geofence_task")
public class GeofenceTask extends BaseProductAuthInfo {

    /**
     * 主键ID
     */
    @Id
    private String id;

    /**
     * 围栏任务名称
     */
    private String task_name;

    /**
     * 产品code（权限控制）
     */
    private String product_code;

    /**
     * 围栏类型: adcode-行政区划(省市县区乡镇), polygon-坐标多边形, circle-圆形
     */
    private String fence_type;

    /**
     * 围栏数据(JSON格式)
     * adcode类型: {"adcodes":["110000","110101","110102"]}
     * polygon类型: {"paths":[[[lng,lat],[lng,lat],...], ...]}  (支持多个多边形)
     * circle类型: {"circles":[{"center":[lng,lat],"radius":1000}, ...]}  (支持多个圆形)
     *
     * 兼容旧格式:
     * polygon旧格式: {"paths":[[lng,lat],[lng,lat],...]}  (单个多边形)
     * circle旧格式: {"center":[lng,lat],"radius":1000}  (单个圆形)
     */
    private String fence_data;

    /**
     * 中心点坐标(用于地图默认定位), 格式: lng,lat
     */
    private String center_point;

    /**
     * 圆形围栏半径(米)，仅fence_type=circle时有效
     */
    private Double radius;

    /**
     * 状态: 0-启用, 1-停用
     */
    private String status;

    /**
     * Owner/负责人
     */
    private String owner;

    /**
     * 任务说明
     */
    private String task_desc;

    /**
     * 消息模板ID（关联push_template_info的id）
     */
    private String template_id;

    /**
     * 模板自定义参数(JSON格式)，如: {"param1":"value1","param2":"value2"}
     */
    private String template_params;

    /**
     * 删除标志:0-未删除,1-已删除
     */
    private String is_delete;

    /**
     * 创建时间
     */
    private Timestamp create_time;

    /**
     * 更新时间
     */
    private Timestamp update_time;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTask_name() { return task_name; }
    public void setTask_name(String task_name) { this.task_name = task_name; }

    public String getProduct_code() { return product_code; }
    public void setProduct_code(String product_code) { this.product_code = product_code; }

    public String getFence_type() { return fence_type; }
    public void setFence_type(String fence_type) { this.fence_type = fence_type; }

    public String getFence_data() { return fence_data; }
    public void setFence_data(String fence_data) { this.fence_data = fence_data; }

    public String getCenter_point() { return center_point; }
    public void setCenter_point(String center_point) { this.center_point = center_point; }

    public Double getRadius() { return radius; }
    public void setRadius(Double radius) { this.radius = radius; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getOwner() { return owner; }
    public void setOwner(String owner) { this.owner = owner; }

    public String getTask_desc() { return task_desc; }
    public void setTask_desc(String task_desc) { this.task_desc = task_desc; }

    public String getTemplate_id() { return template_id; }
    public void setTemplate_id(String template_id) { this.template_id = template_id; }

    public String getTemplate_params() { return template_params; }
    public void setTemplate_params(String template_params) { this.template_params = template_params; }

    public String getIs_delete() { return is_delete; }
    public void setIs_delete(String is_delete) { this.is_delete = is_delete; }

    public Timestamp getCreate_time() { return create_time; }
    public void setCreate_time(Timestamp create_time) { this.create_time = create_time; }

    public Timestamp getUpdate_time() { return update_time; }
    public void setUpdate_time(Timestamp update_time) { this.update_time = update_time; }
}
