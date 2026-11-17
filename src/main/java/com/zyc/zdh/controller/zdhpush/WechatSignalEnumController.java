package com.zyc.zdh.controller.zdhpush;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.controller.BaseController;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.entity.WechatSignalEnum;
import com.zyc.zdh.service.WechatSignalEnumService;
import com.zyc.zdh.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * 信令枚举管理服务
 * 负责会话信息构建与请求转发, 数据权限校验与业务逻辑下沉至WechatSignalEnumService
 */
@Controller
public class WechatSignalEnumController extends BaseController {

    @Autowired
    private WechatSignalEnumService wechatSignalEnumService;

    /**
     * 信令枚举列表首页
     * @return
     */
    @RequestMapping(value = "/wechat_signal_enum_index", method = RequestMethod.GET)
    public String wechat_signal_enum_index() {
        return "push/wechat_signal_enum_index";
    }

    /**
     * 信令枚举分页列表
     * @param context 关键字
     * @param product_code 产品code
     * @param wechat_channel 服务号
     * @param limit 分页大小
     * @param offset 分页下标
     * @return
     */
    @SentinelResource(value = "wechat_signal_enum_list_by_page", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_signal_enum_list_by_page", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PageResult<List<WechatSignalEnum>>> wechat_signal_enum_list_by_page(String context, String product_code, String wechat_channel, int limit, int offset) {
        try{
            PageResult<List<WechatSignalEnum>> pageResult = wechatSignalEnumService.selectByParamsByPage(userContext(), context, product_code, wechat_channel, limit, offset);
            return ReturnInfo.buildSuccess(pageResult);
        }catch(Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("信令枚举列表查询失败", e);
        }
    }

    /**
     * 信令枚举新增首页
     * @return
     */
    @RequestMapping(value = "/wechat_signal_enum_add_index", method = RequestMethod.GET)
    public String wechat_signal_enum_add_index() {
        return "push/wechat_signal_enum_add_index";
    }

    /**
     * 信令枚举明细
     * @param id 主键ID
     * @return
     */
    @SentinelResource(value = "wechat_signal_enum_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_signal_enum_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<WechatSignalEnum> wechat_signal_enum_detail(String id) {
        try {
            WechatSignalEnum wechatSignalEnum = wechatSignalEnumService.selectById(userContext(), id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", wechatSignalEnum);
        } catch (Exception e) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 信令枚举新增
     * @param wechatSignalEnum
     * @return
     */
    @SentinelResource(value = "wechat_signal_enum_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_signal_enum_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<WechatSignalEnum> wechat_signal_enum_add(WechatSignalEnum wechatSignalEnum) {
        try {
            wechatSignalEnum = wechatSignalEnumService.add(userContext(), wechatSignalEnum);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "新增成功", wechatSignalEnum);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "新增失败", e);
        }
    }

    /**
     * 信令枚举更新
     * @param wechatSignalEnum
     * @return
     */
    @SentinelResource(value = "wechat_signal_enum_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_signal_enum_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<WechatSignalEnum> wechat_signal_enum_update(WechatSignalEnum wechatSignalEnum) {
        try {
            wechatSignalEnum = wechatSignalEnumService.update(userContext(), wechatSignalEnum);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", wechatSignalEnum);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }

    /**
     * 信令枚举删除
     * @param ids
     * @return
     */
    @SentinelResource(value = "wechat_signal_enum_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_signal_enum_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo wechat_signal_enum_delete(String[] ids) {
        try {
            wechatSignalEnumService.delete(userContext(), ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e.getMessage());
        }
    }
}
