package com.zyc.zdh.controller;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.entity.SqlTaskInfo;
import com.zyc.zdh.service.ZdhSqlService;
import com.zyc.zdh.util.JsonUtil;
import com.zyc.zdh.util.LogUtil;
import org.apache.shiro.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;
import java.util.Map;

/**
 * spark sql服务
 * 负责会话信息构建与请求转发, 数据权限校验与业务逻辑下沉至ZdhSqlService
 */
@Controller
public class ZdhSqlController extends BaseController {

    @Autowired
    private ZdhSqlService zdhSqlService;
    /**
     * spark sql任务首页
     * @return
     */
    @RequestMapping("/sql_task_index")
    public String etl_task_ssh_index() {

        return "etl/sql_task_index";
    }

    /**
     * spark sql任务新增首页
     * @return
     */
    @RequestMapping("/sql_task_add_index")
    public String sql_task_add_index() {

        return "etl/sql_task_add_index";
    }


    /**
     * 模糊查询Sql任务
     *
     * @param sql_context sql任务说明
     * @param id          sql任务id
     * @return
     */
    @SentinelResource(value = "sql_task_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/sql_task_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<SqlTaskInfo>> sql_task_list(String sql_context, String id, String product_code, String dim_group) {

        try{
            List<SqlTaskInfo> sqlTaskInfos = zdhSqlService.listTasks(userContext(), sql_context, id, product_code, dim_group);
            return ReturnInfo.buildSuccess(sqlTaskInfos);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("sparksql任务列表", e);
        }

    }

    /**
     * 分页模糊查询Sql任务
     *
     * @param sql_context sql任务说明
     * @param id          sql任务id
     * @return
     */
    @SentinelResource(value = "sql_task_list_by_page", blockHandler = "handleReturn")
    @RequestMapping(value = "/sql_task_list_by_page", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PageResult<List<SqlTaskInfo>>> sql_task_list_by_page(String sql_context, String id, String product_code, String dim_group, Integer limit, Integer offset) {

        try{
            PageResult<List<SqlTaskInfo>> pageResult = zdhSqlService.listTasksByPage(userContext(), sql_context, id, product_code, dim_group, limit, offset);
            return ReturnInfo.buildSuccess(pageResult);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("sparksql任务列表", e);
        }

    }

    /**
     * 批量删除sql任务
     *
     * @param ids
     * @return
     */
    @SentinelResource(value = "sql_task_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/sql_task_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo sql_task_delete(String[] ids) {
        try {
            zdhSqlService.deleteTasks(userContext(), ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e);
        }
    }

    /**
     * 新增sql 任务
     *
     * @param sqlTaskInfo
     * @return
     */
    @SentinelResource(value = "sql_task_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/sql_task_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo sql_task_add(SqlTaskInfo sqlTaskInfo) {
        try {
            zdhSqlService.addTask(userContext(), sqlTaskInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "新增成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "新增失败", e);
        }
    }

    /**
     * 更新sql 任务
     *
     * @param sqlTaskInfo
     * @return
     */
    @SentinelResource(value = "sql_task_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/sql_task_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo sql_task_update(SqlTaskInfo sqlTaskInfo) {
        try {
            zdhSqlService.updateTask(userContext(), sqlTaskInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }


    /**
     * 加载元数据信息
     *
     * @return
     */
    @SentinelResource(value = "load_meta_databases", blockHandler = "handleReturn")
    @RequestMapping(value = "/load_meta_databases", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo load_meta_databases() {
        Map<String, Object> js = JsonUtil.createEmptyMap();
        if (!SecurityUtils.getSubject().isPermitted("function:load_meta_databases()")) {
            js.put("data", "您没有权限访问,请联系管理员添加权限");
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "您没有权限访问,请联系管理员添加权限", "您没有权限访问,请联系管理员添加权限");
        }
        try {
            zdhSqlService.syncMetaDatabases(userContext());
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "同步成功", null);

        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "同步失败", e);
        }
    }

    /**
     * 查询当前数据仓库的所有数据库
     *
     * @return
     */
    @SentinelResource(value = "show_databases", blockHandler = "handleReturn")
    @RequestMapping(value = "/show_databases", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<Map<String, Object>>> show_databases() {
        try {
            List<Map<String, Object>> jsa = zdhSqlService.showDatabases(userContext());
            return ReturnInfo.buildSuccess(jsa);

        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("查询数据仓库失败", e);
        }
    }


    /**
     * 获取表结构说明
     *
     * @param table
     * @return
     */
    @RequestMapping(value = "/desc_table", method = RequestMethod.GET)
    @ResponseBody
    public String desc_table(String table) throws Exception {

        return zdhSqlService.descTable(table);
    }

}
