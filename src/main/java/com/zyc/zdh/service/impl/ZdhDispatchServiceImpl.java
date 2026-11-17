package com.zyc.zdh.service.impl;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.QrtzSchedulerStateMapper;
import com.zyc.zdh.dao.primary.QuartzExecutorMapper;
import com.zyc.zdh.dao.primary.QuartzJobMapper;
import com.zyc.zdh.dao.primary.TaskGroupLogInstanceMapper;
import com.zyc.zdh.dao.primary.ZdhHaInfoMapper;
import com.zyc.zdh.entity.QrtzSchedulerState;
import com.zyc.zdh.entity.QuartzExecutorInfo;
import com.zyc.zdh.entity.QuartzJobInfo;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.entity.TaskGroupLogInstance;
import com.zyc.zdh.job.JobCommon2;
import com.zyc.zdh.job.JobStatus;
import com.zyc.zdh.job.JobType;
import com.zyc.zdh.job.ScheduleSource;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.quartz.QuartzManager2;
import com.zyc.zdh.service.ZdhDispatchService;
import com.zyc.zdh.service.ZdhPermissionService;
import com.zyc.zdh.util.Const;
import com.zyc.zdh.util.DateUtil;
import com.zyc.zdh.util.LogUtil;
import com.zyc.zdh.util.MapStructMapper;
import com.zyc.zdh.util.SpringContext;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.StringUtils;
import org.quartz.Trigger;
import org.quartz.TriggerKey;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.quartz.SchedulerFactoryBean;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 调度业务服务实现
 */
@Service
public class ZdhDispatchServiceImpl implements ZdhDispatchService {

    @Autowired
    private QuartzJobMapper quartzJobMapper;
    @Autowired
    private QuartzManager2 quartzManager2;
    @Autowired
    private ZdhHaInfoMapper zdhHaInfoMapper;
    @Autowired
    private TaskGroupLogInstanceMapper tglim;
    @Autowired
    private QrtzSchedulerStateMapper qrtzSchedulerStateMapper;
    @Autowired
    private QuartzExecutorMapper quartzExecutorMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;

    @Override
    public List<QuartzJobInfo> list(UserContext ctx, String[] ids, String product_code, String dim_group) throws Exception {
        List<QuartzJobInfo> list = new ArrayList<>();
        QuartzJobInfo quartzJobInfo = new QuartzJobInfo();
        quartzJobInfo.setOwner(ctx.getOwner());
        if (ids == null){
            Map<String,List<String>> dimMap = zdhPermissionService.dynamicPermissionByProductAndGroup(ctx);
            list = quartzJobMapper.selectByOwner(quartzJobInfo.getOwner(), product_code, dim_group, dimMap.get("product_codes"), dimMap.get("dim_groups"));
        } else {
            quartzJobInfo.setJob_id(ids[0]);
            list.add(quartzJobMapper.selectByPrimaryKey(quartzJobInfo));
        }
        zdhPermissionService.dynamicAuth(ctx, list);

        return list;
    }

    @Override
    public List<QuartzJobInfo> list2(UserContext ctx, String job_context, String etl_context, String status,
                                     String last_status, String product_code, String dim_group) throws Exception {
        List<QuartzJobInfo> list = new ArrayList<>();
        if(!StringUtils.isEmpty(job_context)){
            job_context=getLikeCondition(job_context);
        }
        if(!StringUtils.isEmpty(etl_context)){
            etl_context=getLikeCondition(etl_context);
        }
        Map<String,List<String>> dimMap = zdhPermissionService.dynamicPermissionByProductAndGroup(ctx);
        list = quartzJobMapper.selectByParams(ctx.getOwner(), job_context, etl_context, status, last_status, product_code, dim_group, dimMap.get("product_codes"), dimMap.get("dim_groups"));
        zdhPermissionService.dynamicAuth(ctx, list);

        return list;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void add(UserContext ctx, QuartzJobInfo quartzJobInfo) throws Exception {
        quartzJobInfo.setOwner(ctx.getOwner());
        quartzJobInfo.setJob_id(SnowflakeIdWorker.getInstance().nextId() + "");
        quartzJobInfo.setStatus("create");
        String end_expr = quartzJobInfo.getExpr().toLowerCase();
        if (end_expr.endsWith("s") || end_expr.endsWith("m")
                || end_expr.endsWith("h")) {
            //SimpleScheduleBuilder 表达式 必须指定一个次数,默认式
            if (quartzJobInfo.getPlan_count().equals("")) {
                quartzJobInfo.setPlan_count("3");
            }
        }
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, quartzJobInfo.getProduct_code(), quartzJobInfo.getDim_group(), Const.ATTR_ACTIONS_ADD);
        quartzJobMapper.insertSelective(quartzJobInfo);
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public int delete(UserContext ctx, String[] ids) throws Exception {
        zdhPermissionService.checkAttrPermissionByIds(ctx, quartzJobMapper, quartzJobMapper.getTable(), ids, Const.ATTR_ACTIONS_DEL);
        return quartzJobMapper.deleteLogicByIds(quartzJobMapper.getTable(), ids, new Timestamp(System.currentTimeMillis()));
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void update(UserContext ctx, QuartzJobInfo quartzJobInfo, String reset_last_time) throws Exception {
        quartzJobInfo.setOwner(ctx.getOwner());
        QuartzJobInfo oldQuartzJobInfo = quartzJobMapper.selectByPrimaryKey(quartzJobInfo);

        if(StringUtils.isEmpty(reset_last_time) || !reset_last_time.equalsIgnoreCase(Const.ON)){
            quartzJobInfo.setLast_time(null);
        }

        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, quartzJobInfo.getProduct_code(), quartzJobInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, oldQuartzJobInfo.getProduct_code(), oldQuartzJobInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);
        //每次更新都重新设置任务实例id
        oldQuartzJobInfo.setTask_log_id(null);
        quartzJobMapper.updateByPrimaryKeySelective(quartzJobInfo);
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void execute(UserContext ctx, QuartzJobInfo quartzJobInfo, String reset_count, String concurrency,
                        String start_time, String end_time, String[] sub_tasks) throws Exception {
        QuartzJobInfo dti = quartzJobMapper.selectByPrimaryKey(quartzJobInfo.getJob_id());
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, dti.getProduct_code(), dti.getDim_group(), Const.ATTR_ACTIONS_EDIT);
        List<Date> dates = JobCommon2.resolveQuartzExpr(quartzJobInfo.getUse_quartz_time(),dti.getStep_size(),dti.getExpr(),start_time,end_time);
        List<String> tgli_ids=new ArrayList<>();
        for(Date dt:dates){
            tgli_ids.add(SnowflakeIdWorker.getInstance().nextId() + "");
        }
        dti.setCount(0);
        quartzJobMapper.updateByPrimaryKeySelective(dti);
        for(int i=0;i<dates.size();i++){
            TaskGroupLogInstance tgli=new TaskGroupLogInstance();
            tgli = MapStructMapper.INSTANCE.quartzJobInfoToTaskGroupLogInstance(dti);
            tgli.setId(tgli_ids.get(i));
            tgli.setStart_time(null);
            tgli.setEnd_time(null);
            tgli.setLast_time(null);
            tgli.setLast_task_log_id(null);
            tgli.setNext_time(null);
            tgli.setStatus(JobStatus.NON.getValue());//单独的线程扫描状态时创建并且pre_tasks 不为空的任务
            tgli.setConcurrency(concurrency);
            tgli.setRun_time(new Timestamp(System.currentTimeMillis()));
            tgli.setUpdate_time(new Timestamp(System.currentTimeMillis()));
            tgli.setCur_time(new Timestamp(dates.get(i).getTime()));
            tgli.setEtl_date(DateUtil.formatTime(new Timestamp(dates.get(i).getTime())));
            tgli.setOwner(ctx.getOwner());
            tgli.setSchedule_source(ScheduleSource.MANUAL.getCode());
            //串行生成依赖关系,并行跳过
            if(concurrency==null || concurrency.equalsIgnoreCase("0")){
                if(i>0){
                    tgli.setPre_tasks(tgli_ids.get(i-1));
                }
                if(i<dates.size()-1){
                    tgli.setNext_tasks(tgli_ids.get(i+1));
                }
            }
            JobCommon2.insertLog(tgli,"INFO","生成任务组信息,任务组数据处理日期:"+tgli.getEtl_date());
            tglim.insertSelective(tgli);
            JobCommon2.sub_task_log_instance(tgli,sub_tasks);
        }

        tglim.updateStatus2Create(tgli_ids.toArray(new String[]{}));
    }

    @Override
    public List<String> executeTime(QuartzJobInfo quartzJobInfo, String start_time, String end_time) throws Exception {
        QuartzJobInfo dti = quartzJobMapper.selectByPrimaryKey(quartzJobInfo.getJob_id());
        List<Date> dates = JobCommon2.resolveQuartzExpr(quartzJobInfo.getUse_quartz_time(),dti.getStep_size(),dti.getExpr(),start_time,end_time);
        List<String> result=new ArrayList<>();
        for(Date date:dates){
            result.add(DateUtil.formatTime(new Timestamp(date.getTime())));
        }

        return result;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public ReturnInfo executeQuartz(UserContext ctx, QuartzJobInfo quartzJobInfo, String reset) throws Exception {
        QuartzJobInfo dti = quartzJobMapper.selectByPrimaryKey(quartzJobInfo.getJob_id());

        dti.setCount(0);

        ReturnInfo result= null;

        //判断调度时间是否超过限制
        if(!reset.equalsIgnoreCase("1") && dti.getUse_quartz_time().equalsIgnoreCase(Const.OFF) && dti.getLast_time()!=null && dti.getLast_time().getTime() >= dti.getEnd_time().getTime()){
            result= ReturnInfo.build(RETURN_CODE.FAIL.getCode(),"调度时间超过最大限制",null);
            return result;
        }
        try {
            zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, dti.getProduct_code(), dti.getDim_group(), Const.ATTR_ACTIONS_EDIT);
            //重置次数,清除上次运行日志id
            if(reset.equalsIgnoreCase("1")){
                dti.setTask_log_id(null);
                dti.setLast_time(null);
                dti.setNext_time(null);
                dti.setUpdate_time(new Timestamp(System.currentTimeMillis()));
                quartzJobMapper.updateByPrimaryKey(dti);
            }
            //添加调度器并更新quartzjobinfo
            quartzManager2.addTaskToQuartz(dti);
            result = ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(),"调度开启成功",null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            result=ReturnInfo.build(RETURN_CODE.FAIL.getCode(),"调度开启失败",e);

        }


        return result;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void pause(UserContext ctx, QuartzJobInfo quartzJobInfo) throws Exception {
        QuartzJobInfo dti = quartzJobMapper.selectByPrimaryKey(quartzJobInfo.getJob_id());
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, dti.getProduct_code(), dti.getDim_group(), Const.ATTR_ACTIONS_EDIT);
        if (quartzJobInfo.getStatus().equals(JobStatus.RUNNING.getValue())) {
            //需要恢复暂停任务
            quartzManager2.resumeTask(dti);
            quartzJobMapper.updateStatus(quartzJobInfo.getJob_id(), quartzJobInfo.getStatus());
        } else {
            //暂停任务,//状态在pauseTask 方法中修改
            quartzManager2.pauseTask(dti);
        }
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void deleteQuartz(UserContext ctx, QuartzJobInfo quartzJobInfo) throws Exception {
        QuartzJobInfo qji = quartzJobMapper.selectByPrimaryKey(quartzJobInfo);
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, qji.getProduct_code(), qji.getDim_group(), Const.ATTR_ACTIONS_EDIT);
        quartzManager2.deleteTask(qji, "remove");
    }

    @Override
    public List<String> listInstances() throws Exception {
        return zdhHaInfoMapper.selectServerInstance();
    }

    @Override
    public List<QrtzSchedulerState> listExecutors(QrtzSchedulerState qrtzSchedulerState) throws Exception {
        Example example=new Example(qrtzSchedulerState.getClass());
        Example.Criteria criteria=example.createCriteria();
        if(!StringUtils.isEmpty(qrtzSchedulerState.getInstance_name())){
            criteria.orLike("instance_name", getLikeCondition(qrtzSchedulerState.getInstance_name()));
        }
        Example.Criteria criteria2=example.createCriteria();
        if(!StringUtils.isEmpty(qrtzSchedulerState.getStatus())){
            criteria2.andEqualTo("status", qrtzSchedulerState.getStatus());
            example.and(criteria2);
        }

        return qrtzSchedulerStateMapper.selectByExample(example);
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void updateExecutorStatus(String instance_name, String status) throws Exception {
        QuartzExecutorInfo qei=new QuartzExecutorInfo();
        qei.setCreate_time(new Timestamp(System.currentTimeMillis()));
        qei.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        qei.setInstance_name(instance_name);
        qei.setStatus(status);
        qei.setIs_handle(Const.FALSE);
        quartzExecutorMapper.insertSelective(qei);
    }

    @Override
    public List<QuartzJobInfo> listSystemTasks(String instance_name) throws Exception {
        Example example=new Example(QuartzJobInfo.class);

        Example.Criteria criteria = example.createCriteria();
        criteria.andIn("job_type", Arrays.asList(new String[]{JobType.CHECK.getCode(),JobType.EMAIL.getCode(),JobType.RETRY.getCode(),JobType.BLOOD.getCode()}));
        if(!StringUtils.isEmpty(instance_name)){
            criteria.andLike("job_context", getLikeCondition(instance_name));
        }
        List<QuartzJobInfo> quartzJobInfos = quartzJobMapper.selectByExample(example);

        SchedulerFactoryBean schedulerFactoryBean = (SchedulerFactoryBean) SpringContext.getBean("&schedulerFactoryBean");
        if(quartzJobInfos != null && quartzJobInfos.size()>0){
            for (QuartzJobInfo quartzJobInfo: quartzJobInfos){
                TriggerKey triggerKey = new TriggerKey(quartzJobInfo.getJob_id(), quartzJobInfo.getEtl_task_id());
                Trigger.TriggerState triggerState = schedulerFactoryBean.getScheduler().getTriggerState(triggerKey);
                if(triggerState == null || triggerState.equals(Trigger.TriggerState.NONE)){
                    quartzJobInfo.setStatus("remove");
                }
                if(triggerState.equals(Trigger.TriggerState.PAUSED)){
                    quartzJobInfo.setStatus("pause");
                }
            }
        }

        return quartzJobInfos;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void addSystemTask(UserContext ctx, QuartzJobInfo quartzJobInfo) throws Exception {
        QuartzJobInfo qji = quartzManager2.createQuartzJobInfo(quartzJobInfo.getJob_type(),quartzJobInfo.getJob_model(),new Date(), DateUtil.pase("2999-12-31"),
                quartzJobInfo.getJob_context(), quartzJobInfo.getExpr(), Const.PLAN_COUNT_UNLIMITED, "",  quartzJobInfo.getJob_type());
        qji.setAlarm_account(ctx.getOwner());
        qji.setAlarm_email(Const.SWITCH_ON);
        qji.setAlarm_zdh(Const.SWITCH_ON);
        qji.setAlarm_sms(Const.SWITCH_ON);
        quartzManager2.addQuartzJobInfo(qji);
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void updateSystemTask(QuartzJobInfo quartzJobInfo) throws Exception {
        quartzJobMapper.updateByPrimaryKeySelective(quartzJobInfo);
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public String createSystemTask(String id) throws Exception {
        if(StringUtils.isEmpty(id)){
            return "id参数不可为空";
        }
        QuartzJobInfo qji = quartzJobMapper.selectByPrimaryKey(id);
        String sql=String.format("delete from QRTZ_SIMPLE_TRIGGERS where TRIGGER_GROUP in ('%s')", qji.getJob_type());
        String sql2=String.format("delete from QRTZ_TRIGGERS where TRIGGER_GROUP in ('%s')", qji.getJob_type());
        String sql3=String.format("delete from QRTZ_JOB_DETAILS where  JOB_GROUP in ('%s')", qji.getJob_type());
        quartzJobMapper.deleteBySql(sql);
        quartzJobMapper.deleteBySql(sql2);
        quartzJobMapper.deleteBySql(sql3);

        quartzManager2.addTaskToQuartz(qji);
        return null;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public String deleteSystemTask(String id, String is_delete) throws Exception {
        if(StringUtils.isEmpty(id)){
            return "id参数不可为空";
        }
        QuartzJobInfo qji = quartzJobMapper.selectByPrimaryKey(id);


        if(!EnumUtils.isValidEnum(JobType.class, qji.getJob_type())){
            return "无法识别当前任务类型:"+qji.getJob_type();
        }

        String sql=String.format("delete from QRTZ_SIMPLE_TRIGGERS where TRIGGER_GROUP in ('%s')", qji.getJob_type());
        String sql2=String.format("delete from QRTZ_TRIGGERS where TRIGGER_GROUP in ('%s')", qji.getJob_type());
        String sql3=String.format("delete from QRTZ_JOB_DETAILS where  JOB_GROUP in ('%s')", qji.getJob_type());
        quartzJobMapper.deleteBySql(sql);
        quartzJobMapper.deleteBySql(sql2);
        quartzJobMapper.deleteBySql(sql3);
        quartzManager2.deleteTask(qji, "remove");
        if(!StringUtils.isEmpty(is_delete) && is_delete.equalsIgnoreCase(Const.TRUR)){
            quartzJobMapper.deleteByPrimaryKey(id);
        }
        return null;
    }

    /**
     * 模糊查询条件, 返回 %condition% 格式
     */
    private String getLikeCondition(String condition) {
        if (StringUtils.isEmpty(condition)) {
            return condition;
        }
        return "%" + condition + "%";
    }
}
