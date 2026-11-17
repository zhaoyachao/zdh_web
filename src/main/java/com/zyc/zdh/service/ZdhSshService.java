package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.JarFileInfo;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.SshTaskInfo;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * SSH任务业务服务
 * 负责SSH任务的增删改查(含数据权限校验), jar文件上传/删除(sftp或本地), 上传文件明细查询
 * 用户账号及相关信息通过UserContext传入
 */
public interface ZdhSshService {

    /**
     * SSH任务列表(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param ssh_context 关键字
     * @param id 主键ID
     * @param product_code 产品code
     * @param dim_group 维度-归属组
     * @return
     */
    List<SshTaskInfo> listTasks(UserContext ctx, String ssh_context, String id, String product_code, String dim_group) throws Exception;

    /**
     * SSH任务列表分页(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param ssh_context 关键字
     * @param id 主键ID
     * @param product_code 产品code
     * @param dim_group 维度-归属组
     * @param limit 分页大小
     * @param offset 偏移量
     * @return
     */
    PageResult<List<SshTaskInfo>> listTasksByPage(UserContext ctx, String ssh_context, String id, String product_code, String dim_group,
                                                  Integer limit, Integer offset) throws Exception;

    /**
     * 批量删除SSH任务(含数据权限校验, 逻辑删除)
     * @param ctx 用户上下文
     * @param ids id数组
     * @return
     */
    int deleteTasks(UserContext ctx, String[] ids) throws Exception;

    /**
     * 新增SSH任务(含数据权限校验, 含更新日志写入与jar文件上传)
     * @param ctx 用户上下文
     * @param sshTaskInfo 任务信息
     * @param jar_files jar文件
     * @return
     */
    int addTask(UserContext ctx, SshTaskInfo sshTaskInfo, MultipartFile[] jar_files) throws Exception;

    /**
     * 更新SSH任务(含数据权限校验, 新旧数据双重校验, 含更新日志写入与jar文件上传)
     * @param ctx 用户上下文
     * @param sshTaskInfo 任务信息
     * @param jar_files jar文件
     * @return
     */
    int updateTask(UserContext ctx, SshTaskInfo sshTaskInfo, MultipartFile[] jar_files) throws Exception;

    /**
     * 删除SSH任务已上传文件(通过sftp或本地删除, 并删除文件记录)
     * @param ctx 用户上下文
     * @param ids 文件记录id数组
     */
    void deleteFiles(UserContext ctx, String[] ids) throws Exception;

    /**
     * SSH任务已上传文件明细(按当前用户与任务id查询)
     * @param ctx 用户上下文
     * @param id 任务id
     * @return
     */
    List<JarFileInfo> listFiles(UserContext ctx, String id) throws Exception;
}
