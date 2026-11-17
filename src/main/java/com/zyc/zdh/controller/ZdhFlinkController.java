package com.zyc.zdh.controller;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.entity.EtlTaskFlinkInfo;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.service.ZdhFlinkService;
import com.zyc.zdh.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * FLINK采集服务
 * 负责会话信息构建与请求转发, 数据权限校验与业务逻辑下沉至ZdhFlinkService
 */
@Controller
public class ZdhFlinkController extends BaseController {

    @Autowired
    private ZdhFlinkService zdhFlinkService;

    /**
     * flink任务首页
     * @return
     */
    @RequestMapping("/etl_task_flink_index")
    public String etl_task_flink_index() {

        return "etl/etl_task_flink_index";
    }

    /**
     * flink任务新增首页
     * @return
     */
    @RequestMapping("/etl_task_flink_add_index")
    public String etl_task_flink_add_index() {

        return "etl/etl_task_flink_add_index";
    }

    /**
     * 模糊查询flink任务
     *
     * @param sql_context sql任务说明
     * @param id          sql任务id
     * @return
     */
    @SentinelResource(value = "etl_task_flink_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/etl_task_flink_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<EtlTaskFlinkInfo>> etl_task_flink_list(String sql_context, String id, String product_code, String dim_group) {

        try{
            List<EtlTaskFlinkInfo> sqlTaskInfos = zdhFlinkService.listByParams(userContext(), sql_context, id, product_code, dim_group);
            return ReturnInfo.buildSuccess(sqlTaskInfos);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("flink任务列表查询失败", e);
        }

    }

    /**
     * 模糊查询flink任务
     *
     * @param sql_context sql任务说明
     * @param id          sql任务id
     * @return
     */
    @SentinelResource(value = "etl_task_flink_list_by_page", blockHandler = "handleReturn")
    @RequestMapping(value = "/etl_task_flink_list_by_page", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PageResult<List<EtlTaskFlinkInfo>>> etl_task_flink_list_by_page(String sql_context, String id, String product_code, String dim_group, Integer limit, Integer offset) {

        try{
            PageResult<List<EtlTaskFlinkInfo>> pageResult = zdhFlinkService.listByParamsByPage(userContext(), sql_context, id, product_code, dim_group, limit, offset);
            return ReturnInfo.buildSuccess(pageResult);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("flink任务列表查询失败", e);
        }

    }

    /**
     * 批量删除sql任务
     *
     * @param ids id数组
     * @return
     */
    @SentinelResource(value = "etl_task_flink_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/etl_task_flink_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo etl_task_flink_delete(String[] ids) {
        try {
            zdhFlinkService.delete(userContext(), ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e);
        }
    }

    /**
     * 新增flink任务
     *
     * @param etlTaskFlinkInfo
     * @return
     */
    @SentinelResource(value = "etl_task_flink_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/etl_task_flink_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo etl_task_flink_add(EtlTaskFlinkInfo etlTaskFlinkInfo) {
        try {
            zdhFlinkService.add(userContext(), etlTaskFlinkInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "新增成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "新增失败", e);
        }
    }

    /**
     * 更新flink任务
     *
     * @param etlTaskFlinkInfo
     * @return
     */
    @SentinelResource(value = "etl_task_flink_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/etl_task_flink_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo etl_task_flink_update(EtlTaskFlinkInfo etlTaskFlinkInfo) {
        try {
            zdhFlinkService.update(userContext(), etlTaskFlinkInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }

}
