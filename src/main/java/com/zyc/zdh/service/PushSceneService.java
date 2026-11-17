package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.PushSceneInfo;
import com.zyc.zdh.entity.ReturnInfo;

import java.util.List;

/**
 * 场景推送业务服务
 * 负责数据权限校验、场景列表/明细查询、场景新增/更新/删除
 * 用户账号及相关信息通过UserContext传入
 */
public interface PushSceneService {

    /**
     * 场景推送列表(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param context 关键字
     * @param product_code 产品code
     * @param scene_type 场景类型
     * @return
     */
    List<PushSceneInfo> selectByParams(UserContext ctx, String context, String product_code, String scene_type) throws Exception;

    /**
     * 场景推送分页列表(含数据权限过滤与动态权限)
     * @param ctx 用户上下文
     * @param context 关键字
     * @param product_code 产品code
     * @param scene_type 场景类型
     * @param limit 分页大小
     * @param offset 分页下标
     * @return
     */
    PageResult<List<PushSceneInfo>> selectByParamsByPage(UserContext ctx, String context, String product_code, String scene_type, int limit, int offset) throws Exception;

    /**
     * 场景推送明细(含数据权限校验)
     * @param ctx 用户上下文
     * @param id 主键ID
     * @return
     */
    PushSceneInfo selectById(UserContext ctx, String id) throws Exception;

    /**
     * 场景推送新增(含数据权限校验与场景编码查重)
     * 场景编码已存在时返回失败ReturnInfo
     * @param ctx 用户上下文
     * @param pushSceneInfo 场景信息
     * @return
     */
    ReturnInfo<PushSceneInfo> addScene(UserContext ctx, PushSceneInfo pushSceneInfo) throws Exception;

    /**
     * 场景推送更新(含数据权限校验与场景编码查重)
     * 场景编码已存在时返回失败ReturnInfo
     * @param ctx 用户上下文
     * @param pushSceneInfo 场景信息
     * @return
     */
    ReturnInfo<PushSceneInfo> updateScene(UserContext ctx, PushSceneInfo pushSceneInfo) throws Exception;

    /**
     * 场景推送删除(含数据权限校验, 逻辑删除)
     * @param ctx 用户上下文
     * @param ids id数组
     */
    void deleteScenes(UserContext ctx, String[] ids) throws Exception;
}
