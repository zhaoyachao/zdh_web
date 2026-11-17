package com.zyc.zdh.controller.zdhpush;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.controller.BaseController;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.entity.WechatQrsceneInfo;
import com.zyc.zdh.service.WechatQrsceneService;
import com.zyc.zdh.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * 微信二维码场景信息表服务
 *
 * 使用权限控制需要WechatQrsceneInfo 继承BaseProductAuthInfo 或者 BaseProductAndDimGroupAuthInfo
 */
@Controller
public class WechatQrsceneController extends BaseController {

    @Autowired
    private WechatQrsceneService wechatQrsceneService;

    /**
     * 微信二维码场景信息表列表首页
     * @return
     */
    @RequestMapping(value = "/wechat_qrscene_index", method = RequestMethod.GET)
    public String wechat_qrscene_index() {

        return "push/wechat_qrscene_index";
    }

    /**
     * 微信二维码场景信息表列表
     * @param context 关键字
     * @param product_code 产品
     * @param dim_group 归属组
     * @return
     */
    @SentinelResource(value = "wechat_qrscene_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_qrscene_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<WechatQrsceneInfo>> wechat_qrscene_list(String context, String product_code, String dim_group) {
        try{
            List<WechatQrsceneInfo> wechatQrsceneInfos = wechatQrsceneService.list(userContext(), context, product_code, dim_group);
            return ReturnInfo.buildSuccess(wechatQrsceneInfos);
        }catch(Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("微信二维码场景信息表列表查询失败", e);
        }

    }


    /**
    * 微信二维码场景信息表分页列表
    * @param context 关键字
    * @param product_code 产品code
    * @param dim_group 归属组code
    * @param limit 分页大小
    * @param offset 分页下标
    * @return
    */
    @SentinelResource(value = "wechat_qrscene_list_by_page", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_qrscene_list_by_page", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PageResult<List<WechatQrsceneInfo>>> wechat_qrscene_list_by_page(String context,String product_code, String dim_group, int limit, int offset) {
        try{
            PageResult<List<WechatQrsceneInfo>> pageResult = wechatQrsceneService.listByPage(userContext(), context, product_code, dim_group, limit, offset);
            return ReturnInfo.buildSuccess(pageResult);
        }catch(Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("微信二维码场景信息表列表分页查询失败", e);
        }

    }

    /**
     * 微信二维码场景信息表新增首页
     * @return
     */
    @RequestMapping(value = "/wechat_qrscene_add_index", method = RequestMethod.GET)
    public String wechat_qrscene_add_index() {

        return "push/wechat_qrscene_add_index";
    }

    /**
     * 微信二维码场景信息表明细
     * @param id 主键ID
     * @return
     */
    @SentinelResource(value = "wechat_qrscene_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_qrscene_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<WechatQrsceneInfo> wechat_qrscene_detail(String id) {
        try {
            WechatQrsceneInfo wechatQrsceneInfo = wechatQrsceneService.detail(userContext(), id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", wechatQrsceneInfo);
        } catch (Exception e) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 微信二维码场景信息表更新
     * @param wechatQrsceneInfo
     * @return
     */
    @SentinelResource(value = "wechat_qrscene_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_qrscene_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<WechatQrsceneInfo> wechat_qrscene_update(WechatQrsceneInfo wechatQrsceneInfo) {
        try {
            WechatQrsceneInfo result = wechatQrsceneService.update(userContext(), wechatQrsceneInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", result);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }


    /**
     * 微信二维码场景信息表新增
     * @param wechatQrsceneInfo
     * @return
     */
    @SentinelResource(value = "wechat_qrscene_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_qrscene_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<WechatQrsceneInfo> wechat_qrscene_add(WechatQrsceneInfo wechatQrsceneInfo) {
        try {
            WechatQrsceneInfo result = wechatQrsceneService.add(userContext(), wechatQrsceneInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "新增成功", result);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "新增失败", e);
        }
    }

    /**
     * 微信二维码场景信息表删除
     * @param ids
     * @return
     */
    @SentinelResource(value = "wechat_qrscene_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_qrscene_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo wechat_qrscene_delete(String[] ids) {
        try {
            wechatQrsceneService.delete(userContext(), ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e.getMessage());
        }
    }
}
