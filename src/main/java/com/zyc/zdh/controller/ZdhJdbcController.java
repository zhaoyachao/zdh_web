package com.zyc.zdh.controller;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.entity.EtlTaskJdbcInfo;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.service.ZdhJdbcService;
import com.zyc.zdh.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * MPP jdbc服务
 * 负责会话信息构建与请求转发, 数据权限校验与业务逻辑下沉至ZdhJdbcService
 */
@Controller
public class ZdhJdbcController extends BaseController {

    @Autowired
    private ZdhJdbcService zdhJdbcService;

    /**
     * jdbc任务首页
     * @return
     */
    @RequestMapping("/etl_task_jdbc_index")
    public String etl_task_jdbc_index() {

        return "etl/etl_task_jdbc_index";
    }

    /**
     * jdbc任务新增首页
     * @return
     */
    @RequestMapping("/etl_task_jdbc_add_index")
    public String etl_task_jdbc_add_index() {

        return "etl/etl_task_jdbc_add_index";
    }


    /**
     * 模糊查询jdbc任务
     *
     * @param etl_context jdbc任务说明
     * @param id          jdbc任务id
     * @return
     */
    @SentinelResource(value = "etl_task_jdbc_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/etl_task_jdbc_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<EtlTaskJdbcInfo>> etl_task_jdbc_list(String etl_context, String id, String product_code, String dim_group) {

        try{
            List<EtlTaskJdbcInfo> etlTaskJdbcInfos = zdhJdbcService.listByParams(userContext(), etl_context, id, product_code, dim_group);
            return ReturnInfo.buildSuccess(etlTaskJdbcInfos);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("jdbc任务列表查询失败", e);
        }

    }

    /**
     * 模糊查询jdbc任务
     *
     * @param etl_context jdbc任务说明
     * @param id          jdbc任务id
     * @return
     */
    @SentinelResource(value = "etl_task_jdbc_list_by_page", blockHandler = "handleReturn")
    @RequestMapping(value = "/etl_task_jdbc_list_by_page", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PageResult<List<EtlTaskJdbcInfo>>> etl_task_jdbc_list_by_page(String etl_context, String id, String product_code, String dim_group, Integer limit, Integer offset) {

        try{
            PageResult<List<EtlTaskJdbcInfo>> pageResult = zdhJdbcService.listByParamsByPage(userContext(), etl_context, id, product_code, dim_group, limit, offset);
            return ReturnInfo.buildSuccess(pageResult);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("jdbc任务列表查询失败", e);
        }

    }

    /**
     * 批量删除sql任务
     *
     * @param ids id数组
     * @return
     */
    @SentinelResource(value = "etl_task_jdbc_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/etl_task_jdbc_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo etl_task_jdbc_delete(String[] ids) {
        try {
            zdhJdbcService.delete(userContext(), ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e);
        }
    }

    /**
     * 新增sql 任务
     *
     * @param etlTaskJdbcInfo
     * @return
     */
    @SentinelResource(value = "etl_task_jdbc_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/etl_task_jdbc_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo etl_task_jdbc_add(EtlTaskJdbcInfo etlTaskJdbcInfo) {
        try {
            zdhJdbcService.add(userContext(), etlTaskJdbcInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "新增成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "新增失败", e);
        }
    }

    /**
     * 更新sql 任务
     *
     * @param etlTaskJdbcInfo
     * @return
     */
    @SentinelResource(value = "etl_task_jdbc_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/etl_task_jdbc_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo etl_task_jdbc_update(EtlTaskJdbcInfo etlTaskJdbcInfo) {
        try {
            zdhJdbcService.update(userContext(), etlTaskJdbcInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }

}
