package com.zyc.zdh.controller;


import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.annotation.White;
import com.zyc.zdh.entity.ApplyInfo;
import com.zyc.zdh.entity.ApplyIssueInfo;
import com.zyc.zdh.entity.IssueDataInfo;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.service.ZdhIssueDataService;
import com.zyc.zdh.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * 数据仓库服务
 * 发布服务,申请服务
 * 负责会话信息构建与请求转发, 数据权限校验与业务逻辑下沉至ZdhIssueDataService
 */
@Controller
public class ZdhIssueDataController extends BaseController {

    @Autowired
    private ZdhIssueDataService zdhIssueDataService;

    /**
     * 数据发布首页
     * @return
     */
    @RequestMapping("/data_issue_index")
    public String data_issue_index() {

        return "etl/data_issue_index";
    }

    /**
     * 数据发布新增首页
     * @return
     */
    @RequestMapping("/data_issue_add_index")
    public String data_issue_add_index() {

        return "etl/data_issue_add_index";
    }

    /**
     * 数据集市查询首页
     *
     * @return
     */
    @RequestMapping("/data_ware_house_index")
    public String etl_task_index() {

        return "etl/data_ware_house_index";
    }

    /**
     * 数据已申请首页
     *
     * @return
     */
    @RequestMapping("/data_apply_index")
    public String data_apply_index() {

        return "etl/data_apply_index";
    }

    /**
     * 数据申请首页
     *
     * @return
     */
    @White
    @RequestMapping("/data_apply_add_index")
    public String data_apply_add_index() {

        return "etl/data_apply_add_index";
    }

    /**
     * 数据明细首页
     *
     * @return
     */
    @RequestMapping("/data_ware_house_detail_index")
    public String data_ware_house_detail_index() {

        return "etl/data_ware_house_detail_index";
    }


    /**
     * 根据id获取对应的数据明细
     *
     * @param id 发布数据ID
     * @return
     */
    @SentinelResource(value = "data_ware_house_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/data_ware_house_list", method=RequestMethod.POST,produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<IssueDataInfo> data_ware_house_list(String id) {
        try{
            IssueDataInfo idi = zdhIssueDataService.dataWareHouseDetail(userContext(), id);
            return ReturnInfo.buildSuccess(idi);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("数据集市任务列表查询失败", e);
        }
    }

    /**
     * 数据集市-查询列表
     * 获取有权限的产品线数据
     *
     * 根据条件模糊查询发布数据
     *
     * @param issue_context 关键字
     * @return
     */
    @SentinelResource(value = "data_ware_house_list2", blockHandler = "handleReturn")
    @RequestMapping(value = "/data_ware_house_list2",method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<IssueDataInfo>> data_ware_house_list2(String issue_context, String product_code) {
        try{
            List<IssueDataInfo> list = zdhIssueDataService.dataWareHouseList2(userContext(), issue_context, product_code);
            return ReturnInfo.buildSuccess(list);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("数据集市任务列表2查询失败"+e.getMessage(), e);
        }
    }

    /**
     * 数据发布-查询列表
     * 根据条件模糊查询发布数据源,查询有权限的产品
     *
     * @param issue_context
     * @param product_code 产品code
     * @return
     */
    @SentinelResource(value = "data_ware_house_list3", blockHandler = "handleReturn")
    @RequestMapping(value = "/data_ware_house_list3", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<IssueDataInfo>> data_ware_house_list3(String issue_context, String product_code) throws Exception {
        try{
            List<IssueDataInfo> list = zdhIssueDataService.dataWareHouseList3(userContext(), issue_context, product_code);
            return ReturnInfo.buildSuccess(list);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("数据集市任务列表3查询失败"+e.getMessage(), e);
        }
    }


    /**
     * 发布数据删除
     * @param id 主键ID
     * @return
     */
    @SentinelResource(value = "data_ware_house_del", blockHandler = "handleReturn")
    @RequestMapping(value = "/data_ware_house_del", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo data_ware_house_del(String id) {
        try {
            zdhIssueDataService.dataWareHouseDel(userContext(), id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e);
        }
    }


    /**
     * 发布数据表信息
     * 走审批流
     * 1 创建数据表-> 2 根据当前接口从功能资源列表查询绑定的审批事件 -> 3 根据审批事件查询所有审批节点 -> 4 创建审批流 -> 审批人在审批页面审批
     * @param issueDataInfo
     * @return
     */
    @SentinelResource(value = "issue_data_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/issue_data_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo issue_data_add(IssueDataInfo issueDataInfo) {
        try {
            String message = zdhIssueDataService.issueDataAdd(userContext(), issueDataInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), message, null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "新增失败", e);
        }
    }

    /**
     * 发布数据更新
     * @param issueDataInfo
     * @return
     */
    @SentinelResource(value = "issue_data_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/issue_data_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo issue_data_update(IssueDataInfo issueDataInfo) {
        try {
            zdhIssueDataService.issueDataUpdate(userContext(), issueDataInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", null);

        } catch (Exception e) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }

    }

    /**
     * 发布数据删除
     * @param ids id数组
     * @return
     */
    @SentinelResource(value = "issue_data_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/issue_data_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo issue_data_delete(String[] ids) {
        try {
            zdhIssueDataService.issueDataDelete(userContext(), ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e);
        }
    }


    /**
     * 申请数据表信息
     *
     * @param dim_group 申请组
     * @param issue_id 数据仓库发布数据id
     * @return
     */
    @SentinelResource(value = "data_apply_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/data_apply_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo data_apply_add(String product_code,String dim_group,String issue_id) {
        try {
            return zdhIssueDataService.dataApplyAdd(userContext(), product_code, dim_group, issue_id);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "申请失败", e);
        }

    }

    /**
     * 数据申请列表
     * @param product_code 产品code
     * @param apply_context 关键字
     * @return
     * @throws Exception
     */
    @SentinelResource(value = "data_apply_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/data_apply_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<ApplyInfo>> data_apply_list(String product_code, String apply_context) throws Exception {

        try{
            List<ApplyInfo> applyInfos = zdhIssueDataService.dataApplyList(userContext(), product_code, apply_context);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "获取申请列表成功", applyInfos);
        }catch (Exception e){
            return ReturnInfo.buildError("数据申请列表查询失败"+e.getMessage(), e);
        }

    }

    /**
     * 数据申请
     * @param apply_context 关键字
     * @return
     * @throws Exception
     */
    @SentinelResource(value = "data_apply_list2", blockHandler = "handleReturn")
    @RequestMapping(value = "/data_apply_list2", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<ApplyIssueInfo>> data_apply_list2(String apply_context, String product_code, String dim_group) throws Exception {

        List<ApplyIssueInfo> applyInfos = zdhIssueDataService.dataApplyList2(userContext(), apply_context, product_code, dim_group);
        return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "获取申请明细", applyInfos);
    }

    /**
     * 根据主键查询数据申请信息
     * @param id 申请任务主键ID
     * @return
     * @throws Exception
     */
    @SentinelResource(value = "data_apply_list3", blockHandler = "handleReturn")
    @RequestMapping(value = "/data_apply_list3", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<ApplyIssueInfo> data_apply_list3(String id) throws Exception {

        ApplyIssueInfo applyInfos = zdhIssueDataService.dataApplyList3(userContext(), id);
        return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "获取申请明细", applyInfos);
    }

    /**
     * 取消申请
     * @param id
     * @return
     */
    @SentinelResource(value = "data_apply_cancel", blockHandler = "handleReturn")
    @RequestMapping(value = "/data_apply_cancel", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<Object> data_apply_cancel(String id) {
        try {
            zdhIssueDataService.dataApplyCancel(userContext(), id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "撤销申请完成", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "撤销申请失败", e);
        }
    }

    /**
     * 审批列表
     *
     * @param apply_context 关键字
     * @return
     */
    @SentinelResource(value = "data_approve_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/data_approve_list", method = RequestMethod.GET, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<ApplyInfo>> data_approve_list(String apply_context) throws Exception {

        List<ApplyInfo> applyInfos = zdhIssueDataService.dataApproveList(userContext(), apply_context);
        return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "获取审批明细", applyInfos);
    }

    /**
     * 数据审批
     * @param id 申请任务ID
     * @param status 审批状态
     * @return
     */
    @SentinelResource(value = "data_approve", blockHandler = "handleReturn")
    @RequestMapping(value = "/data_approve", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo data_approve(String id, String status) {
        try {
            zdhIssueDataService.dataApprove(userContext(), id, status);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "审批流程结束", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "审批失败", e);
        }

    }

}
