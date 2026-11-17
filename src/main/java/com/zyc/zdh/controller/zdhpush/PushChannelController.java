package com.zyc.zdh.controller.zdhpush;


import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.controller.BaseController;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.PushChannelInfo;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.service.PushChannelService;
import com.zyc.zdh.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;
import java.util.Map;

/**
 * push通道配置服务
 * 负责会话信息构建与请求转发, 数据权限校验与业务逻辑下沉至PushChannelService
 */
@Controller
public class PushChannelController extends BaseController {

    @Autowired
    private PushChannelService pushChannelService;

    /**
     * push通道配置列表首页
     * @return
     */
    @RequestMapping(value = "/push_channel_index", method = RequestMethod.GET)
    public String push_channel_index() {

        return "push/push_channel_index";
    }

    /**
     * push通道配置列表
     * @param context 关键字
     * @param product_code 产品
     * @param dim_group 归属组
     * @return
     */
    @SentinelResource(value = "push_channel_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_channel_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<PushChannelInfo>> push_channel_list(String context, String product_code, String dim_group, String channel_type) {
        try{
            List<PushChannelInfo> pushChannelInfos = pushChannelService.list(userContext(), context, product_code, dim_group, channel_type);
            return ReturnInfo.buildSuccess(pushChannelInfos);
        }catch(Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("push通道配置列表查询失败", e);
        }

    }


    /**
    * push通道配置分页列表
    * @param context 关键字
    * @param product_code 产品code
    * @param dim_group 归属组code
    * @param limit 分页大小
    * @param offset 分页下标
    * @return
    */
    @SentinelResource(value = "push_channel_list_by_page", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_channel_list_by_page", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PageResult<List<PushChannelInfo>>> push_channel_list_by_page(String context,String product_code, String dim_group, int limit, int offset) {
        try{
            PageResult<List<PushChannelInfo>> pageResult = pushChannelService.listByPage(userContext(), context, product_code, dim_group, limit, offset);
            return ReturnInfo.buildSuccess(pageResult);
        }catch(Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("push通道配置列表分页查询失败", e);
        }

    }

    /**
     * push通道配置新增首页
     * @return
     */
    @RequestMapping(value = "/push_channel_add_index", method = RequestMethod.GET)
    public String push_channel_add_index() {

        return "push/push_channel_add_index";
    }

    /**
     * push通道
     * @return
     */
    @RequestMapping(value = "/push_channel_execute_detail_index", method = RequestMethod.GET)
    public String push_channel_execute_detail_index() {

        return "push/push_channel_execute_detail_index";
    }


    /**
     * xx明细
     * @param id 主键ID
     * @return
     */
    @SentinelResource(value = "push_channel_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_channel_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PushChannelInfo> push_channel_detail(String id) {
        try {
            PushChannelInfo pushChannelInfo = pushChannelService.detail(userContext(), id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", pushChannelInfo);
        } catch (Exception e) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * push通道配置更新
     * @param pushChannelInfo
     * @return
     */
    @SentinelResource(value = "push_channel_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_channel_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PushChannelInfo> push_channel_update(PushChannelInfo pushChannelInfo) {
        try {

            String error = pushChannelService.update(userContext(), pushChannelInfo);
            if (error != null) {
                return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), error, null);
            }
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", pushChannelInfo);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }


    /**
     * push通道配置新增
     * @param pushChannelInfo
     * @return
     */
    @SentinelResource(value = "push_channel_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_channel_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PushChannelInfo> push_channel_add(PushChannelInfo pushChannelInfo) {
        try {
            String error = pushChannelService.add(userContext(), pushChannelInfo);
            if (error != null) {
                return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), error, null);
            }
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "新增成功", pushChannelInfo);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "新增失败", e);
        }
    }

    /**
     * push通道配置删除
     * @param ids
     * @return
     */
    @SentinelResource(value = "push_channel_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_channel_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo push_channel_delete(String[] ids) {
        try {
            pushChannelService.delete(userContext(), ids);

            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e.getMessage());
        }
    }

    /**
     * push通道配置更新
     * @param id
     * @param status
     * @return
     */
    @SentinelResource(value = "push_channel_update_status", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_channel_update_status", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PushChannelInfo> push_channel_update_status(String id, String status) {
        try {

            PushChannelInfo oldPushChannelInfo = pushChannelService.updateStatus(userContext(), id, status);

            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", oldPushChannelInfo);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }

    /**
     * 推送渠道策略
     * 用于渠道临时切换
     * @param id 主键ID
     * @return
     */
    @SentinelResource(value = "push_channel_execute_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_channel_execute_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<Map<String, String>> push_channel_execute_detail(String id) {
        try {
            Map<String, String> forwardMap = pushChannelService.executeDetail(userContext(), id);

            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", forwardMap);
        } catch (Exception e) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 推送渠道策略
     * 用于渠道临时切换
     * @param id 主键ID
     * @return
     */
    @SentinelResource(value = "push_channel_execute_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_channel_execute_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<String> push_channel_execute_update(String id, String channel_code) {
        try {
            String error = pushChannelService.executeUpdate(userContext(), id, channel_code);
            if (error != null) {
                return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), error, null);
            }

            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", null);
        } catch (Exception e) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

}
