package com.zyc.zdh.controller.zdhpush;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.controller.BaseController;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.entity.WechatTagInfo;
import com.zyc.zdh.service.WechatTagService;
import com.zyc.zdh.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * 微信标签信息表服务
 * 负责会话信息构建与请求转发, 数据权限校验与业务逻辑下沉至WechatTagService
 */
@Controller
public class WechatTagController extends BaseController {

    @Autowired
    private WechatTagService wechatTagService;

    /**
     * 微信标签信息表列表首页
     * @return
     */
    @RequestMapping(value = "/wechat_tag_index", method = RequestMethod.GET)
    public String wechat_tag_index() {

        return "push/wechat_tag_index";
    }

    /**
     * 微信标签信息表列表
     * @param context 关键字
     * @param product_code 产品
     * @return
     */
    @SentinelResource(value = "wechat_tag_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_tag_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<WechatTagInfo>> wechat_tag_list(String context, String product_code) {
        try{
            List<WechatTagInfo> wechatTagInfos = wechatTagService.selectByParams(userContext(), context, product_code);
            return ReturnInfo.buildSuccess(wechatTagInfos);
        }catch(Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("微信标签信息表列表查询失败", e);
        }

    }


    /**
    * 微信标签信息表分页列表
    * @param context 关键字
    * @param product_code 产品code
    * @param limit 分页大小
    * @param offset 分页下标
    * @return
    */
    @SentinelResource(value = "wechat_tag_list_by_page", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_tag_list_by_page", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PageResult<List<WechatTagInfo>>> wechat_tag_list_by_page(String context,String product_code, String wechat_channel, int limit, int offset) {
        try{
            PageResult<List<WechatTagInfo>> pageResult = wechatTagService.selectByParamsByPage(userContext(), context, product_code, wechat_channel, limit, offset);
            return ReturnInfo.buildSuccess(pageResult);
        }catch(Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("微信标签信息表列表分页查询失败", e);
        }

    }

    /**
     * 微信标签信息表新增首页
     * @return
     */
    @RequestMapping(value = "/wechat_tag_add_index", method = RequestMethod.GET)
    public String wechat_tag_add_index() {

        return "push/wechat_tag_add_index";
    }

    /**
     * 微信标签信息表明细
     * @param id 主键ID
     * @return
     */
    @SentinelResource(value = "wechat_tag_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_tag_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<WechatTagInfo> wechat_tag_detail(String id) {
        try {
            WechatTagInfo wechatTagInfo = wechatTagService.selectById(userContext(), id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", wechatTagInfo);
        } catch (Exception e) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 微信标签信息表更新
     * @param wechatTagInfo
     * @return
     */
    @SentinelResource(value = "wechat_tag_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_tag_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<WechatTagInfo> wechat_tag_update(WechatTagInfo wechatTagInfo) {
        try {
            wechatTagInfo = wechatTagService.update(userContext(), wechatTagInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", wechatTagInfo);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }


    /**
     * 微信标签信息表新增
     * @param wechatTagInfo
     * @return
     */
    @SentinelResource(value = "wechat_tag_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_tag_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<WechatTagInfo> wechat_tag_add(WechatTagInfo wechatTagInfo) {
        try {
            wechatTagInfo = wechatTagService.add(userContext(), wechatTagInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "新增成功", wechatTagInfo);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "新增失败", e);
        }
    }

    /**
     * 微信标签信息表删除
     * @param ids
     * @return
     */
    @SentinelResource(value = "wechat_tag_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_tag_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo wechat_tag_delete(String[] ids) {
        try {
            wechatTagService.delete(userContext(), ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e.getMessage());
        }
    }

    /**
     * 微信端-标签编辑,新增/编辑
     * @param id
     * @return
     */
    @SentinelResource(value = "wechat_tag_cloud_edit", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_tag_cloud_edit", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo wechat_tag_cloud_edit(String id) {
        try {
            return wechatTagService.cloudEdit(userContext(), id);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "同步失败", e.getMessage());
        }
    }

    /**
     * 微信端-标签删除
     * @param id
     * @return
     */
    @SentinelResource(value = "wechat_tag_cloud_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_tag_cloud_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo wechat_tag_cloud_delete(String id) {
        try {
            return wechatTagService.cloudDelete(userContext(), id);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "同步失败", e.getMessage());
        }
    }

}
