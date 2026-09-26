package com.zyc.zdh.controller.zdhpush;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.controller.BaseController;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.PushBudgetInfo;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.service.ZdhPermissionService;
import com.zyc.zdh.shiro.RedisUtil;
import com.zyc.zdh.util.JsonUtil;
import com.zyc.zdh.util.LogUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Set;

/**
 * 推送预算管理服务（数据存储于Redis，非数据库表）
 * Redis key: push_budget:{product_code}:{push_server}
 */
@Controller
public class PushBudgetController extends BaseController {

    public final static String PUSH_BUDGET_KEY_PREFIX = "budgetinfo-";
    public final static String PUSH_BUDGET_DATA_KEY_PREFIX = "budget-";
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private ZdhPermissionService zdhPermissionService;

    /**
     * 推送预算管理列表首页
     */
    @RequestMapping(value = "/push_budget_index", method = RequestMethod.GET)
    public String push_budget_index() {
        return "push/push_budget_index";
    }

    /**
     * 推送预算管理新增/编辑首页
     */
    @RequestMapping(value = "/push_budget_add_index", method = RequestMethod.GET)
    public String push_budget_add_index() {
        return "push/push_budget_add_index";
    }

    /**
     * 推送预算分页列表（Redis scan + 内存过滤分页）
     */
    @SentinelResource(value = "push_budget_list_by_page", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_budget_list_by_page", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PageResult<List<PushBudgetInfo>>> push_budget_list_by_page(String context, String product_code, int limit, int offset) {
        try {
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
            dynamicAuth(zdhPermissionService, rows);

            PageResult<List<PushBudgetInfo>> pageResult = new PageResult<>();
            pageResult.setTotal(total);
            pageResult.setRows(rows);

            return ReturnInfo.buildSuccess(pageResult);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("推送预算列表查询失败", e);
        }
    }

    /**
     * 推送预算明细
     */
    @SentinelResource(value = "push_budget_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_budget_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PushBudgetInfo> push_budget_detail(String product_code, String channel_code, String push_server) {
        try {
            if (StringUtils.isEmpty(product_code) || StringUtils.isEmpty(push_server)) {
                return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "产品Code和推送服务不能为空", null);
            }
            Object value = redisUtil.get(buildBudgetKey(product_code, push_server, channel_code));
            if (value == null || StringUtils.isEmpty(value.toString())) {
                return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "预算配置不存在", null);
            }
            PushBudgetInfo pushBudgetInfo = JsonUtil.toJavaBean(value.toString(), PushBudgetInfo.class);
            checkAttrPermissionByProduct(zdhPermissionService, pushBudgetInfo.getProduct_code(), getAttrSelect());
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", pushBudgetInfo);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 推送预算新增
     */
    @SentinelResource(value = "push_budget_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_budget_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PushBudgetInfo> push_budget_add(PushBudgetInfo pushBudgetInfo) {
        try {
            String error = checkBudget(pushBudgetInfo);
            if (error != null) {
                return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), error, null);
            }
            checkAttrPermissionByProduct(zdhPermissionService, pushBudgetInfo.getProduct_code(), getAttrAdd());

            if (redisUtil.exists(buildBudgetKey(pushBudgetInfo.getProduct_code(), pushBudgetInfo.getPush_server(), pushBudgetInfo.getChannel_code()))) {
                return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "产品[" + pushBudgetInfo.getProduct_code() + "]的["
                        + pushBudgetInfo.getPush_server() + "]推送预算已存在", null);
            }

            saveBudget(pushBudgetInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "新增成功", pushBudgetInfo);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "新增失败", e);
        }
    }

    /**
     * 推送预算更新
     */
    @SentinelResource(value = "push_budget_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_budget_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PushBudgetInfo> push_budget_update(PushBudgetInfo pushBudgetInfo) {
        try {
            String error = checkBudget(pushBudgetInfo);
            if (error != null) {
                return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), error, null);
            }
            checkAttrPermissionByProduct(zdhPermissionService, pushBudgetInfo.getProduct_code(), getAttrEdit());

            saveBudget(pushBudgetInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", pushBudgetInfo);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }

    /**
     * 推送预算删除
     * ids格式: product_code|push_server，多个以英文逗号分隔
     */
    @SentinelResource(value = "push_budget_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_budget_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PushBudgetInfo> push_budget_delete(String ids) {
        try {
            if (StringUtils.isEmpty(ids)) {
                return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "请选择要删除的推送预算", null);
            }
            String[] idArr = ids.split(",");
            for (String id : idArr) {
                // id格式: product_code|push_server
                String[] parts = id.split("\\|");
                if (parts.length != 3 || StringUtils.isEmpty(parts[0]) || StringUtils.isEmpty(parts[1])) {
                    continue;
                }
                checkAttrPermissionByProduct(zdhPermissionService, parts[0], getAttrEdit());

                redisUtil.remove(buildBudgetKey(parts[0], parts[1],parts[2]));
            }
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e);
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

    private void saveBudget(PushBudgetInfo pushBudgetInfo) throws Exception {
        pushBudgetInfo.setOwner(getOwner());
        pushBudgetInfo.setUpdate_time(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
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
}
