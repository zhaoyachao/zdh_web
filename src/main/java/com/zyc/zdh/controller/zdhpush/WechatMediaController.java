package com.zyc.zdh.controller.zdhpush;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.controller.BaseController;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.entity.WechatMediaInfo;
import com.zyc.zdh.service.WechatMediaService;
import com.zyc.zdh.util.LogUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 微信素材表服务
 * 负责会话信息构建与请求转发, 数据权限校验与业务逻辑下沉至WechatMediaService
 *
 * 使用权限控制需要WechatMediaInfo 继承BaseProductAuthInfo 或者 BaseProductAndDimGroupAuthInfo
 */
@Slf4j
@Controller
public class WechatMediaController extends BaseController {

    @Autowired
    private WechatMediaService wechatMediaService;

    /**
     * 微信素材表列表首页
     * @return
     */
    @RequestMapping(value = "/wechat_media_index", method = RequestMethod.GET)
    public String wechat_media_index() {

        return "push/wechat_media_index";
    }

    /**
     * 微信素材表列表
     * @param context 关键字
     * @param product_code 产品
     * @param dim_group 归属组
     * @return
     */
    @SentinelResource(value = "wechat_media_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_media_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<WechatMediaInfo>> wechat_media_list(String context, String product_code, String dim_group) {
        try{
            List<WechatMediaInfo> wechatMediaInfos = wechatMediaService.selectByParams(userContext(), context, product_code, dim_group);
            return ReturnInfo.buildSuccess(wechatMediaInfos);
        }catch(Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("微信素材表列表查询失败", e);
        }

    }


    /**
    * 微信素材表分页列表
    * @param context 关键字
    * @param product_code 产品code
    * @param dim_group 归属组code
    * @param limit 分页大小
    * @param offset 分页下标
    * @return
    */
    @SentinelResource(value = "wechat_media_list_by_page", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_media_list_by_page", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PageResult<List<WechatMediaInfo>>> wechat_media_list_by_page(String context,String product_code, String dim_group, int limit, int offset) {
        try{
            PageResult<List<WechatMediaInfo>> pageResult = wechatMediaService.selectByParamsByPage(userContext(), context, product_code, dim_group, limit, offset);
            return ReturnInfo.buildSuccess(pageResult);
        }catch(Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("微信素材表列表分页查询失败", e);
        }

    }

    /**
     * 微信素材表新增首页
     * @return
     */
    @RequestMapping(value = "/wechat_media_add_index", method = RequestMethod.GET)
    public String wechat_media_add_index() {

        return "push/wechat_media_add_index";
    }

    /**
     * 微信素材表明细
     * @param id 主键ID
     * @return
     */
    @SentinelResource(value = "wechat_media_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_media_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<WechatMediaInfo> wechat_media_detail(String id) {
        try {
            WechatMediaInfo wechatMediaInfo = wechatMediaService.selectById(userContext(), id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", wechatMediaInfo);
        } catch (Exception e) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 微信素材表更新
     * @param wechatMediaInfo
     * @return
     */
    @SentinelResource(value = "wechat_media_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_media_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<WechatMediaInfo> wechat_media_update(WechatMediaInfo wechatMediaInfo) {
        try {
            WechatMediaInfo wechatMediaInfoResult = wechatMediaService.update(userContext(), wechatMediaInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", wechatMediaInfoResult);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }


    /**
     * 微信素材表新增
     * @param wechatMediaInfo
     * @param jar_files
     * @return
     */
    @SentinelResource(value = "wechat_media_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_media_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<WechatMediaInfo> wechat_media_add(WechatMediaInfo wechatMediaInfo, MultipartFile jar_files) {
        try {
            WechatMediaInfo wechatMediaInfoResult = wechatMediaService.add(userContext(), wechatMediaInfo, jar_files);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "新增成功", wechatMediaInfoResult);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "新增失败", e);
        }
    }

    /**
     * 微信素材表删除
     * @param ids
     * @return
     */
    @SentinelResource(value = "wechat_media_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_media_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo wechat_media_delete(String[] ids) {
        try {
            wechatMediaService.delete(userContext(), ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e.getMessage());
        }
    }
}
