package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.EnumInfo;

import java.util.List;

/**
 * 枚举业务服务
 * 负责数据权限校验、枚举增删改查与枚举code唯一性校验
 * 用户账号及相关信息通过UserContext传入
 */
public interface ZdhEnumService {

    /**
     * 根据id查询枚举详情(含数据权限校验)
     * @param ctx 用户上下文
     * @param id 主键
     * @return
     */
    EnumInfo selectById(UserContext ctx, String id) throws Exception;

    /**
     * 根据条件模糊查询枚举列表(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param enum_context 关键字
     * @return
     */
    List<EnumInfo> selectByParams(UserContext ctx, String enum_context, String product_code) throws Exception;

    /**
     * 批量删除枚举信息(含数据权限校验, 逻辑删除)
     * @param ctx 用户上下文
     * @param ids 主键数组
     * @return
     */
    int deleteTasks(UserContext ctx, String[] ids) throws Exception;

    /**
     * 新增枚举(含数据权限校验)
     * @param ctx 用户上下文
     * @param enumInfo 枚举信息
     * @param enum_value 枚举code数组
     * @param enum_value_context 枚举code说明数组
     * @return true:枚举code已存在(未新增), false:新增成功
     */
    boolean addEnum(UserContext ctx, EnumInfo enumInfo, String[] enum_value, String[] enum_value_context) throws Exception;

    /**
     * 更新枚举(含数据权限校验)
     * @param ctx 用户上下文
     * @param enumInfo 枚举信息
     * @param enum_value 枚举code数组
     * @param enum_value_context 枚举code说明数组
     */
    void updateEnum(UserContext ctx, EnumInfo enumInfo, String[] enum_value, String[] enum_value_context) throws Exception;

    /**
     * 根据枚举code查询枚举(限当前产品)
     * @param ctx 用户上下文
     * @param enum_code 枚举code
     * @param product_code 产品code
     * @return
     */
    EnumInfo selectByCode(UserContext ctx, String enum_code, String product_code) throws Exception;
}
