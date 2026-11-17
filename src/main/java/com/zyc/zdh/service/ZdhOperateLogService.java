package com.zyc.zdh.service;

import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.UserOperateLogInfo;

import java.util.List;

/**
 * 操作日志业务服务
 * 负责按条件分页查询用户操作日志
 */
public interface ZdhOperateLogService {

    /**
     * 按条件分页查询操作日志
     * @param log_context 关键字(匹配用户名/操作输入/操作输出/操作内容/操作URL)
     * @param owner 用户名关键字
     * @param operate_url 操作URL关键字
     * @param start_time 创建时间范围-开始
     * @param end_time 创建时间范围-结束
     * @param limit 分页大小
     * @param offset 偏移量
     * @return
     */
    PageResult<List<UserOperateLogInfo>> listByParams(String log_context, String owner, String operate_url,
                                                      String start_time, String end_time, int limit, int offset) throws Exception;
}
