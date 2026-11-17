package com.zyc.zdh.controller.zdhpush;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.controller.BaseController;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.entity.WechatUserTagInfo;
import com.zyc.zdh.service.WechatUserTagService;
import com.zyc.zdh.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * 微信用户标签明细服务
 * 负责会话信息构建与请求转发, 数据权限校验与业务逻辑下沉至WechatUserTagService
 *
 * 使用权限控制需要WechatUserTagInfo 继承BaseProductAuthInfo 或者 BaseProductAndDimGroupAuthInfo
 */
@Controller
public class WechatUserTagController extends BaseController {

    @Autowired
    private WechatUserTagService wechatUserTagService;

    /**
     * 微信用户标签明细列表首页
     * @return
     */
    @RequestMapping(value = "/wechat_user_tag_index", method = RequestMethod.GET)
    public String wechat_user_tag_index() {

        return "push/wechat_user_tag_index";
    }

    /**
     * 微信用户标签明细列表
     * @param context 关键字
     * @param wechat_channel 微信服务号
     * @return
     */
    @SentinelResource(value = "wechat_user_tag_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_user_tag_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<WechatUserTagInfo>> wechat_user_tag_list(String context, String wechat_channel) {
        try{
            List<WechatUserTagInfo> wechatUserTagInfos = wechatUserTagService.selectByParams(userContext(), context, wechat_channel);
            return ReturnInfo.buildSuccess(wechatUserTagInfos);
        }catch(Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("微信用户标签明细列表查询失败", e);
        }

    }


    /**
    * 微信用户标签明细分页列表
    * @param context 关键字
    * @param wechat_channel 微信服务号
    * @param limit 分页大小
    * @param offset 分页下标
    * @return
    */
    @SentinelResource(value = "wechat_user_tag_list_by_page", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_user_tag_list_by_page", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PageResult<List<WechatUserTagInfo>>> wechat_user_tag_list_by_page(String context,String wechat_channel, int limit, int offset) {
        try{
            PageResult<List<WechatUserTagInfo>> pageResult = wechatUserTagService.selectByParamsByPage(userContext(), context, wechat_channel, limit, offset);
            return ReturnInfo.buildSuccess(pageResult);
        }catch(Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("微信用户标签明细列表分页查询失败", e);
        }

    }

    /**
     * 微信用户标签明细新增首页
     * @return
     */
    @RequestMapping(value = "/wechat_user_tag_add_index", method = RequestMethod.GET)
    public String wechat_user_tag_add_index() {

        return "push/wechat_user_tag_add_index";
    }

    /**
     * 微信用户标签明细明细
     * @param id 主键ID
     * @return
     */
    @SentinelResource(value = "wechat_user_tag_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_user_tag_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<WechatUserTagInfo> wechat_user_tag_detail(String id) {
        try {
            WechatUserTagInfo wechatUserTagInfo = wechatUserTagService.selectById(userContext(), id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", wechatUserTagInfo);
        } catch (Exception e) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 微信用户标签明细新增
     * @param wechatUserTagInfo
     * @return
     */
    @SentinelResource(value = "wechat_user_tag_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_user_tag_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<WechatUserTagInfo> wechat_user_tag_add(WechatUserTagInfo wechatUserTagInfo) {
        try {
            wechatUserTagInfo = wechatUserTagService.add(userContext(), wechatUserTagInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "新增成功", wechatUserTagInfo);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "新增失败", e);
        }
    }

    /**
     * 微信用户标签明细删除
     * @param ids
     * @return
     */
    @SentinelResource(value = "wechat_user_tag_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_user_tag_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo wechat_user_tag_delete(String[] ids) {
        try {
            wechatUserTagService.delete(userContext(), ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e.getMessage());
        }
    }
}
