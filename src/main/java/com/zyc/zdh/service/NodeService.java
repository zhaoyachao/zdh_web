package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.ServerTaskInfo;
import com.zyc.zdh.entity.ServerTaskInstance;
import com.zyc.zdh.entity.ZdhHaInfo;

import java.util.List;

/**
 * 升级扩容server业务服务
 * 负责server构建模板与部署实例的查询、上下线管理、一键部署、部署记录维护
 */
public interface NodeService {

    /**
     * server构建列表查询
     * @param id id,非必填
     * @param context 关键字
     * @return
     */
    List<ServerTaskInfo> serverList(String id, String context);

    /**
     * server服务列表查询
     * @param online 0下线/1在线
     * @param context 关键字
     * @return
     */
    List<ZdhHaInfo> onlineList(String online, String context);

    /**
     * server服务更新上下线
     * @param id 主键ID
     * @param online 0:逻辑下线,1:逻辑上线,2:物理下线
     */
    void onlineUpdate(String id, String online) throws Exception;

    /**
     * server新增
     * @param ctx 用户上下文
     * @param serverTaskInfo
     */
    void add(UserContext ctx, ServerTaskInfo serverTaskInfo) throws Exception;

    /**
     * server模板更新
     * @param ctx 用户上下文
     * @param serverTaskInfo
     */
    void update(UserContext ctx, ServerTaskInfo serverTaskInfo) throws Exception;

    /**
     * server一键部署
     * 生成部署实例并异步执行构建任务
     * @param id 模板ID
     * @param build_branch 构建分支,非必填
     * @return 生成的部署实例
     */
    ServerTaskInstance setup(String id, String build_branch) throws Exception;

    /**
     * 获取server部署记录
     * @param templete_id 模板ID
     * @return
     */
    List<ServerTaskInstance> buildLog(String templete_id);

    /**
     * 批量删除server部署记录
     * @param ids id数组
     */
    void deleteLogs(String[] ids) throws Exception;
}
