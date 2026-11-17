package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.ZdhDownloadInfo;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 文件下载业务服务
 * 负责下载记录查询、删除、文件下载(本地或SFTP)与下载计数更新
 * 用户账号及相关信息通过UserContext传入
 */
public interface ZdhDownService {

    /**
     * 按文件名模糊查询当前用户的下载记录
     * @param ctx 用户上下文
     * @param file_name 文件名
     * @return
     */
    List<ZdhDownloadInfo> listDownloads(UserContext ctx, String file_name) throws Exception;

    /**
     * 批量删除下载记录
     * @param ctx 用户上下文
     * @param ids id数组
     */
    void deleteDownloads(UserContext ctx, String[] ids) throws Exception;

    /**
     * 下载文件(本地或nginx SFTP), 并累加下载次数
     * @param ctx 用户上下文
     * @param response 响应回话
     * @param id 下载任务ID
     */
    void downloadFile(UserContext ctx, HttpServletResponse response, String id) throws Exception;
}
