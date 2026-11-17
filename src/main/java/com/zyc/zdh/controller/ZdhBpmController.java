package com.zyc.zdh.controller;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.BpmDefinitionInfo;
import com.zyc.zdh.entity.BpmNodeConfigInfo;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.entity.User;
import com.zyc.zdh.service.ZdhBpmService;
import com.zyc.zdh.util.Const;
import com.zyc.zdh.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;
import java.util.Map;

/**
 * BPMN 流程设计器控制器
 * 负责会话信息构建与请求转发, 数据权限校验与业务逻辑下沉至ZdhBpmService
 */
@Controller
public class ZdhBpmController extends BaseController {

    @Autowired
    private ZdhBpmService zdhBpmService;

    /**
     * BPMN 设计器页面
     */
    @RequestMapping("/bpm_designer_index")
    public String bpm_designer_index() {
        return "bpm2/bpm_designer_index";
    }

    /**
     * 流程定义列表页面
     */
    @RequestMapping("/bpm_definition_index")
    public String bpm_definition_index() {
        return "bpm2/bpm_definition_index";
    }

    /**
     * 移动端表单设计页面
     */
    @RequestMapping("/bpm_mobile_design_index")
    public String bpm_mobile_design_index() {
        return "bpm2/bpm_mobile_design_index";
    }

    /**
     * 保存流程定义的移动端表单配置
     * @param id 流程定义ID
     * @param mobile_form_config 表单配置json数组
     */
    @RequestMapping(value = "/bpm_definition_mobile_form_save", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<String> bpm_definition_mobile_form_save(String id, String mobile_form_config) {
        try {
            return zdhBpmService.saveMobileForm(userContext(), id, mobile_form_config);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "保存失败", e);
        }
    }

    /**
     * 查询流程定义列表
     */
    @SentinelResource(value = "bpm_definition_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/bpm_definition_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<BpmDefinitionInfo>> bpm_definition_list(String name, String code, String category) {
        try {
            List<BpmDefinitionInfo> list = zdhBpmService.listDefinitions(userContext(), name, code, category);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", list);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 查询流程定义列表
     */
    @SentinelResource(value = "bpm_definition_list_by_page", blockHandler = "handleReturn")
    @RequestMapping(value = "/bpm_definition_list_by_page", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PageResult<List<BpmDefinitionInfo>>> bpm_definition_list_by_page(String product_code, String name, String code, String category, String show_expired, Integer limit, Integer offset) {
        try {
            PageResult<List<BpmDefinitionInfo>> pageResult = zdhBpmService.listDefinitionsByPage(userContext(), product_code, name, code, category, show_expired, limit, offset);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", pageResult);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }
    /**
     * 保存流程定义
     */
    @SentinelResource(value = "bpm_definition_save", blockHandler = "handleReturn")
    @RequestMapping(value = "/bpm_definition_save", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<String> bpm_definition_save(BpmDefinitionInfo bpmInfo) {
        try {
            return zdhBpmService.saveDefinition(userContext(), bpmInfo);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "保存失败", e);
        }
    }

    /**
     * 查询流程定义详情（含XML内容）
     */
    @SentinelResource(value = "bpm_definition_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/bpm_definition_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<BpmDefinitionInfo> bpm_definition_detail(String id) {
        try {
            BpmDefinitionInfo info = zdhBpmService.detail(userContext(), id);
            if (info == null) {
                return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "流程定义不存在", null);
            }
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", info);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 部署流程定义
     */
    @SentinelResource(value = "bpm_definition_deploy", blockHandler = "handleReturn")
    @RequestMapping(value = "/bpm_definition_deploy", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<String> bpm_definition_deploy(String id) {
        try {
            return zdhBpmService.deploy(userContext(), id);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "部署失败", e);
        }
    }

    /**
     * 停用流程定义
     */
    @SentinelResource(value = "bpm_definition_disable", blockHandler = "handleReturn")
    @RequestMapping(value = "/bpm_definition_disable", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<String> bpm_definition_disable(String id) {
        try {
            return zdhBpmService.disable(userContext(), id);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "停用失败", e);
        }
    }

    /**
     * 启用流程定义(将已停用的改为使用中)
     */
    @SentinelResource(value = "bpm_definition_enable", blockHandler = "handleReturn")
    @RequestMapping(value = "/bpm_definition_enable", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<String> bpm_definition_enable(String id) {
        try {
            return zdhBpmService.enable(userContext(), id);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "启用失败", e);
        }
    }

    /**
     * 删除流程定义（逻辑删除）
     */
    @SentinelResource(value = "bpm_definition_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/bpm_definition_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<String> bpm_definition_delete(String id) {
        try {
            return zdhBpmService.deleteDefinition(userContext(), id);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e);
        }
    }

    // ==================== 节点配置接口 ====================

    /**
     * 查询流程下所有节点配置
     */
    @SentinelResource(value = "bpm_node_config_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/bpm_node_config_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<BpmNodeConfigInfo>> bpm_node_config_list(String definition_id) {
        try {
            List<BpmNodeConfigInfo> list = zdhBpmService.listNodeConfigs(definition_id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", list);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 查询单个节点配置
     */
    @SentinelResource(value = "bpm_node_config_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/bpm_node_config_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<BpmNodeConfigInfo> bpm_node_config_detail(String definition_id, String node_id) {
        try {
            BpmNodeConfigInfo config = zdhBpmService.nodeConfigDetail(definition_id, node_id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", config);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 保存节点配置
     */
    @SentinelResource(value = "bpm_node_config_save", blockHandler = "handleReturn")
    @RequestMapping(value = "/bpm_node_config_save", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<String> bpm_node_config_save(BpmNodeConfigInfo nodeConfig) {
        try {
            return zdhBpmService.saveNodeConfig(userContext(), nodeConfig);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "保存失败", e);
        }
    }

    /**
     * 批量保存节点配置（保存整个流程时一次性提交所有节点配置）
     */
    @SentinelResource(value = "bpm_node_config_batch_save", blockHandler = "handleReturn")
    @RequestMapping(value = "/bpm_node_config_batch_save", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<String> bpm_node_config_batch_save(String definition_id, String node_configs) {
        try {
            return zdhBpmService.batchSaveNodeConfigs(userContext(), definition_id, node_configs);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "批量保存失败", e);
        }
    }

    /**
     * 审批流测试页面
     */
    @RequestMapping("/bpm_process_test_index")
    public String bpm_process_test_index() {
        return "bpm2/bpm_process_test_index";
    }

    /**
     * 测试创建审批流
     */
    @SentinelResource(value = "bpm_process_test_create", blockHandler = "handleReturn")
    @RequestMapping(value = "/bpm_process_test_create", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<String> bpm_process_test_create(String event_code, String product_code, String context, String event_id, String params) {
        try {
            return zdhBpmService.processTestCreate(userContext(), event_code, product_code, context, event_id, params);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "审批流创建失败: " + e.getMessage(), null);
        }
    }

    /**
     * 流程进度可视化页面
     */
    @RequestMapping("/bpm_process_progress_index")
    public String bpm_process_progress_index() {
        return "bpm2/bpm_process_progress_index";
    }

    /**
     * 查询流程进度数据(BPMN XML + 各节点状态)
     */
    @SentinelResource(value = "bpm_process_progress_data", blockHandler = "handleReturn")
    @RequestMapping(value = "/bpm_process_progress_data", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<Map<String, Object>> bpm_process_progress_data(String flow_id) {
        try {
            return zdhBpmService.processProgressData(flow_id);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败: " + e.getMessage(), null);
        }
    }
}
