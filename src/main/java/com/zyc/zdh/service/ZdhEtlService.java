package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.EtlTaskInfo;
import com.zyc.zdh.entity.PageResult;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 单源ETL任务业务服务
 * 负责数据权限校验、任务新增/更新(含外部上传文件路径补全与更新日志)、外部文件上传、数据源表与schema查询
 * 用户账号及相关信息通过UserContext传入
 */
public interface ZdhEtlService {

    /**
     * 根据id查询单源ETL任务(含数据权限校验)
     * @param ctx 用户上下文
     * @param id 主键ID
     * @return
     */
    EtlTaskInfo selectById(UserContext ctx, String id) throws Exception;

    /**
     * 根据条件模糊查询单源ETL任务信息(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param etl_context 关键字
     * @param file_name 数据源关键字
     * @param product_code 产品编码
     * @param dim_group 维度组
     * @return
     */
    List<EtlTaskInfo> selectByParams(UserContext ctx, String etl_context, String file_name,
                                     String product_code, String dim_group) throws Exception;

    /**
     * 根据条件模糊分页查询单源ETL任务信息(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param etl_context 关键字
     * @param file_name 数据源关键字
     * @param product_code 产品编码
     * @param dim_group 维度组
     * @param limit 分页大小
     * @param offset 偏移量
     * @return
     */
    PageResult<List<EtlTaskInfo>> selectByParamsByPage(UserContext ctx, String etl_context, String file_name,
                                                       String product_code, String dim_group,
                                                       Integer limit, Integer offset) throws Exception;

    /**
     * 批量删除单源ETL任务(含数据权限校验, 逻辑删除)
     * @param ctx 用户上下文
     * @param ids id数组
     * @return
     */
    int deleteTasks(UserContext ctx, String[] ids) throws Exception;

    /**
     * 新增单源ETL任务(含数据权限校验)
     * 输入数据源类型是外部上传时补充文件服务器路径, 含更新日志写入
     * @param ctx 用户上下文
     * @param etlTaskInfo 任务信息
     * @return
     */
    int addTask(UserContext ctx, EtlTaskInfo etlTaskInfo) throws Exception;

    /**
     * 更新单源ETL任务(含数据权限校验)
     * 输入数据源类型是外部上传时补充文件服务器路径, 含更新日志写入
     * @param ctx 用户上下文
     * @param etlTaskInfo 任务信息
     * @return
     */
    int updateTask(UserContext ctx, EtlTaskInfo etlTaskInfo) throws Exception;

    /**
     * 输入数据源是外部上传时, 上传文件到文件服务器(本地或nginx SFTP)
     * @param ctx 用户上下文
     * @param up_file 上传文件
     */
    void uploadExternalFile(UserContext ctx, MultipartFile up_file) throws Exception;

    /**
     * 根据数据源id获取数据源下所有的表名
     * @param dataSourceId 数据源id
     * @return
     */
    List<String> listTables(String dataSourceId);

    /**
     * 根据数据源id, 表名获取表的schema
     * @param dataSourceId 数据源id
     * @param table_name 表名
     * @return
     */
    List<String> listSchema(String dataSourceId, String table_name);
}
