package com.zyc.zdh.controller.zdhpush;


import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.controller.BaseController;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.PushParamInfo;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.service.PushParamService;
import com.zyc.zdh.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * 模版参数配置服务
 * 负责会话信息构建与请求转发, 数据权限校验与业务逻辑下沉至PushParamService
 */
@Controller
public class PushParamController extends BaseController {

    @Autowired
    private PushParamService pushParamService;

    /**
     * 模版参数配置列表首页
     */
    @RequestMapping(value = "/push_param_index", method = RequestMethod.GET)
    public String push_param_index() {
        return "push/push_param_index";
    }

    /**
     * 模版参数配置列表
     */
    @SentinelResource(value = "push_param_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_param_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<PushParamInfo>> push_param_list(String context, String product_code) {
        try {
            List<PushParamInfo> pushParamInfos = pushParamService.list(userContext(), context, product_code);
            return ReturnInfo.buildSuccess(pushParamInfos);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("模版参数配置列表查询失败", e);
        }
    }

    /**
     * 模版参数配置分页列表
     */
    @SentinelResource(value = "push_param_list_by_page", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_param_list_by_page", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PageResult<List<PushParamInfo>>> push_param_list_by_page(String context, String product_code, int limit, int offset) {
        try {
            PageResult<List<PushParamInfo>> pageResult = pushParamService.listByPage(userContext(), context, product_code, limit, offset);
            return ReturnInfo.buildSuccess(pageResult);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("模版参数配置列表分页查询失败", e);
        }
    }

    /**
     * 模版参数配置新增/编辑首页
     */
    @RequestMapping(value = "/push_param_add_index", method = RequestMethod.GET)
    public String push_param_add_index() {
        return "push/push_param_add_index";
    }

    /**
     * 模版参数配置明细
     */
    @SentinelResource(value = "push_param_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_param_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PushParamInfo> push_param_detail(String id) {
        try {
            PushParamInfo pushParamInfo = pushParamService.detail(userContext(), id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", pushParamInfo);
        } catch (Exception e) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 模版参数配置新增
     */
    @SentinelResource(value = "push_param_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_param_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PushParamInfo> push_param_add(PushParamInfo pushParamInfo) {
        try {
            String error = pushParamService.add(userContext(), pushParamInfo);
            if (error != null) {
                return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), error, null);
            }
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "新增成功", pushParamInfo);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "新增失败", e);
        }
    }

    /**
     * 模版参数配置更新
     */
    @SentinelResource(value = "push_param_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_param_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PushParamInfo> push_param_update(PushParamInfo pushParamInfo) {
        try {
            String error = pushParamService.update(userContext(), pushParamInfo);
            if (error != null) {
                return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), error, null);
            }
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", pushParamInfo);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }

    /**
     * 模版参数配置删除
     */
    @SentinelResource(value = "push_param_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_param_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo push_param_delete(String[] ids) {
        try {
            pushParamService.delete(userContext(), ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e.getMessage());
        }
    }
}
