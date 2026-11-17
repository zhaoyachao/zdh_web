package com.zyc.zdh.controller.digitalmarket;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.controller.BaseController;
import com.zyc.zdh.entity.LabelInfo;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.service.LabelService;
import com.zyc.zdh.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * 智能营销-标签服务
 * 负责会话信息构建与请求转发, 数据权限校验与业务逻辑下沉至LabelService
 */
@Controller
public class LabelController extends BaseController {

    @Autowired
    private LabelService labelService;

    /**
     * 标签列表首页
     * @return
     */
    @RequestMapping(value = "/label_index", method = RequestMethod.GET)
    public String label_index() {

        return "digitalmarket/label_index";
    }

    /**
     * 标签列表
     * @param label_context 关键字
     * @param label_use_type 标签使用场景
     * @param product_code 产品code
     * @return
     */
    @SentinelResource(value = "label_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/label_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<LabelInfo>> label_list(String label_context, String label_use_type, String product_code) {
        try{
            List<LabelInfo> labelInfos = labelService.selectByParams(userContext(), label_context, label_use_type, product_code);
            return ReturnInfo.buildSuccess(labelInfos);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("标签列表查询失败", e);
        }

    }

    /**
     * 标签新增首页
     * @return
     */
    @RequestMapping(value = "/label_add_index", method = RequestMethod.GET)
    public String label_add_index() {

        return "digitalmarket/label_add_index";
    }


    /**
     * 标签明细
     * @param id 主键ID
     * @return
     */
    @SentinelResource(value = "label_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/label_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo label_detail(String id) {
        try {
            LabelInfo labelInfo = labelService.selectById(userContext(), id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", labelInfo);
        } catch (Exception e) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 根据code查询标签明细
     * @param label_code
     * @return
     */
    @SentinelResource(value = "label_detail_by_code", blockHandler = "handleReturn")
    @RequestMapping(value = "/label_detail_by_code", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo label_detail_by_code(String label_code, String label_use_type) {
        try {
            LabelInfo labelInfo = labelService.selectByCode(userContext(), label_code, label_use_type);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", labelInfo);
        } catch (Exception e) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 标签更新
     * @param labelInfo
     * @param param_code 参数code
     * @param param_context 参数说明
     * @param param_operate 参数操作符
     * @param param_value 参数可选值
     * @return
     */
    @SentinelResource(value = "label_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/label_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo label_update(LabelInfo labelInfo,String[] param_code, String[] param_context, String[] param_type,String[] param_operate, String[] param_value, String[] param_enum_key, String[] param_return_type) {
        try {
            LabelInfo updated = labelService.update(userContext(), labelInfo, param_code, param_context, param_type, param_operate, param_value, param_enum_key, param_return_type);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", updated);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }


    /**
     * 标签新增
     * @param labelInfo
     * @param param_code 参数code
     * @param param_context 参数说明
     * @param param_operate 参数操作符
     * @param param_value 参数可选值
     * @return
     */
    @SentinelResource(value = "label_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/label_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo label_add(LabelInfo labelInfo,String[] param_code, String[] param_context, String[] param_type, String[] param_operate, String[] param_value, String[] param_enum_key, String[] param_return_type) {
        try {
            labelService.add(userContext(), labelInfo, param_code, param_context, param_type, param_operate, param_value, param_enum_key, param_return_type);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "新增成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "新增失败", e.getMessage());
        }
    }

    /**
     * 标签删除
     * @param ids
     * @return
     */
    @SentinelResource(value = "label_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/label_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo label_delete(String[] ids) {
        try {
            labelService.delete(userContext(), ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e.getMessage());
        }
    }

    /**
     * 标签启用/禁用
     * @param id
     * @return
     */
    @SentinelResource(value = "label_enable", blockHandler = "handleReturn")
    @RequestMapping(value = "/label_enable", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo label_enable(String id) {
        try {
            labelService.enable(userContext(), id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e.getMessage());
        }
    }


    /**
     * 标签值新增首页
     * @return
     */
    @RequestMapping(value = "/label_online_add_value_index", method = RequestMethod.GET)
    public String label_online_add_value_index() {

        return "digitalmarket/label_online_add_value_index";
    }

    /**
     * 标签值新增
     * @param labelInfo
     * @param param_code 参数code
     * @param param_context 参数说明
     * @param param_value 参数可选值
     * @return
     */
    @SentinelResource(value = "label_online_add_value", blockHandler = "handleReturn")
    @RequestMapping(value = "/label_online_add_value", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo label_online_add_value(LabelInfo labelInfo,String[] param_code, String[] param_context, String[] param_type, String[] param_value, String uid) {
        try {
            labelService.onlineAddValue(userContext(), labelInfo, param_code, param_context, param_type, param_value, uid);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "新增成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "新增失败", e.getMessage());
        }
    }

}
