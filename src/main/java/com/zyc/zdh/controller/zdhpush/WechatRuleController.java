package com.zyc.zdh.controller.zdhpush;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.controller.BaseController;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.entity.WechatRuleInfo;
import com.zyc.zdh.service.WechatRuleService;
import com.zyc.zdh.util.LogUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * 微信回复规则表服务
 *
 * 使用权限控制需要WechatRuleInfo 继承BaseProductAuthInfo 或者 BaseProductAndDimGroupAuthInfo
 */
@Slf4j
@Controller
public class WechatRuleController extends BaseController {

    @Autowired
    private WechatRuleService wechatRuleService;

    /**
     * 微信回复规则表列表首页
     * @return
     */
    @RequestMapping(value = "/wechat_rule_index", method = RequestMethod.GET)
    public String wechat_rule_index() {

        return "push/wechat_rule_index";
    }

    /**
     * 微信回复规则表列表
     * @param context 关键字
     * @param product_code 产品
     * @return
     */
    @SentinelResource(value = "wechat_rule_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_rule_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<WechatRuleInfo>> wechat_rule_list(String context, String product_code) {
        try{
            List<WechatRuleInfo> wechatRuleInfos = wechatRuleService.list(userContext(), context, product_code);
            return ReturnInfo.buildSuccess(wechatRuleInfos);
        }catch(Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("微信回复规则表列表查询失败", e);
        }

    }


    /**
    * 微信回复规则表分页列表
    * @param context 关键字
    * @param product_code 产品code
    * @param limit 分页大小
    * @param offset 分页下标
    * @return
    */
    @SentinelResource(value = "wechat_rule_list_by_page", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_rule_list_by_page", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PageResult<List<WechatRuleInfo>>> wechat_rule_list_by_page(String context,String product_code, int limit, int offset) {
        try{
            PageResult<List<WechatRuleInfo>> pageResult = wechatRuleService.listByPage(userContext(), context, product_code, limit, offset);
            return ReturnInfo.buildSuccess(pageResult);
        }catch(Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("微信回复规则表列表分页查询失败", e);
        }

    }

    /**
     * 微信回复规则表新增首页
     * @return
     */
    @RequestMapping(value = "/wechat_rule_add_index", method = RequestMethod.GET)
    public String wechat_rule_add_index() {

        return "push/wechat_rule_add_index";
    }

    /**
     * 微信回复规则表明细
     * @param id 主键ID
     * @return
     */
    @SentinelResource(value = "wechat_rule_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_rule_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<WechatRuleInfo> wechat_rule_detail(String id) {
        try {
            WechatRuleInfo wechatRuleInfo = wechatRuleService.detail(userContext(), id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", wechatRuleInfo);
        } catch (Exception e) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 微信回复规则表更新
     * @param wechatRuleInfo
     * @return
     */
    @SentinelResource(value = "wechat_rule_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_rule_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<WechatRuleInfo> wechat_rule_update(WechatRuleInfo wechatRuleInfo, String match_mode, String msg_type, String content, String title,
                                                         String description, String musicurl, String hqmusicurl, String thumbmediaid, String picurl, String url) {
        try {
            WechatRuleInfo result = wechatRuleService.update(userContext(), wechatRuleInfo, match_mode, msg_type, content, title, description, musicurl, hqmusicurl, thumbmediaid, picurl, url);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", result);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }


    /**
     * 微信回复规则表新增
     * @param wechatRuleInfo
     * @return
     */
    @SentinelResource(value = "wechat_rule_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_rule_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<WechatRuleInfo> wechat_rule_add(WechatRuleInfo wechatRuleInfo, String match_mode, String msg_type, String content, String title,
                                                      String description, String musicurl, String hqmusicurl, String thumbmediaid, String picurl, String url) {
        try {
            WechatRuleInfo result = wechatRuleService.add(userContext(), wechatRuleInfo, match_mode, msg_type, content, title, description, musicurl, hqmusicurl, thumbmediaid, picurl, url);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "新增成功", result);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "新增失败", e);
        }
    }

    /**
     * 微信回复规则表删除
     * @param ids
     * @return
     */
    @SentinelResource(value = "wechat_rule_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_rule_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo wechat_rule_delete(String[] ids) {
        try {
            wechatRuleService.delete(userContext(), ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e.getMessage());
        }
    }

    @SentinelResource(value = "wechat_rule_status", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_rule_status", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo wechat_rule_status(String id, String status) {
        try {
            wechatRuleService.updateStatus(userContext(), id, status);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e.getMessage());
        }
    }
}
