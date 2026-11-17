package com.zyc.zdh.controller.zdhpush;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.controller.BaseController;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.entity.WechatInfo;
import com.zyc.zdh.service.WechatService;
import com.zyc.zdh.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * 微信信息表服务
 * 负责会话信息构建与请求转发, 数据权限校验与业务逻辑下沉至WechatService
 *
 * 使用权限控制需要WechatInfo 继承BaseProductAuthInfo 或者 BaseProductAndDimGroupAuthInfo
 */
@Controller
public class WechatController extends BaseController {

    @Autowired
    private WechatService wechatService;

    /**
     * 微信信息表列表首页
     * @return
     */
    @RequestMapping(value = "/wechat_index", method = RequestMethod.GET)
    public String wechat_index() {

        return "push/wechat_index";
    }

    @RequestMapping(value = "/wechat_auth_index", method = RequestMethod.GET)
    public String wechat_auth_index() {

        return "push/wechat_auth_index";
    }

    /**
     * 微信信息表列表
     * @param context 关键字
     * @param product_code 产品
     * @return
     */
    @SentinelResource(value = "wechat_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<WechatInfo>> wechat_list(String context, String product_code) {
        try{
            List<WechatInfo> wechatInfos = wechatService.selectByParams(userContext(), context, product_code);
            return ReturnInfo.buildSuccess(wechatInfos);
        }catch(Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("微信信息表列表查询失败", e);
        }

    }


    /**
    * 微信信息表分页列表
    * @param context 关键字
    * @param product_code 产品code
    * @param limit 分页大小
    * @param offset 分页下标
    * @return
    */
    @SentinelResource(value = "wechat_list_by_page", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_list_by_page", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PageResult<List<WechatInfo>>> wechat_list_by_page(String context,String product_code, int limit, int offset) {
        try{
            PageResult<List<WechatInfo>> pageResult = wechatService.selectByParamsByPage(userContext(), context, product_code, limit, offset);
            return ReturnInfo.buildSuccess(pageResult);
        }catch(Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("微信信息表列表分页查询失败", e);
        }

    }

    /**
     * 微信信息表新增首页
     * @return
     */
    @RequestMapping(value = "/wechat_add_index", method = RequestMethod.GET)
    public String wechat_add_index() {

        return "push/wechat_add_index";
    }

    /**
     * 微信信息表明细
     * @param id 主键ID
     * @return
     */
    @SentinelResource(value = "wechat_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<WechatInfo> wechat_detail(String id) {
        try {
            WechatInfo wechatInfo = wechatService.selectById(userContext(), id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", wechatInfo);
        } catch (Exception e) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 微信信息表更新
     * @param wechatInfo
     * @return
     */
    @SentinelResource(value = "wechat_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<WechatInfo> wechat_update(WechatInfo wechatInfo) {
        try {
            return wechatService.update(userContext(), wechatInfo);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }


    /**
     * 微信信息表新增
     * @param wechatInfo
     * @return
     */
    @SentinelResource(value = "wechat_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<WechatInfo> wechat_add(WechatInfo wechatInfo) {
        try {
            return wechatService.add(userContext(), wechatInfo);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "新增失败", e);
        }
    }

    /**
     * 微信信息表删除
     * @param ids
     * @return
     */
    @SentinelResource(value = "wechat_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo wechat_delete(String[] ids) {
        try {
            wechatService.delete(userContext(), ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e.getMessage());
        }
    }

    /**
     * 同步微信粉丝数据
     * @param id
     * @return
     */
    @SentinelResource(value = "wechat_refresh", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_refresh", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo wechat_refresh(String id) {
        try {
            return wechatService.refresh(userContext(), id);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "同步失败", e.getMessage());
        }
    }

    @SentinelResource(value = "wechat_gen_auth_url", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_gen_auth_url", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<String> wechat_gen_auth_url(String id) {
        try {
            return wechatService.genAuthUrl(userContext(), id);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "授权链接生成失败", e.getMessage());
        }
    }

    /**
     * 生成服务号回调链接
     * @param id 主键ID
     * @return 回调链接
     */
    @SentinelResource(value = "wechat_gen_callback_url", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_gen_callback_url", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<String> wechat_gen_callback_url(String id) {
        try {
            return wechatService.genCallbackUrl(userContext(), id);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "回调链接生成失败", e.getMessage());
        }
    }

}
