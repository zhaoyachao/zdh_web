package com.zyc.zdh.controller.digitalmarket;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.controller.BaseController;
import com.zyc.zdh.entity.PluginInfo;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.service.PluginService;
import com.zyc.zdh.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * 智能营销-插件服务
 * 负责会话信息构建与请求转发, 数据权限校验与业务逻辑下沉至PluginService
 */
@Controller
public class PluginController extends BaseController {

    @Autowired
    private PluginService pluginService;

    /**
     * 插件列表首页
     * @return
     */
    @RequestMapping(value = "/plugin_index", method = RequestMethod.GET)
    public String plugin_index() {

        return "digitalmarket/plugin_index";
    }

    /**
     * 插件列表
     * @param plugin_name 关键字
     * @return
     */
    @SentinelResource(value = "plugin_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/plugin_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<PluginInfo>> plugin_list(String plugin_name, String product_code, String dim_group) {
        try{
            List<PluginInfo> pluginInfos = pluginService.selectByParams(userContext(), plugin_name, product_code, dim_group);
            return ReturnInfo.buildSuccess(pluginInfos);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("插件列表查询失败", e);
        }

    }

    /**
     * 插件新增首页
     * @return
     */
    @RequestMapping(value = "/plugin_add_index", method = RequestMethod.GET)
    public String plugin_add_index() {

        return "digitalmarket/plugin_add_index";
    }

    /**
     * 插件明细页面
     * @return
     */
    @RequestMapping(value = "/plugin_detail2", method = RequestMethod.GET)
    public String plugin_detail2() {

        return "digitalmarket/plugin_detail2";
    }
    /**
     * 插件明细
     * @param id 主键ID
     * @return
     */
    @SentinelResource(value = "plugin_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/plugin_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PluginInfo> plugin_detail(String id) {
        try {
            PluginInfo pluginInfo = pluginService.selectById(userContext(), id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", pluginInfo);
        } catch (Exception e) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 根据code查询插件明细
     * @param plugin_code
     * @return
     */
    @SentinelResource(value = "plugin_detail_by_code", blockHandler = "handleReturn")
    @RequestMapping(value = "/plugin_detail_by_code", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PluginInfo> plugin_detail_by_code(String plugin_code, String product_code) {
        try {
            PluginInfo pluginInfo = pluginService.selectByCode(userContext(), plugin_code, product_code);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", pluginInfo);
        } catch (Exception e) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 插件更新
     * @param pluginInfo
     * @param param_code 参数code
     * @param param_context 参数说明
     * @param param_operate 参数操作符
     * @param param_value 参数可选值
     * @return
     */
    @SentinelResource(value = "plugin_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/plugin_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PluginInfo> plugin_update(PluginInfo pluginInfo,String[] param_code, String[] param_context, String[] param_type,String[] param_operate, String[] param_value) {
        try {
            PluginInfo updated = pluginService.update(userContext(), pluginInfo, param_code, param_context, param_type, param_operate, param_value);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", updated);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }


    /**
     * 插件新增
     * @param pluginInfo
     * @param param_code 参数code
     * @param param_context 参数说明
     * @param param_operate 参数操作符
     * @param param_value 参数可选值
     * @return
     */
    @SentinelResource(value = "plugin_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/plugin_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PluginInfo> plugin_add(PluginInfo pluginInfo,String[] param_code, String[] param_context, String[] param_type, String[] param_operate, String[] param_value) {
        try {
            PluginInfo added = pluginService.add(userContext(), pluginInfo, param_code, param_context, param_type, param_operate, param_value);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "新增成功", added);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "新增失败", e);
        }
    }

    /**
     * 插件删除
     * @param ids
     * @return
     */
    @SentinelResource(value = "plugin_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/plugin_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo plugin_delete(String[] ids) {
        try {
            pluginService.delete(userContext(), ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e.getMessage());
        }
    }


}
