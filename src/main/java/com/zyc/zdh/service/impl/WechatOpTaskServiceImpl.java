package com.zyc.zdh.service.impl;

import com.zyc.notscan.ExampleBuilder;
import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.WechatMapper;
import com.zyc.zdh.dao.primary.WechatOpTaskMapper;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.UserAndGroupPermissionDimensionValueInfo;
import com.zyc.zdh.entity.WechatInfo;
import com.zyc.zdh.entity.WechatOpTask;
import com.zyc.zdh.service.WechatOpTaskService;
import com.zyc.zdh.service.ZdhPermissionService;
import com.zyc.zdh.util.Const;
import com.zyc.zdh.util.LogUtil;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.session.RowBounds;
import org.quartz.TriggerUtils;
import org.quartz.impl.triggers.CronTriggerImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;

import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 运营任务管理业务服务实现
 */
@Service
public class WechatOpTaskServiceImpl implements WechatOpTaskService {

    /** 数据权限过滤:无权限时用于占位过滤的值(不存在的维度值,保证查询结果为空) */
    private static final String PERM_FILTER_NONE = "-1";

    @Autowired
    private WechatMapper wechatMapper;
    @Autowired
    private WechatOpTaskMapper wechatOpTaskMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;

    @Override
    public PageResult<List<WechatOpTask>> listByPage(UserContext ctx, String context, String product_code, String status,
                                                     int limit, int offset) throws Exception {
        Example example = new Example(WechatOpTask.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        criteria.andIn("wechat_channel", zdhPermissionService.getWechatChannelList(ctx));

        if (!StringUtils.isEmpty(product_code)) {
            criteria.andEqualTo("product_code", product_code);
        }
        if (!StringUtils.isEmpty(status)) {
            criteria.andEqualTo("status", status);
        }

        if (!StringUtils.isEmpty(context)) {
            Example.Criteria criteria2 = example.createCriteria();
            criteria2.orLike("task_name", getLikeCondition(context));
            criteria2.orLike("cron_expression", getLikeCondition(context));
            example.and(criteria2);
        }
        example.setOrderByClause("id desc");
        RowBounds rowBounds = new RowBounds(offset, limit);
        int total = wechatOpTaskMapper.selectCountByExample(example);
        List<WechatOpTask> list = wechatOpTaskMapper.selectByExampleAndRowBounds(example, rowBounds);
        zdhPermissionService.dynamicAuth(ctx, list);

        PageResult<List<WechatOpTask>> pageResult = new PageResult<>();
        pageResult.setTotal(total);
        pageResult.setRows(list);

        return pageResult;
    }

    @Override
    public WechatOpTask detail(UserContext ctx, String id) throws Exception {
        WechatOpTask task = wechatOpTaskMapper.selectByPrimaryKey(id);
        zdhPermissionService.checkAttrPermissionByProduct(ctx, task.getProduct_code(), Const.ATTR_ACTIONS_SELECT);
        return task;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public WechatOpTask add(UserContext ctx, WechatOpTask task) throws Exception {
        task.setStatus("0"); // 默认待执行
        task.setIs_delete(Const.NOT_DELETE);
        task.setOwner(ctx.getOwner());
        task.setCreate_time(new Timestamp(System.currentTimeMillis()));
        task.setUpdate_time(new Timestamp(System.currentTimeMillis()));

        // 根据cron表达式计算下次执行时间
        if (StringUtils.isNotEmpty(task.getCron_expression())) {
            Timestamp nextTime = calculateNextExecTime(task.getCron_expression());
            task.setNext_exec_time(nextTime);
        }

        zdhPermissionService.checkAttrPermissionByProduct(ctx, task.getProduct_code(), Const.ATTR_ACTIONS_ADD);

        wechatOpTaskMapper.insertSelective(task);
        return task;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public WechatOpTask update(UserContext ctx, WechatOpTask task) throws Exception {
        WechatOpTask old = wechatOpTaskMapper.selectByPrimaryKey(task.getId());

        zdhPermissionService.checkAttrPermissionByProduct(ctx, old.getProduct_code(), Const.ATTR_ACTIONS_EDIT);
        zdhPermissionService.checkAttrPermissionByProduct(ctx, task.getProduct_code(), Const.ATTR_ACTIONS_EDIT);

        // 重新计算下次执行时间
        if (StringUtils.isNotEmpty(task.getCron_expression())) {
            Timestamp nextTime = calculateNextExecTime(task.getCron_expression());
            task.setNext_exec_time(nextTime);
        }

        task.setCreate_time(old.getCreate_time());
        task.setOwner(old.getOwner());
        task.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        task.setIs_delete(Const.NOT_DELETE);
        wechatOpTaskMapper.updateByPrimaryKeySelective(task);

        return task;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void delete(UserContext ctx, String[] ids) throws Exception {
        List<WechatOpTask> list = wechatOpTaskMapper.selectObjectByIds(wechatOpTaskMapper.getTable(), ids);
        Set<String> collect = list.stream().map(item -> item.getProduct_code()).collect(Collectors.toSet());
        for (String pc : collect) {
            zdhPermissionService.checkAttrPermissionByProduct(ctx, pc, Const.ATTR_ACTIONS_DEL);
        }
        wechatOpTaskMapper.deleteLogicByIds(wechatOpTaskMapper.getTable(), ids, new Timestamp(System.currentTimeMillis()));
    }

    /**
     * 根据cron表达式计算下次执行时间（复用项目中Quartz CronTriggerImpl方式）
     * 参考: SystemController.cronExpression2executeDates / JobCommon2.resolveQuartzExpr
     */
    private Timestamp calculateNextExecTime(String cronExpression) {
        try {
            List<String> resultList = new ArrayList<String>() ;
            CronTriggerImpl cronTriggerImpl = new CronTriggerImpl();
            cronTriggerImpl.setCronExpression(cronExpression);//这里写要准备猜测的cron表达式
            List<Date> dates = TriggerUtils.computeFireTimes(cronTriggerImpl, null, 1);
            SimpleDateFormat dateFormat = new SimpleDateFormat(Const.DATE_TIME_FORMAT);

            return new Timestamp(dates.get(0).getTime());
        } catch (Exception e) {
            LogUtil.error(this.getClass(), "解析cron表达式失败: " + cronExpression, e);
            return null;
        }
    }

    /**
     * 返回 %conditon% 格式
     * @param condition
     * @return
     */
    private String getLikeCondition(String condition){
        return "%"+condition+"%";
    }
}
