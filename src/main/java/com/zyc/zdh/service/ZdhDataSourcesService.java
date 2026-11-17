package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.DataSourcesInfo;

import java.util.List;

/**
 * 数据源业务服务
 * 负责数据源查询(含数据权限过滤与密码脱敏)、新增/更新/删除、类型查询与连通性测试
 * 用户账号及相关信息通过UserContext传入
 */
public interface ZdhDataSourcesService {

    /**
     * 查询数据源列表(含数据权限过滤,密码脱敏)
     * @param ctx 用户上下文
     * @param product_code 产品code
     * @param dim_group 归属组
     * @return 数据源列表
     */
    List<DataSourcesInfo> list(UserContext ctx, String product_code, String dim_group) throws Exception;

    /**
     * 按条件查询数据源列表(含数据权限过滤,动态权限与密码脱敏)
     * @param ctx 用户上下文
     * @param data_source_context 数据源说明
     * @param data_source_type 数据源类型
     * @param url 连接串
     * @param product_code 产品code
     * @param dim_group 归属组
     * @return 数据源列表
     */
    List<DataSourcesInfo> list2(UserContext ctx, String data_source_context, String data_source_type,
                                String url, String product_code, String dim_group) throws Exception;

    /**
     * 根据数据源id(主键)获取数据源(含权限校验,密码脱敏)
     * @param ctx 用户上下文
     * @param id 主键ID
     * @return 数据源信息
     */
    DataSourcesInfo info(UserContext ctx, String id) throws Exception;

    /**
     * 批量删除数据源(逻辑删除,含权限校验)
     * @param ctx 用户上下文
     * @param ids id数组
     * @return 删除行数
     */
    int deleteIds(UserContext ctx, String[] ids) throws Exception;

    /**
     * 新增数据源(含权限校验)
     * @param ctx 用户上下文
     * @param dataSourcesInfo 数据源信息
     * @param check_password 是否校验密码(空或off时密码置空)
     */
    void add(UserContext ctx, DataSourcesInfo dataSourcesInfo, String check_password) throws Exception;

    /**
     * 更新数据源(含新旧数据权限校验)
     * @param ctx 用户上下文
     * @param dataSourcesInfo 数据源信息
     * @param check_password 是否校验密码(空或off时密码置空)
     */
    void update(UserContext ctx, DataSourcesInfo dataSourcesInfo, String check_password) throws Exception;

    /**
     * 获取所有的数据源类型
     * @return 数据源类型列表
     */
    List<String> selectTypes() throws Exception;

    /**
     * 测试数据源联通性(含权限校验,密码为空时从库中回填)
     * @param ctx 用户上下文
     * @param dataSourcesInfo 数据源信息
     * @return null=测试连接成功, 非null=业务失败信息
     */
    String testConnect(UserContext ctx, DataSourcesInfo dataSourcesInfo) throws Exception;
}
