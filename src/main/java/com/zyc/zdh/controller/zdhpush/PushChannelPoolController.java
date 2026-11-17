package com.zyc.zdh.controller.zdhpush;


import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.controller.BaseController;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.PushChannelPoolInfo;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.service.PushChannelPoolService;
import com.zyc.zdh.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * push通道池配置服务
 * 负责会话信息构建与请求转发, 数据权限校验与业务逻辑下沉至PushChannelPoolService
 */
@Controller
public class PushChannelPoolController extends BaseController {

    @Autowired
    private PushChannelPoolService pushChannelPoolService;

    /**
     * push通道池配置列表首页
     * @return
     */
    @RequestMapping(value = "/push_channel_pool_index", method = RequestMethod.GET)
    public String push_channel_pool_index() {

        return "push/push_channel_pool_index";
    }

    /**
     * push通道池配置列表
     * @param context 关键字
     * @param product_code 产品
     * @param dim_group 归属组
     * @return
     */
    @SentinelResource(value = "push_channel_pool_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_channel_pool_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<PushChannelPoolInfo>> push_channel_pool_list(String context, String product_code, String dim_group) {
        try{
            List<PushChannelPoolInfo> pushChannelPoolInfos = pushChannelPoolService.list(userContext(), context, product_code, dim_group);
            return ReturnInfo.buildSuccess(pushChannelPoolInfos);
        }catch(Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("push通道池配置列表查询失败", e);
        }

    }


    /**
    * push通道池配置分页列表
    * @param context 关键字
    * @param product_code 产品code
    * @param dim_group 归属组code
    * @param limit 分页大小
    * @param offset 分页下标
    * @return
    */
    @SentinelResource(value = "push_channel_pool_list_by_page", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_channel_pool_list_by_page", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PageResult<List<PushChannelPoolInfo>>> push_channel_pool_list_by_page(String context,String product_code, String dim_group, int limit, int offset) {
        try{
            PageResult<List<PushChannelPoolInfo>> pageResult = pushChannelPoolService.listByPage(userContext(), context, product_code, dim_group, limit, offset);
            return ReturnInfo.buildSuccess(pageResult);
        }catch(Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("push通道池配置列表分页查询失败", e);
        }

    }

    /**
     * push通道池配置新增首页
     * @return
     */
    @RequestMapping(value = "/push_channel_pool_add_index", method = RequestMethod.GET)
    public String push_channel_pool_add_index() {

        return "push/push_channel_pool_add_index";
    }

    /**
     * push通道池配置明细
     * @param id 主键ID
     * @return
     */
    @SentinelResource(value = "push_channel_pool_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_channel_pool_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PushChannelPoolInfo> push_channel_pool_detail(String id) {
        try {
            PushChannelPoolInfo pushChannelPoolInfo = pushChannelPoolService.detail(userContext(), id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", pushChannelPoolInfo);
        } catch (Exception e) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * push通道池配置更新
     * @param pushChannelPoolInfo
     * @return
     */
    @SentinelResource(value = "push_channel_pool_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_channel_pool_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PushChannelPoolInfo> push_channel_pool_update(PushChannelPoolInfo pushChannelPoolInfo) {
        try {

            pushChannelPoolService.update(userContext(), pushChannelPoolInfo);

            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", pushChannelPoolInfo);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }


    /**
     * push通道池配置新增
     * @param pushChannelPoolInfo
     * @return
     */
    @SentinelResource(value = "push_channel_pool_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_channel_pool_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PushChannelPoolInfo> push_channel_pool_add(PushChannelPoolInfo pushChannelPoolInfo) {
        try {
            pushChannelPoolService.add(userContext(), pushChannelPoolInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "新增成功", pushChannelPoolInfo);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "新增失败", e);
        }
    }

    /**
     * push通道池配置删除
     * @param ids
     * @return
     */
    @SentinelResource(value = "push_channel_pool_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_channel_pool_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo push_channel_pool_delete(String[] ids) {
        try {
            pushChannelPoolService.delete(userContext(), ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e.getMessage());
        }
    }
}
