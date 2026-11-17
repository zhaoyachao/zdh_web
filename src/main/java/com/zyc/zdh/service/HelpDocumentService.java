package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.HelpDocumentInfo;

import java.util.List;

/**
 * 帮助文档业务服务
 * 负责帮助文档查询/新增/更新/删除(白名单接口, 无数据权限校验)
 */
public interface HelpDocumentService {

    /**
     * 根据关键字模糊查询帮助文档
     * @param context 关键字
     * @return
     */
    List<HelpDocumentInfo> selectByParams(String context) throws Exception;

    /**
     * 帮助文档明细
     * @param id 主键ID
     * @return
     */
    HelpDocumentInfo selectById(String id) throws Exception;

    /**
     * 帮助文档更新(保留原文档归属与创建时间)
     * @param helpDocumentInfo 帮助文档信息
     * @return
     */
    HelpDocumentInfo update(HelpDocumentInfo helpDocumentInfo) throws Exception;

    /**
     * 帮助文档新增
     * @param ctx 用户上下文
     * @param helpDocumentInfo 帮助文档信息
     * @return
     */
    int add(UserContext ctx, HelpDocumentInfo helpDocumentInfo) throws Exception;

    /**
     * 帮助文档删除(逻辑删除)
     * @param ids id数组
     * @return
     */
    int delete(String[] ids) throws Exception;
}
