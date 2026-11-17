package com.zyc.zdh.controller.zdhpush;


import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.controller.BaseController;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.PushBudgetInfo;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.service.PushBudgetService;
import com.zyc.zdh.util.LogUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * 推送预算管理服务（数据存储于Redis，非数据库表）
 * Redis key: push_budget:{product_code}:{push_server}
 * 负责会话信息构建与请求转发, 数据权限校验与业务逻辑下沉至PushBudgetService
 */
@Controller
public class PushBudgetController extends BaseController {

    @Autowired
    private PushBudgetService pushBudgetService;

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
            PageResult<List<PushBudgetInfo>> pageResult = pushBudgetService.listByPage(userContext(), context, product_code, limit, offset);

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
            PushBudgetInfo pushBudgetInfo = pushBudgetService.detail(userContext(), product_code, channel_code, push_server);
            if (pushBudgetInfo == null) {
                return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "预算配置不存在", null);
            }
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
            String error = pushBudgetService.add(userContext(), pushBudgetInfo);
            if (error != null) {
                return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), error, null);
            }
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
            String error = pushBudgetService.update(userContext(), pushBudgetInfo);
            if (error != null) {
                return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), error, null);
            }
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
            pushBudgetService.delete(userContext(), ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e);
        }
    }
}
