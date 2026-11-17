package com.zyc.zdh.controller.zdhpush;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.controller.BaseController;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.entity.WechatOpTask;
import com.zyc.zdh.service.WechatOpTaskService;
import com.zyc.zdh.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * 运营任务管理服务
 */
@Controller
public class WechatOpTaskController extends BaseController {

    @Autowired
    private WechatOpTaskService wechatOpTaskService;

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
            PageResult<List<WechatOpTask>> pageResult = wechatOpTaskService.listByPage(userContext(), context, product_code, status, limit, offset);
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
            WechatOpTask task = wechatOpTaskService.detail(userContext(), id);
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
    public ReturnInfo<WechatOpTask> wechat_op_task_add(WechatOpTask task) {
        try {
            WechatOpTask result = wechatOpTaskService.add(userContext(), task);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "新增成功", result);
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
    public ReturnInfo<WechatOpTask> wechat_op_task_update(WechatOpTask task) {
        try {
            WechatOpTask result = wechatOpTaskService.update(userContext(), task);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", result);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }

    /**
     * 运营任务删除
     */
    @SentinelResource(value = "wechat_op_task_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_op_task_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo wechat_op_task_delete(String[] ids) {
        try {
            wechatOpTaskService.delete(userContext(), ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e.getMessage());
        }
    }
}
