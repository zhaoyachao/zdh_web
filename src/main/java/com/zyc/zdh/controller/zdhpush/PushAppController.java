package com.zyc.zdh.controller.zdhpush;


import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.controller.BaseController;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.PushAppInfo;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.service.PushAppService;
import com.zyc.zdh.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * push app 配置服务
 * 负责会话信息构建与请求转发, 数据权限校验与业务逻辑下沉至PushAppService
 */
@Controller
public class PushAppController extends BaseController {

    @Autowired
    private PushAppService pushAppService;

    /**
     * push app 配置列表首页
     * @return
     */
    @RequestMapping(value = "/push_app_index", method = RequestMethod.GET)
    public String push_app_index() {

        return "push/push_app_index";
    }

    /**
     * push app 配置列表
     * @param context 关键字
     * @param product_code 产品
     * @param dim_group 归属组
     * @return
     */
    @SentinelResource(value = "push_app_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_app_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<PushAppInfo>> push_app_list(String context, String product_code, String dim_group) {
        try{
            List<PushAppInfo> pushAppInfos = pushAppService.list(userContext(), context, product_code, dim_group);
            return ReturnInfo.buildSuccess(pushAppInfos);
        }catch(Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("push app 配置列表查询失败", e);
        }

    }


    /**
    * push app 配置分页列表
    * @param context 关键字
    * @param product_code 产品code
    * @param dim_group 归属组code
    * @param limit 分页大小
    * @param offset 分页下标
    * @return
    */
    @SentinelResource(value = "push_app_list_by_page", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_app_list_by_page", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PageResult<List<PushAppInfo>>> push_app_list_by_page(String context,String product_code, String dim_group, int limit, int offset) {
        try{
            PageResult<List<PushAppInfo>> pageResult = pushAppService.listByPage(userContext(), context, product_code, dim_group, limit, offset);
            return ReturnInfo.buildSuccess(pageResult);
        }catch(Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("push app 配置列表分页查询失败", e);
        }

    }

    /**
     * push app 配置新增首页
     * @return
     */
    @RequestMapping(value = "/push_app_add_index", method = RequestMethod.GET)
    public String push_app_add_index() {

        return "push/push_app_add_index";
    }

    /**
     * xx明细
     * @param id 主键ID
     * @return
     */
    @SentinelResource(value = "push_app_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_app_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PushAppInfo> push_app_detail(String id) {
        try {
            PushAppInfo pushAppInfo = pushAppService.detail(userContext(), id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", pushAppInfo);
        } catch (Exception e) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * push app 配置更新
     * @param pushAppInfo
     * @return
     */
    @SentinelResource(value = "push_app_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_app_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PushAppInfo> push_app_update(PushAppInfo pushAppInfo) {
        try {
            pushAppService.update(userContext(), pushAppInfo);

            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", pushAppInfo);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }


    /**
     * push app 配置新增
     * @param pushAppInfo
     * @return
     */
    @SentinelResource(value = "push_app_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_app_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PushAppInfo> push_app_add(PushAppInfo pushAppInfo) {
        try {

            pushAppService.add(userContext(), pushAppInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "新增成功", pushAppInfo);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "新增失败", e);
        }
    }

    /**
     * push app 配置删除
     * @param ids
     * @return
     */
    @SentinelResource(value = "push_app_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_app_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo push_app_delete(String[] ids) {
        try {
            pushAppService.delete(userContext(), ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e.getMessage());
        }
    }
}
