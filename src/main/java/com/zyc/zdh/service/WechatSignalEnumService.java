package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.WechatSignalEnum;

import java.util.List;

/**
 * 信令枚举管理业务服务
 * 负责数据权限校验、信令枚举分页查询/新增/更新/删除
 * 用户账号及相关信息通过UserContext传入
 */
public interface WechatSignalEnumService {

    /**
     * 信令枚举分页列表(含服务号数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param context 关键字
     * @param product_code 产品code
     * @param wechat_channel 服务号
     * @param limit 分页大小
     * @param offset 分页下标
     * @return
     */
    PageResult<List<WechatSignalEnum>> selectByParamsByPage(UserContext ctx, String context, String product_code, String wechat_channel, int limit, int offset) throws Exception;

    /**
     * 信令枚举明细(含产品权限校验)
     * @param ctx 用户上下文
     * @param id 主键ID
     * @return
     */
    WechatSignalEnum selectById(UserContext ctx, String id) throws Exception;

    /**
     * 信令枚举新增(含产品权限校验)
     * @param ctx 用户上下文
     * @param wechatSignalEnum 新增信息
     * @return
     */
    WechatSignalEnum add(UserContext ctx, WechatSignalEnum wechatSignalEnum) throws Exception;

    /**
     * 信令枚举更新(含新旧数据产品权限校验)
     * @param ctx 用户上下文
     * @param wechatSignalEnum 更新信息
     * @return
     */
    WechatSignalEnum update(UserContext ctx, WechatSignalEnum wechatSignalEnum) throws Exception;

    /**
     * 信令枚举删除(按产品逐个校验删除权限, 逻辑删除)
     * @param ctx 用户上下文
     * @param ids id数组
     * @return
     */
    void delete(UserContext ctx, String[] ids) throws Exception;
}
