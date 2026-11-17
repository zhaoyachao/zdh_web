package com.zyc.zdh.controller;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.PermissionDimensionInfo;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.service.PermissionDimensionService;
import com.zyc.zdh.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * 维度信息服务
 * 负责会话信息构建与请求转发, 数据权限校验与业务逻辑下沉至PermissionDimensionService
 */
@Controller
public class PermissionDimensionController extends BaseController {

    @Autowired
    private PermissionDimensionService permissionDimensionService;

    /**
     * 维度信息列表首页
     * @return
     */
    @RequestMapping(value = "/permission_dimension_index", method = RequestMethod.GET)
    public String permission_dimension_index() {

        return "admin/permission_dimension_index";
    }

    /**
     * 根据产品code查询维度列表
     * @param product_code 产品code
     * @return
     */
    @SentinelResource(value = "permission_dimension_list_by_product_code", blockHandler = "handleReturn")
    @RequestMapping(value = "/permission_dimension_list_by_product_code", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<PermissionDimensionInfo>> permission_dimension_list_by_product_code(String product_code) {
        try{
            List<PermissionDimensionInfo> permissionDimensionInfos = permissionDimensionService.listByProductCode(userContext(), product_code);
            return ReturnInfo.buildSuccess(permissionDimensionInfos);
        }catch(Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("维度信息列表查询失败", e);
        }

    }


    /**
     * 维度信息列表
     * @param context 关键字
     * @return
     */
    @SentinelResource(value = "permission_dimension_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/permission_dimension_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PageResult<List<PermissionDimensionInfo>>> permission_dimension_list(String context,String product_code,int limit, int offset) {
        try{
            PageResult<List<PermissionDimensionInfo>> pageResult = permissionDimensionService.listByPage(userContext(), context, product_code, limit, offset);
            return ReturnInfo.buildSuccess(pageResult);
        }catch(Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("维度信息列表查询失败", e);
        }

    }

    /**
     * 维度信息新增首页
     * @return
     */
    @RequestMapping(value = "/permission_dimension_add_index", method = RequestMethod.GET)
    public String permission_dimension_add_index() {

        return "admin/permission_dimension_add_index";
    }

    /**
     * 维度信息明细页面
     * @return
     */
    @RequestMapping(value = "/permission_dimension_detail", method = RequestMethod.GET)
    public String permission_dimension_detail() {

        return "admin/permission_dimension_detail";
    }
    /**
     * xx明细
     * @param id 主键ID
     * @return
     */
    @SentinelResource(value = "permission_dimension_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/permission_dimension_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PermissionDimensionInfo> permission_dimension_detail(String id) {
        try {
            PermissionDimensionInfo permissionDimensionInfo = permissionDimensionService.detail(userContext(), id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", permissionDimensionInfo);
        } catch (Exception e) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 维度信息更新
     * @param permissionDimensionInfo
     * @return
     */
    @SentinelResource(value = "permission_dimension_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/permission_dimension_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PermissionDimensionInfo> permission_dimension_update(PermissionDimensionInfo permissionDimensionInfo) {
        try {
            permissionDimensionInfo = permissionDimensionService.update(userContext(), permissionDimensionInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", permissionDimensionInfo);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }


    /**
     * 维度信息新增
     * @param permissionDimensionInfo
     * @return
     */
    @SentinelResource(value = "permission_dimension_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/permission_dimension_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PermissionDimensionInfo> permission_dimension_add(PermissionDimensionInfo permissionDimensionInfo) {
        try {
            permissionDimensionInfo = permissionDimensionService.add(userContext(), permissionDimensionInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "新增成功", permissionDimensionInfo);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "新增失败", e);
        }
    }

    /**
     * 维度信息删除
     * @param ids
     * @return
     */
    @SentinelResource(value = "permission_dimension_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/permission_dimension_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo permission_dimension_delete(String[] ids) {
        try {
            permissionDimensionService.delete(userContext(), ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e.getMessage());
        }
    }

}
