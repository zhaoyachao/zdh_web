package com.zyc.zdh.service.impl;

import com.zyc.zdh.entity.CommonTreeInfo;
import com.zyc.zdh.service.BaseService;
import com.zyc.zdh.service.ServiceManagerService;
import com.zyc.zdh.shiro.RedisUtil;
import com.zyc.zdh.util.DateUtil;
import com.zyc.zdh.util.JsonUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 智能营销-服务控制业务实现
 */
@Service
public class ServiceManagerServiceImpl extends BaseService implements ServiceManagerService {

    public static String SERVICE_NAME_KEY = "ZDH_SERVER_MANAGER_SERVICE_NAME";

    public static String SERVICE_INSTANCE_KEY = "ZDH_SERVER_MANAGER_SERVICE_NAME:";

    public static String SERVICE_MODE_STOP = "stop";
    public static String SERVICE_MODE_SUSPEND = "suspend";
    public static String SERVICE_MODE_RUN = "run";

    @Autowired
    private RedisUtil redisUtil;

    @Override
    public List<CommonTreeInfo> serviceManagerList() throws Exception {
        List<CommonTreeInfo> commonTreeInfos = new ArrayList<>();
        Map<Object, Object> entries = redisUtil.getRedisTemplate().opsForHash().entries(SERVICE_NAME_KEY);
        Collection<Object> values = entries.keySet();

        if(values != null && values.size()>0){
            for (Object serviceName: values){
                CommonTreeInfo commonTreeInfo = CommonTreeInfo.build(serviceName.toString(), "#", serviceName.toString(), "1");
                commonTreeInfos.add(commonTreeInfo);
            }
        }

        return commonTreeInfos;
    }

    @Override
    public List<Map<String, Object>> serviceManagerDetail(String service_name) throws Exception {
        List<Map<String, Object>> serviceList = new ArrayList<>();

        Map<Object, Object> services = redisUtil.getRedisTemplate().opsForHash().entries(SERVICE_INSTANCE_KEY+""+service_name);
        for (Map.Entry<Object, Object> entry: services.entrySet()){

            Map<String, Object> jsonObject = JsonUtil.createEmptyMap();
            String instanceId = entry.getKey().toString();

            Object serviceConfStr = redisUtil.getRedisTemplate().opsForHash().get(instanceId, "service");
            if(serviceConfStr == null){
                continue;
            }

            Map<String, Object> serviceConf = JsonUtil.toJavaMap(serviceConfStr.toString());
            String host = serviceConf.getOrDefault("host", "").toString();
            String pid = serviceConf.getOrDefault("pid", "").toString();
            String register_time = serviceConf.getOrDefault("register_time", "").toString();
            String last_time = serviceConf.getOrDefault("last_time", "").toString();


            jsonObject.put("service_name", service_name);
            jsonObject.put("instance_id", instanceId);

            register_time = DateUtil.formatTime(new Timestamp(Long.valueOf(register_time)));
            String content = "注册时间: "+ register_time;

            if(!StringUtils.isEmpty(last_time)){
                last_time = DateUtil.formatTime(new Timestamp(Long.valueOf(last_time)));
            }

            content = content+" ,最后更新时间: "+last_time;

            Object status= redisUtil.getRedisTemplate().opsForHash().get(instanceId, "mode");
            if(status==null){
                status = "未知";
            }
            content = content+" ,当前服务状态: "+status.toString();

            //占用槽位
            Object slot= redisUtil.getRedisTemplate().opsForHash().get(instanceId, "slot");

            if(slot==null){
                slot = "未知";
            }
            jsonObject.put("slot_str", slot.toString());
            content = content+" ,服务槽位: "+slot.toString();


            //占用槽位
            Object task_num= redisUtil.getRedisTemplate().opsForHash().get(instanceId, "task_num");

            if(task_num==null){
                task_num = "0";
            }
            jsonObject.put("task_str", task_num.toString());
            content = content+" ,执行中任务数: "+task_num.toString();

            Object version_tag= redisUtil.getRedisTemplate().opsForHash().get(instanceId, "version_tag");

            if(version_tag==null){
                version_tag = "未知";
            }
            jsonObject.put("version_str", version_tag.toString());
            content = content+" ,版本标识: "+version_tag.toString();

            jsonObject.put("data_context", content);

            serviceList.add(jsonObject);
        }

        return serviceList;
    }

    @Override
    public void serviceManagerSuspend(String service_name, String instance_id) throws Exception {
        redisUtil.getRedisTemplate().opsForHash().put(instance_id, "mode",SERVICE_MODE_SUSPEND);
    }

    @Override
    public void serviceManagerStop(String service_name, String instance_id) throws Exception {
        redisUtil.getRedisTemplate().opsForHash().put(instance_id, "mode",SERVICE_MODE_STOP);
    }

    @Override
    public void serviceManagerRun(String service_name, String instance_id) throws Exception {
        redisUtil.getRedisTemplate().opsForHash().put(instance_id, "mode",SERVICE_MODE_RUN);
    }

    @Override
    public void serviceManagerSlotUpdate(String slot, String instance_id) throws Exception {
        String[] slots = slot.split(";");

        Object serviceStr = redisUtil.getRedisTemplate().opsForHash().get(instance_id, "service");
        if(serviceStr == null){
            throw new Exception("无法获取实例对应服务信息");
        }
        Map<String, Object> serviceConf = JsonUtil.toJavaMap(serviceStr.toString());
        String service_name = serviceConf.getOrDefault("service_name", "").toString();

        //检查非当前实例是否有重复slot
        Map<Object, Object> services = redisUtil.getRedisTemplate().opsForHash().entries(SERVICE_INSTANCE_KEY+""+service_name);
        for (Map.Entry<Object, Object> entry: services.entrySet()) {

            String instanceId = entry.getKey().toString();
            if(instanceId.equalsIgnoreCase(instance_id)){
                continue;
            }

            //任意的区间包含slots中值及可认为重复
            Object slotStr = redisUtil.getRedisTemplate().opsForHash().get(instanceId, "slot");
            if(slotStr == null){
                continue;
            }

            String[] runSlots = slotStr.toString().split(",");

            if(Integer.valueOf(runSlots[0]) >= Integer.valueOf(slots[0]) && Integer.valueOf(runSlots[1]) <= Integer.valueOf(slots[0])){
                throw new Exception("slot信息重复,命中实例: "+instanceId);
            }

            if(Integer.valueOf(runSlots[0]) >= Integer.valueOf(slots[1]) && Integer.valueOf(runSlots[1]) <= Integer.valueOf(slots[1])){
                throw new Exception("slot信息重复,命中实例: "+instanceId);
            }

        }

        redisUtil.getRedisTemplate().opsForHash().put(instance_id, "slot", slot.replaceAll(";", ","));
    }

    @Override
    public void serviceManagerVersionUpdate(String version_tag, String instance_id) throws Exception {
        Object serviceStr = redisUtil.getRedisTemplate().opsForHash().get(instance_id, "service");
        if(serviceStr == null){
            throw new Exception("无法获取实例对应服务信息");
        }

        redisUtil.getRedisTemplate().opsForHash().put(instance_id, "version_tag", version_tag);
    }
}
