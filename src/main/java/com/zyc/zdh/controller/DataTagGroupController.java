package com.zyc.zdh.controller;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.entity.DataTagGroupInfo;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.service.DataTagGroupService;
import com.zyc.zdh.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * 数据标识组服务
 * 2024-12-31 v5.6.0+版本废弃
 * 负责会话信息构建与请求转发, 数据权限校验与业务逻辑下沉至DataTagGroupService
 */
@Deprecated
@Controller
public class DataTagGroupController extends BaseController {


    @Autowired
    private DataTagGroupService dataTagGroupService;


    /**
     * 数据标识组首页
     * @return
     */
    @RequestMapping(value = "/data_tag_group_index", method = RequestMethod.GET)
    public String data_tag_group_index() {

        return "admin/data_tag_group_index";
    }

    /**
     * 数据标识组列表
     * @param tag_context 关键字
     * @param product_code 产品代码
     * @return
     */
    @SentinelResource(value = "data_tag_group_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/data_tag_group_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<DataTagGroupInfo>> data_tag_group_list(String tag_context, String product_code) {
        try{
            List<DataTagGroupInfo> dataTagGroupInfos = dataTagGroupService.selectByParams(userContext(), tag_context, product_code);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", dataTagGroupInfos);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }

    }


    /**
     * 数据标识组新增首页
     * @return
     */
    @RequestMapping(value = "/data_tag_group_add_index", method = RequestMethod.GET)
    public String data_tag_group_add_index() {

        return "admin/data_tag_group_add_index";
    }


    /**
     * 数据标识组明细
     * @param id 主键ID
     * @return
     */
    @SentinelResource(value = "data_tag_group_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/data_tag_group_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<DataTagGroupInfo> data_tag_group_detail(String id) {
        try {
            DataTagGroupInfo dataTagGroupInfo = dataTagGroupService.selectById(id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", dataTagGroupInfo);
        } catch (Exception e) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 数据标识组更新
     * @param dataTagGroupInfo
     * @return
     */
    @SentinelResource(value = "data_tag_group_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/data_tag_group_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<Object> data_tag_group_update(DataTagGroupInfo dataTagGroupInfo) {
        try {
            dataTagGroupService.update(userContext(), dataTagGroupInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }


    /**
     * 数据标识组新增
     * @param dataTagGroupInfo
     * @return
     */
    @SentinelResource(value = "data_tag_group_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/data_tag_group_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<Object> data_tag_group_add(DataTagGroupInfo dataTagGroupInfo) {
        try {
            dataTagGroupService.add(userContext(), dataTagGroupInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "新增成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "新增失败",e);
        }
    }

    /**
     * 数据标识组删除
     * @param ids id数组
     * @return
     */
    @SentinelResource(value = "data_tag_group_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/data_tag_group_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<Object> data_tag_group_delete(String[] ids) {
        try {
            dataTagGroupService.delete(userContext(), ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e);
        }
    }

}
