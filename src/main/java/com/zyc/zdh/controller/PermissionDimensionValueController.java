package com.zyc.zdh.controller;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.entity.PermissionDimensionValueInfo;
import com.zyc.zdh.entity.PermissionDimensionValueNodeInfo;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.service.PermissionDimensionValueService;
import com.zyc.zdh.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * 维度值信息服务
 * 负责会话信息构建与请求转发, 数据权限校验与业务逻辑下沉至PermissionDimensionValueService
 */
@Controller
public class PermissionDimensionValueController extends BaseController {

    @Autowired
    private PermissionDimensionValueService permissionDimensionValueService;

    /**
     * 维度值信息列表首页
     * @return
     */
    @RequestMapping(value = "/permission_dimension_value_index", method = RequestMethod.GET)
    public String permission_dimension_value_index() {

        return "admin/permission_dimension_value_index";
    }

    /**
     * 维度值信息列表
     * @param product_code 产品代码
     * @param dim_code 维度code
     * @return
     */
    @SentinelResource(value = "permission_dimension_value_node", blockHandler = "handleReturn")
    @RequestMapping(value = "/permission_dimension_value_node", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<PermissionDimensionValueNodeInfo>> permission_dimension_value_node(String product_code, String dim_code) {
        try{
            List<PermissionDimensionValueNodeInfo> permissionDimensionValueNodeInfos = permissionDimensionValueService.nodeList(userContext(), product_code, dim_code);
            return ReturnInfo.buildSuccess(permissionDimensionValueNodeInfos);
        }catch(Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("维度值信息列表查询失败", e);
        }
    }

    /**
     * 维度值信息列表
     * @param product_code 产品代码
     * @param dim_code 维度code
     * @return
     */
    @SentinelResource(value = "permission_dimension_value_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/permission_dimension_value_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<PermissionDimensionValueInfo>> permission_dimension_value_list(String product_code, String dim_code) {
        try{
            List<PermissionDimensionValueInfo> permissionDimensionValueInfos = permissionDimensionValueService.list(userContext(), product_code, dim_code);
            return ReturnInfo.buildSuccess(permissionDimensionValueInfos);
        }catch(Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("维度值信息列表查询失败", e);
        }
    }

    /**
     * 维度值信息新增首页
     * @return
     */
    @RequestMapping(value = "/permission_dimension_value_add_index", method = RequestMethod.GET)
    public String permission_dimension_value_add_index() {

        return "admin/permission_dimension_value_add_index";
    }

    /**
     * 查询维度值明细
     * @param product_code 产品code
     * @param dim_code 维度code
     * @param dim_value_code 维度值code
     * @return
     */
    @SentinelResource(value = "permission_dimension_value_detail_by_code", blockHandler = "handleReturn")
    @RequestMapping(value = "/permission_dimension_value_detail_by_code", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PermissionDimensionValueInfo> permission_dimension_value_detail_by_code(String product_code, String dim_code,String dim_value_code) {
        try {
            PermissionDimensionValueInfo permissionDimensionValueInfo = permissionDimensionValueService.detailByCode(userContext(), product_code, dim_code, dim_value_code);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", permissionDimensionValueInfo);
        } catch (Exception e) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }


    /**
     * xx明细
     * @param id 主键ID
     * @return
     */
    @SentinelResource(value = "permission_dimension_value_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/permission_dimension_value_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PermissionDimensionValueInfo> permission_dimension_value_detail(String id) {
        try {
            PermissionDimensionValueInfo permissionDimensionValueInfo = permissionDimensionValueService.detail(userContext(), id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", permissionDimensionValueInfo);
        } catch (Exception e) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 维度值信息更新
     * @param permissionDimensionValueInfo
     * @return
     */
    @SentinelResource(value = "permission_dimension_value_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/permission_dimension_value_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PermissionDimensionValueInfo> permission_dimension_value_update(PermissionDimensionValueInfo permissionDimensionValueInfo) {
        try {
            permissionDimensionValueInfo = permissionDimensionValueService.update(userContext(), permissionDimensionValueInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", permissionDimensionValueInfo);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }

    /**
     * 维度值更新父节点
     * @param permissionDimensionValueInfo
     * @return
     */
    @SentinelResource(value = "permission_dimension_value_parent", blockHandler = "handleReturn")
    @RequestMapping(value = "/permission_dimension_value_parent", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PermissionDimensionValueInfo> permission_dimension_value_parent(PermissionDimensionValueInfo permissionDimensionValueInfo) {
        try {
            permissionDimensionValueInfo = permissionDimensionValueService.updateParent(userContext(), permissionDimensionValueInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", permissionDimensionValueInfo);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }

    /**
     * 维度值信息新增
     * @param permissionDimensionValueInfo
     * @return
     */
    @SentinelResource(value = "permission_dimension_value_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/permission_dimension_value_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PermissionDimensionValueInfo> permission_dimension_value_add(PermissionDimensionValueInfo permissionDimensionValueInfo) {
        try {
            permissionDimensionValueInfo = permissionDimensionValueService.add(userContext(), permissionDimensionValueInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "新增成功", permissionDimensionValueInfo);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "新增失败", e);
        }
    }

    /**
     * 维度值信息删除
     * @param id
     * @return
     */
    @SentinelResource(value = "permission_dimension_value_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/permission_dimension_value_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo permission_dimension_value_delete(String id) {
        try {
            permissionDimensionValueService.delete(userContext(), id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e.getMessage());
        }
    }

}
