package com.zyc.zdh.service.impl;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.EtlTaskInfo;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.command.CommandEnvelope;
import com.zyc.zdh.entity.command.CommandEnvelope.Intent;
import com.zyc.zdh.entity.command.CommandEnvelope.SubPrompt;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.service.CommandDispatchService;
import com.zyc.zdh.service.ZdhEtlService;
import com.zyc.zdh.util.ConfigUtil;
import com.zyc.zdh.util.HttpUtil;
import com.zyc.zdh.util.JsonUtil;
import com.zyc.zdh.util.LogUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 业务指令调度服务实现
 * 无框架、无FunctionCall: 意图路由用规则匹配(关键词打分), 槽位抽取与子Prompt执行
 * 通过顺序调用AI服务完成, 每个Prompt输出统一填充到标准结构 CommandEnvelope
 */
@Service
public class CommandDispatchServiceImpl implements CommandDispatchService {

    /** 指令会话过期时间(毫秒) */
    private static final long SESSION_TTL_MS = 30 * 60 * 1000L;

    /** 意图路由兜底置信度 */
    private static final double BASE_CONFIDENCE = 0.6;

    /** 单个子Prompt上下文携带的最大前序输出长度 */
    private static final int PREV_CONTEXT_MAX = 800;

    /** 进行中的指令会话(等待用户确认或执行), key=session_id */
    private static final Map<String, CommandSession> SESSIONS = new ConcurrentHashMap<>();

    @Autowired
    private ZdhEtlService zdhEtlService;

    /**
     * 意图注册表: 后续扩容新指令时在此追加定义即可, 前端与标准结构无需改动
     * SubPromptDef.action为空时走AI模板调用, action非空时执行真实业务方法
     */
    private static final Map<String, IntentDef> INTENTS = new LinkedHashMap<>();

    static {
        // 意图码: ETL_TASK_PAGE_QUERY, 对应单源ETL任务分页查询(/etl_task_list_by_page)
        // 注册在最前, 使"etl任务"等关键词与task_query意图重叠时优先命中本意图
        registerIntent(new IntentDef("etl_task_query", "单源ETL任务查询",
                Arrays.asList("单源etl", "etl任务", "任务分页", "分页查询", "任务列表"),
                Arrays.asList("etl_context", "file_name", "limit", "offset", "page_no"),
                Arrays.asList(
                        // ACTION型子Prompt: 直接调用ZdhEtlService.selectByParamsByPage真实分页查询
                        new SubPromptDef("sp_page_query", "任务分页查询", "ETL_TASK_PAGE_QUERY", null),
                        // AI型子Prompt: 基于查询结果做解读
                        new SubPromptDef("sp_result_summary", "结果解读", null,
                                "你是数据平台任务分析助手。基于分页查询结果给出解读, 只输出一个JSON对象, 不要输出其他文字: "
                                        + "{\"summary\":\"结果概述\",\"highlights\":[\"值得关注的任务或异常\"],\"advice\":\"后续建议\"}。"
                                        + "查询条件: etl_context={etl_context}, file_name={file_name}。前序查询结果: {prev}。用户输入: {question}")),
                "将按分页方式查询单源ETL任务并给出解读, 确认后开始执行"));

        registerIntent(new IntentDef("etl_task_create", "数据任务创建",
                Arrays.asList("创建任务", "新建任务", "建任务", "etl任务", "数据任务", "同步任务", "数据同步", "备份任务", "迁移任务"),
                Arrays.asList("source", "target", "schedule", "content"),
                Arrays.asList(
                        new SubPromptDef("sp_clarify", "需求澄清",
                                "你是数据平台任务需求分析师。请分析用户输入, 澄清任务需求要素, 只输出一个JSON对象, 不要输出其他文字: "
                                        + "{\"task_type\":\"任务类型\",\"source\":{\"type\":\"输入源类型\",\"desc\":\"输入源描述\"},\"target\":{\"type\":\"输出目标类型\",\"desc\":\"输出目标描述\"},\"schedule\":\"执行频率或cron\",\"risks\":[\"需要注意的风险\"]}。"
                                        + "用户输入: {question}"),
                        new SubPromptDef("sp_config", "任务配置草案",
                                "你是数据平台ETL配置生成器。基于需求要素生成任务配置草案, 只输出一个JSON对象, 不要输出其他文字: "
                                        + "{\"task_name\":\"任务名称\",\"source\":{\"type\":\"...\",\"desc\":\"...\"},\"target\":{\"type\":\"...\",\"desc\":\"...\"},\"schedule_cron\":\"cron表达式\",\"params\":{}}。"
                                        + "已知槽位: source={source}, target={target}, schedule={schedule}。前序分析: {prev}。用户输入: {question}"),
                        new SubPromptDef("sp_plan", "执行计划",
                                "你是任务执行计划规划器。为该任务生成执行计划, 只输出一个JSON对象, 不要输出其他文字: "
                                        + "{\"steps\":[{\"name\":\"步骤名\",\"desc\":\"步骤说明\"}],\"cron\":\"建议cron\",\"owner_advice\":\"执行责任人建议\"}。前序分析: {prev}。用户输入: {question}")),
                "将为你生成数据任务的配置草案与执行计划, 确认后开始逐个子Prompt分析"));

        registerIntent(new IntentDef("task_query", "任务查询诊断",
                Arrays.asList("查询任务", "任务状态", "运行状态", "执行结果", "任务失败", "失败原因", "任务日志"),
                Arrays.asList("content", "scope", "time_range"),
                Arrays.asList(
                        new SubPromptDef("sp_filter", "查询条件解析",
                                "你是数据平台查询条件解析器。从用户输入解析查询条件, 只输出一个JSON对象, 不要输出其他文字: "
                                        + "{\"filters\":{\"task_name\":\"任务名\",\"owner\":\"责任人\"},\"time_range\":\"时间范围\",\"status\":\"运行状态\"}。"
                                        + "用户输入: {question}"),
                        new SubPromptDef("sp_diagnose", "诊断建议",
                                "你是数据平台任务诊断助手。基于查询条件给出诊断思路与建议, 只输出一个JSON对象, 不要输出其他文字: "
                                        + "{\"possible_causes\":[\"可能原因\"],\"check_steps\":[\"排查步骤\"],\"advice\":\"处置建议\"}。前序分析: {prev}。用户输入: {question}")),
                "将解析查询条件并给出诊断建议, 确认后开始分析"));

        registerIntent(new IntentDef("data_report", "数据报表生成",
                Arrays.asList("报表", "统计", "汇总", "日报", "周报", "月报", "看板", "数据报告"),
                Arrays.asList("content", "time_range", "dimension"),
                Arrays.asList(
                        new SubPromptDef("sp_metric", "指标口径确认",
                                "你是数据分析指标专家。确认报表的指标与维度口径, 只输出一个JSON对象, 不要输出其他文字: "
                                        + "{\"metrics\":[{\"name\":\"指标名\",\"desc\":\"口径说明\"}],\"dimensions\":[\"维度\"],\"time_range\":\"时间范围\"}。"
                                        + "已知槽位: time_range={time_range}, dimension={dimension}。用户输入: {question}"),
                        new SubPromptDef("sp_report", "报表定义草案",
                                "你是数据平台报表配置生成器。基于指标口径生成报表定义草案, 只输出一个JSON对象, 不要输出其他文字: "
                                        + "{\"report_name\":\"报表名\",\"layout\":{\"type\":\"图表类型\"},\"query_desc\":\"取数逻辑描述\",\"schedule_cron\":\"刷新频率cron\"}。前序分析: {prev}。用户输入: {question}")),
                "将确认指标口径并生成报表定义草案, 确认后开始分析"));
    }

    private static void registerIntent(IntentDef def) {
        INTENTS.put(def.code, def);
    }

    /**
     * 槽位语义描述: 提供给AI抽取提示词, 明确每个槽位该提取什么, 避免AI复制整句话
     */
    private static final Map<String, String> SLOT_DESCS = new LinkedHashMap<>();

    static {
        SLOT_DESCS.put("etl_context", "任务名称或任务描述中包含的过滤关键字, 只提取关键字本身, 如「名称包含sftp」则值为sftp");
        SLOT_DESCS.put("file_name", "数据源名称或文件名中包含的过滤关键字, 只提取关键字本身");
        SLOT_DESCS.put("limit", "每页条数, 纯数字, 如「每页10条」则值为10");
        SLOT_DESCS.put("offset", "分页偏移量, 纯数字");
        SLOT_DESCS.put("page_no", "页码, 纯数字, 如「第2页」则值为2");
        SLOT_DESCS.put("source", "数据来源描述");
        SLOT_DESCS.put("target", "数据目标描述");
        SLOT_DESCS.put("schedule", "执行频率或cron表达式");
        SLOT_DESCS.put("content", "查询、统计或分析的内容描述");
        SLOT_DESCS.put("scope", "查询范围");
        SLOT_DESCS.put("time_range", "时间范围, 如「昨天」「最近7天」「2026-11-01至2026-11-07」");
        SLOT_DESCS.put("dimension", "统计维度");
    }

    /** 关键字槽位修正: 匹配「(名称/描述)包含/为 X」类表达, 提取X */
    private static final java.util.regex.Pattern KEYWORD_CONTAIN_PATTERN =
            java.util.regex.Pattern.compile("(?:名称|名字|任务名|描述|关键字|关键词)?\\s*(?:包含|含有|含|匹配|包括)\\s*[\"'“”‘’]?([\\w\\u4e00-\\u9fa5.-]+)");
    private static final java.util.regex.Pattern KEYWORD_EQ_PATTERN =
            java.util.regex.Pattern.compile("(?:名称|名字|任务名|描述)\\s*(?:为|是|叫|等于)\\s*[\"'“”‘’]?([^,，。;；]+?)(?:的|\\s|$)");

    /**
     * 关键字类槽位(etl_context/file_name)确定性修正:
     * AI误把整句话当槽位值时, 从「包含X」「名称为X」等表达中提取核心关键字
     */
    private String normalizeKeywordSlot(String value, String question) {
        if (StringUtils.isBlank(value)) {
            return value;
        }
        String v = value.trim();

        // 形如 "名称 包含 sftp 的 单源ETL任务" → 提取 sftp
        java.util.regex.Matcher matcher = KEYWORD_CONTAIN_PATTERN.matcher(v);
        if (matcher.find()) {
            return matcher.group(1);
        }
        // 形如 "名称为 xxx" → 提取 xxx
        matcher = KEYWORD_EQ_PATTERN.matcher(v);
        if (matcher.find()) {
            return matcher.group(1).trim();
        }
        // 值与整个问题相同(整句误抽取)时, 去掉动词/修饰词前缀与任务类型后缀
        if (question != null && v.equals(question.trim())) {
            String stripped = v.replaceAll("^.*?(?:名称|名字|任务名|描述|关键字|关键词)?\\s*(?:包含|含有|含|匹配|包括|为|是|叫)", "");
            stripped = stripped.replaceAll("^[\"'“”‘’]+|[\"'“”‘’]+$", "");
            stripped = stripped.replaceAll("(?:的)?(?:单源|多源)?(?:etl|ETL)?任务.*$", "").trim();
            if (StringUtils.isNotBlank(stripped)) {
                return stripped;
            }
        }
        return v;
    }

    /* ================= 意图路由 + 子Prompt抽取 ================= */

    @Override
    public CommandEnvelope resolveIntent(UserContext ctx, String session_id, String question) throws Exception {
        long start = System.currentTimeMillis();
        cleanupExpiredSessions();

        String sid = StringUtils.isNotBlank(session_id) ? session_id : SnowflakeIdWorker.getInstance().nextId() + "";

        // 1. 规则打分做意图路由(不依赖框架/FunctionCall)
        String lower = question == null ? "" : question.toLowerCase();
        IntentDef best = null;
        int bestScore = 0;
        for (IntentDef def : INTENTS.values()) {
            int score = 0;
            for (String keyword : def.keywords) {
                if (lower.contains(keyword.toLowerCase())) {
                    score++;
                }
            }
            if (score > bestScore) {
                bestScore = score;
                best = def;
            }
        }

        if (best == null) {
            CommandEnvelope env = baseEnvelope(sid);
            env.setStage("CLARIFY");
            env.setNeed_confirm(false);
            env.setMessage("暂未识别到对应的业务指令, 请换一种说法, 例如: 帮我创建一个每日凌晨2点的数据备份任务 / 查询昨天的任务运行状态 / 生成上周数据汇总报表。当前支持的指令: " + intentSummary());
            env.setCost_ms(System.currentTimeMillis() - start);
            return env;
        }

        // 2. 子Prompt抽取: 调用AI做槽位抽取(单个Prompt, 输出JSON), 失败则空槽位兜底
        Map<String, String> slots = extractSlots(best, question);

        // 3. 生成待确认的执行计划(子Prompt列表为PENDING)
        List<SubPrompt> subPrompts = new ArrayList<>();
        for (SubPromptDef def : best.subPrompts) {
            SubPrompt sp = new SubPrompt();
            sp.setId(def.id);
            sp.setName(def.name);
            sp.setInput(buildInputSnapshot(question, slots));
            sp.setStatus("PENDING");
            sp.setCost_ms(0L);
            subPrompts.add(sp);
        }

        // 4. 会话登记, 等待用户回复"确定"
        CommandSession session = new CommandSession();
        session.sessionId = sid;
        session.owner = ctx.getOwner();
        session.intentDef = best;
        session.question = question;
        session.slots = slots;
        session.subPrompts = subPrompts;
        session.createTime = System.currentTimeMillis();
        SESSIONS.put(sid, session);

        CommandEnvelope env = baseEnvelope(sid);
        env.setStage("CONFIRM");
        env.setNeed_confirm(true);

        Intent intent = new Intent();
        intent.setCode(best.code);
        intent.setName(best.name);
        intent.setConfidence(Math.min(0.99, BASE_CONFIDENCE + bestScore * 0.1));
        intent.setSlots(slots);
        env.setIntent(intent);
        env.setSub_prompts(subPrompts);
        env.setMessage(best.confirmMessage + "。请回复「确定」以执行。");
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
        intent.setCode(session.intentDef.code);
        intent.setName(session.intentDef.name);
        intent.setConfidence(1.0);
        intent.setSlots(session.slots);
        env.setIntent(intent);
        env.setSub_prompts(session.subPrompts);

        // Java顺序调度: 逐个执行子Prompt, 前序输出作为后续Prompt的上下文
        boolean allSuccess = true;
        StringBuilder prevContext = new StringBuilder();
        for (SubPrompt sp : session.subPrompts) {
            SubPromptDef def = session.intentDef.find(sp.getId());
            long spStart = System.currentTimeMillis();
            sp.setStatus("RUNNING");
            try {
                SubPrompt.Output output = new SubPrompt.Output();
                if (def != null && StringUtils.isNotBlank(def.action)) {
                    // ACTION型子Prompt: 调用真实业务方法
                    executeAction(def.action, ctx, session, sp, output);
                } else {
                    // AI型子Prompt: 模板填充后调用AI服务
                    String prompt = def == null ? sp.getName() : fillTemplate(def.template, session.question, session.slots, prevContext);
                    sp.setPrompt(prompt);

                    Map<String, Object> aiParams = new HashMap<>();
                    aiParams.put("query", prompt);
                    aiParams.put("collection", "rag_zdh");
                    aiParams.put("user_id", ctx.getProductCode() + "_" + ctx.getOwner());
                    aiParams.put("top_k", 1);

                    String ask = HttpUtil.builder()
                            .retryCount(0)
                            .socketTimeout(1000 * 60)
                            .connectionTimeout(1000 * 60)
                            .connectionRequestTimeout(1000 * 60)
                            .postJSON(ConfigUtil.getValue(ConfigUtil.ZDH_RAG_URL), JsonUtil.formatJsonString(aiParams));

                    String text = "";
                    try {
                        com.zyc.zdh.entity.RagResponse response = JsonUtil.toJavaBean(ask, com.zyc.zdh.entity.RagResponse.class);
                        if (response != null && response.getData() != null) {
                            text = response.getData().getAnswer();
                        }
                    } catch (Exception e) {
                        LogUtil.warn(this.getClass(), "子Prompt响应解析失败: " + e.getMessage());
                    }

                    output.setText(text == null ? "" : text);
                    output.setData(extractJson(text));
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
    private void executeAction(String action, UserContext ctx, CommandSession session, SubPrompt sp,
                               SubPrompt.Output output) throws Exception {
        if ("ETL_TASK_PAGE_QUERY".equals(action)) {
            executeEtlTaskPageQuery(ctx, session, sp, output);
            return;
        }
        throw new Exception("未实现的业务动作码: " + action);
    }

    /**
     * 意图码ETL_TASK_PAGE_QUERY实现: 单源ETL任务分页查询
     * 与/etl_task_list_by_page共用同一service入口(内部含数据权限过滤)
     * 槽位: etl_context(任务描述关键字) file_name(数据源关键字) limit(每页条数) offset(偏移量) page_no(页码, 优先于offset换算)
     */
    private void executeEtlTaskPageQuery(UserContext ctx, CommandSession session, SubPrompt sp,
                                         SubPrompt.Output output) throws Exception {
        Map<String, String> slots = session.slots;
        String etlContext = blankToNull(slots.get("etl_context"));
        String fileName = blankToNull(slots.get("file_name"));

        int limit = parsePageInt(slots.get("limit"), 10, 50);
        int offset = parsePageInt(slots.get("offset"), 0, Integer.MAX_VALUE);
        int pageNo = parsePageInt(slots.get("page_no"), 1, Integer.MAX_VALUE);
        if (pageNo > 1 && offset <= 0) {
            offset = (pageNo - 1) * limit;
        }

        // 真实业务调用: 分页查询单源ETL任务
        PageResult<List<EtlTaskInfo>> pageResult =
                zdhEtlService.selectByParamsByPage(ctx, etlContext, fileName, null, null, limit, offset);

        List<EtlTaskInfo> rows = pageResult != null && pageResult.getRows() != null
                ? pageResult.getRows() : new ArrayList<EtlTaskInfo>();
        int total = pageResult != null ? pageResult.getTotal() : 0;

        // 标准结构: data承载原始分页数据, text承载可读摘要
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("action", "ETL_TASK_PAGE_QUERY");
        data.put("total", total);
        data.put("limit", limit);
        data.put("offset", offset);
        data.put("row_count", rows.size());
        StringBuilder text = new StringBuilder();
        text.append("共").append(total).append("条任务, 当前页返回").append(rows.size()).append("条");
        int cap = Math.min(rows.size(), 20);
        List<Map<String, Object>> rowMaps = new ArrayList<>();
        if (cap > 0) {
            text.append(":\n");
        }
        for (int i = 0; i < cap; i++) {
            EtlTaskInfo task = rows.get(i);
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", task.getId());
            row.put("etl_context", task.getEtl_context());
            row.put("file_name", task.getData_sources_file_name_input());
            row.put("product_code", task.getProduct_code());
            row.put("dim_group", task.getDim_group());
            rowMaps.add(row);
            text.append(i + 1).append(". ").append(task.getEtl_context()).append("\n");
        }
        data.put("rows", rowMaps);

        // 补充分页参数到子Prompt输入快照
        Map<String, String> input = new LinkedHashMap<>();
        input.put("question", session.question == null ? "" : session.question);
        input.put("etl_context", etlContext == null ? "未提供" : etlContext);
        input.put("file_name", fileName == null ? "未提供" : fileName);
        input.put("limit", String.valueOf(limit));
        input.put("offset", String.valueOf(offset));
        input.put("page_no", String.valueOf(pageNo));
        sp.setInput(input);

        output.setText(text.toString().trim());
        output.setData(data);
    }

    private String blankToNull(String value) {
        return StringUtils.isBlank(value) ? null : value.trim();
    }

    /**
     * 从槽位文本中解析数字(如"10"/"每页10条"), 非法或越界时返回默认值
     */
    private int parsePageInt(String value, int defaultValue, int maxValue) {
        if (StringUtils.isBlank(value)) {
            return defaultValue;
        }
        java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("\\d+").matcher(value);
        if (!matcher.find()) {
            return defaultValue;
        }
        try {
            int parsed = Integer.parseInt(matcher.group());
            return Math.max(0, Math.min(parsed, maxValue));
        } catch (Exception e) {
            return defaultValue;
        }
    }

    /**
     * AI槽位抽取: 单个Prompt, 要求只输出JSON; 解析失败回退空槽位
     */
    private Map<String, String> extractSlots(IntentDef def, String question) {
        Map<String, String> slots = new LinkedHashMap<>();
        try {
            StringBuilder slotHint = new StringBuilder();
            for (String slot : def.slots) {
                if (slotHint.length() > 0) {
                    slotHint.append("\n");
                }
                slotHint.append("- ").append(slot).append(": ")
                        .append(SLOT_DESCS.getOrDefault(slot, "该槽位的值"));
            }
            String prompt = "你是意图槽位抽取器。从用户输入中抽取以下槽位的值:\n"
                    + slotHint + "\n"
                    + "抽取规则:\n"
                    + "1. 关键字类槽位(etl_context/file_name/content中的过滤条件等)只提取核心关键字本身, 不要复制整句话, 也不要包含「名称」「包含」「的」等修饰词。例如用户输入「帮我查找 名称 包含 sftp 的 单源ETL任务」, 则 etl_context=sftp。\n"
                    + "2. 数字类槽位(limit/offset/page_no)只输出纯数字。\n"
                    + "3. 用户没有提到的槽位输出空字符串。\n"
                    + "只输出一个JSON对象, 不要输出其他任何文字。用户输入: " + question;

            Map<String, Object> aiParams = new HashMap<>();
            aiParams.put("query", prompt);
            aiParams.put("collection", "rag_zdh");
            aiParams.put("user_id", "command_dispatch");
            aiParams.put("top_k", 1);

            String ask = HttpUtil.builder()
                    .retryCount(0)
                    .socketTimeout(1000 * 60)
                    .connectionTimeout(1000 * 60)
                    .connectionRequestTimeout(1000 * 60)
                    .postJSON(ConfigUtil.getValue(ConfigUtil.ZDH_RAG_URL), JsonUtil.formatJsonString(aiParams));

            String text = "";
            try {
                com.zyc.zdh.entity.RagResponse response = JsonUtil.toJavaBean(ask, com.zyc.zdh.entity.RagResponse.class);
                if (response != null && response.getData() != null) {
                    text = response.getData().getAnswer();
                }
            } catch (Exception e) {
                LogUtil.warn(this.getClass(), "槽位抽取响应解析失败: " + e.getMessage());
            }

            Map<String, Object> parsed = extractJson(text);
            for (String slot : def.slots) {
                Object value = parsed.get(slot);
                if (value != null && StringUtils.isNotBlank(String.valueOf(value))) {
                    String slotValue = String.valueOf(value);
                    // 关键字类槽位做确定性修正, 兜住AI整句误抽取
                    if ("etl_context".equals(slot) || "file_name".equals(slot)) {
                        slotValue = normalizeKeywordSlot(slotValue, question);
                    }
                    if (StringUtils.isNotBlank(slotValue)) {
                        slots.put(slot, slotValue);
                    }
                }
            }
        } catch (Exception e) {
            LogUtil.warn(this.getClass(), "槽位抽取失败, 使用空槽位兜底: " + e.getMessage());
        }
        return slots;
    }

    /**
     * 模板槽位填充: {question}=用户输入, {prev}=前序输出摘要, 其余按slots替换, 缺失填"未提供"
     */
    private String fillTemplate(String template, String question, Map<String, String> slots, StringBuilder prevContext) {
        String result = template
                .replace("{question}", question == null ? "" : question)
                .replace("{prev}", prevContext.length() == 0 ? "无" : prevContext.toString());
        StringBuilder out = new StringBuilder();
        int i = 0;
        while (i < result.length()) {
            char c = result.charAt(i);
            if (c == '{') {
                int close = result.indexOf('}', i);
                if (close > i) {
                    String name = result.substring(i + 1, close);
                    if (name.matches("[a-zA-Z_][a-zA-Z0-9_]*")) {
                        String value = slots.get(name);
                        out.append(StringUtils.isNotBlank(value) ? value : "未提供");
                        i = close + 1;
                        continue;
                    }
                }
            }
            out.append(c);
            i++;
        }
        return out.toString();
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

    private String intentSummary() {
        StringBuilder sb = new StringBuilder();
        for (IntentDef def : INTENTS.values()) {
            if (sb.length() > 0) {
                sb.append(" / ");
            }
            sb.append(def.name);
        }
        return sb.toString();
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
        IntentDef intentDef;
        String question;
        Map<String, String> slots;
        List<SubPrompt> subPrompts;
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
