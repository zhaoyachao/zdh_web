package com.zyc.zdh.entity.command;

import java.util.List;
import java.util.Map;

/**
 * 业务指令标准输出结构(信封)
 * 场景=业务指令时, 意图路由/子Prompt执行/最终结果统一使用该结构返回,
 * 字段向后兼容: 新增字段不影响旧前端, 前端只渲染已识别的字段
 */
public class CommandEnvelope {

    /** 结构版本号, 为后续扩容做兼容 */
    private String version = "1.0";

    /** 场景标识, 当前固定 command */
    private String scenario = "command";

    /** 指令会话id, 跨两次请求(意图识别->确认执行)串联上下文 */
    private String session_id;

    /** 流转阶段: INTENT(意图识别完成) CONFIRM(待用户确认) RUNNING(执行中) DONE(执行完成) FAILED(执行失败) CLARIFY(需要澄清) */
    private String stage;

    /** 是否需要用户回复"确定"后才执行 */
    private Boolean need_confirm;

    /** 识别出的意图 */
    private Intent intent;

    /** 子Prompt执行明细 */
    private List<SubPrompt> sub_prompts;

    /** 面向用户的可读消息 */
    private String message;

    /** AI原始返回文本(便于排查/审计) */
    private String raw;

    /** 整体耗时(毫秒) */
    private Long cost_ms;

    public static class Intent {

        /** 意图编码, 如 etl_task_create */
        private String code;

        /** 意图名称 */
        private String name;

        /** 置信度 0~1 */
        private Double confidence;

        /** 槽位抽取结果, 如 {source, target, schedule} */
        private Map<String, String> slots;

        public String getCode() {
            return code;
        }

        public void setCode(String code) {
            this.code = code;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public Double getConfidence() {
            return confidence;
        }

        public void setConfidence(Double confidence) {
            this.confidence = confidence;
        }

        public Map<String, String> getSlots() {
            return slots;
        }

        public void setSlots(Map<String, String> slots) {
            this.slots = slots;
        }
    }

    public static class SubPrompt {

        /** 子Prompt唯一id */
        private String id;

        /** 子Prompt名称, 如 需求澄清/配置生成/计划生成 */
        private String name;

        /** 实际发送给AI的Prompt内容(槽位填充后) */
        private String prompt;

        /** 子Prompt的输入参数快照 */
        private Map<String, String> input;

        /** 子Prompt的输出: text为AI原文, data为从text中解析出的JSON(可能为空) */
        private Output output;

        /** 执行状态: PENDING RUNNING SUCCESS FAILED */
        private String status;

        /** 单个子Prompt耗时(毫秒) */
        private Long cost_ms;

        public static class Output {

            /** AI返回原文 */
            private String text;

            /** 从AI返回中解析出的结构化数据(如JSON配置草案), 可为空 */
            private Map<String, Object> data;

            public String getText() {
                return text;
            }

            public void setText(String text) {
                this.text = text;
            }

            public Map<String, Object> getData() {
                return data;
            }

            public void setData(Map<String, Object> data) {
                this.data = data;
            }
        }

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getPrompt() {
            return prompt;
        }

        public void setPrompt(String prompt) {
            this.prompt = prompt;
        }

        public Map<String, String> getInput() {
            return input;
        }

        public void setInput(Map<String, String> input) {
            this.input = input;
        }

        public Output getOutput() {
            return output;
        }

        public void setOutput(Output output) {
            this.output = output;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public Long getCost_ms() {
            return cost_ms;
        }

        public void setCost_ms(Long cost_ms) {
            this.cost_ms = cost_ms;
        }
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public String getScenario() {
        return scenario;
    }

    public void setScenario(String scenario) {
        this.scenario = scenario;
    }

    public String getSession_id() {
        return session_id;
    }

    public void setSession_id(String session_id) {
        this.session_id = session_id;
    }

    public String getStage() {
        return stage;
    }

    public void setStage(String stage) {
        this.stage = stage;
    }

    public Boolean getNeed_confirm() {
        return need_confirm;
    }

    public void setNeed_confirm(Boolean need_confirm) {
        this.need_confirm = need_confirm;
    }

    public Intent getIntent() {
        return intent;
    }

    public void setIntent(Intent intent) {
        this.intent = intent;
    }

    public List<SubPrompt> getSub_prompts() {
        return sub_prompts;
    }

    public void setSub_prompts(List<SubPrompt> sub_prompts) {
        this.sub_prompts = sub_prompts;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getRaw() {
        return raw;
    }

    public void setRaw(String raw) {
        this.raw = raw;
    }

    public Long getCost_ms() {
        return cost_ms;
    }

    public void setCost_ms(Long cost_ms) {
        this.cost_ms = cost_ms;
    }
}
