package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.ProjectInfo;

import java.util.List;

/**
 * 项目信息业务服务
 * 负责项目数据权限校验、项目新增/更新/删除及分页查询
 * 用户账号及相关信息通过UserContext传入
 */
public interface ProjectService {

    /**
     * 查询项目信息列表(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param context 关键字
     * @param product_code 产品code
     * @param dim_group 归属组code
     * @return
     */
    List<ProjectInfo> selectByParams(UserContext ctx, String context, String product_code, String dim_group) throws Exception;

    /**
     * 分页查询项目信息列表(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param context 关键字
     * @param product_code 产品code
     * @param dim_group 归属组code
     * @param limit 分页大小
     * @param offset 分页下标
     * @return
     */
    PageResult<List<ProjectInfo>> selectByParamsByPage(UserContext ctx, String context, String product_code,
                                                       String dim_group, int limit, int offset) throws Exception;

    /**
     * 根据id查询项目信息(含数据权限校验)
     * @param ctx 用户上下文
     * @param id 主键ID
     * @return
     */
    ProjectInfo selectById(UserContext ctx, String id) throws Exception;

    /**
     * 更新项目信息(含新旧数据编辑权限校验)
     * @param ctx 用户上下文
     * @param projectInfo 项目信息
     * @param enum_value 枚举值数组
     * @param enum_value_context 枚举值说明数组
     * @return
     */
    ProjectInfo updateProject(UserContext ctx, ProjectInfo projectInfo, String[] enum_value, String[] enum_value_context) throws Exception;

    /**
     * 新增项目信息(含新增权限校验)
     * @param ctx 用户上下文
     * @param projectInfo 项目信息
     * @param enum_value 枚举值数组
     * @param enum_value_context 枚举值说明数组
     * @return
     */
    ProjectInfo addProject(UserContext ctx, ProjectInfo projectInfo, String[] enum_value, String[] enum_value_context) throws Exception;

    /**
     * 批量删除项目信息(含数据权限校验, 逻辑删除)
     * @param ctx 用户上下文
     * @param ids id数组
     * @return
     */
    int deleteProjects(UserContext ctx, String[] ids) throws Exception;
}
