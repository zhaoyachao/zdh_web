package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.BpmDefinitionInfo;
import com.zyc.zdh.entity.BpmNodeConfigInfo;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.ReturnInfo;

import java.util.List;
import java.util.Map;

/**
 * BPMN 流程设计业务服务
 * 负责流程定义的新增/更新(含已部署流程版本升级)、部署/停用/启用/删除、移动端表单配置、
 * 节点配置维护与审批流进度数据构建, 数据权限校验下沉至本服务
 * 用户账号及相关信息通过UserContext传入
 */
public interface ZdhBpmService {

    /**
     * 保存流程定义的移动端表单配置(含产品编辑权限校验)
     * @param ctx 用户上下文
     * @param id 流程定义ID
     * @param mobile_form_config 表单配置json数组
     * @return 保存结果
     */
    ReturnInfo<String> saveMobileForm(UserContext ctx, String id, String mobile_form_config) throws Exception;

    /**
     * 查询流程定义列表(按归属产品过滤数据权限并生成动态权限)
     * @param ctx 用户上下文
     * @param name 名称关键字
     * @param code 流程编码
     * @param category 分类
     * @return 流程定义列表
     */
    List<BpmDefinitionInfo> listDefinitions(UserContext ctx, String name, String code, String category) throws Exception;

    /**
     * 分页查询流程定义列表(按归属产品过滤数据权限并生成动态权限)
     * @param ctx 用户上下文
     * @param product_code 产品code
     * @param name 名称关键字
     * @param code 流程编码
     * @param category 分类
     * @param show_expired 是否显示已过期版本
     * @param limit 分页大小
     * @param offset 偏移量
     * @return 分页结果
     */
    PageResult<List<BpmDefinitionInfo>> listDefinitionsByPage(UserContext ctx, String product_code, String name,
                                                              String code, String category, String show_expired,
                                                              Integer limit, Integer offset) throws Exception;

    /**
     * 保存流程定义
     * 已部署流程不覆盖,新建草稿版本并复制节点配置; 新增时校验code重复
     * @param ctx 用户上下文
     * @param bpmInfo 流程定义信息
     * @return 保存结果
     */
    ReturnInfo<String> saveDefinition(UserContext ctx, BpmDefinitionInfo bpmInfo) throws Exception;

    /**
     * 查询流程定义详情(含XML内容,含产品查询权限校验)
     * @param ctx 用户上下文
     * @param id 主键ID
     * @return 流程定义信息,不存在时返回null
     */
    BpmDefinitionInfo detail(UserContext ctx, String id) throws Exception;

    /**
     * 部署流程定义(含产品编辑权限校验)
     * 同code已部署流程置为已过期,编译BPMN为审批流配置
     * @param ctx 用户上下文
     * @param id 主键ID
     * @return 部署结果
     */
    ReturnInfo<String> deploy(UserContext ctx, String id) throws Exception;

    /**
     * 停用流程定义
     * @param ctx 用户上下文
     * @param id 主键ID
     * @return 停用结果
     */
    ReturnInfo<String> disable(UserContext ctx, String id) throws Exception;

    /**
     * 启用流程定义(将已停用/已过期改为使用中,同code使用中版本置为已过期)
     * @param ctx 用户上下文
     * @param id 主键ID
     * @return 启用结果
     */
    ReturnInfo<String> enable(UserContext ctx, String id) throws Exception;

    /**
     * 删除流程定义(逻辑删除,含产品编辑权限校验)
     * @param ctx 用户上下文
     * @param id 主键ID
     * @return 删除结果
     */
    ReturnInfo<String> deleteDefinition(UserContext ctx, String id) throws Exception;

    /**
     * 查询流程下所有节点配置
     * @param definition_id 流程定义ID
     * @return 节点配置列表
     */
    List<BpmNodeConfigInfo> listNodeConfigs(String definition_id) throws Exception;

    /**
     * 查询单个节点配置
     * @param definition_id 流程定义ID
     * @param node_id 节点ID
     * @return 节点配置,不存在时返回null
     */
    BpmNodeConfigInfo nodeConfigDetail(String definition_id, String node_id) throws Exception;

    /**
     * 保存节点配置(存在同definition_id+node_id配置时更新,否则新增)
     * @param ctx 用户上下文
     * @param nodeConfig 节点配置
     * @return 保存结果
     */
    ReturnInfo<String> saveNodeConfig(UserContext ctx, BpmNodeConfigInfo nodeConfig) throws Exception;

    /**
     * 批量保存节点配置(保存整个流程时一次性提交所有节点配置)
     * @param ctx 用户上下文
     * @param definition_id 流程定义ID
     * @param node_configs 节点配置json数组
     * @return 保存结果
     */
    ReturnInfo<String> batchSaveNodeConfigs(UserContext ctx, String definition_id, String node_configs) throws Exception;

    /**
     * 测试创建审批流(根据event_code+product_code查找已部署流程定义并创建流程实例)
     * @param ctx 用户上下文
     * @param event_code 事件编码
     * @param product_code 产品code
     * @param context 流程上下文
     * @param event_id 事件ID
     * @param params 流程变量json
     * @return 创建结果
     */
    ReturnInfo<String> processTestCreate(UserContext ctx, String event_code, String product_code,
                                         String context, String event_id, String params) throws Exception;

    /**
     * 查询流程进度数据(BPMN XML + 各节点状态)
     * @param flow_id 流程实例ID
     * @return 进度数据
     */
    ReturnInfo<Map<String, Object>> processProgressData(String flow_id) throws Exception;
}
