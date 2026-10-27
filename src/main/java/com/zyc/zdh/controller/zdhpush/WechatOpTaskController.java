package com.zyc.zdh.controller.zdhpush;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.controller.BaseController;
import com.zyc.zdh.dao.primary.WechatMapper;
import com.zyc.zdh.dao.primary.WechatOpTaskMapper;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.entity.WechatOpTask;
import com.zyc.zdh.service.ZdhPermissionService;
import com.zyc.zdh.util.Const;
import com.zyc.zdh.util.LogUtil;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.session.RowBounds;
import org.quartz.TriggerUtils;
import org.quartz.impl.triggers.CronTriggerImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import tk.mybatis.mapper.entity.Example;

import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 运营任务管理服务
 */
@Controller
public class WechatOpTaskController extends BaseController {

    @Autowired
    private WechatMapper wechatMapper;
    @Autowired
    private WechatOpTaskMapper wechatOpTaskMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;

    /**
     * 运营任务列表首页
     */
    @RequestMapping(value = "/wechat_op_task_index", method = RequestMethod.GET)
    public String wechat_op_task_index() {
        return "push/wechat_op_task_index";
    }

    /**
     * 运营任务分页列表
     */
    @SentinelResource(value = "wechat_op_task_list_by_page", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_op_task_list_by_page", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PageResult<List<WechatOpTask>>> wechat_op_task_list_by_page(String context, String product_code, String status, int limit, int offset) {
        try {
            Example example = new Example(WechatOpTask.class);
            Example.Criteria criteria = example.createCriteria();
            criteria.andEqualTo("is_delete", Const.NOT_DELETE);
            criteria.andIn("wechat_channel", getWechatChannelList(wechatMapper, zdhPermissionService));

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
            dynamicAuth(zdhPermissionService, list);

            PageResult<List<WechatOpTask>> pageResult = new PageResult<>();
            pageResult.setTotal(total);
            pageResult.setRows(list);

            return ReturnInfo.buildSuccess(pageResult);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("运营任务列表查询失败", e);
        }
    }

    /**
     * 运营任务新增首页
     */
    @RequestMapping(value = "/wechat_op_task_add_index", method = RequestMethod.GET)
    public String wechat_op_task_add_index() {
        return "push/wechat_op_task_add_index";
    }

    /**
     * 运营任务明细
     */
    @SentinelResource(value = "wechat_op_task_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_op_task_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<WechatOpTask> wechat_op_task_detail(String id) {
        try {
            WechatOpTask task = wechatOpTaskMapper.selectByPrimaryKey(id);
            checkAttrPermissionByProduct(zdhPermissionService, task.getProduct_code(), getAttrSelect());
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", task);
        } catch (Exception e) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 运营任务新增（自动计算下次执行时间）
     */
    @SentinelResource(value = "wechat_op_task_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_op_task_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    @Transactional(propagation = Propagation.NESTED)
    public ReturnInfo<WechatOpTask> wechat_op_task_add(WechatOpTask task) {
        try {
            task.setStatus("0"); // 默认待执行
            task.setIs_delete(Const.NOT_DELETE);
            task.setOwner(getOwner());
            task.setCreate_time(new Timestamp(System.currentTimeMillis()));
            task.setUpdate_time(new Timestamp(System.currentTimeMillis()));

            // 根据cron表达式计算下次执行时间
            if (StringUtils.isNotEmpty(task.getCron_expression())) {
                Timestamp nextTime = calculateNextExecTime(task.getCron_expression());
                task.setNext_exec_time(nextTime);
            }

            checkAttrPermissionByProduct(zdhPermissionService, task.getProduct_code(), getAttrAdd());

            wechatOpTaskMapper.insertSelective(task);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "新增成功", task);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "新增失败", e);
        }
    }

    /**
     * 运营任务更新
     */
    @SentinelResource(value = "wechat_op_task_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_op_task_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    @Transactional(propagation = Propagation.NESTED)
    public ReturnInfo<WechatOpTask> wechat_op_task_update(WechatOpTask task) {
        try {
            WechatOpTask old = wechatOpTaskMapper.selectByPrimaryKey(task.getId());

            checkAttrPermissionByProduct(zdhPermissionService, old.getProduct_code(), getAttrEdit());
            checkAttrPermissionByProduct(zdhPermissionService, task.getProduct_code(), getAttrEdit());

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

            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", task);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }

    /**
     * 运营任务删除
     */
    @SentinelResource(value = "wechat_op_task_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_op_task_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    @Transactional(propagation = Propagation.NESTED)
    public ReturnInfo wechat_op_task_delete(String[] ids) {
        try {
            List<WechatOpTask> list = wechatOpTaskMapper.selectObjectByIds(wechatOpTaskMapper.getTable(), ids);
            Set<String> collect = list.stream().map(item -> item.getProduct_code()).collect(Collectors.toSet());
            for (String pc : collect) {
                checkAttrPermissionByProduct(zdhPermissionService, pc, getAttrDel());
            }
            wechatOpTaskMapper.deleteLogicByIds(wechatOpTaskMapper.getTable(), ids, new Timestamp(System.currentTimeMillis()));
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e.getMessage());
        }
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
}
