package com.zyc.zdh.controller;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.entity.PermissionDimensionInfo;
import com.zyc.zdh.entity.PermissionUserDimensionValueInfo;
import com.zyc.zdh.entity.PermissionUserGroupDimensionValueInfo;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.service.PermissionUserGroupDimensionValueService;
import com.zyc.zdh.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * 用户组维度关系信息服务
 * 负责会话信息构建与请求转发, 数据权限校验与业务逻辑下沉至PermissionUserGroupDimensionValueService
 */
@Controller
public class PermissionUserGroupDimensionValueController extends BaseController {

    @Autowired
    private PermissionUserGroupDimensionValueService permissionUserGroupDimensionValueService;

    /**
     * 用户组维度关系信息列表首页
     * @return
     */
    @RequestMapping(value = "/permission_usergroup_dimension_value_index", method = RequestMethod.GET)
    public String permission_usergroup_dimension_value_index() {

        return "admin/permission_usergroup_dimension_value_index";
    }


    /**
     * 用户组绑定的维度列表
     * @param context 关键字
     * @return
     */
    @SentinelResource(value = "permission_usergroup_dimension_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/permission_usergroup_dimension_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<PermissionDimensionInfo>> permission_usergroup_dimension_list(String context, String product_code, String group_code) {
        try{
            List<PermissionDimensionInfo> permissionUserDimensionValueInfos = permissionUserGroupDimensionValueService.dimensionList(userContext(), context, product_code, group_code);
            return ReturnInfo.buildSuccess(permissionUserDimensionValueInfos);
        }catch(Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("用户维度关系信息列表查询失败", e);
        }

    }

    /**
     * 用户组维度关系信息列表
     * @param context 关键字
     * @return
     */
    @SentinelResource(value = "permission_usergroup_dimension_value_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/permission_usergroup_dimension_value_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<PermissionUserGroupDimensionValueInfo>> permission_usergroup_dimension_value_list(String context,String product_code, String group_code, String dim_code) {
        try{
            List<PermissionUserGroupDimensionValueInfo> permissionUserGroupDimensionValueInfos = permissionUserGroupDimensionValueService.list(userContext(), context, product_code, group_code, dim_code);
            return ReturnInfo.buildSuccess(permissionUserGroupDimensionValueInfos);
        }catch(Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("用户组维度关系信息列表查询失败", e);
        }

    }

    /**
     * 用户组维度关系信息新增首页
     * @return
     */
    @RequestMapping(value = "/permission_usergroup_dimension_value_add_index", method = RequestMethod.GET)
    public String permission_usergroup_dimension_value_add_index() {

        return "admin/permission_usergroup_dimension_value_add_index";
    }

    /**
     * 用户组维度关系信息更新
     * @param product_code 产品code
     * @param dim_code 维度code
     * @param group_code 用户组
     * @param dim_value_codes 维度值code
     * @return
     */
    @SentinelResource(value = "permission_usergroup_dimension_value_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/permission_usergroup_dimension_value_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PermissionUserGroupDimensionValueInfo> permission_usergroup_dimension_value_update(String product_code, String dim_code, String group_code, String[] dim_value_codes) {
        try {
            permissionUserGroupDimensionValueService.updateBinding(userContext(), product_code, dim_code, group_code, dim_value_codes);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }


    /**
     * 用户组维度删除绑定
     * @param ids 维度id
     * @param group_code 用户组
     * @return
     */
    @SentinelResource(value = "permission_usergroup_dimension_value_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/permission_usergroup_dimension_value_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PermissionUserDimensionValueInfo> permission_usergroup_dimension_value_delete(String[] ids, String group_code) {
        try {
            permissionUserGroupDimensionValueService.deleteBinding(userContext(), ids, group_code);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }

    /**
     * 用户组维度扩展属性
     * @param dim_value_code 维度值code
     * @param product_code 产品code
     * @param group_code 组code
     * @param dim_code 维度code
     * @return
     */
    @SentinelResource(value = "permission_usergroup_dimension_value_attr", blockHandler = "handleReturn")
    @RequestMapping(value = "/permission_usergroup_dimension_value_attr", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PermissionUserGroupDimensionValueInfo> permission_usergroup_dimension_value_attr(String dim_value_code, String product_code, String group_code, String dim_code) {
        try{
            PermissionUserGroupDimensionValueInfo permissionUserGroupDimensionValueInfo = permissionUserGroupDimensionValueService.attr(userContext(), dim_value_code, product_code, group_code, dim_code);
            if(permissionUserGroupDimensionValueInfo != null){
                return ReturnInfo.buildSuccess(permissionUserGroupDimensionValueInfo);
            }
            return ReturnInfo.buildError("无维度属性信息", new Exception());
        }catch(Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("用户组维度关系信息列表查询失败", e);
        }
    }

    /**
     * 用户维度关系信息更新
     * @param product_code 产品code
     * @param dim_code 维度code
     * @param group_code 用户组
     * @param dim_value_code 维度值code
     * @return
     */
    @SentinelResource(value = "permission_usergroup_dimension_value_attr_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/permission_usergroup_dimension_value_attr_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PermissionUserGroupDimensionValueInfo> permission_usergroup_dimension_value_attr_update(String product_code, String dim_code, String group_code, String dim_value_code,
                                                                                                    String add,String edit,String del,String approve, String auto_attr) {
        try {
            PermissionUserGroupDimensionValueInfo permissionUserGroupDimensionValueInfo = permissionUserGroupDimensionValueService.attrUpdate(userContext(), product_code, dim_code, group_code, dim_value_code,
                    add, edit, del, approve, auto_attr);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", permissionUserGroupDimensionValueInfo);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }
}
