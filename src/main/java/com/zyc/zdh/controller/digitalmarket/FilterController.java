package com.zyc.zdh.controller.digitalmarket;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.controller.BaseController;
import com.zyc.zdh.entity.FilterInfo;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.service.FilterService;
import com.zyc.zdh.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * 智能营销-过滤规则服务
 * 负责会话信息构建与请求转发, 数据权限校验与业务逻辑下沉至FilterService
 */
@Controller
public class FilterController extends BaseController {

    @Autowired
    private FilterService filterService;

    /**
     * 过滤列表首页
     * @return
     */
    @RequestMapping(value = "/filter_index", method = RequestMethod.GET)
    public String filter_index() {

        return "digitalmarket/filter_index";
    }

    /**
     * 过滤列表
     * @param filter_name 关键字
     * @return
     */
    @SentinelResource(value = "filter_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/filter_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public  ReturnInfo<List<FilterInfo>> filter_list(String filter_name, String product_code, String dim_group) {
        try{
            List<FilterInfo> filterInfos = filterService.selectByParams(userContext(), filter_name, product_code, dim_group);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", filterInfos);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }

    }

    /**
     * 过滤新增首页
     * @return
     */
    @RequestMapping(value = "/filter_add_index", method = RequestMethod.GET)
    public String filter_add_index() {

        return "digitalmarket/filter_add_index";
    }


    /**
     * 过滤明细
     * @param id 主键ID
     * @return
     */
    @SentinelResource(value = "filter_detail2", blockHandler = "handleReturn")
    @RequestMapping(value = "/filter_detail2", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<FilterInfo> filter_detail(String id) {
        try {
            FilterInfo filterInfo = filterService.selectById(userContext(), id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", filterInfo);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 过滤更新
     * @param filterInfo
     * @return
     */
    @SentinelResource(value = "filter_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/filter_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<FilterInfo> filter_update(FilterInfo filterInfo) {
        try {
            FilterInfo updated = filterService.update(userContext(), filterInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", updated);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }


    /**
     * 过滤新增
     * @param filterInfo
     * @return
     */
    @SentinelResource(value = "filter_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/filter_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo filter_add(FilterInfo filterInfo) {
        try {
            filterService.add(userContext(), filterInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "新增成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "新增失败", e.getMessage());
        }
    }

    /**
     * 过滤删除
     * @param ids id数组
     * @return
     */
    @SentinelResource(value = "filter_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/filter_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo filter_delete(String[] ids) {
        try {
            filterService.delete(userContext(), ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e.getMessage());
        }
    }

    /**
     * 过滤值新增首页
     * @return
     */
    @RequestMapping(value = "/filter_add_value_index", method = RequestMethod.GET)
    public String filter_add_value_index() {

        return "digitalmarket/filter_add_value_index";
    }

    /**
     * 过滤值新增
     * @param id 过滤规则ID
     * @param filter_value 过滤值
     * @param filter_operate 操作,del:出过滤 ,add: 入过滤
     * @return
     */
    @SentinelResource(value = "filter_add_value", blockHandler = "handleReturn")
    @RequestMapping(value = "/filter_add_value", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo filter_add_value(String id, String filter_value, String filter_operate) {
        try {
            filterService.addValue(userContext(), id, filter_value, filter_operate);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "操作成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "操作失败", e.getMessage());
        }
    }

}
