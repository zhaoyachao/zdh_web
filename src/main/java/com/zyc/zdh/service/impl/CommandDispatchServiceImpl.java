package com.zyc.zdh.service.impl;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.PromptTemplateMapper;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.PromptTemplateInfo;
import com.zyc.zdh.entity.command.CommandEnvelope;
import com.zyc.zdh.entity.command.CommandEnvelope.Intent;
import com.zyc.zdh.entity.command.CommandEnvelope.SubPrompt;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.pushx.PushxAiService;
import com.zyc.zdh.service.BaseService;
import com.zyc.zdh.service.CommandDispatchService;
import com.zyc.zdh.service.ZdhEtlService;
import com.zyc.zdh.util.Const;
import com.zyc.zdh.util.JsonUtil;
import com.zyc.zdh.util.LogUtil;
import com.zyc.zdh.util.SpringContext;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.DefaultParameterNameDiscoverer;
import org.springframework.core.ParameterNameDiscoverer;
import org.springframework.stereotype.Service;
import tk.mybatis.mapper.entity.Example;

import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 业务指令调度服务实现
 * 无框架、无FunctionCall: 意图路由由prompt_template_info(scene=intent_route)的识别提示词驱动,
 * 识别出意图码后加载意图提示词(prompt_code=意图码)预分析出槽位, 用户回复"确定"后顺序调度子Prompt执行
 * AI调用统一走pushxAiService, 每个Prompt输出统一填充到标准结构 CommandEnvelope
 */
@Service
public class CommandDispatchServiceImpl extends BaseService implements CommandDispatchService {

    /** 指令会话过期时间(毫秒) */
    private static final long SESSION_TTL_MS = 30 * 60 * 1000L;

    /** 单个子Prompt上下文携带的最大前序输出长度 */
    private static final int PREV_CONTEXT_MAX = 800;

    /**
     * 内置默认意图识别提示词(prompt_template_info未配置scene=intent_route时兜底)
     * 占位符: {{intent}}=预定义意图清单, {{input}}=用户输入
     */
    private static final String DEFAULT_INTENT_ROUTE_PROMPT =
            "# 角色：意图识别服务\n"
                    + "根据用户输入文本识别意图，输出严格JSON，无多余内容。\n"
                    + "字段：\n"
                    + "- intentCode：意图编码，字符串；无法匹配则为 UNKNOWN\n"
                    + "- confidence：置信度，0~1小数（可选，方便你做阈值过滤）\n"
                    + "约束：\n"
                    + "1. 只输出json，不要其他文字；\n"
                    + "2. 只选一个最匹配意图；\n"
                    + "预定义意图清单：\n{{intent}}\n\n"
                    + "用户输入：\n{{input}}";

    /** 进行中的指令会话(等待用户确认或执行), key=session_id */
    private static final Map<String, CommandSession> SESSIONS = new ConcurrentHashMap<>();

    @Autowired
    private PushxAiService pushxAiService;
    @Autowired
    private PromptTemplateMapper promptTemplateMapper;


    /* ================= 意图路由(提示词驱动) + 意图提示词预分析 ================= */

    @Override
    public CommandEnvelope resolveIntent(UserContext ctx, String session_id, String question) throws Exception {
        long start = System.currentTimeMillis();
        cleanupExpiredSessions();

        String sid = StringUtils.isNotBlank(session_id) ? session_id : SnowflakeIdWorker.getInstance().nextId() + "";
        CommandEnvelope env = baseEnvelope(sid);

        // 1. 从prompt_template_info(scene=intent_route)加载意图识别提示词, 未配置时用内置默认
        String routePrompt = loadPromptByScene("intent_route");
        if (StringUtils.isBlank(routePrompt)) {
            routePrompt = DEFAULT_INTENT_ROUTE_PROMPT;
        }
        routePrompt = routePrompt
                .replace("{{intent}}", buildIntentCatalog())
                .replace("{{input}}", question == null ? "" : question);

        // 2. pushxAiService调用AI识别意图, 解析json中的intentCode/confidence
        String intentCode = null;
        Double confidence = null;
        try {
            String answer = callAi(ctx, routePrompt);
            Map<String, Object> parsed = extractJson(answer);
            Object code = parsed.get("intentCode");
            if (code != null && StringUtils.isNotBlank(String.valueOf(code))) {
                intentCode = String.valueOf(code).trim();
            }
            Object conf = parsed.get("confidence");
            if (conf != null) {
                try {
                    confidence = Double.parseDouble(String.valueOf(conf));
                } catch (Exception ignore) {
                    // confidence解析失败不阻断流程
                }
            }
        } catch (Exception e) {
            LogUtil.warn(this.getClass(), "AI意图识别失败, 回退关键词规则路由: " + e.getMessage());
        }


        // 4. UNKNOWN或无法匹配 → CLARIFY
        if (intentCode != null && "UNKNOWN".equalsIgnoreCase(intentCode) ) {
            env.setStage("CLARIFY");
            env.setNeed_confirm(false);
            env.setMessage("暂未识别到对应的业务指令, 请换一种说法, 例如: 帮我创建一个每日凌晨2点的数据备份任务 / 查询昨天的任务运行状态 / 生成上周数据汇总报表。当前支持的指令: xxx" );
            env.setCost_ms(System.currentTimeMillis() - start);
            return env;
        }
        if (StringUtils.isBlank(intentCode)) {
            env.setStage("CLARIFY");
            env.setNeed_confirm(false);
            env.setMessage("暂未识别到对应的业务指令, 请换一种说法。当前支持的指令: xxx" );
            env.setCost_ms(System.currentTimeMillis() - start);
            return env;
        }

        // 5. 加载意图提示词(prompt_code=意图码), AI识别出的意图必须存在提示词才可执行
        PromptTemplateInfo promptInfo = loadPromptEntityByCode(intentCode);
        if (promptInfo == null || StringUtils.isBlank(promptInfo.getContent())) {
            env.setStage("CLARIFY");
            env.setNeed_confirm(false);
            env.setMessage("意图[" + intentCode + "]未配置提示词(prompt_code=" + intentCode + "), 暂不可执行。当前支持的指令: xx" );
            env.setCost_ms(System.currentTimeMillis() - start);
            return env;
        }
        String intentPrompt = promptInfo.getContent();

        // 6. 根据意图提示词调用AI, 生成必要的参数信息(JSON), 解析后返回给前端供用户确认
        Map<String, String> params = new LinkedHashMap<>();
        String analysis = "";
        String filled = intentPrompt
                .replace("{{input}}", question == null ? "" : question)
                .replace("{{intent}}", intentCode);
        try {
            analysis = callAi(ctx, filled);
            Map<String, Object> parsed = extractJson(analysis);
            for (Map.Entry<String, Object> entry : parsed.entrySet()) {
                Object value = entry.getValue();
                if (value == null || value instanceof Map) {
                    continue;
                }
                String paramValue;
                if (value instanceof List) {
                    // 数组参数(如param_list)序列化为JSON字符串保留, 供反射调用解析参数顺序
                    paramValue = JsonUtil.formatJsonString(value);
                } else {
                    paramValue = String.valueOf(value);
                }
                if (StringUtils.isNotBlank(paramValue)) {
                    params.put(entry.getKey(), paramValue);
                }
            }
        } catch (Exception e) {
            LogUtil.warn(this.getClass(), "意图提示词参数生成失败, 使用空参数兜底: " + e.getMessage());
        }

        // 7. 生成待确认的执行计划(子Prompt列表为PENDING, 参数快照随子Prompt返回给前端)
        List<SubPrompt> subPrompts = new ArrayList<>();

        // 提示词驱动的意图: 单个AI子Prompt, 模板=意图提示词, 执行时按参数/前序上下文填充
        SubPrompt sp = new SubPrompt();
        sp.setId("sp_intent_prompt");
        sp.setName("意图提示词执行");
        sp.setInput(buildInputSnapshot(question, params));
        sp.setStatus("PENDING");
        sp.setCost_ms(0L);
        subPrompts.add(sp);


        // 8. 会话登记, 等待用户回复"确定"
        CommandSession session = new CommandSession();
        session.sessionId = sid;
        session.owner = ctx.getOwner();
        session.intentDef = null;
        session.intentCode =  intentCode;
        session.intentName =  StringUtils.isNotBlank(promptInfo.getPrompt_name()) ? promptInfo.getPrompt_name() : intentCode;
        session.extraTemplate =  intentPrompt;
        session.question = question;
        session.slots = params;
        session.subPrompts = subPrompts;
        session.createTime = System.currentTimeMillis();
        SESSIONS.put(sid, session);

        env.setStage("CONFIRM");
        env.setNeed_confirm(true);

        Intent intent = new Intent();
        intent.setCode(session.intentCode);
        intent.setName(session.intentName);
        intent.setConfidence(confidence != null ? Math.min(0.99, Math.max(0.01, confidence)) : 0.8);
        intent.setSlots(params);
        env.setIntent(intent);
        env.setSub_prompts(subPrompts);
        env.setRaw(analysis);
        env.setMessage(buildConfirmMessage(session.intentName, params));
        env.setCost_ms(System.currentTimeMillis() - start);
        return env;
    }

    /* ================= 子Prompt顺序调度执行 ================= */

    @Override
    public CommandEnvelope executePlan(UserContext ctx, String session_id) throws Exception {
        long start = System.currentTimeMillis();
        cleanupExpiredSessions();

        CommandEnvelope env = baseEnvelope(session_id == null ? "" : session_id);
        env.setNeed_confirm(false);

        CommandSession session = session_id == null ? null : SESSIONS.get(session_id);
        if (session == null) {
            env.setStage("FAILED");
            env.setMessage("指令会话不存在或已过期, 请重新描述业务指令");
            env.setCost_ms(System.currentTimeMillis() - start);
            return env;
        }
        if (!session.owner.equals(ctx.getOwner())) {
            // 越权防护: 只能执行自己的指令会话
            env.setStage("FAILED");
            env.setMessage("无权执行该指令会话");
            env.setCost_ms(System.currentTimeMillis() - start);
            return env;
        }

        env.setStage("RUNNING");
        Intent intent = new Intent();
        intent.setCode(session.intentCode);
        intent.setName(session.intentName);
        intent.setConfidence(1.0);
        intent.setSlots(session.slots);
        env.setIntent(intent);
        env.setSub_prompts(session.subPrompts);

        // Java顺序调度: 逐个执行子Prompt, 前序输出作为后续Prompt的上下文
        boolean allSuccess = true;
        StringBuilder prevContext = new StringBuilder();
        for (SubPrompt sp : session.subPrompts) {
            long spStart = System.currentTimeMillis();
            sp.setStatus("RUNNING");
            try {
                SubPrompt.Output output = new SubPrompt.Output();
                if (StringUtils.isNotBlank(session.intentCode)) {
                    // ACTION型子Prompt: 调用真实业务方法
                    executeAction(session.intentCode, ctx, session, sp, output);
                } else {
                    // 模板型子Prompt: 填充模板, 调用AI
                    throw new Exception("模板子Prompt暂不支持");
                }

                sp.setOutput(output);
                sp.setStatus("SUCCESS");

                if (prevContext.length() < PREV_CONTEXT_MAX) {
                    prevContext.append(sp.getName()).append(": ")
                            .append(output.getText(), 0, Math.min(output.getText().length(), 300)).append("\n");
                }
            } catch (Exception e) {
                LogUtil.error(this.getClass(), e);
                sp.setStatus("FAILED");
                SubPrompt.Output output = new SubPrompt.Output();
                output.setText("执行失败: " + e.getMessage());
                sp.setOutput(output);
                allSuccess = false;
            }
            sp.setCost_ms(System.currentTimeMillis() - spStart);
        }

        SESSIONS.remove(session_id);
        env.setStage(allSuccess ? "DONE" : "FAILED");
        env.setMessage(allSuccess
                ? "指令执行完成, 共" + session.subPrompts.size() + "个子Prompt, 结果如下"
                : "指令执行完成, 但部分子Prompt失败, 结果如下");
        env.setCost_ms(System.currentTimeMillis() - start);
        return env;
    }

    /* ================= 内部实现 ================= */

    /**
     * ACTION型子Prompt分发: 按动作码调用真实业务方法
     */
    /** 方法参数名解析器(优先-parameters编译参数, 回退LocalVariableTable调试信息) */
    private static final ParameterNameDiscoverer PARAM_NAME_DISCOVERER = new DefaultParameterNameDiscoverer();

    private void executeAction(String action, UserContext ctx, CommandSession session, SubPrompt sp,
                               SubPrompt.Output output) throws Exception {
        // 通用反射调用: 槽位携带 service_name/method(param_list可选)时, 动态定位业务方法并invoke
        if (session.slots != null && StringUtils.isNotBlank(session.slots.get("service_name"))
                && StringUtils.isNotBlank(session.slots.get("method"))) {
            invokeServiceMethod(ctx, session, sp, output);
            return;
        }
        throw new Exception("未实现的业务动作码: " + action);
    }

    /**
     * 通用反射调用: 根据槽位JSON中的service_name获取Spring Bean, method反射定位方法,
     * 按方法参数名(编译调试信息)或param_list顺序从槽位中取值, 通过invoke调用
     */
    private void invokeServiceMethod(UserContext ctx, CommandSession session, SubPrompt sp,
                                     SubPrompt.Output output) throws Exception {
        Map<String, String> slots = session.slots == null ? Collections.emptyMap() : session.slots;
        String serviceName = slots.get("service_name");
        String methodName = slots.get("method");
        if (StringUtils.isBlank(serviceName) || StringUtils.isBlank(methodName)) {
            throw new Exception("反射调用缺少service_name或method参数");
        }

        // 1. 获取Spring Bean(拒绝controller等非service对象)
        Object bean;
        try {
            bean = SpringContext.getBean(serviceName);
        } catch (Exception e) {
            throw new Exception("未找到服务对象: " + serviceName);
        }
        Class<?> beanClass = bean.getClass();
        String className = beanClass.getName();
        if (className.endsWith("Controller") || !className.startsWith("com.zyc.zdh")) {
            throw new Exception("不允许调用的服务对象: " + serviceName);
        }

        // 2. 解析param_list(槽位中为JSON数组字符串), 作为参数名顺序的兜底来源
        List<String> paramList = new ArrayList<>();
        String rawParamList = slots.get("param_list");
        if (StringUtils.isNotBlank(rawParamList)) {
            try {
                List parsed = JsonUtil.toJavaBean(rawParamList, List.class);
                if (parsed != null) {
                    for (Object item : parsed) {
                        if (item != null && StringUtils.isNotBlank(String.valueOf(item))) {
                            paramList.add(String.valueOf(item).trim());
                        }
                    }
                }
            } catch (Exception e) {
                // param_list不是JSON数组时按逗号拆分兜底
                for (String item : rawParamList.split("[,，]")) {
                    if (StringUtils.isNotBlank(item)) {
                        paramList.add(item.trim());
                    }
                }
            }
        }

        // 3. 反射定位方法: 名称匹配, param_list存在时要求参数个数一致
        Method targetMethod = null;
        for (Method m : beanClass.getMethods()) {
            if (!m.getName().equals(methodName)) {
                continue;
            }
            if (!paramList.isEmpty() && m.getParameterCount() != paramList.size()) {
                continue;
            }
            targetMethod = m;
            break;
        }
        if (targetMethod == null) {
            throw new Exception("未找到方法: " + serviceName + "." + methodName
                    + (paramList.isEmpty() ? "" : "(参数个数=" + paramList.size() + ")"));
        }

        // 4. 解析方法参数名: 优先编译期参数名, 失败时回退param_list顺序
        String[] paramNames = PARAM_NAME_DISCOVERER.getParameterNames(targetMethod);
        if (paramNames == null || paramNames.length != targetMethod.getParameterCount()) {
            if (!paramList.isEmpty() && paramList.size() == targetMethod.getParameterCount()) {
                paramNames = paramList.toArray(new String[0]);
            } else {
                // 参数名不可知时按argN兜底, 仅ctx参数与同名单参数可匹配
                paramNames = new String[targetMethod.getParameterCount()];
                for (int i = 0; i < paramNames.length; i++) {
                    paramNames[i] = "arg" + i;
                }
            }
        }

        // 5. 按参数名从槽位取值并做类型转换(ctx参数注入UserContext)
        Class<?>[] paramTypes = targetMethod.getParameterTypes();
        Object[] args = new Object[paramTypes.length];
        for (int i = 0; i < paramTypes.length; i++) {
            if (UserContext.class.isAssignableFrom(paramTypes[i])) {
                args[i] = ctx;
                continue;
            }
            args[i] = convertParamValue(slots.get(paramNames[i]), paramTypes[i], paramNames[i]);
        }

        // 6. invoke调用并填充标准输出
        targetMethod.setAccessible(true);
        Object result = targetMethod.invoke(bean, args);
        fillOutputFromResult(result, output);
    }

    /**
     * 反射调用参数类型转换: 支持String/数字/布尔/String[]等基础类型
     */
    private Object convertParamValue(String value, Class<?> type, String paramName) throws Exception {
        if (type == UserContext.class) {
            return null;
        }
        if (value == null || StringUtils.isBlank(value) || "null".equalsIgnoreCase(value.trim())) {
            if (type.isPrimitive()) {
                if (type == boolean.class) return false;
                return 0;
            }
            return null;
        }
        String s = value.trim();
        try {
            if (type == String.class) return s;
            if (type == Integer.class || type == int.class) return Integer.parseInt(s);
            if (type == Long.class || type == long.class) return Long.parseLong(s);
            if (type == Double.class || type == double.class) return Double.parseDouble(s);
            if (type == Float.class || type == float.class) return Float.parseFloat(s);
            if (type == Boolean.class || type == boolean.class) return Boolean.parseBoolean(s);
            if (type == String[].class) {
                List parsed = JsonUtil.toJavaBean(s, List.class);
                if (parsed != null) {
                    return parsed.stream().map(String::valueOf).toArray(String[]::new);
                }
                return s.split("[,，]");
            }
            throw new Exception("参数[" + paramName + "]类型暂不支持反射赋值: " + type.getName());
        } catch (Exception e) {
            if (e.getMessage() != null && e.getMessage().contains("暂不支持")) {
                throw e;
            }
            throw new Exception("参数[" + paramName + "]值「" + s + "」转换为" + type.getSimpleName() + "失败");
        }
    }

    /**
     * 反射调用结果填充标准输出: PageResult/List/实体等分别转可读文本+结构化数据
     */
    private void fillOutputFromResult(Object result, SubPrompt.Output output) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("action", "reflect_invoke");
        if (result == null) {
            output.setText("调用成功, 无返回结果");
            output.setData(data);
            return;
        }
        if (result instanceof PageResult) {
            PageResult pr = (PageResult) result;
            List rows = pr.getRows() instanceof List ? (List) pr.getRows() : null;
            data.put("total", pr.getTotal());
            data.put("row_count", rows == null ? 0 : rows.size());
            data.put("rows", rows == null ? new ArrayList<>() : rows);
            output.setText("查询完成, 共 " + pr.getTotal() + " 条, 本页返回 " + data.get("row_count") + " 条");
            output.setData(data);
            return;
        }
        if (result instanceof List) {
            List list = (List) result;
            data.put("list", list);
            output.setText("调用成功, 返回 " + list.size() + " 条记录");
            output.setData(data);
            return;
        }
        if (result instanceof Integer || result instanceof Long || result instanceof Boolean
                || result instanceof String) {
            data.put("result", result);
            output.setText("调用成功, 返回: " + result);
            output.setData(data);
            return;
        }
        // 其他实体对象: 序列化为JSON再解析成Map, 便于前端结构化渲染
        try {
            Map parsed = extractJson(JsonUtil.formatJsonString(result));
            if (parsed != null && !parsed.isEmpty()) {
                data.putAll(parsed);
            } else {
                data.put("result", String.valueOf(result));
            }
        } catch (Exception e) {
            data.put("result", String.valueOf(result));
        }
        output.setText("调用成功, 返回结果见结构化数据");
        output.setData(data);
    }

    /**
     * AI调用统一入口: 通过pushxAiService走RAG服务(默认集合), 返回AI回答文本
     */
    private String callAi(UserContext ctx, String prompt) throws Exception {
        com.zyc.zdh.entity.RagResponse.RagData data = pushxAiService.question(ctx, prompt, null);
        return data == null || data.getAnswer() == null ? "" : data.getAnswer();
    }

    /**
     * 按场景加载启用的意图识别提示词(prompt_template_info, scene=intent_route), 取版本最高的一条
     */
    private String loadPromptByScene(String scene) {
        try {
            Example example = new Example(PromptTemplateInfo.class);
            example.createCriteria()
                    .andEqualTo("scene", scene)
                    .andEqualTo("status", "1")
                    .andEqualTo("is_delete", Const.NOT_DELETE);
            example.setOrderByClause("version desc");
            List<PromptTemplateInfo> list = promptTemplateMapper.selectByExample(example);
            return list.isEmpty() ? null : list.get(0).getContent();
        } catch (Exception e) {
            LogUtil.warn(this.getClass(), "意图识别提示词加载失败, 使用内置默认: " + e.getMessage());
            return null;
        }
    }

    /**
     * 按编码加载启用的意图提示词实体(prompt_code=意图码), 取版本最高的一条
     */
    private PromptTemplateInfo loadPromptEntityByCode(String prompt_code) {
        if (StringUtils.isBlank(prompt_code)) {
            return null;
        }
        try {
            Example example = new Example(PromptTemplateInfo.class);
            example.createCriteria()
                    .andEqualTo("prompt_code", prompt_code)
                    .andEqualTo("status", "1")
                    .andEqualTo("is_delete", Const.NOT_DELETE);
            example.setOrderByClause("version desc");
            List<PromptTemplateInfo> list = promptTemplateMapper.selectByExample(example);
            return list.isEmpty() ? null : list.get(0);
        } catch (Exception e) {
            LogUtil.warn(this.getClass(), "意图提示词加载失败: " + e.getMessage());
            return null;
        }
    }

    /**
     * 构建确认消息: 意图名称 + 参数清单, 供用户确认是否执行
     */
    private String buildConfirmMessage(String intentName, Map<String, String> params) {
        StringBuilder sb = new StringBuilder();
        sb.append("已识别意图[").append(intentName).append("]");
        if (params != null && !params.isEmpty()) {
            sb.append(", 参数如下:\n");
            for (Map.Entry<String, String> entry : params.entrySet()) {
                sb.append("- ").append(entry.getKey()).append(": ").append(entry.getValue()).append("\n");
            }
        } else {
            sb.append(", 未抽取到参数");
        }
        sb.append("请确认以上信息, 回复「确定」以执行; 如需调整请直接描述修改要求。");
        return sb.toString();
    }

    /**
     * 构建预定义意图清单(供{{intent}}占位符填充)
     */
    private String buildIntentCatalog() {
        String s = "## ZdhEtlController（单源ETL任务服务）\n" +
                "\n" +
                "| 意图码 | 意图名称 | 触发关键词 | 槽位 | 后端接口 | 类型 | 说明 |\n" +
                "|---|---|---|---|---|---|---|\n" +
                "| ETL_TASK_DETAIL | 单源ETL任务明细 | etl明细,任务详情 | id=主键ID | POST /etl_task_detail | 查询 | 按ID获取单源ETL任务明细 |\n" +
                "| ETL_TASK_LIST | 单源ETL任务列表 | etl任务列表,单源任务查询 | etl_context=任务描述关键字, file_name=数据源关键字, product_code=产品代码, dim_group=归属组 | POST /etl_task_list2 | 查询 | 模糊查询单源ETL任务 |\n" +
                "| ETL_TASK_LIST_PAGE | 单源ETL任务分页查询 | etl任务分页,任务分页,查询任务 | etl_context=任务描述关键字, file_name=数据源关键字, product_code=产品代码, dim_group=归属组, limit=分页大小, offset=分页下标 | POST /etl_task_list_by_page | 查询 | 分页查询单源ETL任务 |\n" +
                "| ETL_TASK_DELETE | 单源ETL任务删除 | 删除etl任务 | ids=ID数组 | POST /etl_task_delete | 删除 | 批量删除单源ETL任务 |\n" +
                "| ETL_TASK_ADD | 单源ETL任务新增 | 新增etl任务,建etl任务 | etlTaskInfo=ETL任务对象 | POST /etl_task_add | 写入 | 新增单源ETL任务（外部上传类型自动补文件服务器信息） |\n" +
                "| ETL_TASK_ADD_FILE | ETL外部文件上传 | 上传外部文件,etl上传文件 | up_file=上传文件 | POST /etl_task_add_file | 写入 | 单源ETL输入数据源为外部上传时上传文件 |\n" +
                "| ETL_TASK_UPDATE | 单源ETL任务更新 | 更新etl任务 | etlTaskInfo=ETL任务对象 | POST /etl_task_update | 写入 | 更新单源ETL任务 |\n" +
                "| ETL_TASK_TABLES | 数据源表列表 | 查表,数据源表名,获取表列表 | id=数据源id | POST /etl_task_tables | 查询 | 根据数据源id获取所有表名 |\n" +
                "| ETL_TASK_SCHEMA | 表结构字段查询 | 表结构,schema字段,查字段 | id=数据源id, table_name=表名 | POST /etl_task_schema | 查询 | 根据数据源id和表名获取表schema字段 |\n";
        return s;
    }

    /**
     * 从AI返回文本中提取第一个JSON对象, 解析失败返回空Map
     */
    @SuppressWarnings("unchecked")
    private Map<String, Object> extractJson(String text) {
        Map<String, Object> data = new LinkedHashMap<>();
        if (StringUtils.isBlank(text)) {
            return data;
        }
        int start = text.indexOf('{');
        int end = text.lastIndexOf('}');
        if (start < 0 || end <= start) {
            return data;
        }
        try {
            Map<String, Object> parsed = JsonUtil.toJavaBean(text.substring(start, end + 1), Map.class);
            if (parsed != null) {
                return parsed;
            }
        } catch (Exception e) {
            LogUtil.warn(this.getClass(), "AI输出JSON解析失败: " + e.getMessage());
        }
        return data;
    }

    private Map<String, String> buildInputSnapshot(String question, Map<String, String> slots) {
        Map<String, String> input = new LinkedHashMap<>();
        input.put("question", question == null ? "" : question);
        for (Map.Entry<String, String> entry : slots.entrySet()) {
            input.put("slot_" + entry.getKey(), entry.getValue());
        }
        return input;
    }

    private CommandEnvelope baseEnvelope(String sessionId) {
        CommandEnvelope env = new CommandEnvelope();
        env.setSession_id(sessionId);
        return env;
    }


    private void cleanupExpiredSessions() {
        long now = System.currentTimeMillis();
        for (Map.Entry<String, CommandSession> entry : SESSIONS.entrySet()) {
            if (now - entry.getValue().createTime > SESSION_TTL_MS) {
                SESSIONS.remove(entry.getKey());
            }
        }
    }

    /* ================= 会话与意图定义 ================= */

    private static class CommandSession {
        String sessionId;
        String owner;
        /** 注册表意图定义, 提示词驱动的意图为null */
        IntentDef intentDef;
        /** 意图码(AI识别或注册表) */
        String intentCode;
        /** 意图名称 */
        String intentName;
        /** 提示词驱动的意图: 意图提示词模板(prompt_code=意图码), 注册表意图为null */
        String extraTemplate;
        String question;
        Map<String, String> slots;
        List<SubPrompt> subPrompts;
        Map<String, Object> params;
        long createTime;
    }

    private static class IntentDef {
        String code;
        String name;
        List<String> keywords;
        List<String> slots;
        List<SubPromptDef> subPrompts;
        String confirmMessage;

        IntentDef(String code, String name, List<String> keywords, List<String> slots,
                  List<SubPromptDef> subPrompts, String confirmMessage) {
            this.code = code;
            this.name = name;
            this.keywords = keywords;
            this.slots = slots;
            this.subPrompts = subPrompts;
            this.confirmMessage = confirmMessage;
        }

        SubPromptDef find(String id) {
            for (SubPromptDef def : subPrompts) {
                if (def.id.equals(id)) {
                    return def;
                }
            }
            return null;
        }
    }

    private static class SubPromptDef {
        String id;
        String name;
        /** 业务动作码, 非空时执行真实业务方法(不走AI), 如 ETL_TASK_PAGE_QUERY */
        String action;
        String template;

        SubPromptDef(String id, String name, String template) {
            this.id = id;
            this.name = name;
            this.template = template;
        }

        SubPromptDef(String id, String name, String action, String template) {
            this.id = id;
            this.name = name;
            this.action = action;
            this.template = template;
        }
    }
}
