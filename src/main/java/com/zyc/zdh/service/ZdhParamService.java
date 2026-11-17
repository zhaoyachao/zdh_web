package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.ParamInfo;

import java.util.List;

/**
 * 系统参数业务服务
 * 负责数据权限校验、参数增删改查、参数缓存写入与多版本参数合并
 * 用户账号及相关信息通过UserContext传入
 */
public interface ZdhParamService {

    /**
     * 系统参数列表(含产品数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param product_code 产品编码
     * @param param_context 关键字(匹配参数名/参数描述/参数值/参数类型)
     * @param version 版本号
     * @return
     */
    List<ParamInfo> list(UserContext ctx, String product_code, String param_context, String version) throws Exception;

    /**
     * 系统参数明细(含产品权限校验)
     * @param ctx 用户上下文
     * @param id id主键
     * @return
     */
    ParamInfo detail(UserContext ctx, String id) throws Exception;

    /**
     * 系统参数新增(含产品权限校验)
     * @param ctx 用户上下文
     * @param paramInfo 参数信息
     * @return
     */
    void add(UserContext ctx, ParamInfo paramInfo) throws Exception;

    /**
     * 系统参数更新(含产品权限校验)
     * @param ctx 用户上下文
     * @param paramInfo 参数信息
     * @return
     */
    void update(UserContext ctx, ParamInfo paramInfo) throws Exception;

    /**
     * 系统参数删除(含数据权限校验, 逻辑删除)
     * @param ctx 用户上下文
     * @param ids id数组
     * @return
     */
    void delete(UserContext ctx, String[] ids) throws Exception;

    /**
     * 系统参数写入redis缓存(含数据权限校验)
     * @param ctx 用户上下文
     * @param ids id数组
     * @return
     */
    void toRedis(UserContext ctx, String[] ids) throws Exception;

    /**
     * 参数合并, 把当前版本参数同步到指定版本(含产品权限校验), 按需逻辑删除当前版本参数
     * @param ctx 用户上下文
     * @param id 当前版本参数id
     * @param version 目标版本号(default表示默认版本)
     * @param is_delete 是否删除当前版本参数(true/false)
     * @return
     */
    void merge(UserContext ctx, String id, String version, String is_delete) throws Exception;
}
