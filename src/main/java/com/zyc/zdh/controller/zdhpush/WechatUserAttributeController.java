package com.zyc.zdh.controller.zdhpush;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.controller.BaseController;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.entity.WechatUserAttribute;
import com.zyc.zdh.service.WechatUserAttributeService;
import com.zyc.zdh.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * 微信用户属性绑定表服务
 * 负责会话信息构建与请求转发, 数据权限校验与业务逻辑下沉至WechatUserAttributeService
 *
 * 使用权限控制需要WechatUserAttribute 继承BaseProductAuthInfo 或者 BaseProductAndDimGroupAuthInfo
 */
@Controller
public class WechatUserAttributeController extends BaseController {

    @Autowired
    private WechatUserAttributeService wechatUserAttributeService;

    /**
     * 微信用户属性绑定表列表首页
     * @return
     */
    @RequestMapping(value = "/wechat_user_attribute_index", method = RequestMethod.GET)
    public String wechat_user_attribute_index() {

        return "push/wechat_user_attribute_index";
    }

    /**
     * 微信用户属性绑定表列表
     * @param context 关键字
     * @param product_code 产品
     * @param dim_group 归属组
     * @return
     */
    @SentinelResource(value = "wechat_user_attribute_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_user_attribute_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<WechatUserAttribute>> wechat_user_attribute_list(String context, String product_code, String dim_group) {
        try{
            List<WechatUserAttribute> wechatUserAttributes = wechatUserAttributeService.selectByParams(userContext(), context, product_code, dim_group);
            return ReturnInfo.buildSuccess(wechatUserAttributes);
        }catch(Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("微信用户属性绑定表列表查询失败", e);
        }

    }


    /**
    * 微信用户属性绑定表分页列表
    * @param context 关键字
    * @param openid openid
    * @param wechat_channel 微信渠道
    * @param limit 分页大小
    * @param offset 分页下标
    * @return
    */
    @SentinelResource(value = "wechat_user_attribute_list_by_page", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_user_attribute_list_by_page", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PageResult<List<WechatUserAttribute>>> wechat_user_attribute_list_by_page(String context,String openid, String wechat_channel, int limit, int offset) {
        try{
            PageResult<List<WechatUserAttribute>> pageResult = wechatUserAttributeService.selectByParamsByPage(userContext(), context, openid, wechat_channel, limit, offset);
            return ReturnInfo.buildSuccess(pageResult);
        }catch(Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("微信用户属性绑定表列表分页查询失败", e);
        }

    }

    /**
     * 微信用户属性绑定表新增首页
     * @return
     */
    @RequestMapping(value = "/wechat_user_attribute_add_index", method = RequestMethod.GET)
    public String wechat_user_attribute_add_index() {

        return "push/wechat_user_attribute_add_index";
    }

    /**
     * 微信用户属性绑定表明细
     * @param id 主键ID
     * @return
     */
    @SentinelResource(value = "wechat_user_attribute_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_user_attribute_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<WechatUserAttribute> wechat_user_attribute_detail(String id) {
        try {
            WechatUserAttribute wechatUserAttribute = wechatUserAttributeService.selectById(userContext(), id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", wechatUserAttribute);
        } catch (Exception e) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 微信用户属性绑定表更新
     * @param wechatUserAttribute
     * @return
     */
    @SentinelResource(value = "wechat_user_attribute_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_user_attribute_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<WechatUserAttribute> wechat_user_attribute_update(WechatUserAttribute wechatUserAttribute) {
        try {
            wechatUserAttribute = wechatUserAttributeService.update(userContext(), wechatUserAttribute);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", wechatUserAttribute);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }


    /**
     * 微信用户属性绑定表新增
     * @param wechatUserAttribute
     * @return
     */
    @SentinelResource(value = "wechat_user_attribute_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_user_attribute_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<WechatUserAttribute> wechat_user_attribute_add(WechatUserAttribute wechatUserAttribute) {
        try {
            wechatUserAttribute = wechatUserAttributeService.add(userContext(), wechatUserAttribute);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "新增成功", wechatUserAttribute);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "新增失败", e);
        }
    }

    /**
     * 微信用户属性绑定表删除
     * @param ids
     * @return
     */
    @SentinelResource(value = "wechat_user_attribute_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_user_attribute_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo wechat_user_attribute_delete(String[] ids) {
        try {
            wechatUserAttributeService.delete(userContext(), ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e.getMessage());
        }
    }
}
