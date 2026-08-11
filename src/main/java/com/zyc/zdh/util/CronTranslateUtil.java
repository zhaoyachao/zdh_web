package com.zyc.zdh.util;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Cron表达式转为中文描述工具类
 * 支持：Quartz 6位表达式 秒 分 时 日 月 周
 * 支持符号：* , - / ?
 * 不支持：L W #
 */
public class CronTranslateUtil {

    private static final List<String> FIELD_NAME = Arrays.asList("秒", "分", "时", "日", "月", "星期");
    private static final int[] FIELD_MIN = {0, 0, 0, 1, 1, 1};
    private static final int[] FIELD_MAX = {59, 59, 23, 31, 12, 7};
    // 星期映射 Quartz:1=周一 ...7=周日
    private static final Map<Integer, String> WEEK_MAP = new HashMap<>();

    static {
        WEEK_MAP.put(1, "周一");
        WEEK_MAP.put(2, "周二");
        WEEK_MAP.put(3, "周三");
        WEEK_MAP.put(4, "周四");
        WEEK_MAP.put(5, "周五");
        WEEK_MAP.put(6, "周六");
        WEEK_MAP.put(7, "周日");
    }

    /**
     * 对外入口：转换cron为中文描述
     * @param cronExpr quartz 6位表达式
     * @return 中文描述，表达式非法返回null
     */
    public static String translate(String cronExpr) {
        if (cronExpr == null || cronExpr.isEmpty()) {
            return null;
        }
        String[] parts = cronExpr.trim().split("\\s+");
        if (parts.length != 6) {
            return null;
        }
        try {
            return buildDesc(parts);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 构建描述文本
     */
    private static String buildDesc(String[] parts) {
        String secStr = parts[0];
        String minStr = parts[1];
        String hourStr = parts[2];
        String dayStr = parts[3];
        String monthStr = parts[4];
        String weekStr = parts[5];

        StringBuilder sb = new StringBuilder();

        // 解析时分秒
        String secDesc = parseField(secStr, 0);
        String minDesc = parseField(minStr, 1);
        String hourDesc = parseField(hourStr, 2);

        // 日期、月份、星期
        String dayDesc = parseField(dayStr, 3);
        String monthDesc = parseField(monthStr, 4);
        String weekDesc = parseWeekField(weekStr);

        // 组装逻辑（简化自然语言）
        sb.append(monthDesc).append(dayDesc).append(weekDesc);
        sb.append(hourDesc).append(minDesc).append(secDesc);

        String result = sb.toString();
        // 简单美化，清理多余连接词
        result = result.replace("每月每一天每星期", "每天");
        result = result.replace("每月每一天", "每天");
        result = result.replace("每一天每星期", "每天");
        if (result.startsWith("每天")) {
            result = result.replace("每天每月", "每月");
        }
        return result;
    }

    /**
     * 通用字段解析（秒/分/时/日/月）
     * @param text 字段文本
     * @param index 域下标 0秒 1分 2时 3日 4月
     */
    private static String parseField(String text, int index) {
        String unit = FIELD_NAME.get(index);
        int min = FIELD_MIN[index];
        int max = FIELD_MAX[index];

        if ("*".equals(text)) {
            if (index == 0) return "每秒";
            if (index == 1) return "每分钟";
            if (index == 2) return "每小时";
            if (index == 3) return "每一天";
            if (index == 4) return "每月";
        }
        // 间隔 */n
        if (text.startsWith("*/")) {
            int step = Integer.parseInt(text.split("/")[1]);
            return String.format("每%d%s", step, unit);
        }
        // a/b
        if (text.contains("/") && !text.startsWith("*/")) {
            String[] arr = text.split("/");
            int start = Integer.parseInt(arr[0]);
            int step = Integer.parseInt(arr[1]);
            return String.format("从%d%s开始，每%d%s", start, unit, step, unit);
        }
        // 区间 a-b
        if (text.contains("-") && !text.contains(",")) {
            String[] arr = text.split("-");
            int start = Integer.parseInt(arr[0]);
            int end = Integer.parseInt(arr[1]);
            return String.format("%d~%d%s", start, end, unit);
        }
        // 枚举 a,b,c
        if (text.contains(",")) {
            List<Integer> nums = Arrays.stream(text.split(","))
                    .map(Integer::parseInt).collect(Collectors.toList());
            String numStr = nums.stream().map(String::valueOf).collect(Collectors.joining("、"));
            return String.format("%s%s", numStr, unit);
        }
        // 固定值
        int val = Integer.parseInt(text);
        return String.format("%d%s", val, unit);
    }

    /**
     * 单独处理星期域
     */
    private static String parseWeekField(String text) {
        if ("?".equals(text) || "*".equals(text)) {
            return "";
        }
        // 区间
        if (text.contains("-") && !text.contains(",")) {
            String[] arr = text.split("-");
            int s = Integer.parseInt(arr[0]);
            int e = Integer.parseInt(arr[1]);
            return getWeekName(s) + "至" + getWeekName(e);
        }
        // 枚举
        if (text.contains(",")) {
            String[] arr = text.split(",");
            List<String> names = new ArrayList<>();
            for (String s : arr) {
                names.add(getWeekName(Integer.parseInt(s)));
            }
            return String.join("、", names);
        }
        // 单个
        return getWeekName(Integer.parseInt(text));
    }

    private static String getWeekName(int num) {
        return WEEK_MAP.getOrDefault(num, "未知星期");
    }


    // ========== 测试 ==========
    public static void main(String[] args) {
        test("0 0 9 * * ?");
        test("0 30 18 ? * 1-5");
        test("0 */10 * * * ?");
        test("0 0 0 1 * ?");
        test("0 5 2 * * ?");
    }

    private static void test(String cron) {
        String desc = translate(cron);
        System.out.printf("cron: %-20s 释义: %s%n", cron, desc);
    }
}