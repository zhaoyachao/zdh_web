package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.CustomerManagerInfo;
import com.zyc.zdh.entity.PageResult;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 客户信息表业务服务
 * 负责数据权限校验、客户信息增删改查与批量导入
 * 用户账号及相关信息通过UserContext传入
 */
public interface CustomerManagerService {

    /**
     * 查询客户信息表列表(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param context 关键字
     * @param product_code 产品code
     * @return
     */
    List<CustomerManagerInfo> selectByParams(UserContext ctx, String context, String product_code) throws Exception;

    /**
     * 分页查询客户信息表列表(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param context 关键字
     * @param product_code 产品code
     * @param limit 分页大小
     * @param offset 分页下标
     * @return
     */
    PageResult<List<CustomerManagerInfo>> selectByParamsByPage(UserContext ctx, String context, String product_code,
                                                               int limit, int offset) throws Exception;

    /**
     * 根据id查询客户信息表明细(含数据权限校验)
     * @param ctx 用户上下文
     * @param id 主键ID
     * @return
     */
    CustomerManagerInfo selectById(UserContext ctx, String id) throws Exception;

    /**
     * 更新客户信息表(含数据权限校验)
     * @param ctx 用户上下文
     * @param customerManagerInfo 客户信息
     * @return 更新后的客户信息
     */
    CustomerManagerInfo update(UserContext ctx, CustomerManagerInfo customerManagerInfo) throws Exception;

    /**
     * 新增客户信息表(含数据权限校验)
     * @param ctx 用户上下文
     * @param customerManagerInfo 客户信息
     * @return 新增后的客户信息
     */
    CustomerManagerInfo add(UserContext ctx, CustomerManagerInfo customerManagerInfo) throws Exception;

    /**
     * 批量删除客户信息表(含数据权限校验, 逻辑删除)
     * @param ctx 用户上下文
     * @param ids id数组
     */
    void delete(UserContext ctx, String[] ids) throws Exception;

    /**
     * 客户信息表批量导入(含数据权限校验)
     * 解析excel按账号合并, 已存在则合并参数, 不存在则新增
     * @param ctx 用户上下文
     * @param product_code 产品code
     * @param jar_files 上传文件
     * @return
     */
    CustomerManagerInfo batchAdd(UserContext ctx, String product_code, MultipartFile jar_files) throws Exception;
}
