package com.zyc.zdh.controller.zdhpush;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.controller.BaseController;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.entity.WechatSendNewsInfo;
import com.zyc.zdh.service.WechatSendNewsService;
import com.zyc.zdh.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * 微信草稿发布明细服务
 * 负责会话信息构建与请求转发, 数据权限校验与业务逻辑下沉至WechatSendNewsService
 *
 * 使用权限控制需要WechatSendNewsInfo 继承BaseProductAuthInfo 或者 BaseProductAndDimGroupAuthInfo
 */
@Controller
public class WechatSendNewsController extends BaseController {

    @Autowired
    private WechatSendNewsService wechatSendNewsService;

    /**
     * 微信草稿发布明细列表首页
     * @return
     */
    @RequestMapping(value = "/wechat_send_news_index", method = RequestMethod.GET)
    public String wechat_send_news_index() {

        return "push/wechat_send_news_index";
    }

    /**
     * 微信草稿发布明细列表
     * @param context 关键字
     * @param wechat_channel 产品
     * @return
     */
    @SentinelResource(value = "wechat_send_news_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_send_news_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<WechatSendNewsInfo>> wechat_send_news_list(String context, String wechat_channel) {
        try{
            List<WechatSendNewsInfo> wechatSendNewsInfos = wechatSendNewsService.selectByParams(userContext(), context, wechat_channel);
            return ReturnInfo.buildSuccess(wechatSendNewsInfos);
        }catch(Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("微信草稿发布明细列表查询失败", e);
        }

    }


    /**
    * 微信草稿发布明细分页列表
    * @param context 关键字
    * @param wechat_channel 产品code
    * @param limit 分页大小
    * @param offset 分页下标
    * @return
    */
    @SentinelResource(value = "wechat_send_news_list_by_page", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_send_news_list_by_page", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PageResult<List<WechatSendNewsInfo>>> wechat_send_news_list_by_page(String context,String wechat_channel, int limit, int offset) {
        try{
            PageResult<List<WechatSendNewsInfo>> pageResult = wechatSendNewsService.selectByParamsByPage(userContext(), context, wechat_channel, limit, offset);
            return ReturnInfo.buildSuccess(pageResult);
        }catch(Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("微信草稿发布明细列表分页查询失败", e);
        }

    }

    /**
     * 微信草稿发布明细新增首页
     * @return
     */
    @RequestMapping(value = "/wechat_send_news_add_index", method = RequestMethod.GET)
    public String wechat_send_news_add_index() {

        return "push/wechat_send_news_add_index";
    }

    /**
     * 微信草稿发布明细明细
     * @param id 主键ID
     * @return
     */
    @SentinelResource(value = "wechat_send_news_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_send_news_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<WechatSendNewsInfo> wechat_send_news_detail(String id) {
        try {
            WechatSendNewsInfo wechatSendNewsInfo = wechatSendNewsService.selectById(userContext(), id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", wechatSendNewsInfo);
        } catch (Exception e) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 微信草稿发布明细更新
     * @param wechatSendNewsInfo
     * @return
     */
    @SentinelResource(value = "wechat_send_news_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_send_news_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<WechatSendNewsInfo> wechat_send_news_update(WechatSendNewsInfo wechatSendNewsInfo) {
        try {
            wechatSendNewsInfo = wechatSendNewsService.update(userContext(), wechatSendNewsInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", wechatSendNewsInfo);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }


    /**
     * 微信草稿发布明细新增
     * @param wechatSendNewsInfo
     * @return
     */
    @SentinelResource(value = "wechat_send_news_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_send_news_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<WechatSendNewsInfo> wechat_send_news_add(WechatSendNewsInfo wechatSendNewsInfo) {
        try {
            wechatSendNewsInfo = wechatSendNewsService.add(userContext(), wechatSendNewsInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "新增成功", wechatSendNewsInfo);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "新增失败", e);
        }
    }

    /**
     * 微信草稿发布明细删除
     * @param ids
     * @return
     */
    @SentinelResource(value = "wechat_send_news_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_send_news_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo wechat_send_news_delete(String[] ids) {
        try {
            wechatSendNewsService.delete(userContext(), ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e.getMessage());
        }
    }


    /**
     * 同步评论信息
     * @param id
     * @return
     */
    @SentinelResource(value = "wechat_send_news_refresh_comment", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_send_news_refresh_comment", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<WechatSendNewsInfo> wechat_send_news_refresh_comment(String id) {
        try {
            WechatSendNewsInfo wechatSendNewsInfo = wechatSendNewsService.refreshComment(userContext(), id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", wechatSendNewsInfo);
        } catch (Exception e) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }
}
