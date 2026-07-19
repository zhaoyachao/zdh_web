package com.zyc.zdh.util;

import com.google.common.collect.Lists;
import com.zyc.zdh.entity.PageResult;

import java.util.List;

public class ListPageUtil {

    /**
     * List内存分页
     * @param list 原始全量数据
     * @param offset 开始下标,从0开始
     * @param limit 每页大小
     * @return 当前页数据
     */
    public static <T> List<T> page(List<T> list, int offset, int limit) {
        if (list == null || list.isEmpty()) {
            return list;
        }
        // 边界容错
        limit = Math.max(limit, 1);

        int total = list.size();
        int start = offset;
        // 超过总条数，返回空集合
        if (start >= total) {
            return Lists.newArrayList();
        }
        int end = Math.min(start + limit, total);
        // subList是视图，不生成新对象；如需独立新list new ArrayList<>(subList)
        return list.subList(start, end);
    }

    /**
     * 带分页信息返回（封装分页对象）
     */
    public static <T> PageResult<List<T>> pageWithInfo(List<T> list, int offset, int limit) {
        int total = list.size();
        List<T> rows =  page(list, offset, limit);
        PageResult<List<T>> pageResult=new PageResult<>();
        pageResult.setTotal(total);
        pageResult.setRows(rows);

        return pageResult;
    }
}