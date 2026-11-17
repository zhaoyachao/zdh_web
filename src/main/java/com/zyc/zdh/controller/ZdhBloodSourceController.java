package com.zyc.zdh.controller;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.entity.User;
import com.zyc.zdh.service.ZdhBloodSourceService;
import com.zyc.zdh.util.Const;
import com.zyc.zdh.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;
import java.util.Map;

/**
 * 血缘服务
 * 负责会话信息构建与请求转发, 数据权限校验与业务逻辑下沉至ZdhBloodSourceService
 */
@Controller
public class ZdhBloodSourceController extends BaseController{

    @Autowired
    private ZdhBloodSourceService zdhBloodSourceService;

    /**
     * 血缘首页
     * @return
     */
    @RequestMapping("/blood_source_index")
    public String etl_task_jdbc_index() {

        return "etl/blood_source_index";
    }

    /**
     * 血缘分析首页
     * @return
     */
    @RequestMapping("/blood_source_detail_index")
    public String blood_source_detail_index() {

        return "etl/blood_source_detail_index";
    }

    /**
     * 血缘上报首页
     * @return
     */
    @RequestMapping("/blood_source_report_index")
    public String blood_source_report_index() {

        return "etl/blood_source_report_index";
    }

    /**
     * 血缘上报
     * @return
     */
    @SentinelResource(value = "blood_source_report", blockHandler = "handleReturn")
    @RequestMapping(value = "/blood_source_report", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<String> blood_source_report(String product_code,String context, String data_sources_choose_input, String data_sources_file_name_input, String data_sources_choose_output,String data_sources_file_name_output) {
        try{
            zdhBloodSourceService.report(userContext(), product_code, context, data_sources_choose_input, data_sources_file_name_input, data_sources_choose_output, data_sources_file_name_output);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("上报失败",e);
        }

        return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(),"上报完成", null);
    }

    /**
     * 生成血缘关系
     * @return
     */
    @SentinelResource(value = "blood_source_create", blockHandler = "handleReturn")
    @RequestMapping(value = "/blood_source_create", method = RequestMethod.GET, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<Object> blood_source_create() {
        try{
            zdhBloodSourceService.create(userContext());
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(),"生成血源关系", null);
        }catch (Exception e){
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(),"生成血源关系失败", e);
        }
    }

    /**
     * 模糊查询输入源
     * @param input 表名/文件名
     * @return
     */
    @SentinelResource(value = "blood_source_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/blood_source_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<Object> blood_source_list(String input) {

        try{
            return zdhBloodSourceService.list(userContext(), input);
        }catch (Exception e){
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }

    }

    /**
     * 数据血缘明细
     * @param input 表名/文件名
     * @param level 血源深度
     * @param stream_type 上游/下游  1：上游,2：下游, 3：全部
     * @return
     */
    @SentinelResource(value = "blood_source_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/blood_source_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<Map<String, Object>>> blood_source_detail(String input, String input_md5, String level, String stream_type) {
        try{
            return zdhBloodSourceService.detail(userContext(), input, input_md5, level, stream_type);
        }catch (Exception e){
            return ReturnInfo.buildError(e.getMessage(), e);
        }
    }
}
