package com.zyc.zdh.controller.zdhpush;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.controller.BaseController;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.entity.WechatSubscriptionInfo;
import com.zyc.zdh.service.WechatFollowService;
import com.zyc.zdh.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * 微信关注状态表服务
 * 负责会话信息构建与请求转发, 数据权限校验与业务逻辑下沉至WechatFollowService
 *
 * 使用权限控制需要WechatSubscriptionInfo 继承BaseProductAuthInfo 或者 BaseProductAndDimGroupAuthInfo
 */
@Controller
public class WechatFollowController extends BaseController {

    @Autowired
    private WechatFollowService wechatFollowService;

    /**
     * 微信关注状态表列表首页
     * @return
     */
    @RequestMapping(value = "/wechat_follow_index", method = RequestMethod.GET)
    public String wechat_follow_index() {

        return "push/wechat_follow_index";
    }

    /**
     * 微信关注状态表列表
     * @param context 关键字
     * @param wechat_channel 服务号
     * @return
     */
    @SentinelResource(value = "wechat_follow_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_follow_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<WechatSubscriptionInfo>> wechat_follow_list(String context, String wechat_channel) {
        try{
            List<WechatSubscriptionInfo> wechatSubscriptionInfos = wechatFollowService.selectByParams(userContext(), context, wechat_channel);
            return ReturnInfo.buildSuccess(wechatSubscriptionInfos);
        }catch(Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("微信关注状态表列表查询失败", e);
        }

    }


    /**
    * 微信关注状态表分页列表
    * @param context 关键字
    * @param wechat_channel 服务号
    * @param limit 分页大小
    * @param offset 分页下标
    * @return
    */
    @SentinelResource(value = "wechat_follow_list_by_page", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_follow_list_by_page", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PageResult<List<WechatSubscriptionInfo>>> wechat_follow_list_by_page(String context,String wechat_channel, int limit, int offset) {
        try{
            PageResult<List<WechatSubscriptionInfo>> pageResult = wechatFollowService.selectByParamsByPage(userContext(), context, wechat_channel, limit, offset);
            return ReturnInfo.buildSuccess(pageResult);
        }catch(Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("微信关注状态表列表分页查询失败", e);
        }

    }

    /**
     * 微信关注状态表新增首页
     * @return
     */
    @RequestMapping(value = "/wechat_follow_add_index", method = RequestMethod.GET)
    public String wechat_follow_add_index() {

        return "push/wechat_follow_add_index";
    }

    /**
     * 微信关注状态表明细
     * @param id 主键ID
     * @return
     */
    @SentinelResource(value = "wechat_follow_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_follow_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<WechatSubscriptionInfo> wechat_follow_detail(String id) {
        try {
            WechatSubscriptionInfo wechatSubscriptionInfo = wechatFollowService.selectById(userContext(), id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", wechatSubscriptionInfo);
        } catch (Exception e) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 微信关注状态表更新
     * @param wechatSubscriptionInfo
     * @return
     */
    @SentinelResource(value = "wechat_follow_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_follow_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<WechatSubscriptionInfo> wechat_follow_update(WechatSubscriptionInfo wechatSubscriptionInfo) {
        try {
            WechatSubscriptionInfo wechatSubscriptionInfoResult = wechatFollowService.update(userContext(), wechatSubscriptionInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", wechatSubscriptionInfoResult);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }


    /**
     * 微信关注状态表新增
     * @param wechatSubscriptionInfo
     * @return
     */
    @SentinelResource(value = "wechat_follow_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_follow_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<WechatSubscriptionInfo> wechat_follow_add(WechatSubscriptionInfo wechatSubscriptionInfo) {
        try {
            WechatSubscriptionInfo wechatSubscriptionInfoResult = wechatFollowService.add(userContext(), wechatSubscriptionInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "新增成功", wechatSubscriptionInfoResult);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "新增失败", e);
        }
    }

    /**
     * 微信关注状态表删除
     * @param ids
     * @return
     */
    @SentinelResource(value = "wechat_follow_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_follow_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo wechat_follow_delete(String[] ids) {
        try {
            wechatFollowService.delete(userContext(), ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e.getMessage());
        }
    }

}
