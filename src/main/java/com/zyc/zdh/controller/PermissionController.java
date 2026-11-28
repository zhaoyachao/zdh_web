package com.zyc.zdh.controller;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.entity.*;
import com.zyc.zdh.service.PermissionService;
import com.zyc.zdh.util.LogUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import tk.mybatis.mapper.entity.Example;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 权限服务
 * 负责会话信息构建与请求转发, 数据权限校验与业务逻辑下沉至PermissionService
 */
@Controller
public class PermissionController extends BaseController {

    @Autowired
    private PermissionService permissionService;

    /**
     * 权限首页(废弃)
     * @return
     */
    @RequestMapping(value = "/permission_index", method = RequestMethod.GET)
    public String permission_index() {

        return "admin/permission_index";
    }

    /**
     * 权限用户列表
     * @param product_code 产品代码
     * @param user_context 关键字
     * @return
     */
    @SentinelResource(value = "user_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/user_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<PermissionUserInfo>> user_list(String product_code,String user_context) {
        try{
            List<PermissionUserInfo> result = new ArrayList<>();
            if(StringUtils.isEmpty(product_code)){
                return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "产品代码不可为空", result);
            }

            List<PermissionUserInfo> users = permissionService.userList(userContext(), product_code, user_context);

            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", users);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }

    }

    /**
     * 用户账号列表
     * @param product_code 产品代码
     * @return
     */
    @SentinelResource(value = "user_account_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/user_account_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<String>> user_account_list(String product_code) {
        try{
            List<String> result = new ArrayList<>();
            if(StringUtils.isEmpty(product_code)){
                return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "产品代码不可为空", result);
            }

            List<String> users = permissionService.userAccountList(userContext(), product_code);

            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", users);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }

    }

    /**
     * 获取用户上级账号
     * 未完成,待完善
     * @param product_code 产品代码
     * @return
     */
    @SentinelResource(value = "user_team_list_by_user", blockHandler = "handleReturn")
    @RequestMapping(value = "/user_team_list_by_user", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<String>> user_team_list_by_user(String product_code, String user_account) {
        List<String> result = new ArrayList<>();
        if(StringUtils.isEmpty(product_code)){
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "产品代码不可为空", result);
        }
        if(StringUtils.isEmpty(user_account)){
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "用户账户不可为空", result);
        }

        Example example=new Example(PermissionUserInfo.class);
        Example.Criteria criteria=example.createCriteria();

        criteria.andEqualTo("product_code", product_code);
        criteria.andEqualTo("user_account", user_account);
        List<String> users = new ArrayList<>();

        return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", users);
    }

    /**
     * 启用/禁用用户
     * @param ids 用户ID数组
     * @param enable true/false
     * @return
     */
    @SentinelResource(value = "user_enable", blockHandler = "handleReturn")
    @RequestMapping(value = "/user_enable", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<Object> user_enable(String[] ids, String enable) {

        try {
            permissionService.userEnable(userContext(), ids, enable);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }

    }

    /**
     * 菜单资源权限配置页面
     * @return
     */
    @RequestMapping(value = "/permission_add_index", method = RequestMethod.GET)
    public String permission_add_index() {

        return "admin/permission_add_index";
    }

    /**
     * 新增用户页面
     * @return
     */
    @RequestMapping(value = "/user_add_index", method = RequestMethod.GET)
    public String user_add_index() {

        return "admin/user_add_index";
    }

    /**
     * 查询权限用户明细
     * @param id 主键ID
     * @return
     */
    @SentinelResource(value = "user_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/user_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PermissionUserInfo> user_detail(String id) {
        try {
            PermissionUserInfo user = permissionService.userDetail(userContext(), id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", user);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 权限用户信息更新
     * @param user
     * @return
     */
    @SentinelResource(value = "user_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/user_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<Object> user_update(PermissionUserInfo user) {
        try {
            permissionService.userUpdate(userContext(), user);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }

    /**
     * 新增用户组页面
     * @return
     */
    @RequestMapping(value = "/user_group_add_index", method = RequestMethod.GET)
    public String user_group_add_index() {

        return "admin/user_group_add_index";
    }

    /**
     * 新增用户组
     * @param ugi
     * @return
     */
    @SentinelResource(value = "user_group_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/user_group_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<Object> user_group_add(UserGroupInfo ugi) {
        try {
            permissionService.userGroupAdd(userContext(), ugi);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "新增成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "新增失败", e);
        }
    }

    /**
     *
     * @param enable 是否启用true/false
     * @param product_code 产品代码
     * @return
     */
    @SentinelResource(value = "user_group_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/user_group_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<UserGroupInfo>> user_group_list(String enable, String product_code) {
        try {
            List<UserGroupInfo> ugis = permissionService.userGroupList(userContext(), enable, product_code);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", ugis);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 角色首页
     * @return
     */
    @RequestMapping(value = "/role_index", method = RequestMethod.GET)
    public String role_index() {

        return "admin/role_index";
    }

    /**
     * 新增角色页面
     * @return
     */
    @RequestMapping(value = "/role_add_index", method = RequestMethod.GET)
    public String role_add_index() {

        return "admin/role_add_index";
    }

    /**
     * 角色列表
     * @param role_context 关键字
     * @param enable 是否启用true/false
     * @param product_code 产品代码
     * @return
     */
    @SentinelResource(value = "role_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/role_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<RoleInfo>> role_list(String role_context, String enable, String product_code) {
        try{
            List<RoleInfo> users = permissionService.roleList(userContext(), role_context, enable, product_code);
            return ReturnInfo.buildSuccess(users);
        }catch (Exception e){
            return ReturnInfo.buildError(e);
        }
    }

    /**
     * 角色批量启用
     * @param ids id数组
     * @param enable 是否启用 true/false
     * @return
     */
    @SentinelResource(value = "role_enable", blockHandler = "handleReturn")
    @RequestMapping(value = "/role_enable", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<Object> role_enable(String[] ids, String enable) {

        try {
            permissionService.roleEnable(userContext(), ids, enable);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }

    }

    /**
     * 角色明细
     * @param id 主键ID
     * @return
     */
    @SentinelResource(value = "role_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/role_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<RoleInfo> role_detail(String id) {
        try {
            RoleInfo role = permissionService.roleDetail(userContext(), id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", role);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 根据角色code查询角色信息
     * @param code 角色code
     * @param product_code 产品代码
     * @return
     */
    @SentinelResource(value = "role_by_code", blockHandler = "handleReturn")
    @RequestMapping(value = "/role_by_code", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<RoleInfo> role_by_code(String code, String product_code) {
        try {
            RoleInfo roleInfo = permissionService.roleByCode(userContext(), code, product_code);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", roleInfo);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 资源树页面
     * @return
     */
    @RequestMapping(value = "/jstree_add_index", method = RequestMethod.GET)
    public String jstree_add_index() {

        return "admin/jstree_add_index";
    }

    /**
     * 快速添加资源节点
     * 一键生成 增删改查
     * @param rti
     * @return
     */
    @SentinelResource(value = "jstree_quick_add_nodes", blockHandler = "handleReturn")
    @RequestMapping(value = "/jstree_quick_add_nodes", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<Object> jstree_quick_add_nodes(ResourceTreeInfo rti) {
        //{ "id" : "ajson1", "parent" : "#", "text" : "Simple root node" },
        try {
            if (rti.getNotice_title()!=null && rti.getNotice_title().length() > 4) {
                return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "参数验证不通过-提示语长度不可超过4个汉字", null);
            }
            if (org.apache.commons.lang3.StringUtils.isEmpty(rti.getProduct_code())) {
                return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "产品代码不可为空", null);
            }

            permissionService.jstreeQuickAddNodes(userContext(), rti);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), RETURN_CODE.SUCCESS.getDesc(), null);
        } catch (PermissionService.BizCheckException e) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), e.getMessage(), null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), e.getMessage(), e);
        }

    }
    /**
     * 资源树-新增资源
     * @param rti
     * @return
     */
    @SentinelResource(value = "jstree_add_node", blockHandler = "handleReturn")
    @RequestMapping(value = "/jstree_add_node", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<Object> jstree_add_node(ResourceTreeInfo rti) {
        //{ "id" : "ajson1", "parent" : "#", "text" : "Simple root node" },
        try {
            if (rti.getNotice_title()!=null && rti.getNotice_title().length() > 4) {
                return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "参数验证不通过-提示语长度不可超过4个汉字", null);
            }
            if (org.apache.commons.lang3.StringUtils.isEmpty(rti.getProduct_code())) {
                return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "产品代码不可为空", null);
            }
            permissionService.jstreeAddNode(userContext(), rti);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), RETURN_CODE.SUCCESS.getDesc(), null);
        } catch (PermissionService.BizCheckException e) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), e.getMessage(), null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), e.getMessage(), e);
        }

    }

    /**
     * 资源新增根节点
     * @param rti
     * @return
     */
    @SentinelResource(value = "jstree_add_root_node", blockHandler = "handleReturn")
    @RequestMapping(value = "/jstree_add_root_node", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<Object> jstree_add_root_node(ResourceTreeInfo rti) {
        //{ "id" : "ajson1", "parent" : "#", "text" : "Simple root node" },
        try {
            if (rti.getNotice_title()!=null && rti.getNotice_title().length() > 4) {
                return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "参数验证不通过-提示语长度不可超过4个汉字", null);
            }
            if (org.apache.commons.lang3.StringUtils.isEmpty(rti.getProduct_code())) {
                return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "产品代码不可为空", null);
            }
            permissionService.jstreeAddRootNode(userContext(), rti);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), RETURN_CODE.SUCCESS.getDesc(), null);
        } catch (PermissionService.BizCheckException e) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), e.getMessage(), null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), e.getMessage(), e);
        }

    }

    /**
     * 获取资源信息
     * @param parent_id 未使用
     * @param text 未使用
     * @param product_code 产品代码
     * @return
     */
    @SentinelResource(value = "jstree_node", blockHandler = "handleReturn")
    @RequestMapping(value = "/jstree_node",method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<ResourceTreeInfo>> jstree_node(String parent_id, String text,String product_code) {
        //{ "id" : "ajson1", "parent" : "#", "text" : "Simple root node" },
        try{
            if(org.apache.commons.lang3.StringUtils.isEmpty(product_code)){
                return ReturnInfo.build("201","产品参数不可为空",getBaseException());
            }

            List<ResourceTreeInfo> rtis = permissionService.jstreeNode(userContext(), product_code);
            return ReturnInfo.build("200","查询成功",rtis);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查找节点失败",e);
        }
    }

    /**
     * 根据主键获取资源信息
     * @param id 主键ID
     * @param text
     * @return
     */
    @SentinelResource(value = "jstree_get_node", blockHandler = "handleReturn")
    @RequestMapping(value = "/jstree_get_node",method = RequestMethod.GET, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<ResourceTreeInfo> jstree_get_node(String id, String text) {
        //{ "id" : "ajson1", "parent" : "#", "text" : "Simple root node" },
        try{
            ResourceTreeInfo resourceTreeInfo = permissionService.jstreeGetNode(userContext(), id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "",resourceTreeInfo);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查找节点失败",e);
        }
    }

    /**
     * 更新资源信息
     * @param rti
     * @return
     */
    @SentinelResource(value = "jstree_update_node", blockHandler = "handleReturn")
    @RequestMapping(value = "/jstree_update_node", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<Object> jstree_update_node(ResourceTreeInfo rti) {
        //{ "id" : "ajson1", "parent" : "#", "text" : "Simple root node" },
        try {
            permissionService.jstreeUpdateNode(userContext(), rti);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), RETURN_CODE.SUCCESS.getDesc(), null);
        } catch (PermissionService.BizCheckException e) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), e.getMessage(), null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), e.getMessage(), e);
        }

    }

    /**
     * 删除资源信息
     * 当前删除为物理删除-删除后无法恢复信息
     * @param id 主键ID
     * @return
     */
    @SentinelResource(value = "jstree_del_node", blockHandler = "handleReturn")
    @RequestMapping(value = "/jstree_del_node", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<Object> jstree_del_node(String id) {
        //{ "id" : "ajson1", "parent" : "#", "text" : "Simple root node" },
        try {
            permissionService.jstreeDelNode(userContext(), id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), RETURN_CODE.SUCCESS.getDesc(), null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), e.getMessage(), e);
        }

    }


    /**
     * 更新资源层级
     * @param id 资源ID
     * @param parent_id 资源父ID
     * @param level 资源层级
     * @return
     */
    @SentinelResource(value = "jstree_update_parent", blockHandler = "handleReturn")
    @RequestMapping(value = "/jstree_update_parent", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<Object> jstree_update_parent(String id, String parent_id, String level) {
        //{ "id" : "ajson1", "parent" : "#", "text" : "Simple root node" },
        try {
            permissionService.jstreeUpdateParent(userContext(), id, parent_id, level);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), RETURN_CODE.SUCCESS.getDesc(), null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), e.getMessage(), e);
        }
    }

    /**
     * 根据url查询资源说明
     * @param url
     * @return
     */
    @SentinelResource(value = "jstree_get_desc", blockHandler = "handleReturn")
    @RequestMapping(value = "/jstree_get_desc", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<String> jstree_get_desc(String url){
        try{
            String resource_desc = permissionService.jstreeGetDesc(userContext(), url);
            return ReturnInfo.buildSuccess(resource_desc);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 角色绑定资源
     * @param id 角色ID
     * @param resource_id 资源ID数组
     * @param code 角色code
     * @param name 角色name
     * @param product_code 产品代码
     * @return
     */
    @SentinelResource(value = "jstree_add_permission", blockHandler = "handleReturn")
    @RequestMapping(value = "/jstree_add_permission", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<Object> jstree_add_permission(String id, String[] resource_id, String code, String name,String product_code) {
        //{ "id" : "ajson1", "parent" : "#", "text" : "Simple root node" },
        try {
            permissionService.jstreeAddPermission(userContext(), id, resource_id, code, name, product_code);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), RETURN_CODE.SUCCESS.getDesc(), null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), e.getMessage(), e);
        }
    }


    /**
     * 通过角色id获取资源
     * @param id
     * @param code 角色code
     * @param product_code 产品code
     * @return
     */
    @SentinelResource(value = "jstree_permission_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/jstree_permission_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<RoleResourceInfo>> jstree_permission_list(String id,String code, String product_code) {
        //{ "id" : "ajson1", "parent" : "#", "text" : "Simple root node" },
        try{
            List<RoleResourceInfo> uris = permissionService.jstreePermissionList(userContext(), id, code, product_code);
            return ReturnInfo.buildSuccess(uris);
        }catch (Exception e){
            return ReturnInfo.buildError(e);
        }
    }

    /**
     * 通过用户id获取资源
     * @return
     */
    @SentinelResource(value = "jstree_permission_list2", blockHandler = "handleReturn")
    @RequestMapping(value = "/jstree_permission_list2", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<UserResourceInfo2>> jstree_permission_list2() {
        //{ "id" : "ajson1", "parent" : "#", "text" : "Simple root node" },
        try{
            List<String> roles = getUser().getRoles();
            List<UserResourceInfo2> uris = permissionService.jstreePermissionList2(userContext(), roles);
            return ReturnInfo.buildSuccess(uris);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError(e);
        }
    }


    /**
     * 权限用户首页
     * @return
     */
    @RequestMapping(value = "/user_index", method = RequestMethod.GET)
    public String user_index() {

        return "admin/user_index";
    }

    /**
     * 获取当前系统的数据组标识
     * @return
     */
    @SentinelResource(value = "user_tag_group_code", blockHandler = "handleReturn")
    @RequestMapping(value = "/user_tag_group_code", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<DataTagGroupInfo>> user_tag_group_code() {
        try {
            List<DataTagGroupInfo> dataTagGroupInfos = permissionService.userTagGroupCode(userContext());
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", dataTagGroupInfos);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 权限申请列表首页
     * @return
     */
    @RequestMapping(value = "/permission_apply_index", method = RequestMethod.GET)
    public String permission_apply_index() {

        return "admin/permission_apply_index";
    }

    /**
     * 权限新增申请首页
     * @return
     */
    @RequestMapping(value = "/permission_apply_add_index", method = RequestMethod.GET)
    public String permission_apply_add_index() {

        return "admin/permission_apply_add_index";
    }

    /**
     * 权限申请
     * @param product_code 产品代码
     * @param apply_type 申请类型 role,user_group,data_group
     * @return
     */
    @SentinelResource(value = "permission_apply_by_product_code", blockHandler = "handleReturn")
    @RequestMapping(value = "/permission_apply_by_product_code", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<Object> permission_apply_by_product_code(String product_code, String apply_type) throws Exception {

        Object result = permissionService.applyByProductCode(product_code, apply_type);

        return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", result);
    }

    /**
     * 权限申请列表
     * @param permission_context 关键字
     * @return
     */
    @SentinelResource(value = "permission_apply_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/permission_apply_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<PermissionApplyInfo>> permission_apply_list(String permission_context){
        try{
            List<PermissionApplyInfo> permissionApplyInfos = permissionService.applyList(userContext(), permission_context);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", permissionApplyInfos);
        }catch (Exception e){
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }


    /**
     * 权限申请列表
     * @param permission_context 关键字
     * @return
     */
    @SentinelResource(value = "permission_apply_list_by_page", blockHandler = "handleReturn")
    @RequestMapping(value = "/permission_apply_list_by_page", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PageResult<List<PermissionApplyInfo>>> permission_apply_list(String permission_context, Integer limit, Integer offset){
        try{
            PageResult<List<PermissionApplyInfo>> pageResult = permissionService.applyListByPage(userContext(), permission_context, limit, offset);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", pageResult);
        }catch (Exception e){
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 新建申请,并创建审批流
     * @param permissionApplyInfo
     * @param apply_context 申请说明
     * @return
     */
    @SentinelResource(value = "permission_apply_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/permission_apply_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PermissionApplyInfo> permission_apply_add(PermissionApplyInfo permissionApplyInfo, String apply_context) {
        try{
            permissionApplyInfo = permissionService.applyAdd(userContext(), permissionApplyInfo, apply_context);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "新增成功", permissionApplyInfo);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "新增失败", e);
        }
    }

    /**
     * 删除申请,并撤销审批流
     * @param ids 申请ID数组
     * @return
     */
    @SentinelResource(value = "permission_apply_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/permission_apply_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<PermissionApplyInfo>> permission_apply_delete(String[] ids){
        try{
            List<PermissionApplyInfo> permissionApplyInfos = permissionService.applyDelete(ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", permissionApplyInfos);
        }catch (Exception e){
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 权限申请明细
     * @param id 主键ID
     * @return
     */
    @SentinelResource(value = "permission_apply_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/permission_apply_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PermissionApplyInfo> permission_apply_detail(String id){
        try{
            PermissionApplyInfo pai = permissionService.applyDetail(id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", pai);
        }catch (Exception e){
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 用户组首页
     * @return
     */
    @RequestMapping(value = "/user_group_index", method = RequestMethod.GET)
    public String user_group_index() {

        return "admin/user_group_index";
    }

    /**
     * 分页查询用户组列表
     * @param group_context
     * @param limit
     * @param offset
     * @return
     */
    @SentinelResource(value = "user_group_list2", blockHandler = "handleReturn")
    @RequestMapping(value = "/user_group_list2", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PageResult<List<UserGroupInfo>>> user_group_list2(String product_code,String group_context, int limit, int offset){
        try{
            PageResult<List<UserGroupInfo>> pageResult = permissionService.userGroupList2(userContext(), product_code, group_context, limit, offset);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", pageResult);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }


    /**
     * 查询用户组明细
     * @param id
     * @return
     */
    @SentinelResource(value = "user_group_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/user_group_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<UserGroupInfo> user_group_detail(String id) {

        try {
            UserGroupInfo userGroupInfo = permissionService.userGroupDetail(userContext(), id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", userGroupInfo);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }

    }


    /**
     * 大数据权限申请列表首页
     * @return
     */
    @RequestMapping(value = "/permission_bigdata_index", method = RequestMethod.GET)
    public String permission_bigdata_index() {

        return "admin/permission_bigdata_index";
    }

    /**
     * 大数据权限新增首页
     * @return
     */
    @RequestMapping(value = "/permission_bigdata_add_index", method = RequestMethod.GET)
    public String permission_bigdata_add_index() {

        return "admin/permission_bigdata_add_index";
    }


    /**
     * 大数据权限-列表
     * @param permission_context
     * @param limit
     * @param offset
     * @return
     */
    @SentinelResource(value = "permission_bigdata_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/permission_bigdata_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PageResult<List<PermissionBigdataInfo>>> permission_bigdata_list(String permission_context, int limit, int offset){
        try{
            PageResult<List<PermissionBigdataInfo>> pageResult = permissionService.bigdataList(userContext(), permission_context, limit, offset);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", pageResult);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 大数据权限-明细
     * @param id
     * @return
     */
    @SentinelResource(value = "permission_bigdata_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/permission_bigdata_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PermissionBigdataInfo> permission_bigdata_detail(String id){
        try{
            PermissionBigdataInfo permissionBigdataInfo = permissionService.bigdataDetail(id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", permissionBigdataInfo);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 大数据权限新增
     * @param permissionBigdataInfo
     * @return
     */
    @SentinelResource(value = "permission_bigdata_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/permission_bigdata_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PermissionBigdataInfo> permission_bigdata_add(PermissionBigdataInfo permissionBigdataInfo){
        try{
            permissionBigdataInfo = permissionService.bigdataAdd(userContext(), permissionBigdataInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", permissionBigdataInfo);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 大数据权限-更新
     * @param permissionBigdataInfo
     * @return
     */
    @SentinelResource(value = "permission_bigdata_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/permission_bigdata_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PermissionBigdataInfo> permission_bigdata_update(PermissionBigdataInfo permissionBigdataInfo){
        try{
            permissionBigdataInfo = permissionService.bigdataUpdate(permissionBigdataInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", permissionBigdataInfo);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 大数据权限-删除
     * @param ids
     * @return
     */
    @SentinelResource(value = "permission_bigdata_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/permission_bigdata_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<PermissionApplyInfo>> permission_bigdata_delete(String[] ids){
        try{
            permissionService.bigdataDelete(ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", null);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 根据产品获取对应的权限规则列表
     * @param product_code
     * @return
     */
    @SentinelResource(value = "permission_rule_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/permission_rule_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<Map<String, Object>>> permission_rule_list(String product_code){
        try{
            List<Map<String, Object>> permissionRuleList = permissionService.ruleList(product_code);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", permissionRuleList);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 图标页
     * @return
     */
    @RequestMapping(value = "/fontawesome", method = RequestMethod.GET)
    public String fontawesome() {

        return "admin/fontawesome";
    }

}
