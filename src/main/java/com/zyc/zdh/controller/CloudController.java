package com.zyc.zdh.controller;


import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.entity.ConversationInfo;
import com.zyc.zdh.entity.ConversationMessageInfo;
import com.zyc.zdh.entity.KnowledgeBaseInfo;
import com.zyc.zdh.entity.KnowledgeFileInfo;
import com.zyc.zdh.entity.RagResponse;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.entity.command.CommandEnvelope;
import com.zyc.zdh.service.CloudConsoleService;
import com.zyc.zdh.service.CommandDispatchService;
import com.zyc.zdh.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * 云控制台服务
 * 含云问答与知识库管理
 * 负责会话信息构建与请求转发, 业务逻辑下沉至CloudConsoleService
 */
@Controller
public class CloudController extends BaseController {

    @Autowired
    private CloudConsoleService cloudConsoleService;
    @Autowired
    private CommandDispatchService commandDispatchService;

    /**
     * 项目信息列表首页
     * @return
     */
    @RequestMapping(value = "/cloud_console", method = RequestMethod.GET)
    public String cloud_console() {

        return "cloud_console";
    }

    /**
     * 云问答
     * @param question 问题
     * @param kb_id 关联知识库id(可选, 选中后基于该知识库检索)
     * @return
     */
    @SentinelResource(value = "cloud_question", blockHandler = "handleReturn")
    @RequestMapping(value = "/cloud_question", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<RagResponse.RagData> cloud_question(String question, String kb_id) {
        try{
            return ReturnInfo.buildSuccess(cloudConsoleService.question(userContext(), question, kb_id));
        }catch(Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("服务异常,重试或者联系管理员", e);
        }
    }

    /**
     * 业务指令: 意图路由 + 子Prompt抽取
     * 场景=业务指令时调用, 返回标准结构, need_confirm=true时等待用户回复"确定"
     * @param session_id 指令会话id(可选, 为空则生成)
     * @param question 用户输入
     * @return
     */
    @SentinelResource(value = "cloud_command_intent", blockHandler = "handleReturn")
    @RequestMapping(value = "/cloud_command_intent", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<CommandEnvelope> cloud_command_intent(String session_id, String question) {
        try{
            return ReturnInfo.buildSuccess(commandDispatchService.resolveIntent(userContext(), session_id, question));
        }catch(Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("服务异常,重试或者联系管理员", e);
        }
    }

    /**
     * 业务指令: 执行已确认的指令计划(顺序调度子Prompt)
     * @param session_id 已完成意图识别的指令会话id
     * @return
     */
    @SentinelResource(value = "cloud_command_execute", blockHandler = "handleReturn")
    @RequestMapping(value = "/cloud_command_execute", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<CommandEnvelope> cloud_command_execute(String session_id) {
        try{
            return ReturnInfo.buildSuccess(commandDispatchService.executePlan(userContext(), session_id));
        }catch(Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("服务异常,重试或者联系管理员", e);
        }
    }

    /**
     * 新建知识库
     * @param kb_name 知识库名称
     * @param description 描述
     * @return
     */
    @SentinelResource(value = "kb_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/kb_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<String> kb_add(String kb_name, String description) {
        try {
            return cloudConsoleService.addKb(userContext(), kb_name, description);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError(e);
        }
    }

    /**
     * 知识库列表(当前用户)
     * @return
     */
    @SentinelResource(value = "kb_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/kb_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<KnowledgeBaseInfo>> kb_list() {
        try {
            return cloudConsoleService.listKb(userContext());
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError(e);
        }
    }

    /**
     * 删除知识库(软删除, 其下文件绑定关系一并软删)
     * @param id 知识库id
     * @return
     */
    @SentinelResource(value = "kb_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/kb_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<String> kb_delete(String id) {
        try {
            return cloudConsoleService.deleteKb(userContext(), id);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError(e);
        }
    }

    /**
     * 上传文件后绑定到知识库(文件本体走通用上传接口/file/upload存储, 此处记录绑定关系)
     * @param kb_id 知识库id
     * @param file_name 文件名
     * @param file_token 通用文件存储令牌
     * @param file_size 文件大小(字节)
     * @param content_type 文件MIME类型
     * @return
     */
    @SentinelResource(value = "kb_file_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/kb_file_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<String> kb_file_add(String kb_id, String file_name, String file_token,
                                          Long file_size, String content_type) {
        try {
            return cloudConsoleService.addKbFile(userContext(), kb_id, file_name, file_token, file_size, content_type);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError(e);
        }
    }

    /**
     * 知识库文件列表(含同步状态)
     * @param kb_id 知识库id
     * @return
     */
    @SentinelResource(value = "kb_file_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/kb_file_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<KnowledgeFileInfo>> kb_file_list(String kb_id) {
        try {
            return cloudConsoleService.listKbFile(userContext(), kb_id);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError(e);
        }
    }

    /**
     * 从知识库删除文件(软删除绑定关系, 不动通用文件存储)
     * @param id 文件记录id
     * @return
     */
    @SentinelResource(value = "kb_file_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/kb_file_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<String> kb_file_delete(String id) {
        try {
            return cloudConsoleService.deleteKbFile(userContext(), id);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError(e);
        }
    }

    /**
     * 同步文件到知识库(调用pushx中台上传)
     * @param id 文件记录id
     * @return
     */
    @SentinelResource(value = "kb_file_sync", blockHandler = "handleReturn")
    @RequestMapping(value = "/kb_file_sync", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<String> kb_file_sync(String id) {
        try {
            return cloudConsoleService.syncKbFile(userContext(), id);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError(e);
        }
    }

    /**
     * 新建对话
     * @param title 对话标题(前端取首条用户问题前缀)
     * @return
     */
    @SentinelResource(value = "conv_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/conv_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<String> conv_add(String title) {
        try {
            return cloudConsoleService.addConversation(userContext(), title);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError(e);
        }
    }

    /**
     * 对话列表(当前用户)
     * @return
     */
    @SentinelResource(value = "conv_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/conv_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<ConversationInfo>> conv_list() {
        try {
            return cloudConsoleService.listConversations(userContext());
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError(e);
        }
    }

    /**
     * 删除对话(软删除, 其下消息一并软删)
     * @param id 对话id
     * @return
     */
    @SentinelResource(value = "conv_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/conv_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<String> conv_delete(String id) {
        try {
            return cloudConsoleService.deleteConversation(userContext(), id);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError(e);
        }
    }

    /**
     * 清空对话消息(保留对话本身, 消息软删除)
     * @param id 对话id
     * @return
     */
    @SentinelResource(value = "conv_clear", blockHandler = "handleReturn")
    @RequestMapping(value = "/conv_clear", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<String> conv_clear(String id) {
        try {
            return cloudConsoleService.clearConversation(userContext(), id);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError(e);
        }
    }

    /**
     * 追加对话消息
     * @param conv_id 对话id
     * @param role 消息角色(user/assistant)
     * @param content 消息内容
     * @return
     */
    @SentinelResource(value = "conv_msg_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/conv_msg_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<String> conv_msg_add(String conv_id, String role, String content) {
        try {
            return cloudConsoleService.addConversationMessage(userContext(), conv_id, role, content);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError(e);
        }
    }

    /**
     * 对话消息列表(按时间正序)
     * @param conv_id 对话id
     * @return
     */
    @SentinelResource(value = "conv_msg_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/conv_msg_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<ConversationMessageInfo>> conv_msg_list(String conv_id) {
        try {
            return cloudConsoleService.listConversationMessages(userContext(), conv_id);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError(e);
        }
    }
}
