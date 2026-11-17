package com.zyc.zdh.controller.zdhpush;


import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.controller.BaseController;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.PushConfigInfo;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.service.PushConfigService;
import com.zyc.zdh.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * push 通用配置服务
 *
 * 使用权限控制需要PushConfigInfo 继承BaseProductAuthInfo 或者 BaseProductAndDimGroupAuthInfo
 * 负责会话信息构建与请求转发, 数据权限校验与业务逻辑下沉至PushConfigService
 */
@Controller
public class PushConfigController extends BaseController {

    @Autowired
    private PushConfigService pushConfigService;

    /**
     * push 通用配置列表首页
     * @return
     */
    @RequestMapping(value = "/push_config_index", method = RequestMethod.GET)
    public String push_config_index() {

        return "push/push_config_index";
    }

    /**
     * push 通用配置列表
     * @param context 关键字
     * @param product_code 产品
     * @return
     */
    @SentinelResource(value = "push_config_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_config_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<PushConfigInfo>> push_config_list(String context, String product_code) {
        try{
            List<PushConfigInfo> pushConfigInfos = pushConfigService.list(userContext(), context, product_code);
            return ReturnInfo.buildSuccess(pushConfigInfos);
        }catch(Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("push 通用配置列表查询失败", e);
        }

    }


    /**
    * push 通用配置分页列表
    * @param context 关键字
    * @param product_code 产品code
    * @param limit 分页大小
    * @param offset 分页下标
    * @return
    */
    @SentinelResource(value = "push_config_list_by_page", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_config_list_by_page", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PageResult<List<PushConfigInfo>>> push_config_list_by_page(String context,String product_code, int limit, int offset) {
        try{
            PageResult<List<PushConfigInfo>> pageResult = pushConfigService.listByPage(userContext(), context, product_code, limit, offset);
            return ReturnInfo.buildSuccess(pageResult);
        }catch(Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("push 通用配置列表分页查询失败", e);
        }

    }

    /**
     * push 通用配置新增首页
     * @return
     */
    @RequestMapping(value = "/push_config_add_index", method = RequestMethod.GET)
    public String push_config_add_index() {

        return "push/push_config_add_index";
    }

    /**
     * push 通用配置明细
     * @param id 主键ID
     * @return
     */
    @SentinelResource(value = "push_config_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_config_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PushConfigInfo> push_config_detail(String id) {
        try {
            PushConfigInfo pushConfigInfo = pushConfigService.detail(userContext(), id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", pushConfigInfo);
        } catch (Exception e) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * push 通用配置更新
     * @param pushConfigInfo
     * @return
     */
    @SentinelResource(value = "push_config_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_config_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PushConfigInfo> push_config_update(PushConfigInfo pushConfigInfo) {
        try {

            pushConfigService.update(userContext(), pushConfigInfo);

            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", pushConfigInfo);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }


    /**
     * push 通用配置新增
     * @param pushConfigInfo
     * @return
     */
    @SentinelResource(value = "push_config_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_config_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PushConfigInfo> push_config_add(PushConfigInfo pushConfigInfo) {
        try {
            pushConfigService.add(userContext(), pushConfigInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "新增成功", pushConfigInfo);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "新增失败", e);
        }
    }

    /**
     * push 通用配置删除
     * @param ids
     * @return
     */
    @SentinelResource(value = "push_config_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_config_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo push_config_delete(String[] ids) {
        try {
            pushConfigService.delete(userContext(), ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e.getMessage());
        }
    }
}
