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
        criteria.andIn("wechat_channel", getWechatChannelList(ctx));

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
        checkAttrPermissionByProduct(ctx, task.getProduct_code(), Const.ATTR_ACTIONS_SELECT);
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

        checkAttrPermissionByProduct(ctx, task.getProduct_code(), Const.ATTR_ACTIONS_ADD);

        wechatOpTaskMapper.insertSelective(task);
        return task;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public WechatOpTask update(UserContext ctx, WechatOpTask task) throws Exception {
        WechatOpTask old = wechatOpTaskMapper.selectByPrimaryKey(task.getId());

        checkAttrPermissionByProduct(ctx, old.getProduct_code(), Const.ATTR_ACTIONS_EDIT);
        checkAttrPermissionByProduct(ctx, task.getProduct_code(), Const.ATTR_ACTIONS_EDIT);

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
            checkAttrPermissionByProduct(ctx, pc, Const.ATTR_ACTIONS_DEL);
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
     * 查询用户及用户组绑定的产品code集合
     * @param ctx 用户上下文
     * @return
     * @throws Exception
     */
    private List<String> getPermissionByProduct(UserContext ctx) throws Exception {

        //根据账号,查询归属产品
        UserAndGroupPermissionDimensionValueInfo dim_permission = zdhPermissionService.get_dim_permission(ctx.getProductCode(), ctx.getOwner(), ctx.getUserGroup());

        List<String> dim_products = dim_permission.getDim_products();
        if(dim_products != null && dim_products.size() == 0){
            dim_products.add(PERM_FILTER_NONE);
        }
        return dim_products;
    }

    /**
     * 获取有权限的服务号列表
     * @param ctx 用户上下文
     * @return
     * @throws Exception
     */
    private List<String> getWechatChannelList(UserContext ctx) throws Exception {
        List<String> permissionByProduct = getPermissionByProduct(ctx);
        //根据产品code查询所有的服务号
        Example example = ExampleBuilder.forEntity(WechatInfo.class)
                .andEqualTo("is_delete", Const.NOT_DELETE)
                .andIn("product_code", permissionByProduct)
                .build();
        List<WechatInfo> wechatInfos = wechatMapper.selectByExample(example);
        List<String> collect = wechatInfos.stream().map(wechatInfo -> wechatInfo.getWechat_channel()).collect(Collectors.toList());
        if(collect.isEmpty()){
            collect.add("");
        }
        return collect;
    }

    /**
     * 通过指定产品校验是否有对应(增,删,改,查)权限
     * @param ctx 用户上下文
     * @param product_code
     * @param actions
     * @throws Exception
     */
    private void checkAttrPermissionByProduct(UserContext ctx, String product_code, String[] actions) throws Exception {
        if(StringUtils.isEmpty(product_code)){
            throw new Exception("产品code为空");
        }
        Map<String, List<String>> dims = zdhPermissionService.dynamicPermissionByProductAndGroup(ctx);
        if(!dims.get("product_codes").contains(product_code)){
            throw new Exception("无产品权限,产品code: "+product_code);
        }


        //检查是否有维度对应自定义权限(增,删,改,审批等)
        Map<String, Map<String, String>> dim_product_attrs = zdhPermissionService.get_dim_value_attr_by_user_account(ctx.getProductCode(),ctx.getOwner(),ctx.getUserGroup(), "dim_product");
        for (String action: actions){
            if(action.equalsIgnoreCase("select")){
                continue;
            }
            if(!dim_product_attrs.containsKey(product_code)){
                throw new Exception("无归属产品权限,归属产品code: "+product_code);
            }
            if(!dim_product_attrs.get(product_code).containsKey(action) || !dim_product_attrs.get(product_code).get(action).equalsIgnoreCase("true")){
                throw new Exception("归属产品code: "+product_code+", 无"+action+"权限");
            }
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
