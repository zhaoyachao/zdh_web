package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.ReturnInfo;

import java.util.List;
import java.util.Map;

/**
 * 血缘业务服务
 * 负责血缘上报、血缘关系生成、输入源模糊查询与数据血缘明细构建
 * 用户账号及相关信息通过UserContext传入
 */
public interface ZdhBloodSourceService {

    /**
     * 血缘上报(含产品权限校验)
     * @param ctx 用户上下文
     * @param product_code 产品code
     * @param context 上报上下文
     * @param data_sources_choose_input 输入数据源
     * @param data_sources_file_name_input 输入表/文件名
     * @param data_sources_choose_output 输出数据源
     * @param data_sources_file_name_output 输出表/文件名
     */
    void report(UserContext ctx, String product_code, String context, String data_sources_choose_input,
                String data_sources_file_name_input, String data_sources_choose_output,
                String data_sources_file_name_output) throws Exception;

    /**
     * 生成血缘关系(含产品权限校验)
     * @param ctx 用户上下文
     */
    void create(UserContext ctx) throws Exception;

    /**
     * 模糊查询输入源(按当前产品最新版本过滤)
     * @param ctx 用户上下文
     * @param input 表名/文件名
     * @return 查询结果
     */
    ReturnInfo<Object> list(UserContext ctx, String input) throws Exception;

    /**
     * 数据血缘明细(上游/下游血源树数据构建)
     * @param ctx 用户上下文
     * @param input 表名/文件名
     * @param input_md5 输入md5
     * @param level 血源深度
     * @param stream_type 上游/下游  1：上游,2：下游, 3：全部
     * @return 查询结果
     */
    ReturnInfo<List<Map<String, Object>>> detail(UserContext ctx, String input, String input_md5,
                                                 String level, String stream_type) throws Exception;
}
