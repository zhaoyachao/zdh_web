package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.ConversationInfo;
import com.zyc.zdh.entity.ConversationMessageInfo;
import com.zyc.zdh.entity.KnowledgeBaseInfo;
import com.zyc.zdh.entity.KnowledgeFileInfo;
import com.zyc.zdh.entity.RagResponse;
import com.zyc.zdh.entity.ReturnInfo;

import java.util.List;

/**
 * 云控制台业务服务
 * 负责云问答(RAG检索)、知识库管理、知识库文件绑定与同步(pushx中台)、对话会话管理
 * 用户账号及相关信息通过UserContext传入
 */
public interface CloudConsoleService {

    /**
     * 云问答, 基于RAG服务检索问答
     * 选中知识库时以该知识库id作为检索集合, 知识库不存在或非当前用户所有时回退默认集合
     * @param ctx 用户上下文
     * @param question 问题
     * @param kb_id 关联知识库id(可选)
     * @return
     */
    RagResponse.RagData question(UserContext ctx, String question, String kb_id) throws Exception;

    /**
     * 新建知识库(当前用户名下)
     * @param ctx 用户上下文
     * @param kb_name 知识库名称
     * @param description 描述
     * @return
     */
    ReturnInfo<String> addKb(UserContext ctx, String kb_name, String description) throws Exception;

    /**
     * 知识库列表(当前用户)
     * @param ctx 用户上下文
     * @return
     */
    ReturnInfo<List<KnowledgeBaseInfo>> listKb(UserContext ctx) throws Exception;

    /**
     * 删除知识库(软删除, 其下文件绑定关系一并软删)
     * @param ctx 用户上下文
     * @param id 知识库id
     * @return
     */
    ReturnInfo<String> deleteKb(UserContext ctx, String id) throws Exception;

    /**
     * 上传文件后绑定到知识库(文件本体走通用上传接口/file/upload存储, 此处记录绑定关系)
     * @param ctx 用户上下文
     * @param kb_id 知识库id
     * @param file_name 文件名
     * @param file_token 通用文件存储令牌
     * @param file_size 文件大小(字节)
     * @param content_type 文件MIME类型
     * @return
     */
    ReturnInfo<String> addKbFile(UserContext ctx, String kb_id, String file_name, String file_token,
                                 Long file_size, String content_type) throws Exception;

    /**
     * 知识库文件列表(含同步状态)
     * @param ctx 用户上下文
     * @param kb_id 知识库id
     * @return
     */
    ReturnInfo<List<KnowledgeFileInfo>> listKbFile(UserContext ctx, String kb_id) throws Exception;

    /**
     * 从知识库删除文件(软删除绑定关系, 不动通用文件存储, 并调用pushx中台删除)
     * @param ctx 用户上下文
     * @param id 文件记录id
     * @return
     */
    ReturnInfo<String> deleteKbFile(UserContext ctx, String id) throws Exception;

    /**
     * 同步文件到知识库(从通用文件存储取访问URL, 调用pushx中台上传并回写同步状态)
     * @param ctx 用户上下文
     * @param id 文件记录id
     * @return
     */
    ReturnInfo<String> syncKbFile(UserContext ctx, String id) throws Exception;

    /**
     * 新建对话
     * @param ctx 用户上下文
     * @param title 对话标题(前端取首条用户问题前缀)
     * @return
     */
    ReturnInfo<String> addConversation(UserContext ctx, String title) throws Exception;

    /**
     * 对话列表(当前用户)
     * @param ctx 用户上下文
     * @return
     */
    ReturnInfo<List<ConversationInfo>> listConversations(UserContext ctx) throws Exception;

    /**
     * 删除对话(软删除, 其下消息一并软删)
     * @param ctx 用户上下文
     * @param id 对话id
     * @return
     */
    ReturnInfo<String> deleteConversation(UserContext ctx, String id) throws Exception;

    /**
     * 清空对话消息(保留对话本身, 消息软删除)
     * @param ctx 用户上下文
     * @param id 对话id
     * @return
     */
    ReturnInfo<String> clearConversation(UserContext ctx, String id) throws Exception;

    /**
     * 追加对话消息(校验对话归属与消息角色, 并刷新对话更新时间)
     * @param ctx 用户上下文
     * @param conv_id 对话id
     * @param role 消息角色(user/assistant)
     * @param content 消息内容
     * @return
     */
    ReturnInfo<String> addConversationMessage(UserContext ctx, String conv_id, String role, String content) throws Exception;

    /**
     * 对话消息列表(按时间正序)
     * @param ctx 用户上下文
     * @param conv_id 对话id
     * @return
     */
    ReturnInfo<List<ConversationMessageInfo>> listConversationMessages(UserContext ctx, String conv_id) throws Exception;
}
