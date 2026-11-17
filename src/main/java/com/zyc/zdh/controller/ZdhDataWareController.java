package com.zyc.zdh.controller;


import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.ApplyAlarmInfo;
import com.zyc.zdh.entity.EnumInfo;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.entity.User;
import com.zyc.zdh.service.ZdhDataWareService;
import com.zyc.zdh.util.Const;
import com.zyc.zdh.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;

/**
 * 新数据仓库服务
 * 负责会话信息构建与请求转发, 数据权限校验与业务逻辑下沉至ZdhDataWareService
 */
@Controller
public class ZdhDataWareController extends BaseController {

    @Autowired
    private ZdhDataWareService zdhDataWareService;

    /**
     * 数据资产首页
     * @return
     */
    @RequestMapping("/data_ware_house_index_plus")
    public String data_ware_house_index_plus() {

        return "etl/data_ware_house_index_plus";
    }


    /**
     * 数据资产-查询列表
     * 获取已发布的数据
     * @param issue_context 关键字
     * @param current_page 当前页
     * @param label_params 数据标签,多个逗号分割
     * @param page_size 分页大小
     * @return
     */
    @SentinelResource(value = "data_ware_house_list6", blockHandler = "handleReturn")
    @RequestMapping(value = "/data_ware_house_list6", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<Map<String, Object>> data_ware_house_list6(String product_code, String issue_context,String current_page,String label_params,Integer  page_size) {
        try{
            Map<String, Object> jsonObject = zdhDataWareService.listDataWare(userContext(), product_code, issue_context, current_page, label_params, page_size);
            return ReturnInfo.buildSuccess(jsonObject);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("数据资产查询失败"+e.getMessage(), e);
        }
    }

    /**
     * 获取数据仓库标签参数
     * @return
     */
    @SentinelResource(value = "data_ware_house_label", blockHandler = "handleReturn")
    @RequestMapping(value = "/data_ware_house_label", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<EnumInfo>> data_ware_house_label() throws Exception {

        List<EnumInfo> enumInfos = zdhDataWareService.listLabels();

        return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(),"查询成功", enumInfos);
    }


    /**
     * 数据抽样
     * @param context
     * @param id 数据仓库发布唯一ID
     * @return
     * @throws Exception
     */
    @SentinelResource(value = "data_ware_house_sample", blockHandler = "handleReturn")
    @RequestMapping(value = "/data_ware_house_sample", method = RequestMethod.GET, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<Object> data_ware_house_sample(String context, String id) throws Exception {

        return zdhDataWareService.sample(userContext(), context, id);
    }


    /**
     * 导出数据
     * @param id
     * @param response
     * @return
     * @throws Exception
     */
    @SentinelResource(value = "data_ware_house_export", blockHandler = "handleReturn")
    @RequestMapping(value = "/data_ware_house_export", method = RequestMethod.GET, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<Object> data_ware_house_export(String id, HttpServletResponse response) throws Exception {

        return zdhDataWareService.export(userContext(), id, response);
    }

    /**
     * 获取当前数据的申请人列表
     * @param issue_id
     * @return
     */
    @SentinelResource(value = "data_ware_house_apply", blockHandler = "handleReturn")
    @RequestMapping(value = "/data_ware_house_apply", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<ApplyAlarmInfo>> data_ware_house_apply(String issue_id){

        try{
            List<ApplyAlarmInfo> applyAlarmInfos = zdhDataWareService.apply(issue_id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", applyAlarmInfos);

        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("查询申请组失败", e);
        }

    }

    /**
     * 通知下游页面
     * @return
     */
    @RequestMapping("/notice_downstream_email_index")
    public String notice_downstream_email_index() {

        return "etl/notice_downstream_email_index";
    }


    /**
     * 通知
     * @param id 发布数据唯一ID
     * @param subject 主题
     * @param context 内容
     * @return
     */
    @SentinelResource(value = "notice_downstream_email", blockHandler = "handleReturn")
    @RequestMapping(value = "/notice_downstream_email", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<ApplyAlarmInfo>> notice_downstream_email(String id, String subject, String context){

        try{
            List<ApplyAlarmInfo> applyAlarmInfos = zdhDataWareService.noticeDownstreamEmail(id, subject, context);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "发送成功", applyAlarmInfos);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "发送失败",e);
        }

    }
}
