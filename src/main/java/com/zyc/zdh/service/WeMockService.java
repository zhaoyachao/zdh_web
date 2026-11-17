package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.entity.WeMockDataInfo;
import com.zyc.zdh.entity.WeMockTreeInfo;

import java.util.List;
import java.util.Map;

/**
 * mock数据业务服务
 * 负责数据权限校验、mock树节点增删改查与层级维护、mock数据配置增删改查、短链生成
 * 用户账号及相关信息通过UserContext传入
 */
public interface WeMockService {

    /**
     * 根据产品code获取mock树形节点列表(含数据权限校验, 按orderN排序)
     * @param ctx 用户上下文
     * @param product_code 产品code
     * @return
     */
    List<WeMockTreeInfo> selectTreeNodes(UserContext ctx, String product_code) throws Exception;

    /**
     * mock数据增加根节点(含数据权限校验)
     * 产品代码为空或当前产品下已存在根时返回失败信息
     * @param ctx 用户上下文
     * @param wmti mock树形信息
     * @return
     */
    ReturnInfo<Object> addRootNode(UserContext ctx, WeMockTreeInfo wmti) throws Exception;

    /**
     * 根据主键获取mock树节点信息(含数据权限校验)
     * @param ctx 用户上下文
     * @param id 主键ID
     * @return
     */
    WeMockTreeInfo selectNodeById(UserContext ctx, String id) throws Exception;

    /**
     * mock树节点更新(含数据权限校验)
     * 产品代码/父节点/主键为空时返回失败信息
     * @param ctx 用户上下文
     * @param wmti mock树形信息
     * @return
     */
    ReturnInfo<WeMockTreeInfo> updateNode(UserContext ctx, WeMockTreeInfo wmti) throws Exception;

    /**
     * mock树节点新增(含数据权限校验)
     * 产品代码/父节点为空时返回失败信息
     * @param ctx 用户上下文
     * @param wmti mock树形信息
     * @return
     */
    ReturnInfo<WeMockTreeInfo> addNode(UserContext ctx, WeMockTreeInfo wmti) throws Exception;

    /**
     * mock树节点删除(逻辑删除, 根节点不可删除, 含数据权限校验)
     * @param ctx 用户上下文
     * @param id 主键ID
     * @return
     */
    void deleteNode(UserContext ctx, String id) throws Exception;

    /**
     * 更新mock树节点父节点与层级, 并递归修改子节点层级(含数据权限校验)
     * @param ctx 用户上下文
     * @param id 资源ID
     * @param parent_id 资源父ID
     * @param level 资源层级
     * @return
     */
    void updateParent(UserContext ctx, String id, String parent_id, String level) throws Exception;

    /**
     * 分页查询mock数据明细(含数据权限校验与动态权限)
     * @param ctx 用户上下文
     * @param mock_tree_id 树形节点,部门ID
     * @param limit 分页大小
     * @param offset 起始下标
     * @param wemock_context 关键字
     * @return
     */
    PageResult<List<WeMockDataInfo>> selectDataByParams(UserContext ctx, String mock_tree_id, int limit, int offset, String wemock_context) throws Exception;

    /**
     * 根据主键查询mock数据明细(含数据权限校验), 并补全短链访问地址
     * @param ctx 用户上下文
     * @param id 主键
     * @return
     */
    WeMockDataInfo selectDataById(UserContext ctx, String id) throws Exception;

    /**
     * 新增mock数据配置(含数据权限校验)
     * @param ctx 用户上下文
     * @param weMockDataInfo mock数据信息
     * @return
     */
    WeMockDataInfo addData(UserContext ctx, WeMockDataInfo weMockDataInfo) throws Exception;

    /**
     * 更新mock数据配置(含数据权限校验)
     * @param ctx 用户上下文
     * @param weMockDataInfo mock数据信息
     * @return
     */
    WeMockDataInfo updateData(UserContext ctx, WeMockDataInfo weMockDataInfo) throws Exception;

    /**
     * 批量删除mock数据配置(逻辑删除, 含数据权限校验)
     * @param ctx 用户上下文
     * @param ids 主键集合
     * @return
     */
    void deleteData(UserContext ctx, String[] ids) throws Exception;

    /**
     * 短链生成
     * @param param 参数，可以是URL链接或文本内容
     * @param content 内容参数，当param不是URL时使用此参数
     * @param use_cache 是否使用缓存
     * @return
     */
    Map<String, Object> shortUrlGenerator(String param, String content, String use_cache) throws Exception;
}
