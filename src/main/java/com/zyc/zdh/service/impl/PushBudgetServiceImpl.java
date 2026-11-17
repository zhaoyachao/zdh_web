package com.zyc.zdh.service.impl;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.PushBudgetInfo;
import com.zyc.zdh.service.PushBudgetService;
import com.zyc.zdh.service.ZdhPermissionService;
import com.zyc.zdh.shiro.RedisUtil;
import com.zyc.zdh.util.Const;
import com.zyc.zdh.util.JsonUtil;
import com.zyc.zdh.util.LogUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 推送预算业务服务实现（数据存储于Redis，非数据库表）
 */
@Service
public class PushBudgetServiceImpl implements PushBudgetService {

    public final static String PUSH_BUDGET_KEY_PREFIX = "budgetinfo-";
    public final static String PUSH_BUDGET_DATA_KEY_PREFIX = "budget-";

    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private ZdhPermissionService zdhPermissionService;

    @Override
    public PageResult<List<PushBudgetInfo>> listByPage(UserContext ctx, String context, String product_code,
                                                       int limit, int offset) throws Exception {
        List<PushBudgetInfo> list = listAllBudgets();

        if (!StringUtils.isEmpty(product_code)) {
            List<PushBudgetInfo> filtered = new ArrayList<>();
            for (PushBudgetInfo info : list) {
                if (product_code.equals(info.getProduct_code())) {
                    filtered.add(info);
                }
            }
            list = filtered;
        }

        if (!StringUtils.isEmpty(context)) {
            List<PushBudgetInfo> filtered = new ArrayList<>();
            for (PushBudgetInfo info : list) {
                if ((info.getProduct_code() != null && info.getProduct_code().contains(context))
                        || (info.getPush_server() != null && info.getPush_server().contains(context))) {
                    filtered.add(info);
                }
            }
            list = filtered;
        }

        // 按更新时间倒序
        Collections.sort(list, new Comparator<PushBudgetInfo>() {
            @Override
            public int compare(PushBudgetInfo o1, PushBudgetInfo o2) {
                String t1 = o1.getUpdate_time() == null ? "" : o1.getUpdate_time();
                String t2 = o2.getUpdate_time() == null ? "" : o2.getUpdate_time();
                return t2.compareTo(t1);
            }
        });

        int total = list.size();
        int from = Math.min(Math.max(offset, 0), total);
        int to = Math.min(Math.max(offset, 0) + Math.max(limit, 0), total);
        List<PushBudgetInfo> rows = list.subList(from, to);
        zdhPermissionService.dynamicAuth(ctx, rows);

        PageResult<List<PushBudgetInfo>> pageResult = new PageResult<>();
        pageResult.setTotal(total);
        pageResult.setRows(rows);

        return pageResult;
    }

    @Override
    public PushBudgetInfo detail(UserContext ctx, String product_code, String channel_code, String push_server) throws Exception {
        Object value = redisUtil.get(buildBudgetKey(product_code, push_server, channel_code));
        if (value == null || StringUtils.isEmpty(value.toString())) {
            return null;
        }
        PushBudgetInfo pushBudgetInfo = JsonUtil.toJavaBean(value.toString(), PushBudgetInfo.class);
        checkAttrPermissionByProduct(ctx, pushBudgetInfo.getProduct_code(), Const.ATTR_ACTIONS_SELECT);
        return pushBudgetInfo;
    }

    @Override
    public String add(UserContext ctx, PushBudgetInfo pushBudgetInfo) throws Exception {
        String error = checkBudget(pushBudgetInfo);
        if (error != null) {
            return error;
        }
        checkAttrPermissionByProduct(ctx, pushBudgetInfo.getProduct_code(), Const.ATTR_ACTIONS_ADD);

        if (redisUtil.exists(buildBudgetKey(pushBudgetInfo.getProduct_code(), pushBudgetInfo.getPush_server(), pushBudgetInfo.getChannel_code()))) {
            return "产品[" + pushBudgetInfo.getProduct_code() + "]的["
                    + pushBudgetInfo.getPush_server() + "]推送预算已存在";
        }

        saveBudget(ctx, pushBudgetInfo);
        return null;
    }

    @Override
    public String update(UserContext ctx, PushBudgetInfo pushBudgetInfo) throws Exception {
        String error = checkBudget(pushBudgetInfo);
        if (error != null) {
            return error;
        }
        checkAttrPermissionByProduct(ctx, pushBudgetInfo.getProduct_code(), Const.ATTR_ACTIONS_EDIT);

        saveBudget(ctx, pushBudgetInfo);
        return null;
    }

    @Override
    public void delete(UserContext ctx, String ids) throws Exception {
        String[] idArr = ids.split(",");
        for (String id : idArr) {
            // id格式: product_code|push_server
            String[] parts = id.split("\\|");
            if (parts.length != 3 || StringUtils.isEmpty(parts[0]) || StringUtils.isEmpty(parts[1])) {
                continue;
            }
            checkAttrPermissionByProduct(ctx, parts[0], Const.ATTR_ACTIONS_EDIT);

            redisUtil.remove(buildBudgetKey(parts[0], parts[1],parts[2]));
        }
    }

    private List<PushBudgetInfo> listAllBudgets() {
        List<PushBudgetInfo> list = new ArrayList<>();
        Set<String> keys = redisUtil.scan(PUSH_BUDGET_KEY_PREFIX + "*");
        if (keys == null || keys.isEmpty()) {
            return list;
        }
        for (String key : keys) {
            Object value = redisUtil.get(key);
            if (value == null || StringUtils.isEmpty(value.toString())) {
                continue;
            }
            try {
                PushBudgetInfo info = JsonUtil.toJavaBean(value.toString(), PushBudgetInfo.class);
                if (info != null && !StringUtils.isEmpty(info.getProduct_code())
                        && !StringUtils.isEmpty(info.getPush_server())) {
                    list.add(info);
                }
            } catch (Exception e) {
                LogUtil.error(this.getClass(), new Exception("推送预算数据解析失败, key=" + key, e));
            }
        }
        return list;
    }

    private void saveBudget(UserContext ctx, PushBudgetInfo pushBudgetInfo) throws Exception {
        pushBudgetInfo.setOwner(ctx.getOwner());
        pushBudgetInfo.setUpdate_time(new SimpleDateFormat(Const.DATE_TIME_FORMAT).format(new Date()));
        String key = buildBudgetKey(pushBudgetInfo.getProduct_code(), pushBudgetInfo.getPush_server(), pushBudgetInfo.getChannel_code());
        redisUtil.set(key, JsonUtil.formatJsonString(pushBudgetInfo));
        redisUtil.set(buildBudgetKey2(pushBudgetInfo.getProduct_code(), pushBudgetInfo.getPush_server(), pushBudgetInfo.getChannel_code()), pushBudgetInfo.getBudget_count().toString());
    }

    private String checkBudget(PushBudgetInfo pushBudgetInfo) {
        if (pushBudgetInfo == null || StringUtils.isEmpty(pushBudgetInfo.getProduct_code())) {
            return "产品Code不能为空";
        }
        if (StringUtils.isEmpty(pushBudgetInfo.getPush_server())) {
            return "推送服务不能为空";
        }
        if (pushBudgetInfo.getBudget_count() == null || pushBudgetInfo.getBudget_count() < 0) {
            return "预算条数必须大于0";
        }
        return null;
    }

    private String buildBudgetKey(String productCode, String pushServer, String channelCode) {
        return PUSH_BUDGET_KEY_PREFIX + productCode + "-" + pushServer+"-"+channelCode;
    }

    private String buildBudgetKey2(String productCode, String pushServer, String channelCode) {
        return PUSH_BUDGET_DATA_KEY_PREFIX + productCode + "-" + pushServer+"-"+channelCode;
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
        Map<String, Map<String, String>> dim_product_attrs = zdhPermissionService.get_dim_value_attr_by_user_account(ctx.getProductCode(), ctx.getOwner(), ctx.getUserGroup(), Const.PERMISSION_DIM_PRODUCT_CODE);
        for (String action: actions){
            if(action.equalsIgnoreCase(Const.ATTR_ACTION_SELECT)){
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
}
