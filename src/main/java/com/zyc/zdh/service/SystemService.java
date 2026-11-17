package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.EveryDayNotice;
import com.zyc.zdh.entity.NoticeInfo;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.ZdhNginx;

import java.util.List;
import java.util.Map;

/**
 * 系统业务服务(通知/文件服务器/每日登录通知部分)
 * 负责文件服务器信息维护、系统通知查询/删除/已读标记、每日登录通知维护
 * 用户账号及相关信息通过UserContext传入
 */
public interface SystemService {

    /**
     * 获取当前用户的文件服务器信息
     * @param ctx 用户上下文
     * @return
     */
    ZdhNginx getFileManager(UserContext ctx) throws Exception;

    /**
     * 更新当前用户的文件服务器信息(不存在时新增)
     * @param ctx 用户上下文
     * @param zdhNginx 文件服务器信息
     */
    void updateFileManager(UserContext ctx, ZdhNginx zdhNginx) throws Exception;

    /**
     * 查询当前用户未读系统通知(最多返回前10条)
     * @param ctx 用户上下文
     * @return
     */
    Map<String, Object> listNotice(UserContext ctx) throws Exception;

    /**
     * 查询通知信息明细, 未读通知自动标记为已读
     * @param id 主键ID
     * @return
     */
    NoticeInfo noticeMessage(String id) throws Exception;

    /**
     * 分页查询通知信息列表(超级管理员可见所有, 其他用户仅可见自己的)
     * @param ctx 用户上下文
     * @param message 关键字
     * @param limit 分页大小
     * @param offset 分页开始下标
     * @return
     */
    PageResult<List<NoticeInfo>> selectNoticeByPage(UserContext ctx, String message, int limit, int offset) throws Exception;

    /**
     * 批量删除通知信息
     * @param ids id数组
     */
    void deleteNotices(String[] ids) throws Exception;

    /**
     * 通知信息标记已读
     * @param ids id数组
     */
    void updateNoticeSee(String[] ids) throws Exception;

    /**
     * 查询产品每日登录通知
     * @param ctx 用户上下文
     * @param product_code 产品code(为空时取用户当前产品code)
     * @return 无通知时返回null
     */
    EveryDayNotice getEveryDayNotice(UserContext ctx, String product_code) throws Exception;

    /**
     * 更新产品每日登录通知(先逻辑删除旧通知再新增)
     * @param ctx 用户上下文
     * @param product_code 产品code
     * @param msg 通知内容
     * @param show_type 1弹框,2文字,3不展示
     */
    void updateEveryDayNotice(UserContext ctx, String product_code, String msg, String show_type) throws Exception;
}
