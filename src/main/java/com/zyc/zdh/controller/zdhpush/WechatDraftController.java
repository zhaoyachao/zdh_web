package com.zyc.zdh.controller.zdhpush;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.controller.BaseController;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.entity.WechatDraftInfo;
import com.zyc.zdh.service.WechatDraftService;
import com.zyc.zdh.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * 微信草稿表服务
 * 负责会话信息构建与请求转发, 数据权限校验与业务逻辑下沉至WechatDraftService
 *
 * 使用权限控制需要WechatDraftInfo 继承BaseProductAuthInfo 或者 BaseProductAndDimGroupAuthInfo
 */
@Controller
public class WechatDraftController extends BaseController {

    @Autowired
    private WechatDraftService wechatDraftService;

    /**
     * 微信草稿表列表首页
     * @return
     */
    @RequestMapping(value = "/wechat_draft_index", method = RequestMethod.GET)
    public String wechat_draft_index() {

        return "push/wechat_draft_index";
    }

    /**
     * 微信草稿表列表
     * @param context 关键字
     * @param product_code 产品
     * @return
     */
    @SentinelResource(value = "wechat_draft_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_draft_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<WechatDraftInfo>> wechat_draft_list(String context, String product_code) {
        try{
            List<WechatDraftInfo> wechatDraftInfos = wechatDraftService.selectByParams(userContext(), context, product_code);
            return ReturnInfo.buildSuccess(wechatDraftInfos);
        }catch(Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("微信草稿表列表查询失败", e);
        }

    }


    /**
    * 微信草稿表分页列表
    * @param context 关键字
    * @param product_code 产品code
    * @param limit 分页大小
    * @param offset 分页下标
    * @return
    */
    @SentinelResource(value = "wechat_draft_list_by_page", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_draft_list_by_page", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PageResult<List<WechatDraftInfo>>> wechat_draft_list_by_page(String context,String product_code, int limit, int offset) {
        try{
            PageResult<List<WechatDraftInfo>> pageResult = wechatDraftService.selectByParamsByPage(userContext(), context, product_code, limit, offset);
            return ReturnInfo.buildSuccess(pageResult);
        }catch(Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("微信草稿表列表分页查询失败", e);
        }

    }

    /**
     * 微信草稿表新增首页
     * @return
     */
    @RequestMapping(value = "/wechat_draft_add_index", method = RequestMethod.GET)
    public String wechat_draft_add_index() {

        return "push/wechat_draft_add_index";
    }

    /**
     * 微信草稿表明细
     * @param id 主键ID
     * @return
     */
    @SentinelResource(value = "wechat_draft_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_draft_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<WechatDraftInfo> wechat_draft_detail(String id) {
        try {
            WechatDraftInfo wechatDraftInfo = wechatDraftService.selectById(userContext(), id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", wechatDraftInfo);
        } catch (Exception e) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 微信草稿表更新
     * @param wechatDraftInfo
     * @return
     */
    @SentinelResource(value = "wechat_draft_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_draft_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<WechatDraftInfo> wechat_draft_update(WechatDraftInfo wechatDraftInfo) {
        try {
            WechatDraftInfo wechatDraftInfoResult = wechatDraftService.update(userContext(), wechatDraftInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", wechatDraftInfoResult);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }


    /**
     * 微信草稿表新增
     * @param wechatDraftInfo
     * @return
     */
    @SentinelResource(value = "wechat_draft_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_draft_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<WechatDraftInfo> wechat_draft_add(WechatDraftInfo wechatDraftInfo) {
        try {
            WechatDraftInfo wechatDraftInfoResult = wechatDraftService.add(userContext(), wechatDraftInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "新增成功", wechatDraftInfoResult);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "新增失败", e);
        }
    }

    /**
     * 微信草稿表删除
     * @param ids
     * @return
     */
    @SentinelResource(value = "wechat_draft_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_draft_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo wechat_draft_delete(String[] ids) {
        try {
            wechatDraftService.delete(userContext(), ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e.getMessage());
        }
    }
}
