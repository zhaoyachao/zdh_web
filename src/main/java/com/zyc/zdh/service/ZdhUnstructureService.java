package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.EtlTaskUnstructureInfo;
import com.zyc.zdh.entity.EtlTaskUnstructureLogInfo;
import com.zyc.zdh.entity.JarFileInfo;
import com.zyc.zdh.entity.PageResult;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 非结构化任务业务服务
 * 负责非结构化任务的增删改查(含数据权限校验), 手动上传文件分发(sftp/ftp/hdfs)与etl执行, 上传文件与日志管理
 * 用户账号及相关信息通过UserContext传入
 */
public interface ZdhUnstructureService {

    /**
     * 非结构化任务列表(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param unstructure_context 关键字
     * @param id id
     * @param product_code 产品code
     * @param dim_group 维度-归属组
     * @return
     */
    List<EtlTaskUnstructureInfo> listTasks(UserContext ctx, String unstructure_context, String id, String product_code, String dim_group) throws Exception;

    /**
     * 非结构化任务列表分页(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param unstructure_context 关键字
     * @param id id
     * @param product_code 产品code
     * @param dim_group 维度-归属组
     * @param limit 分页大小
     * @param offset 偏移量
     * @return
     */
    PageResult<List<EtlTaskUnstructureInfo>> listTasksByPage(UserContext ctx, String unstructure_context, String id, String product_code, String dim_group,
                                                             Integer limit, Integer offset) throws Exception;

    /**
     * 批量删除非结构化任务(含数据权限校验, 逻辑删除)
     * @param ctx 用户上下文
     * @param ids id数组
     * @return
     */
    int deleteTasks(UserContext ctx, String[] ids) throws Exception;

    /**
     * 新增非结构化任务(含数据权限校验, 含更新日志写入)
     * @param ctx 用户上下文
     * @param etlTaskUnstructureInfo 任务信息
     * @return
     */
    int addTask(UserContext ctx, EtlTaskUnstructureInfo etlTaskUnstructureInfo) throws Exception;

    /**
     * 更新非结构化任务(含数据权限校验, 新旧数据双重校验, 含更新日志写入)
     * @param ctx 用户上下文
     * @param etlTaskUnstructureInfo 任务信息
     * @return
     */
    int updateTask(UserContext ctx, EtlTaskUnstructureInfo etlTaskUnstructureInfo) throws Exception;

    /**
     * 手动上传文件-生成源信息
     * 上传文件写入输出源(sftp/ftp/hdfs), 解析etl模板并入库执行, 写入任务日志
     * @param ctx 用户上下文
     * @param etlTaskUnstructureInfo 任务信息(仅取id)
     * @param files 上传文件
     * @return CUD执行失败消息, null表示成功
     */
    String uploadTask(UserContext ctx, EtlTaskUnstructureInfo etlTaskUnstructureInfo, MultipartFile[] files) throws Exception;

    /**
     * 删除非结构化任务已上传文件(通过sftp或本地删除, 并删除文件记录)
     * @param ctx 用户上下文
     * @param ids 文件记录id数组
     */
    void deleteFiles(UserContext ctx, String[] ids) throws Exception;

    /**
     * 非结构化任务已上传文件明细(按当前用户与任务id查询)
     * @param ctx 用户上下文
     * @param id 任务id
     * @return
     */
    List<JarFileInfo> listFiles(UserContext ctx, String id) throws Exception;

    /**
     * 非结构化任务日志列表(按当前用户查询)
     * @param ctx 用户上下文
     * @param id 日志id
     * @param unstructure_id 任务id
     * @return
     */
    List<EtlTaskUnstructureLogInfo> listLogs(UserContext ctx, String id, String unstructure_id) throws Exception;

    /**
     * 批量删除非结构化任务日志(含数据权限校验, 逻辑删除)
     * @param ctx 用户上下文
     * @param ids id数组
     * @return
     */
    int deleteLogs(UserContext ctx, String[] ids) throws Exception;
}
