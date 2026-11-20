package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.DataTagGroupInfo;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.PermissionApplyInfo;
import com.zyc.zdh.entity.PermissionBigdataInfo;
import com.zyc.zdh.entity.PermissionUserInfo;
import com.zyc.zdh.entity.ResourceTreeInfo;
import com.zyc.zdh.entity.RoleInfo;
import com.zyc.zdh.entity.RoleResourceInfo;
import com.zyc.zdh.entity.UserGroupInfo;
import com.zyc.zdh.entity.UserResourceInfo2;

import java.util.List;
import java.util.Map;

/**
 * 权限业务服务
 * 负责权限用户/用户组/角色/资源树/权限申请/大数据权限等模块的数据权限校验与业务逻辑
 * 用户账号及相关信息通过UserContext传入
 */
public interface PermissionService {

    /**
     * 业务校验异常
     * 校验不通过时前端仅展示提示信息, 返回data为null, 区别于系统异常(data为异常对象)
     */
    class BizCheckException extends Exception {
        public BizCheckException(String message) {
            super(message);
        }
    }

    /**
     * 权限用户列表(含数据权限校验)
     * @param ctx 用户上下文
     * @param product_code 产品代码
     * @param user_context 关键字
     * @return
     */
    List<PermissionUserInfo> userList(UserContext ctx, String product_code, String user_context) throws Exception;

    /**
     * 用户账号列表(含数据权限校验)
     * @param ctx 用户上下文
     * @param product_code 产品代码
     * @return
     */
    List<String> userAccountList(UserContext ctx, String product_code) throws Exception;

    /**
     * 启用/禁用用户(含数据权限校验与redis禁用标志维护, 失败时补偿redis标志)
     * @param ctx 用户上下文
     * @param ids 用户ID数组
     * @param enable true/false
     */
    void userEnable(UserContext ctx, String[] ids, String enable) throws Exception;

    /**
     * 查询权限用户明细(本人或产品管理员可查, 密码置空)
     * @param ctx 用户上下文
     * @param id 主键ID
     * @return
     */
    PermissionUserInfo userDetail(UserContext ctx, String id) throws Exception;

    /**
     * 权限用户信息更新(含数据权限校验, id=-1时新增)
     * @param ctx 用户上下文
     * @param user
     */
    void userUpdate(UserContext ctx, PermissionUserInfo user) throws Exception;

    /**
     * 新增用户组(含数据权限校验, 组名重复校验)
     * @param ctx 用户上下文
     * @param ugi
     */
    void userGroupAdd(UserContext ctx, UserGroupInfo ugi) throws Exception;

    /**
     * 查询用户组列表(含数据权限校验)
     * @param ctx 用户上下文
     * @param enable 是否启用true/false
     * @param product_code 产品代码
     * @return
     */
    List<UserGroupInfo> userGroupList(UserContext ctx, String enable, String product_code) throws Exception;

    /**
     * 角色列表(含数据权限校验)
     * @param ctx 用户上下文
     * @param role_context 关键字
     * @param enable 是否启用true/false
     * @param product_code 产品代码
     * @return
     */
    List<RoleInfo> roleList(UserContext ctx, String role_context, String enable, String product_code) throws Exception;

    /**
     * 角色批量启用(含数据权限校验)
     * @param ctx 用户上下文
     * @param ids id数组
     * @param enable 是否启用 true/false
     */
    void roleEnable(UserContext ctx, String[] ids, String enable) throws Exception;

    /**
     * 角色明细(含数据权限校验)
     * @param ctx 用户上下文
     * @param id 主键ID
     * @return
     */
    RoleInfo roleDetail(UserContext ctx, String id) throws Exception;

    /**
     * 根据角色code查询角色信息
     * @param code 角色code
     * @param product_code 产品代码
     * @return
     */
    RoleInfo roleByCode(UserContext ctx, String code, String product_code) throws Exception;

    /**
     * 快速添加资源节点
     * 一键生成 增删改查(含数据权限校验与url重复校验)
     * @param ctx 用户上下文
     * @param rti
     */
    void jstreeQuickAddNodes(UserContext ctx, ResourceTreeInfo rti) throws Exception;

    /**
     * 资源树-新增资源(含数据权限校验与url重复校验)
     * @param ctx 用户上下文
     * @param rti
     */
    void jstreeAddNode(UserContext ctx, ResourceTreeInfo rti) throws Exception;

    /**
     * 资源新增根节点(含数据权限校验与根节点重复校验)
     * @param ctx 用户上下文
     * @param rti
     */
    void jstreeAddRootNode(UserContext ctx, ResourceTreeInfo rti) throws Exception;

    /**
     * 获取资源信息(含数据权限校验, 按order排序)
     * @param ctx 用户上下文
     * @param product_code 产品代码
     * @return
     */
    List<ResourceTreeInfo> jstreeNode(UserContext ctx, String product_code) throws Exception;

    /**
     * 根据主键获取资源信息(含数据权限校验)
     * @param ctx 用户上下文
     * @param id 主键ID
     * @return
     */
    ResourceTreeInfo jstreeGetNode(UserContext ctx, String id) throws Exception;

    /**
     * 更新资源信息(含数据权限校验与url重复校验)
     * @param ctx 用户上下文
     * @param rti
     */
    void jstreeUpdateNode(UserContext ctx, ResourceTreeInfo rti) throws Exception;

    /**
     * 删除资源信息(含数据权限校验, 物理删除)
     * @param ctx 用户上下文
     * @param id 主键ID
     */
    void jstreeDelNode(UserContext ctx, String id) throws Exception;

    /**
     * 更新资源层级(含数据权限校验, 递归修改子层级)
     * @param ctx 用户上下文
     * @param id 资源ID
     * @param parent_id 资源父ID
     * @param level 资源层级
     */
    void jstreeUpdateParent(UserContext ctx, String id, String parent_id, String level) throws Exception;

    /**
     * 根据url查询资源说明
     * @param ctx 用户上下文
     * @param url
     * @return
     */
    String jstreeGetDesc(UserContext ctx, String url) throws Exception;

    /**
     * 角色绑定资源(含数据权限校验, 角色不存在时新增)
     * @param ctx 用户上下文
     * @param id 角色ID(-1时新增角色)
     * @param resource_id 资源ID数组
     * @param code 角色code
     * @param name 角色name
     * @param product_code 产品代码
     */
    void jstreeAddPermission(UserContext ctx, String id, String[] resource_id, String code, String name, String product_code) throws Exception;

    /**
     * 通过角色code获取资源(含数据权限校验)
     * @param ctx 用户上下文
     * @param id 角色id
     * @param code 角色code
     * @param product_code 产品code
     * @return
     */
    List<RoleResourceInfo> jstreePermissionList(UserContext ctx, String id, String code, String product_code) throws Exception;

    /**
     * 通过当前用户角色获取资源
     * @param ctx 用户上下文
     * @param roles 当前用户角色code集合
     * @return
     */
    List<UserResourceInfo2> jstreePermissionList2(UserContext ctx, List<String> roles) throws Exception;

    /**
     * 获取当前系统的数据组标识
     * @param ctx 用户上下文
     * @return
     */
    List<DataTagGroupInfo> userTagGroupCode(UserContext ctx) throws Exception;

    /**
     * 权限申请可选项查询
     * @param product_code 产品代码
     * @param apply_type 申请类型 role,user_group,data_group,product_admin
     * @return
     */
    Object applyByProductCode(String product_code, String apply_type) throws Exception;

    /**
     * 权限申请列表(按当前用户过滤)
     * @param ctx 用户上下文
     * @param permission_context 关键字
     * @return
     */
    List<PermissionApplyInfo> applyList(UserContext ctx, String permission_context) throws Exception;

    /**
     * 权限申请分页列表(按当前用户过滤)
     * @param ctx 用户上下文
     * @param permission_context 关键字
     * @param limit 分页大小
     * @param offset 偏移量
     * @return
     */
    PageResult<List<PermissionApplyInfo>> applyListByPage(UserContext ctx, String permission_context, Integer limit, Integer offset) throws Exception;

    /**
     * 新建申请,并创建审批流
     * @param ctx 用户上下文
     * @param permissionApplyInfo
     * @param apply_context 申请说明
     * @return
     */
    PermissionApplyInfo applyAdd(UserContext ctx, PermissionApplyInfo permissionApplyInfo, String apply_context) throws Exception;

    /**
     * 删除申请,并撤销审批流(逻辑删除)
     * @param ids 申请ID数组
     * @return 删除的申请信息
     */
    List<PermissionApplyInfo> applyDelete(String[] ids) throws Exception;

    /**
     * 权限申请明细
     * @param id 主键ID
     * @return
     */
    PermissionApplyInfo applyDetail(String id) throws Exception;

    /**
     * 分页查询用户组列表(含数据权限校验)
     * @param ctx 用户上下文
     * @param product_code 产品代码
     * @param group_context 关键字
     * @param limit 分页大小
     * @param offset 偏移量
     * @return
     */
    PageResult<List<UserGroupInfo>> userGroupList2(UserContext ctx, String product_code, String group_context, int limit, int offset) throws Exception;

    /**
     * 查询用户组明细(含数据权限校验)
     * @param ctx 用户上下文
     * @param id 主键ID
     * @return
     */
    UserGroupInfo userGroupDetail(UserContext ctx, String id) throws Exception;

    /**
     * 大数据权限-分页列表(按当前用户过滤)
     * @param ctx 用户上下文
     * @param permission_context 关键字
     * @param limit 分页大小
     * @param offset 偏移量
     * @return
     */
    PageResult<List<PermissionBigdataInfo>> bigdataList(UserContext ctx, String permission_context, int limit, int offset) throws Exception;

    /**
     * 大数据权限-明细
     * @param id 主键ID
     * @return
     */
    PermissionBigdataInfo bigdataDetail(String id) throws Exception;

    /**
     * 大数据权限新增
     * @param ctx 用户上下文
     * @param permissionBigdataInfo
     * @return
     */
    PermissionBigdataInfo bigdataAdd(UserContext ctx, PermissionBigdataInfo permissionBigdataInfo) throws Exception;

    /**
     * 大数据权限-更新(保留原创建时间与归属人)
     * @param permissionBigdataInfo
     * @return
     */
    PermissionBigdataInfo bigdataUpdate(PermissionBigdataInfo permissionBigdataInfo) throws Exception;

    /**
     * 大数据权限-删除(逻辑删除)
     * @param ids id数组
     */
    void bigdataDelete(String[] ids) throws Exception;

    /**
     * 根据产品获取对应的权限规则列表
     * @param product_code 产品代码
     * @return
     */
    List<Map<String, Object>> ruleList(String product_code) throws Exception;
}
