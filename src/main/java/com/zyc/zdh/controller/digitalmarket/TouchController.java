package com.zyc.zdh.controller.digitalmarket;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.controller.BaseController;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.entity.TouchConfigInfo;
import com.zyc.zdh.service.TouchService;
import com.zyc.zdh.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * 智能营销-过滤规则服务
 * 负责会话信息构建与请求转发, 数据权限校验与业务逻辑下沉至TouchService
 */
@Controller
public class TouchController extends BaseController {

    @Autowired
    private TouchService touchService;

    /**
     * 在线节点配置首页
     * @return
     */
    @RequestMapping(value = "/online_detail", method = RequestMethod.GET)
    public String online_detail() {

        return "digitalmarket/online_detail";
    }


    /**
     * 触达配置首页
     * @return
     */
    @RequestMapping(value = "/touch_index", method = RequestMethod.GET)
    public String touch_index() {

        return "digitalmarket/touch_index";
    }


    /**
     * 触达配置列表
     * @param touch_context
     * @param limit
     * @param offset
     * @return
     */
    @SentinelResource(value = "touch_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/touch_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PageResult<List<TouchConfigInfo>>> touch_list(String touch_context, String product_code, String dim_group, int limit, int offset) {
        try {
            PageResult<List<TouchConfigInfo>> pageResult = touchService.touchList(userContext(), touch_context, product_code, dim_group, limit, offset);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", pageResult);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 触达配置新增首页
     * @return
     */
    @RequestMapping(value = "/touch_add_index", method = RequestMethod.GET)
    public String touch_add_index() {

        return "digitalmarket/touch_add_index";
    }

    /**
     * 触达明细
     * @param id
     * @return
     */
    @SentinelResource(value = "touch_detail2", blockHandler = "handleReturn")
    @RequestMapping(value = "/touch_detail2", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<TouchConfigInfo> touch_detail(String id) {
        try {
            TouchConfigInfo touchConfigInfo = touchService.touchDetail(userContext(), id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", touchConfigInfo);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 触达配置更新
     * @param touchConfigInfo
     * @return
     */
    @SentinelResource(value = "touch_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/touch_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo touch_update(TouchConfigInfo touchConfigInfo) {
        try {
            TouchConfigInfo update = touchService.touchUpdate(userContext(), touchConfigInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", update);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }


    /**
     * 触达配置新增
     * @param touchConfigInfo
     * @return
     */
    @SentinelResource(value = "touch_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/touch_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo touch_add(TouchConfigInfo touchConfigInfo) {
        try {
            touchService.touchAdd(userContext(), touchConfigInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "新增成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "新增失败", e.getMessage());
        }
    }

    /**
     * 触达配置删除
     * @param ids
     * @return
     */
    @SentinelResource(value = "touch_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/touch_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo touch_delete(String[] ids) {
        try {
            touchService.touchDelete(userContext(), ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e.getMessage());
        }
    }



    /**
     * 触达组件明细页
     * @return
     */
    @RequestMapping(value = "/touch_detail", method = RequestMethod.GET)
    public String touch_detail() {

        return "digitalmarket/touch_detail";
    }

    /**
     * 触达配置明细
     * @param touch_task 触达任务类型,email,sms
     * @return
     */
    @SentinelResource(value = "touch_list_by_task", blockHandler = "handleReturn")
    @RequestMapping(value = "/touch_list_by_task", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<TouchConfigInfo>> touch_list_by_task(String touch_task) {
        try {
            List<TouchConfigInfo> touchConfigInfos = touchService.touchListByTask(userContext(), touch_task);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", touchConfigInfos);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

}
