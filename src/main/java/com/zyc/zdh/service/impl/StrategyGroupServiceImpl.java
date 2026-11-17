package com.zyc.zdh.service.impl;

import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.StrategyGroupInstanceMapper;
import com.zyc.zdh.dao.primary.StrategyGroupLogMapper;
import com.zyc.zdh.dao.primary.StrategyGroupMapper;
import com.zyc.zdh.dao.primary.StrategyInstanceMapper;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.entity.StrategyGroupInfo;
import com.zyc.zdh.entity.StrategyGroupInstance;
import com.zyc.zdh.entity.StrategyGroupLog;
import com.zyc.zdh.entity.StrategyInstance;
import com.zyc.zdh.job.InstanceType;
import com.zyc.zdh.job.JobDigitalMarket;
import com.zyc.zdh.job.JobStatus;
import com.zyc.zdh.job.ScheduleSource;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.quartz.QuartzManager2;
import com.zyc.zdh.service.FileStorageFactory;
import com.zyc.zdh.service.StrategyGroupService;
import com.zyc.zdh.service.ZdhPermissionService;
import com.zyc.zdh.shiro.RedisUtil;
import com.zyc.zdh.util.ConfigUtil;
import com.zyc.zdh.util.Const;
import com.zyc.zdh.util.DAG;
import com.zyc.zdh.util.DateUtil;
import com.zyc.zdh.util.JsonUtil;
import com.zyc.zdh.util.LogUtil;
import com.zyc.zdh.util.MapStructMapper;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.session.RowBounds;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;

import javax.servlet.http.HttpServletResponse;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.IOException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 智能营销-策略组业务实现
 */
@Service
public class StrategyGroupServiceImpl implements StrategyGroupService {

    /**
     * 数据权限过滤:无权限时用于占位过滤的值(不存在的维度值,保证查询结果为空)
     */
    private static final String PERM_FILTER_NONE = "-1";

    private static List<String> delRunJsmindDataKeys = Lists.newArrayList(Const.STRATEGY_INSTANCE_SUCCESS_NUM, Const.STRATEGY_INSTANCE_FAILED_NUM,
            Const.STRATEGY_INSTANCE_RETRY_COUNT, Const.STRATEGY_INSTANCE_DOUBLECHECK_TIME, Const.STRATEGY_INSTANCE_ASYNC_TASK_ID,
            Const.STRATEGY_INSTANCE_ASYNC_TASK_STATUS, Const.STRATEGY_INSTANCE_ASYNC_TASK_EXT, Const.STRATEGY_INSTANCE_FILE_TOKEN);

    @Autowired
    private StrategyGroupMapper strategyGroupMapper;

    @Autowired
    private StrategyGroupInstanceMapper strategyGroupInstanceMapper;

    @Autowired
    private StrategyInstanceMapper strategyInstanceMapper;

    @Autowired
    private QuartzManager2 quartzManager2;

    @Autowired
    private ZdhPermissionService zdhPermissionService;

    @Autowired
    private RedisUtil redisUtil;

    @Autowired
    private StrategyGroupLogMapper strategyGroupLogMapper;

    @Autowired
    private FileStorageFactory fileStorageFactory;

    @Override
    public PageResult<List<StrategyGroupInfo>> strategyGroupList(UserContext ctx, String group_context, String product_code, String dim_group, int limit, int offset) throws Exception {
        Example example=new Example(StrategyGroupInfo.class);
        Example.Criteria criteria=example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        //动态增加数据权限控制
        dynamicPermissionByProductAndGroup(ctx, criteria);

        if(!StringUtils.isEmpty(product_code)){
            criteria.andEqualTo("product_code", product_code);
        }
        if(!StringUtils.isEmpty(dim_group)){
            criteria.andEqualTo("dim_group", dim_group);
        }

        Example.Criteria criteria2=example.createCriteria();
        if(!StringUtils.isEmpty(group_context)){
            criteria2.orLike("group_context", getLikeCondition(group_context));
            criteria2.orLike("id", getLikeCondition(group_context));
            criteria2.orLike("jsmind_data", getLikeCondition(group_context));
            example.and(criteria2);
        }
        example.setOrderByClause("id desc");
        RowBounds rowBounds=new RowBounds(offset,limit);
        int total = strategyGroupMapper.selectCountByExample(example);

        List<StrategyGroupInfo> strategyGroupInfos = strategyGroupMapper.selectByExampleAndRowBounds(example, rowBounds);
        zdhPermissionService.dynamicAuth(ctx, strategyGroupInfos);

        PageResult<List<StrategyGroupInfo>> pageResult=new PageResult<>();
        pageResult.setTotal(total);
        pageResult.setRows(strategyGroupInfos);

        return pageResult;
    }

    @Override
    public StrategyGroupInfo strategyGroupDetail(UserContext ctx, String id) throws Exception {
        StrategyGroupInfo strategyGroupInfo = strategyGroupMapper.selectByPrimaryKey(id);
        checkPermissionByProductAndDimGroup(ctx, strategyGroupInfo.getProduct_code(), strategyGroupInfo.getDim_group());
        return strategyGroupInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public StrategyGroupInfo strategyGroupUpdate(UserContext ctx, StrategyGroupInfo strategyGroupInfo) throws Exception {
        StrategyGroupInfo oldStrategyGroupInfo = strategyGroupMapper.selectByPrimaryKey(strategyGroupInfo.getId());

        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, strategyGroupInfo.getProduct_code(), strategyGroupInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, oldStrategyGroupInfo.getProduct_code(), oldStrategyGroupInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);

        //strategyGroupInfo.setRule_json(jsonArray.toJSONString());
        strategyGroupInfo.setOwner(oldStrategyGroupInfo.getOwner());
        strategyGroupInfo.setMisfire(oldStrategyGroupInfo.getMisfire());
        strategyGroupInfo.setSchedule_source(oldStrategyGroupInfo.getSchedule_source());
        strategyGroupInfo.setUse_quartz_time(oldStrategyGroupInfo.getUse_quartz_time());
        strategyGroupInfo.setCreate_time(oldStrategyGroupInfo.getCreate_time());
        strategyGroupInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        strategyGroupInfo.setIs_delete(Const.NOT_DELETE);
        strategyGroupMapper.updateByPrimaryKeySelective(strategyGroupInfo);

        return strategyGroupInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void strategyGroupAdd(UserContext ctx, StrategyGroupInfo strategyGroupInfo) throws Exception {
        strategyGroupInfo.setId(SnowflakeIdWorker.getInstance().nextId()+"");
        strategyGroupInfo.setOwner(ctx.getOwner());
        strategyGroupInfo.setIs_delete(Const.NOT_DELETE);
        strategyGroupInfo.setMisfire("0");
        strategyGroupInfo.setSchedule_source(ScheduleSource.SYSTEM.getCode());
        strategyGroupInfo.setUse_quartz_time(Const.OFF);
        strategyGroupInfo.setTime_diff("0");
        strategyGroupInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
        strategyGroupInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));

        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, strategyGroupInfo.getProduct_code(), strategyGroupInfo.getDim_group(), Const.ATTR_ACTIONS_ADD);

        strategyGroupMapper.insertSelective(strategyGroupInfo);
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void strategyGroupDelete(UserContext ctx, String[] ids) throws Exception {
        zdhPermissionService.checkAttrPermissionByIds(ctx, strategyGroupMapper, strategyGroupMapper.getTable(), ids, Const.ATTR_ACTIONS_DEL);
        strategyGroupMapper.deleteLogicByIds(strategyGroupMapper.getTable(),ids, new Timestamp(System.currentTimeMillis()));
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void strategyGroupTaskExecute(StrategyGroupInfo strategyGroupInfo) throws Exception {
        StrategyGroupInfo sgi=strategyGroupMapper.selectByPrimaryKey(strategyGroupInfo.getId());
        sgi.setStart_time(strategyGroupInfo.getStart_time());
        sgi.setCur_time(strategyGroupInfo.getStart_time());

        StrategyGroupInstance strategyGroupInstance = new StrategyGroupInstance();
        //BeanUtils.copyProperties(strategyGroupInstance, sgi);
        strategyGroupInstance = MapStructMapper.INSTANCE.strategyGroupInfoToStrategyGroupInstance(sgi);

        strategyGroupInstance.setId(SnowflakeIdWorker.getInstance().nextId() + "");

        strategyGroupInstance.setStrategy_group_id(strategyGroupInfo.getId());
        strategyGroupInstance.setStatus(JobStatus.NON.getValue());
        strategyGroupInstance.setSchedule_source(ScheduleSource.MANUAL.getCode());
        strategyGroupInstance.setRun_time(new Timestamp(System.currentTimeMillis()));//实例开始时间
        strategyGroupInstance.setCreate_time(new Timestamp(System.currentTimeMillis()));
        strategyGroupInstance.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        strategyGroupInstance.setMisfire("0");
        if(strategyGroupInstance.getGroup_type().equalsIgnoreCase(Const.STRATEGY_GROUP_TYPE_OFFLINE)){
            strategyGroupInstance.setSmall_flow_rate("1,100");
        }

        strategyGroupInstanceMapper.insertSelective(strategyGroupInstance);

        List<StrategyInstance> strategyInstances=JobDigitalMarket.sub_strategy_instance(strategyGroupInstance, null);

        strategyGroupInstance.setStatus(JobStatus.CREATE.getValue());
        strategyGroupInstanceMapper.updateStatus2Create(new String[]{strategyGroupInstance.getId()});
    }

    @Override
    public PageResult<List<StrategyGroupInstance>> strategyGroupInstanceList(String group_id, String group_context, int limit, int offset) throws Exception {
        StrategyGroupInstance strategyGroupInstance = new StrategyGroupInstance();
        Example example = new Example(strategyGroupInstance.getClass());
        List<StrategyGroupInstance> strategyGroupInstances = new ArrayList<>();
        Example.Criteria cri = example.createCriteria();
        cri.andEqualTo("strategy_group_id", group_id);
        if (!StringUtils.isEmpty(group_context)) {
            Example.Criteria cri2 = example.and();
            cri2.andLike("group_context", getLikeCondition(group_context));
            cri2.orLike("jsmind_data", getLikeCondition(group_context));
            cri2.orLike("run_jsmind_data", getLikeCondition(group_context));
            cri2.orLike("owner", getLikeCondition(group_context));
        }


        example.setOrderByClause("create_time desc");
        RowBounds rowBounds=new RowBounds(offset,limit);
        int total = strategyGroupInstanceMapper.selectCountByExample(example);

        strategyGroupInstances = strategyGroupInstanceMapper.selectByExampleAndRowBounds(example, rowBounds);

        //遍历小流量是否同步
        Map<String, Object> tmp = new HashMap<>();
        String small_flow_key = "small_flow_rate_"+group_id;
        Object small_flow_value = redisUtil.get(small_flow_key);
        if(small_flow_value != null){
            tmp = JsonUtil.toJavaMap(small_flow_value.toString());
        }
        for(StrategyGroupInstance sgi: strategyGroupInstances){
            if(!StringUtils.isEmpty(sgi.getGroup_type()) && sgi.getGroup_type().equalsIgnoreCase(Const.STRATEGY_GROUP_TYPE_ONLINE)){
                if(tmp.containsKey(sgi.getId())){
                    sgi.setSmall_flow_status(Const.ON);
                }else{
                    sgi.setSmall_flow_status(Const.OFF);
                }
            }
            if(sgi.getGroup_type().equalsIgnoreCase(Const.STRATEGY_GROUP_TYPE_OFFLINE)){
                sgi.setSmall_flow_status(Const.ON);
            }
        }

        PageResult<List<StrategyGroupInstance>> pageResult=new PageResult<>();
        pageResult.setTotal(total);
        pageResult.setRows(strategyGroupInstances);

        return pageResult;
    }

    @Override
    public StrategyGroupInstance strategyGroupInstanceList2(String id) throws Exception {
        StrategyGroupInstance strategyGroupInstance = strategyGroupInstanceMapper.selectByPrimaryKey(id);

        return strategyGroupInstance;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public StrategyGroupInstance strategyGroupInstanceUpdate(UserContext ctx, StrategyGroupInstance strategyGroupInstance) throws Exception {
        StrategyGroupInstance newStrategyGroupInstance = new StrategyGroupInstance();
        StrategyGroupInstance oldStrategyGroupInstance = strategyGroupInstanceMapper.selectByPrimaryKey(strategyGroupInstance.getId());

        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, oldStrategyGroupInstance.getProduct_code(), oldStrategyGroupInstance.getDim_group(), Const.ATTR_ACTIONS_EDIT);

        newStrategyGroupInstance.setStart_time(strategyGroupInstance.getStart_time());
        newStrategyGroupInstance.setEnd_time(strategyGroupInstance.getEnd_time());
        newStrategyGroupInstance.setExpr(strategyGroupInstance.getExpr());
        newStrategyGroupInstance.setTime_diff(strategyGroupInstance.getTime_diff());
        newStrategyGroupInstance.setPriority(strategyGroupInstance.getPriority());
        newStrategyGroupInstance.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        newStrategyGroupInstance.setId(oldStrategyGroupInstance.getId());

        strategyGroupInstanceMapper.updateByPrimaryKeySelective(newStrategyGroupInstance);

        return newStrategyGroupInstance;
    }

    @Override
    public List<StrategyInstance> strategyInstanceList(String strategy_group_instance_id, String status) throws Exception {
        List<StrategyInstance> strategyGroupInstances = strategyInstanceMapper.selectByGroupInstanceId(strategy_group_instance_id, status);
        return strategyGroupInstances;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void strategyGroupInstanceRestart(UserContext ctx, String id) throws Exception {
        StrategyGroupInstance strategyGroupInstance = strategyGroupInstanceMapper.selectByPrimaryKey(id);

        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, strategyGroupInstance.getProduct_code(), strategyGroupInstance.getDim_group(), Const.ATTR_ACTIONS_EDIT);

        //策略信息按原始数据恢复
        String run_jsmind_data = strategyGroupInstance.getRun_jsmind_data();
        Map<String, Object> run_jsmind_data_map = JsonUtil.toJavaMap(run_jsmind_data);
        List<Map<String, Object>> tasks = (List<Map<String, Object>>)run_jsmind_data_map.get("tasks");
        Map<String, Map<String, Object>> taskMap = new HashMap<>();
        for (Map<String, Object> task: tasks){
            taskMap.put(task.get("id").toString(), task);
        }

        List<StrategyInstance> strategyInstances = strategyInstanceMapper.selectByGroupInstanceId(id, null);

        for (StrategyInstance strategyInstance: strategyInstances){
            boolean is_update = true;
            String strategy_id = strategyInstance.getStrategy_id();
            Map<String, Object> stringObjectMap = taskMap.get(strategy_id);
            Map<String, Object> run_jsmind_data2 = JsonUtil.toJavaMap(strategyInstance.getRun_jsmind_data());

            //重置执行中产生的信息
            for(String rk: delRunJsmindDataKeys){
                run_jsmind_data2.remove(rk);
            }

            strategyInstance.setRun_jsmind_data(JsonUtil.formatJsonString(run_jsmind_data2));

            //恢复任务本来配置
            if(!strategyInstance.getIs_disenable().equalsIgnoreCase(stringObjectMap.getOrDefault("is_disenable", "false").toString())){
                strategyInstance.setIs_disenable(stringObjectMap.getOrDefault("is_disenable", "false").toString());
            }

            if(is_update){
                strategyInstance.setUpdate_time(new Timestamp(System.currentTimeMillis()));
                strategyInstanceMapper.updateByPrimaryKeySelective(strategyInstance);
            }

        }

        int result = strategyGroupInstanceMapper.updateGroupInstanceStatus2Create(new String[]{id}, DateUtil.getCurrentTime());

        if(result <= 0){
            throw new Exception("未找到更新的实例");
        }
        JobDigitalMarket.insertLog(strategyGroupInstance, "INFO", "组实例重启");
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public List<StrategyInstance> retryStrategyGroupInstance(String strategy_group_instance_id, String[] sub_tasks) throws Exception {
        List<StrategyInstance> strategyInstances = strategyInstanceMapper.selectByGroupInstanceId(strategy_group_instance_id, null);
        List<String> ids=new ArrayList<>();
        List<StrategyInstance> manualConfirmStrategys=new ArrayList<>();
        for (StrategyInstance strategyInstance:strategyInstances){
            String divId = JsonUtil.toJavaMap(strategyInstance.getRun_jsmind_data()).getOrDefault("divId", "").toString();
            if(Arrays.asList(sub_tasks).contains(divId)){
                ids.add(strategyInstance.getId());
                if(strategyInstance.getInstance_type().equalsIgnoreCase(InstanceType.MANUAL_CONFIRM.getCode())){
                    strategyInstance.setIs_disenable("false");
                    strategyInstance.setStatus( JobStatus.CREATE.getValue());
                    Map<String, Object> jsonObject = JsonUtil.toJavaMap(strategyInstance.getRun_jsmind_data());
                    jsonObject.put("is_disenable","false");
                    strategyInstance.setRun_jsmind_data(JsonUtil.formatJsonString(jsonObject));
                    manualConfirmStrategys.add(strategyInstance);
                }
            }
        }

        if(ids.size()<=0){
            throw new Exception("无法找到对应的子策略重试,请检查是否有正确选择策略实例");
        }

        for (StrategyInstance strategyInstance:strategyInstances){
            //重置执行中产生的信息
            Map<String, Object> stringObjectMap = JsonUtil.toJavaMap(strategyInstance.getRun_jsmind_data());
            if(ids.contains(strategyInstance.getId())){
                for(String rk: delRunJsmindDataKeys){
                    stringObjectMap.remove(rk);
                }
            }

            StrategyInstance instance = new StrategyInstance();
            instance.setId(strategyInstance.getId());
            instance.setRun_jsmind_data(JsonUtil.formatJsonString(stringObjectMap));
            instance.setUpdate_time(new Timestamp(System.currentTimeMillis()));
            strategyInstanceMapper.updateByPrimaryKeySelective(instance);
        }

        strategyInstanceMapper.updateStatusByIds(ids.toArray(new String[]{}), JobStatus.CREATE.getValue(), DateUtil.getCurrentTime());
        if(manualConfirmStrategys.size()>0){
            for (StrategyInstance strategyInstance: manualConfirmStrategys){
                strategyInstanceMapper.updateByPrimaryKeySelective(strategyInstance);
            }
        }
        strategyGroupInstanceMapper.updateStatusById3(JobStatus.SUB_TASK_DISPATCH.getValue(), DateUtil.getCurrentTime(), strategy_group_instance_id);
        return strategyInstances;
    }

    @Override
    public String getStrategyTaskDownload(String id) throws Exception {
        //根据id 获取策略任务信息
        StrategyInstance strategyInstance = strategyInstanceMapper.selectByPrimaryKey(id);
        Map<String, Object> run_jsmind_data = JsonUtil.toJavaMap(strategyInstance.getRun_jsmind_data());

        String url = run_jsmind_data.getOrDefault(Const.STRATEGY_INSTANCE_FILE_TOKEN, "").toString();

        return url;
    }

    @Override
    public void strategyTaskDownload(HttpServletResponse response, String id) throws Exception {
        response.setHeader("content-type", "text/html;charset=UTF-8");

        response.setContentType("text/html;charset=UTF-8");
        InputStream bis = null;
        OutputStream os = null;
        try{
            //根据id 获取策略任务信息
            StrategyInstance strategyInstance = strategyInstanceMapper.selectByPrimaryKey(id);
            String cur_date = DateUtil.format(strategyInstance.getCur_time());

            String fileName = strategyInstance.getId();
            byte[] buff = new byte[4096];
            response.setHeader("Content-Disposition", "attachment;filename=" + java.net.URLEncoder.encode("日志_"+ cur_date +"_"+ strategyInstance.getStrategy_context() + ".log", Const.UTF_8));

            Map<String, Object> run_jsmind_data = JsonUtil.toJavaMap(strategyInstance.getRun_jsmind_data());
            String url = run_jsmind_data.getOrDefault(Const.STRATEGY_INSTANCE_FILE_TOKEN, "").toString();

            File logFile = new File(url);
            //判断是本地存储
            if(logFile.exists()){
                os = response.getOutputStream();
                bis = new BufferedInputStream(new FileInputStream(logFile));
                int i = bis.read(buff);
                while (i != -1) {
                    os.write(buff, 0, buff.length);
                    os.flush();
                    i = bis.read(buff);
                }
            }else{
                byte[] buff1 = fileStorageFactory.getByType(ConfigUtil.getValue(ConfigUtil.FILE_STORAGE_TYPE)).download(url);
                os = response.getOutputStream();
                os.write(buff1, 0, buff1.length);
                os.flush();
            }
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
        }finally {
            if(os != null){
                try {
                    os.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }

            if(bis != null){
                try {
                    bis.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public StrategyGroupInstance smallFlowRateUpdate(String id, String small_flow_rate) throws Exception {
        StrategyGroupInstance oldStrategyGroupInstance = strategyGroupInstanceMapper.selectByPrimaryKey(id);

        //strategyGroupInfo.setRule_json(jsonArray.toJSONString());

        oldStrategyGroupInstance.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        oldStrategyGroupInstance.setSmall_flow_rate(small_flow_rate.replace(";",","));

        strategyGroupInstanceMapper.updateByPrimaryKeySelective(oldStrategyGroupInstance);

        return oldStrategyGroupInstance;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void smallFlowRateRefash(String[] ids) throws Exception {
        Example example = new Example(StrategyGroupInstance.class);

        Example.Criteria criteria = example.createCriteria();

        criteria.andIn("id", Lists.newArrayList(ids));
        List<StrategyGroupInstance> strategyGroupInstances = strategyGroupInstanceMapper.selectByExample(example);

        String strategyGroupId="";
        Map<String, String> tmp = new HashMap<>();

        for (StrategyGroupInstance strategyGroupInstance: strategyGroupInstances){
            strategyGroupId = strategyGroupInstance.getStrategy_group_id();
            tmp.put(strategyGroupInstance.getId(), strategyGroupInstance.getSmall_flow_rate());
        }
        redisUtil.set("small_flow_rate_"+strategyGroupId, JsonUtil.formatJsonString(tmp));
    }

    @Override
    public void killJobGroup(String id) throws Exception {
        //执行中,跳过,失败的任务保留,其余策略状态都改为已杀死,策略组实例改为kill杀死中
        strategyGroupInstanceMapper.updateStatusById3(JobStatus.KILL.getValue(),DateUtil.getCurrentTime(), id);
        strategyInstanceMapper.updateStatusKilledByGroupInstanceId(id,JobStatus.KILLED.getValue());
        strategyInstanceMapper.updateStatusKillByGroupInstanceId(id,JobStatus.KILL.getValue());
    }

    @Override
    public void killStrategy(String id) throws Exception {
        //此处直接设置为已杀死,后续带优化
        strategyInstanceMapper.updateStatusKillByIds(new String[]{id});
    }

    @Override
    public void strategySkip(String id) throws Exception {
        StrategyInstance strategyInstance = strategyInstanceMapper.selectByPrimaryKey(id);

        StrategyGroupInstance strategyGroupInstance = strategyGroupInstanceMapper.selectByPrimaryKey(strategyInstance.getGroup_instance_id());
        //此处需要修改策略实例状态新建,策略组状态新建
        strategyInstance.setStatus(JobStatus.CREATE.getValue());
        String run_jsmind_data = strategyInstance.getRun_jsmind_data();
        Map<String, Object> jsonObject = JsonUtil.toJavaMap(run_jsmind_data);
        jsonObject.put("is_disenable","true");
        for(String rk: delRunJsmindDataKeys){
            jsonObject.remove(rk);
        }
        strategyInstance.setRun_jsmind_data(JsonUtil.formatJsonString(jsonObject));
        strategyInstance.setIs_disenable("true");
        strategyInstanceMapper.updateByPrimaryKeySelective(strategyInstance);
        if(strategyGroupInstance.getGroup_type().equalsIgnoreCase("offline")){
            strategyGroupInstanceMapper.updateStatusById3(JobStatus.CREATE.getValue(), DateUtil.getCurrentTime(),strategyInstance.getGroup_instance_id());
        }
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void strategyRetry(String id, String downstream) throws Exception {
        StrategyInstance strategyInstance = strategyInstanceMapper.selectByPrimaryKey(id);


        DAG dag=new DAG();
        String group_instance_id=strategyInstance.getGroup_instance_id();
        List<StrategyInstance> strategyInstanceList2=strategyInstanceMapper.selectByGroupInstanceId(group_instance_id, null);
        Map<String,StrategyInstance> dagStrategyInstance=new HashMap<>();
        //此处必须使用group_instance_id实例id查询,因可能有策略实例已完成
        for(StrategyInstance t2 :strategyInstanceList2){
            dagStrategyInstance.put(t2.getId(), t2);
            if(t2.getGroup_instance_id().equalsIgnoreCase(group_instance_id)) {
                String pre_tasks2=t2.getPre_tasks();
                if (!StringUtils.isEmpty(pre_tasks2)) {
                    String[] task_ids = pre_tasks2.split(",");
                    for (String instance_id:task_ids){
                        dag.addEdge(instance_id, t2.getId());
                    }
                }
            }
        }
        Set children = Sets.newHashSet();
        if(!StringUtils.isEmpty(downstream) && downstream.equalsIgnoreCase("true")){
            children = dag.getAllChildren(id);
        }
        children.add(id);
        String[] strChildrens = Iterables.toArray(
                Iterables.transform(children, obj -> obj != null ? obj.toString() : null),
                String.class
        );

        //重试时-重置重试次数
        for(String idstr: strChildrens){
            Map<String, Object> stringObjectMap = JsonUtil.toJavaMap(dagStrategyInstance.get(idstr).getRun_jsmind_data());
            if(stringObjectMap.containsKey(Const.STRATEGY_INSTANCE_RETRY_COUNT)){
                stringObjectMap.remove(Const.STRATEGY_INSTANCE_RETRY_COUNT);
                StrategyInstance instance = new StrategyInstance();
                instance.setId(idstr);
                instance.setRun_jsmind_data(JsonUtil.formatJsonString(stringObjectMap));
                instance.setUpdate_time(new Timestamp(System.currentTimeMillis()));
                strategyInstanceMapper.updateByPrimaryKeySelective(instance);
            }
        }

        strategyInstanceMapper.updateStatusByIds(strChildrens,JobStatus.CREATE.getValue(), DateUtil.getCurrentTime());
        strategyGroupInstanceMapper.updateStatusById3(JobStatus.SUB_TASK_DISPATCH.getValue(), DateUtil.getCurrentTime(), strategyInstance.getGroup_instance_id());
    }

    @Override
    public ReturnInfo strategyGroupExecuteQuartz(String id, String reset) throws Exception {
        StrategyGroupInfo strategyGroupInfo = strategyGroupMapper.selectByPrimaryKey(id);
        ReturnInfo result= null;
        try {
            //添加调度器并更新quartzjobinfo
            quartzManager2.addTaskToQuartz(strategyGroupInfo);
            result = ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(),"调度开启成功",null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            result=ReturnInfo.build(RETURN_CODE.FAIL.getCode(),"调度开启失败",e);

        }


        return result;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void strategyGroupQuartzPause(UserContext ctx, StrategyGroupInfo strategyGroupInfo) throws Exception {
        if (strategyGroupInfo.getStatus().equals(JobStatus.RUNNING.getValue())) {
            //需要恢复暂停任务
            quartzManager2.resumeTask(strategyGroupInfo);
            strategyGroupMapper.updateByPrimaryKeySelective(strategyGroupInfo);
        } else {
            //暂停任务,//状态在pauseTask 方法中修改
            quartzManager2.pauseTask(strategyGroupInfo);
        }
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void strategyGroupQuartzDel(StrategyGroupInfo strategyGroupInfo) throws Exception {
        quartzManager2.deleteTask(strategyGroupInfo);
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void strategyInstancePriority(String[] ids, String priority) throws Exception {
        StrategyInstance strategyInstance = new StrategyInstance();
        strategyInstance.setPriority(priority);

        Example example = new Example(StrategyInstance.class);

        Example.Criteria criteria = example.createCriteria();

        criteria.andIn("group_instance_id", Lists.newArrayList(ids));

        strategyInstanceMapper.updateByExampleSelective(strategyInstance, example);
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void strategyGroupVersionAdd(UserContext ctx, StrategyGroupInfo strategyGroupInfo) throws Exception {
        StrategyGroupInfo oldStrategyGroupInfo = strategyGroupMapper.selectByPrimaryKey(strategyGroupInfo.getId());

        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, strategyGroupInfo.getProduct_code(), strategyGroupInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, oldStrategyGroupInfo.getProduct_code(), oldStrategyGroupInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);

        //strategyGroupInfo.setRule_json(jsonArray.toJSONString());
        strategyGroupInfo.setOwner(oldStrategyGroupInfo.getOwner());
        strategyGroupInfo.setMisfire(oldStrategyGroupInfo.getMisfire());
        strategyGroupInfo.setSchedule_source(oldStrategyGroupInfo.getSchedule_source());
        strategyGroupInfo.setUse_quartz_time(oldStrategyGroupInfo.getUse_quartz_time());
        strategyGroupInfo.setCreate_time(oldStrategyGroupInfo.getCreate_time());
        strategyGroupInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        strategyGroupInfo.setIs_delete(Const.NOT_DELETE);

        StrategyGroupLog strategyGroupLog = new StrategyGroupLog();
        strategyGroupLog.setLog_type("strategy_group");
        strategyGroupLog.setLog_object_id(Long.valueOf(strategyGroupInfo.getId()));

        //此处必须设置同步
        synchronized (strategyGroupInfo.getId().intern()){
            Integer log_version = strategyGroupLogMapper.selectMaxLogVersion("strategy_group", strategyGroupInfo.getId());
            if(log_version == null){
                log_version = 1;
            }else{
                log_version = log_version + 1;
            }
            strategyGroupLog.setLog_json(JsonUtil.formatJsonString(strategyGroupInfo));
            strategyGroupLog.setOwner(ctx.getOwner());
            strategyGroupLog.setProduct_code(strategyGroupInfo.getProduct_code());
            strategyGroupLog.setDim_group(strategyGroupInfo.getDim_group());
            strategyGroupLog.setLog_type("strategy_group");
            strategyGroupLog.setLog_version(log_version);
            strategyGroupLogMapper.insertSelective(strategyGroupLog);
        }
    }

    /**
     * 通过归属产品+归属组校验权限(按BaseController.checkPermissionByProductAndDimGroup原语义复刻)
     * @param ctx 用户上下文
     * @param product_code 产品code
     * @param dim_group 维度-归属组
     * @throws Exception
     */
    private void checkPermissionByProductAndDimGroup(UserContext ctx, String product_code, String dim_group) throws Exception {
        if(StringUtils.isEmpty(product_code)){
            throw new Exception("产品code为空");
        }
        if(StringUtils.isEmpty(dim_group)){
            throw new Exception("维度-归属组为空");
        }
        Map<String, List<String>> dims = zdhPermissionService.dynamicPermissionByProductAndGroup(ctx);
        if(!dims.get("product_codes").contains(product_code)){
            throw new Exception("无产品权限,产品code: "+product_code);
        }
        if(!dims.get("dim_groups").contains(dim_group)){
            throw new Exception("无归属组权限,归属组code: "+dim_group);
        }
    }

    /**
     * 动态增加数据权限控制(按BaseController.dynamicPermissionByProductAndGroup原语义复刻)
     * @param ctx 用户上下文
     * @param criteria 查询条件
     * @throws Exception
     */
    private void dynamicPermissionByProductAndGroup(UserContext ctx, Example.Criteria criteria) throws Exception {
        Map<String, List<String>> dimMap = zdhPermissionService.dynamicPermissionByProductAndGroup(ctx);
        criteria.andIn("dim_group", dimMap.getOrDefault("dim_groups", Lists.newArrayList(PERM_FILTER_NONE)));
        criteria.andIn("product_code", dimMap.getOrDefault("product_codes", Lists.newArrayList(PERM_FILTER_NONE)));
    }

    /**
     * 返回 %conditon% 格式(按BaseController.getLikeCondition原语义复刻)
     * @param condition
     * @return
     */
    private String getLikeCondition(String condition){
        return "%"+condition+"%";
    }
}
