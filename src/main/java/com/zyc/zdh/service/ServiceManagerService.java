package com.zyc.zdh.service;

import com.zyc.zdh.entity.CommonTreeInfo;

import java.util.List;
import java.util.Map;

/**
 * 智能营销-服务控制业务服务
 * 负责服务注册信息查询、实例明细查询、服务暂停/停止/重启、槽位与版本更新等redis操作
 */
public interface ServiceManagerService {

    /**
     * 查询服务列表
     * @return
     */
    List<CommonTreeInfo> serviceManagerList() throws Exception;

    /**
     * 查询服务实例明细
     * @param service_name 服务名
     * @return
     */
    List<Map<String, Object>> serviceManagerDetail(String service_name) throws Exception;

    /**
     * 暂停服务
     * @param service_name 服务名
     * @param instance_id 实例id
     */
    void serviceManagerSuspend(String service_name, String instance_id) throws Exception;

    /**
     * 停止服务
     * @param service_name 服务名
     * @param instance_id 实例id
     */
    void serviceManagerStop(String service_name, String instance_id) throws Exception;

    /**
     * 重启服务
     * @param service_name 服务名
     * @param instance_id 实例id
     */
    void serviceManagerRun(String service_name, String instance_id) throws Exception;

    /**
     * 更新slot
     * @param slot 槽位区间(分号分隔)
     * @param instance_id 实例id
     */
    void serviceManagerSlotUpdate(String slot, String instance_id) throws Exception;

    /**
     * 更新version
     * @param version_tag 版本标识
     * @param instance_id 实例id
     */
    void serviceManagerVersionUpdate(String version_tag, String instance_id) throws Exception;
}
