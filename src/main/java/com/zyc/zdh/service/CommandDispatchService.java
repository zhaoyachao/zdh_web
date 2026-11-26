package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.command.CommandEnvelope;

/**
 * 业务指令调度服务
 * 场景=业务指令时的后端调度: 意图路由 + 子Prompt抽取/执行(无框架、无FunctionCall)
 */
public interface CommandDispatchService {

    /**
     * 意图路由 + 槽位/子Prompt抽取
     * 返回标准结构, stage=CONFIRM且need_confirm=true时等待用户回复"确定"后调用executePlan
     * @param ctx 用户上下文
     * @param session_id 前端指令会话id(为空则生成)
     * @param question 用户输入
     * @return 标准输出结构
     */
    CommandEnvelope resolveIntent(UserContext ctx, String session_id, String question, String kb_id) throws Exception;

    /**
     * 执行已确认的指令计划: 顺序调度子Prompt, 每个子Prompt输出统一填充到标准结构
     * @param ctx 用户上下文
     * @param session_id 已完成意图识别的指令会话id
     * @return 标准输出结构, stage=DONE或FAILED
     */
    CommandEnvelope executePlan(UserContext ctx, String session_id) throws Exception;
}
