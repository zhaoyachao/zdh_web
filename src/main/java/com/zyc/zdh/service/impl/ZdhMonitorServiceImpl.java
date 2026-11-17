package com.zyc.zdh.service.impl;

import com.zyc.notscan.BaseMapper;
import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.QuartzJobMapper;
import com.zyc.zdh.dao.primary.TaskGroupLogInstanceMapper;
import com.zyc.zdh.dao.primary.TaskLogInstanceMapper;
import com.zyc.zdh.dao.primary.ZdhHaInfoMapper;
import com.zyc.zdh.entity.EtlEcharts;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.QuartzJobInfo;
import com.zyc.zdh.entity.TaskGroupLogInstance;
import com.zyc.zdh.entity.TaskLogInstance;
import com.zyc.zdh.entity.ZdhHaInfo;
import com.zyc.zdh.entity.ZdhLogs;
import com.zyc.zdh.job.JobCommon2;
import com.zyc.zdh.job.JobStatus;
import com.zyc.zdh.job.ProcessEnum;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.quartz.QuartzManager2;
import com.zyc.zdh.service.ZdhLogsService;
import com.zyc.zdh.service.ZdhMonitorService;
import com.zyc.zdh.service.ZdhPermissionService;
import com.zyc.zdh.util.ConfigUtil;
import com.zyc.zdh.util.Const;
import com.zyc.zdh.util.DateUtil;
import com.zyc.zdh.util.JsonUtil;
import com.zyc.zdh.util.SpringContext;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * 监控业务服务实现
 */
@Service
public class ZdhMonitorServiceImpl implements ZdhMonitorService {

    @Autowired
    private QuartzJobMapper quartzJobMapper;
    @Autowired
    private QuartzManager2 quartzManager2;
    @Autowired
    private ZdhHaInfoMapper zdhHaInfoMapper;
    @Autowired
    private ZdhLogsService zdhLogsService;
    @Autowired
    private TaskLogInstanceMapper taskLogInstanceMapper;
    @Autowired
    private TaskGroupLogInstanceMapper taskGroupLogInstanceMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;

    @Override
    public List<EtlEcharts> etlEcharts(UserContext ctx) throws Exception {
        Map<String, List<String>> dimMap = zdhPermissionService.dynamicPermissionByProductAndGroup(ctx);
        List<EtlEcharts> echartsList = taskLogInstanceMapper.slectByOwner(ctx.getOwner(), dimMap.get("product_codes"), dimMap.get("dim_groups"));
        if (echartsList == null || echartsList.size() == 0) {
            echartsList = new ArrayList<>();
            EtlEcharts ee = new EtlEcharts();
            ee.setError("0");
            ee.setFinish("0");
            ee.setRunning("0");
            ee.setEtl_date(DateUtil.format(new Date()));
            echartsList.add(ee);
        }
        return echartsList;
    }

    @Override
    public List<EtlEcharts> etlEchartsCurrent(UserContext ctx) throws Exception {
        Map<String, List<String>> dimMap = zdhPermissionService.dynamicPermissionByProductAndGroup(ctx);
        String etl_date = DateUtil.format(new Date()) + " 00:00:00";
        return taskLogInstanceMapper.slectByOwnerEtlDate(etl_date, dimMap.get("product_codes"), dimMap.get("dim_groups"));
    }

    @Override
    public List<TaskLogInstance> taskLogs(UserContext ctx, String start_time, String end_time, String status) throws Exception {
        return taskLogInstanceMapper.selectByTaskLogs(ctx.getOwner(), Timestamp.valueOf(start_time + " 00:00:00"),
                Timestamp.valueOf(end_time + " 23:59:59"), status);
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public int taskLogsDelete(UserContext ctx, String[] ids) throws Exception {
        zdhPermissionService.checkAttrPermissionByIds(ctx, taskLogInstanceMapper, taskLogInstanceMapper.getTable(), ids, Const.ATTR_ACTIONS_DEL);
        return taskLogInstanceMapper.deleteByIds(ids);
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public int taskGroupLogsDelete(UserContext ctx, String[] ids) throws Exception {
        zdhPermissionService.checkAttrPermissionByIds(ctx, taskGroupLogInstanceMapper, taskGroupLogInstanceMapper.getTable(), ids, Const.ATTR_ACTIONS_DEL);
        return taskGroupLogInstanceMapper.deleteByIds(ids);
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void killJob(UserContext ctx, String id) throws Exception {
        zdhPermissionService.checkAttrPermissionByIds(ctx, taskLogInstanceMapper, taskLogInstanceMapper.getTable(), new String[]{id}, Const.ATTR_ACTIONS_EDIT);
        taskLogInstanceMapper.updateStatusById2(id);
        TaskLogInstance tli = taskLogInstanceMapper.selectByPrimaryKey(id);
        JobCommon2.insertLog(tli, "INFO", "接受到杀死请求,开始进行杀死操作...");
        if (tli.getStatus().equalsIgnoreCase(JobStatus.KILLED.getValue())) {
            JobCommon2.insertLog(tli, "INFO", "任务已杀死");
        }
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void skipJob(UserContext ctx, String id) throws Exception {
        zdhPermissionService.checkAttrPermissionByIds(ctx, taskLogInstanceMapper, taskLogInstanceMapper.getTable(), new String[]{id}, Const.ATTR_ACTIONS_EDIT);
        taskLogInstanceMapper.updateSkipById(id);
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void killJobGroup(UserContext ctx, String id) throws Exception {
        zdhPermissionService.checkAttrPermissionByIds(ctx, taskGroupLogInstanceMapper, taskGroupLogInstanceMapper.getTable(), new String[]{id}, Const.ATTR_ACTIONS_EDIT);
        taskGroupLogInstanceMapper.updateStatusById2(id);
        taskLogInstanceMapper.updateStatusByGroupId(id);
        TaskGroupLogInstance tgli = taskGroupLogInstanceMapper.selectByPrimaryKey(id);
        JobCommon2.insertLog(tgli, "INFO", "接受到杀死请求,开始进行杀死操作...");
        if (tgli.getStatus().equalsIgnoreCase(JobStatus.KILLED.getValue())) {
            JobCommon2.insertLog(tgli, "INFO", "任务已杀死");
        }
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void retryJob(UserContext ctx, String id, String new_version) throws Exception {
        zdhPermissionService.checkAttrPermissionByIds(ctx, taskLogInstanceMapper, taskLogInstanceMapper.getTable(), new String[]{id}, Const.ATTR_ACTIONS_EDIT);

        TaskLogInstance tli = taskLogInstanceMapper.selectByPrimaryKey(id);
        tli.setIs_retryed("1");
        taskLogInstanceMapper.updateByPrimaryKeySelective(tli);
        QuartzJobInfo qji = quartzJobMapper.selectByPrimaryKey(tli.getJob_id());

        //重试最新版-拉去quartJobInfo 中的shell 及参数
        if (new_version.equalsIgnoreCase("true")) {
            fillTaskLogInstanceFromQuartzJob(tli, qji);
        }

        String new_id = SnowflakeIdWorker.getInstance().nextId() + "";
        tli.setIs_retryed("0");
        tli.setId(new_id);
        tli.setCount(0);
        tli.setProcess(ProcessEnum.INIT);
        tli.setRun_time(new Timestamp(System.currentTimeMillis()));
        tli.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        tli.setStatus(JobStatus.CREATE.getValue());
        taskLogInstanceMapper.insertSelective(tli);
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void retryJobGroup(UserContext ctx, String id, String new_version, String[] sub_tasks) throws Exception {
        zdhPermissionService.checkAttrPermissionByIds(ctx, taskGroupLogInstanceMapper, taskGroupLogInstanceMapper.getTable(), new String[]{id}, Const.ATTR_ACTIONS_EDIT);

        TaskGroupLogInstance tgli = taskGroupLogInstanceMapper.selectByPrimaryKey(id);
        tgli.setIs_retryed("1");
        taskGroupLogInstanceMapper.updateByPrimaryKeySelective(tgli);
        QuartzJobInfo qji = quartzJobMapper.selectByPrimaryKey(tgli.getJob_id());

        //重试最新版-拉去quartJobInfo 中的shell 及参数
        if (new_version.equalsIgnoreCase("true")) {
            fillTaskGroupLogInstanceFromQuartzJob(tgli, qji, ctx.getOwner());
        }
        tgli.setOwner(ctx.getOwner());

        JobCommon2.chooseJobBean(qji, 2, tgli, sub_tasks);
    }

    @Override
    public List<QuartzJobInfo> getScheduleTask(UserContext ctx) throws Exception {
        Map<String, List<String>> dimMap = zdhPermissionService.dynamicPermissionByProductAndGroup(ctx);
        return quartzManager2.getScheduleTask(ctx.getOwner(), dimMap.get("product_codes"), dimMap.get("dim_groups"));
    }

    @Override
    public ZdhHaInfo getSparkMonitor(String executor) throws Exception {
        return zdhHaInfoMapper.selectByPrimaryKey(executor);
    }

    @Override
    public Map<String, Object> getTotalNum() throws Exception {
        int allTaskNum = taskLogInstanceMapper.allTaskNum();
        int allDispatchNum = taskLogInstanceMapper.allDispatchNum();
        int allDispatchRunNum = taskLogInstanceMapper.allDispatchRunNum();
        int successNum = taskLogInstanceMapper.successNum();
        int errorNum = taskLogInstanceMapper.errorNum();
        int alarmNum = taskLogInstanceMapper.alarmNum();

        Map<String, Object> js = JsonUtil.createEmptyMap();
        js.put("allTaskNum", allTaskNum);
        js.put("allDispatchNum", allDispatchNum);
        js.put("allDispatchRunNum", allDispatchRunNum);
        js.put("successNum", successNum);
        js.put("errorNum", errorNum);
        js.put("alarmNum", alarmNum);
        return js;
    }

    @Override
    public List<TaskLogInstance> taskLogInstanceList(UserContext ctx, String status, String group_id) throws Exception {
        TaskGroupLogInstance taskGroupLogInstance = taskGroupLogInstanceMapper.selectByPrimaryKey(group_id);
        checkPermissionByProductAndDimGroup(ctx, taskGroupLogInstance.getProduct_code(), taskGroupLogInstance.getDim_group());

        return taskLogInstanceMapper.selectByTaskLogs2(ctx.getOwner(), null, null, status, group_id);
    }

    @Override
    public List<TaskGroupLogInstance> taskGroupLogInstanceList(UserContext ctx, String start_time, String end_time, String status, String job_id) throws Exception {
        Map<String, List<String>> dimMap = zdhPermissionService.dynamicPermissionByProductAndGroup(ctx);
        return taskGroupLogInstanceMapper.selectByTaskLogs2(Timestamp.valueOf(start_time + " 00:00:00"),
                Timestamp.valueOf(end_time + " 23:59:59"), status, job_id, dimMap.get("product_codes"), dimMap.get("dim_groups"));
    }

    @Override
    public PageResult<List<TaskGroupLogInstance>> taskGroupLogInstanceList2(UserContext ctx, String start_time, String end_time, String status, int limit, int offset) throws Exception {
        if (StringUtils.isEmpty(start_time)) {
            start_time = DateUtil.format(new Date());
            end_time = DateUtil.format(new Date());
        }
        if (status == null) {
            status = "";
        }
        Map<String, List<String>> dimMap = zdhPermissionService.dynamicPermissionByProductAndGroup(ctx);
        List<TaskGroupLogInstance> list = taskGroupLogInstanceMapper.selectByTaskLogs4(Timestamp.valueOf(start_time + " 00:00:00"),
                Timestamp.valueOf(end_time + " 23:59:59"), status, limit, offset, dimMap.get("product_codes"), dimMap.get("dim_groups"));
        int total = taskGroupLogInstanceMapper.selectCountByTaskLogs4(Timestamp.valueOf(start_time + " 00:00:00"),
                Timestamp.valueOf(end_time + " 23:59:59"), status, dimMap.get("product_codes"), dimMap.get("dim_groups"));
        PageResult<List<TaskGroupLogInstance>> pageResult = new PageResult<>();
        pageResult.setTotal(total);
        pageResult.setRows(list);
        return pageResult;
    }

    @Override
    public List<TaskGroupLogInstance> taskGroupLogInstanceList3(UserContext ctx, String[] ids) throws Exception {
        checkPermissionByProductAndDimGroupByIds(ctx, taskGroupLogInstanceMapper, taskGroupLogInstanceMapper.getTable(), ids);
        return taskGroupLogInstanceMapper.selectByIds(ids, null);
    }

    @Override
    public String zdhLogs(String job_id, String task_log_id, String start_time, String end_time, String del, String level, String log_type) throws Exception {
        if (!StringUtils.isEmpty(log_type) && log_type.equalsIgnoreCase("mock")) {
            return mockLog(task_log_id);
        }
        Timestamp ts_start = null;
        Timestamp ts_end = null;
        if (!start_time.equals("")) {
            ts_start = Timestamp.valueOf(start_time);
        } else {
            ts_start = Timestamp.valueOf("1970-01-01 00:00:00");
        }
        if (!end_time.equals("")) {
            ts_end = Timestamp.valueOf(end_time);
        } else {
            ts_end = Timestamp.valueOf("2999-01-01 00:00:00");
        }

        if (del != null && !del.equals("")) {
            zdhLogsService.deleteByTime(null, task_log_id, ts_start, ts_end);
        }

        String levels = "'DEBUG','WARN','INFO','ERROR'";
        String levels2 = "DEBUG,WARN,INFO,ERROR";
        if (level != null && level.equals("INFO")) {
            levels = "'WARN','INFO','ERROR'";
            levels2 = "WARN,INFO,ERROR";
        }
        if (level != null && level.equals("WARN")) {
            levels = "'WARN','ERROR'";
            levels2 = "WARN,ERROR";
        }
        if (level != null && level.equals("ERROR")) {
            levels = "'ERROR'";
            levels2 = "ERROR";
        }

        StringBuilder sb = new StringBuilder();
        Object logType = ConfigUtil.getParamUtil().getValue(ConfigUtil.getProductCode(), Const.ZDH_LOG_TYPE);
        if (logType == null || logType.toString().equalsIgnoreCase(Const.LOG_MYSQL)) {
            List<ZdhLogs> zhdLogs = zdhLogsService.selectByTime(job_id, task_log_id, ts_start, ts_end, levels);
            Iterator<ZdhLogs> it = zhdLogs.iterator();
            while (it.hasNext()) {
                ZdhLogs next = it.next();
                String info = "调度任务ID:" + next.getJob_id() + ",任务实例ID:" + task_log_id + ",任务执行时间:" + next.getLog_time().toString() + ",日志[" + next.getLevel() + "]:" + next.getMsg();
                sb.append(info + "\r\n");
            }
        }

        if (logType != null && logType.toString().equalsIgnoreCase(Const.LOG_MONGODB)) {
            MongoTemplate mongoTemplate = (MongoTemplate) SpringContext.getBean("mongoTemplate");
            Query query = new Query(Criteria.where("task_logs_id").is(task_log_id));
            query.addCriteria(Criteria.where("level").in(Arrays.asList(levels2.split(","))));
            query.addCriteria(Criteria.where("log_time").gte(ts_start).andOperator(Criteria.where("log_time").lte(ts_end)));
            List<Map> result = mongoTemplate.find(query, Map.class, "zdhLogs");
            for (Map m : result) {
                String info = "调度任务ID:" + m.get("job_id") + ",任务实例ID:" + task_log_id + ",任务执行时间:" + m.get("log_time").toString() + ",日志[" + m.get("level") + "]:" + m.get("msg");
                sb.append(info + "\r\n");
            }
        }

        return sb.toString();
    }

    @Override
    public String downloadLog(String job_id, String task_log_id) throws Exception {
        String levels = "'DEBUG','WARN','INFO','ERROR'";
        List<ZdhLogs> zhdLogs = zdhLogsService.selectByTime(job_id, task_log_id, null, null, levels);
        Iterator<ZdhLogs> it = zhdLogs.iterator();
        StringBuilder sb = new StringBuilder();
        while (it.hasNext()) {
            ZdhLogs next = it.next();
            String info = "调度任务ID:" + next.getJob_id() + ",任务实例ID:" + task_log_id + ",任务执行时间:" + next.getLog_time().toString() + ",日志[" + next.getLevel() + "]:" + next.getMsg();
            sb.append(info + "\r\n");
        }
        return sb.toString();
    }

    /**
     * mock日志查询
     */
    private String mockLog(String job_id) {
        StringBuilder sb = new StringBuilder();
        List<ZdhLogs> zhdLogs = zdhLogsService.selectByTime(job_id);
        Iterator<ZdhLogs> it = zhdLogs.iterator();
        while (it.hasNext()) {
            ZdhLogs next = it.next();
            String info = "MOCK ID:" + next.getJob_id() + ",请求ID:" + next.getTask_logs_id() + ",任务执行时间:" + next.getLog_time().toString() + ",日志[" + next.getLevel() + "]:" + next.getMsg();
            sb.append(info + "\r\n");
        }
        return sb.toString();
    }

    /**
     * 重试最新版时, 拉取调度任务配置填充任务实例
     */
    private void fillTaskLogInstanceFromQuartzJob(TaskLogInstance tli, QuartzJobInfo qji) {
        tli.setIs_script(qji.getIs_script());
        tli.setJob_ids(qji.getJob_ids());
        tli.setJump_script(qji.getJump_script());
        tli.setJump_dep(qji.getJump_dep());
        tli.setInterval_time(qji.getInterval_time());
        tli.setEmail_and_sms(qji.getEmail_and_sms());
        tli.setAlarm_account(qji.getAlarm_account());
        tli.setAlarm_enabled(qji.getAlarm_enabled());
        tli.setCommand(qji.getCommand());
        tli.setParams(qji.getParams());
        tli.setTime_out(qji.getTime_out());
        tli.setAlarm_email(qji.getAlarm_email());
        tli.setAlarm_sms(qji.getAlarm_sms());
        tli.setAlarm_zdh(qji.getAlarm_zdh());
        tli.setNotice_error(qji.getNotice_error());
        tli.setNotice_finish(qji.getNotice_finish());
        tli.setNotice_timeout(qji.getNotice_timeout());
    }

    /**
     * 重试最新版时, 拉取调度任务配置填充任务组实例
     */
    private void fillTaskGroupLogInstanceFromQuartzJob(TaskGroupLogInstance tgli, QuartzJobInfo qji, String owner) {
        tgli.setIs_script(qji.getIs_script());
        tgli.setJob_ids(qji.getJob_ids());
        tgli.setJsmind_data(qji.getJsmind_data());
        tgli.setJump_script(qji.getJump_script());
        tgli.setJump_dep(qji.getJump_dep());
        tgli.setInterval_time(qji.getInterval_time());
        tgli.setEmail_and_sms(qji.getEmail_and_sms());
        tgli.setAlarm_account(qji.getAlarm_account());
        tgli.setAlarm_enabled(qji.getAlarm_enabled());
        tgli.setCommand(qji.getCommand());
        tgli.setParams(qji.getParams());
        tgli.setTime_out(qji.getTime_out());
        tgli.setOwner(owner);
        tgli.setAlarm_email(qji.getAlarm_email());
        tgli.setAlarm_sms(qji.getAlarm_sms());
        tgli.setAlarm_zdh(qji.getAlarm_zdh());
        tgli.setNotice_error(qji.getNotice_error());
        tgli.setNotice_finish(qji.getNotice_finish());
        tgli.setNotice_timeout(qji.getNotice_timeout());
    }

    /**
     * 通过指定产品和用户组校验是否有对应权限
     */
    private void checkPermissionByProductAndDimGroup(UserContext ctx, String product_code, String dim_group) throws Exception {
        if (StringUtils.isEmpty(product_code)) {
            throw new Exception("产品code为空");
        }
        if (StringUtils.isEmpty(dim_group)) {
            throw new Exception("维度-归属组为空");
        }
        Map<String, List<String>> dims = zdhPermissionService.dynamicPermissionByProductAndGroup(ctx);
        if (!dims.get("product_codes").contains(product_code)) {
            throw new Exception("无产品权限,产品code: " + product_code);
        }
        if (!dims.get("dim_groups").contains(dim_group)) {
            throw new Exception("无归属组权限,归属组code: " + dim_group);
        }
    }

    /**
     * 通过主键查询信息,并验证是否有产品和用户组权限
     * 当前数据中不包含产品,用户组字段时,不校验权限
     */
    private void checkPermissionByProductAndDimGroupByIds(UserContext ctx, BaseMapper baseMapper, String table, String[] ids) throws Exception {
        Map<String, List<String>> dims = zdhPermissionService.dynamicPermissionByProductAndGroup(ctx);
        List<Map<String, Object>> list = baseMapper.selectListMapByIds(table, ids);
        if (list == null || list.size() == 0) {
            throw new Exception("权限验证,未找到相关数据信息");
        }
        for (Map<String, Object> objectMap : list) {
            if (objectMap.containsKey("product_code")) {
                String product_code = objectMap.getOrDefault("product_code", "").toString();
                if (!dims.get("product_codes").contains(product_code)) {
                    throw new Exception("无产品权限,产品code: " + product_code);
                }
            }
            if (objectMap.containsKey("dim_group")) {
                String dim_group = objectMap.getOrDefault("dim_group", "").toString();
                if (!dims.get("dim_groups").contains(dim_group)) {
                    throw new Exception("无归属组权限,归属组code: " + dim_group);
                }
            }
        }
    }
}
