package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.CrowdFileInfo;
import com.zyc.zdh.entity.PageResult;

import java.util.List;

/**
 * 智能营销-人群文件业务服务
 * 负责数据权限校验、人群文件增删改查、人群文件同步redis
 * 用户账号及相关信息通过UserContext传入
 */
public interface CrowdFileService {

    /**
     * 分页查询人群文件列表(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param file_name 关键字
     * @param product_code 产品code
     * @param dim_group 归属组
     * @param limit 分页大小
     * @param offset 分页下标
     * @return
     */
    PageResult<List<CrowdFileInfo>> selectByParams(UserContext ctx, String file_name, String product_code,
                                                   String dim_group, int limit, int offset) throws Exception;

    /**
     * 根据id查询人群文件明细(含数据权限校验)
     * @param ctx 用户上下文
     * @param id 主键ID
     * @return
     */
    CrowdFileInfo selectById(UserContext ctx, String id) throws Exception;

    /**
     * 更新人群文件(含数据权限校验)
     * @param ctx 用户上下文
     * @param crowdFileInfo 人群文件信息
     * @return 更新后的人群文件信息
     */
    CrowdFileInfo update(UserContext ctx, CrowdFileInfo crowdFileInfo) throws Exception;

    /**
     * 新增人群文件(含数据权限校验)
     * 文件通过统一文件上传接口/file/upload上传, 此处仅接收file_token
     * @param ctx 用户上下文
     * @param crowdFile 人群文件信息
     * @param jar_file_token 文件token(由/file/upload接口返回)
     */
    void add(UserContext ctx, CrowdFileInfo crowdFile, String jar_file_token) throws Exception;

    /**
     * 批量删除人群文件(含数据权限校验, 逻辑删除)
     * @param ctx 用户上下文
     * @param ids id数组
     */
    void delete(UserContext ctx, String[] ids) throws Exception;

    /**
     * 同步人群文件内容到redis(含数据权限校验)
     * @param ctx 用户上下文
     * @param id 主键ID
     */
    void refash2redis(UserContext ctx, String id) throws Exception;
}
