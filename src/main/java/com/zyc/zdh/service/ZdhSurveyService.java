package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.SurveyInfo;

import java.util.List;
import java.util.Map;

/**
 * 问卷调研业务服务
 * 因com.zyc.zdh.survey.SurveyService已存在, 命名为ZdhSurveyService
 * 负责问卷列表/分页查询、问卷保存(含题目重建)、删除、预览数据获取及问卷统计
 * 用户账号及相关信息通过UserContext传入
 */
public interface ZdhSurveyService {

    /**
     * 查询所有问卷
     * @return
     */
    List<SurveyInfo> listAll() throws Exception;

    /**
     * 分页查询问卷列表
     * @param context 关键字(按问卷标题模糊)
     * @param product_code 产品code
     * @param limit 分页大小
     * @param offset 分页下标
     * @return
     */
    PageResult<List<SurveyInfo>> selectByParamsByPage(String context, String product_code, Integer limit, Integer offset) throws Exception;

    /**
     * 保存问卷(新增或更新, 并按传入题目重建题目列表)
     * @param ctx 用户上下文
     * @param request 问卷保存请求JSON串
     * @return 问卷id
     */
    String saveSurvey(UserContext ctx, String request) throws Exception;

    /**
     * 批量删除问卷及关联题目
     * @param ids 逗号分隔的问卷id串
     */
    void deleteSurveys(String ids) throws Exception;

    /**
     * 获取问卷预览数据(问卷标题/描述及题目列表)
     * @param id 问卷id
     * @return
     */
    Map<String, Object> getPage(String id) throws Exception;

    /**
     * 问卷统计(答题人数/各题型统计)
     * @param survey_id 问卷id
     * @return
     */
    Map<String, Object> statistics(String survey_id) throws Exception;
}
