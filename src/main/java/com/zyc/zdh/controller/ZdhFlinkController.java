package com.zyc.zdh.controller;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.dao.primary.EtlTaskFlinkMapper;
import com.zyc.zdh.dao.primary.EtlTaskUpdateLogsMapper;
import com.zyc.zdh.entity.*;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.service.ZdhPermissionService;
import com.zyc.zdh.util.Const;
import com.zyc.zdh.util.LogUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * FLINK采集服务
 */
@Controller
public class ZdhFlinkController extends BaseController {

    @Autowired
    private EtlTaskUpdateLogsMapper etlTaskUpdateLogsMapper;
    @Autowired
    private EtlTaskFlinkMapper etlTaskFlinkMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;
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
            List<EtlTaskFlinkInfo> sqlTaskInfos = new ArrayList<>();
            if(!StringUtils.isEmpty(sql_context)){
                sql_context=getLikeCondition(sql_context);
            }
            Map<String,List<String>> dimMap = dynamicPermissionByProductAndGroup(zdhPermissionService);
            sqlTaskInfos = etlTaskFlinkMapper.selectByParams(getOwner(), sql_context, id, product_code, dim_group, dimMap.get("product_codes"), dimMap.get("dim_groups"));
            dynamicAuth(zdhPermissionService, sqlTaskInfos);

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
            List<EtlTaskFlinkInfo> sqlTaskInfos = new ArrayList<>();
            if(!StringUtils.isEmpty(sql_context)){
                sql_context=getLikeCondition(sql_context);
            }
            Map<String,List<String>> dimMap = dynamicPermissionByProductAndGroup(zdhPermissionService);

            Integer total = etlTaskFlinkMapper.selectCountByParams(getOwner(), sql_context, id, product_code, dim_group, dimMap.get("product_codes"), dimMap.get("dim_groups"));

            sqlTaskInfos = etlTaskFlinkMapper.selectByParamsAndByPage(getOwner(), sql_context, id, product_code, dim_group, dimMap.get("product_codes"), dimMap.get("dim_groups"), limit, offset);
            dynamicAuth(zdhPermissionService, sqlTaskInfos);

            PageResult<List<EtlTaskFlinkInfo>> pageResult = new PageResult<>();
            pageResult.setTotal(total);
            pageResult.setRows(sqlTaskInfos);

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
    @Transactional(propagation= Propagation.NESTED)
    public ReturnInfo etl_task_flink_delete(String[] ids) {
        try {
            checkAttrPermissionByProductAndDimGroup(zdhPermissionService, etlTaskFlinkMapper, etlTaskFlinkMapper.getTable(), ids, getAttrDel());
            etlTaskFlinkMapper.deleteLogicByIds(etlTaskFlinkMapper.getTable(),ids, new Timestamp(System.currentTimeMillis()));
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
        } catch (Exception e) {
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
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
    @Transactional(propagation= Propagation.NESTED)
    public ReturnInfo etl_task_flink_add(EtlTaskFlinkInfo etlTaskFlinkInfo) {
        //String json_str=JsonUtil.formatJsonString(request.getParameterMap());
        try {
            String owner = getOwner();
            etlTaskFlinkInfo.setOwner(owner);
            etlTaskFlinkInfo.setId(SnowflakeIdWorker.getInstance().nextId() + "");
            etlTaskFlinkInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
            etlTaskFlinkInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
            etlTaskFlinkInfo.setIs_delete(Const.NOT_DELETE);

            checkAttrPermissionByProductAndDimGroup(zdhPermissionService, etlTaskFlinkInfo.getProduct_code(), etlTaskFlinkInfo.getDim_group(), getAttrAdd());

            etlTaskFlinkMapper.insertSelective(etlTaskFlinkInfo);


            if (etlTaskFlinkInfo.getUpdate_context() != null && !etlTaskFlinkInfo.getUpdate_context().equals("")) {
                //插入更新日志表
                EtlTaskUpdateLogs etlTaskUpdateLogs = new EtlTaskUpdateLogs();
                etlTaskUpdateLogs.setId(etlTaskFlinkInfo.getId());
                etlTaskUpdateLogs.setUpdate_context(etlTaskFlinkInfo.getUpdate_context());
                etlTaskUpdateLogs.setUpdate_time(new Timestamp(System.currentTimeMillis()));
                etlTaskUpdateLogs.setOwner(owner);
                etlTaskUpdateLogsMapper.insertSelective(etlTaskUpdateLogs);
            }
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "新增成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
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
    @Transactional(propagation= Propagation.NESTED)
    public ReturnInfo etl_task_flink_update(EtlTaskFlinkInfo etlTaskFlinkInfo) {
        //String json_str=JsonUtil.formatJsonString(request.getParameterMap());
        try {
            String owner = getOwner();
            etlTaskFlinkInfo.setOwner(owner);
            etlTaskFlinkInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
            etlTaskFlinkInfo.setIs_delete(Const.NOT_DELETE);

            EtlTaskFlinkInfo oldEtlTaskFlinkInfo = etlTaskFlinkMapper.selectByPrimaryKey(etlTaskFlinkInfo.getId());

            checkAttrPermissionByProductAndDimGroup(zdhPermissionService, etlTaskFlinkInfo.getProduct_code(), etlTaskFlinkInfo.getDim_group(), getAttrEdit());
            checkAttrPermissionByProductAndDimGroup(zdhPermissionService, oldEtlTaskFlinkInfo.getProduct_code(), oldEtlTaskFlinkInfo.getDim_group(), getAttrEdit());

            etlTaskFlinkMapper.updateByPrimaryKeySelective(etlTaskFlinkInfo);

            if (etlTaskFlinkInfo.getUpdate_context() != null && !etlTaskFlinkInfo.getUpdate_context().equals("")
                    && !etlTaskFlinkInfo.getUpdate_context().equals(oldEtlTaskFlinkInfo.getUpdate_context())) {
                //插入更新日志表
                EtlTaskUpdateLogs etlTaskUpdateLogs = new EtlTaskUpdateLogs();
                etlTaskUpdateLogs.setId(etlTaskFlinkInfo.getId());
                etlTaskUpdateLogs.setUpdate_context(etlTaskFlinkInfo.getUpdate_context());
                etlTaskUpdateLogs.setUpdate_time(new Timestamp(System.currentTimeMillis()));
                etlTaskUpdateLogs.setOwner(getOwner());
                etlTaskUpdateLogsMapper.insertSelective(etlTaskUpdateLogs);
            }
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }

}
