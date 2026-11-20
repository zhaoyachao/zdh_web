package com.zyc.zdh.controller;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.entity.DataTagInfo;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.service.DataTagService;
import com.zyc.zdh.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * 数据标识服务
 * 2024-12-31 v5.6.0+版本废弃
 * 负责会话信息构建与请求转发, 数据权限校验与业务逻辑下沉至DataTagService
 */
@Deprecated
@Controller
public class DataTagController extends BaseController {


    @Autowired
    private DataTagService dataTagService;

    /**
     * 数据标识首页
     * @return
     */
    @RequestMapping(value = "/data_tag_index", method = RequestMethod.GET)
    public String data_tag_index() {

        return "admin/data_tag_index";
    }

    /**
     * 数据标识列表
     * @param tag_context 关键字
     * @param product_code 产品code
     * @param limit
     * @param offset
     * @return
     */
    @SentinelResource(value = "data_tag_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/data_tag_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PageResult<List<DataTagInfo>>> data_tag_list(String tag_context, String product_code,int limit, int offset) {
        try{
            PageResult<List<DataTagInfo>> pageResult = dataTagService.selectByParamsByPage(userContext(), tag_context, product_code, limit, offset);
            return ReturnInfo.buildSuccess(pageResult);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError(e);
        }
    }

    /**
     * 根据产品代码获取数据标识
     * @param product_code 产品代码
     * @return
     */
    @SentinelResource(value = "data_tag_by_product_code", blockHandler = "handleReturn")
    @RequestMapping(value = "/data_tag_by_product_code", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<DataTagInfo>> data_tag_by_product_code(String product_code) {
        try{
            List<DataTagInfo> dataTagInfos = dataTagService.selectByProductCode(userContext(), product_code);
            return ReturnInfo.buildSuccess(dataTagInfos);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError(e);
        }
    }

    /**
     * 数据标识新增首页
     * @return
     */
    @RequestMapping(value = "/data_tag_add_index", method = RequestMethod.GET)
    public String data_tag_add_index() {

        return "admin/data_tag_add_index";
    }


    /**
     * 数据标识明细
     * @param id 主键ID
     * @return
     */
    @SentinelResource(value = "data_tag_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/data_tag_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<DataTagInfo> data_tag_detail(String id) {
        try {
            DataTagInfo dataTagInfo = dataTagService.selectById(userContext(), id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", dataTagInfo);
        } catch (Exception e) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 数据标识更新
     * @param dataTagInfo
     * @return
     */
    @SentinelResource(value = "data_tag_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/data_tag_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<DataTagInfo> data_tag_update(DataTagInfo dataTagInfo) {
        try {
            DataTagInfo updated = dataTagService.update(userContext(), dataTagInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", updated);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }


    /**
     * 数据标识新增
     * @param dataTagInfo
     * @return
     */
    @SentinelResource(value = "data_tag_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/data_tag_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<Object> data_tag_add(DataTagInfo dataTagInfo) {
        try {
            dataTagService.add(userContext(), dataTagInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "新增成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "新增失败", e);
        }
    }

    /**
     * 数据标识删除
     * @param ids id数组
     * @return
     */
    @SentinelResource(value = "data_tag_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/data_tag_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<Object> data_tag_delete(String[] ids) {
        try {
            dataTagService.delete(userContext(), ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e.getMessage());
        }
    }

}
