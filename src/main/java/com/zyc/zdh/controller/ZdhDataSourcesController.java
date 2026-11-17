package com.zyc.zdh.controller;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.annotation.OperateLog;
import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.DataSourcesInfo;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.entity.User;
import com.zyc.zdh.service.ZdhDataSourcesService;
import com.zyc.zdh.util.Const;
import com.zyc.zdh.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * 数据源服务
 * 负责会话信息构建与请求转发, 数据权限校验与业务逻辑下沉至ZdhDataSourcesService
 */
@Controller
public class ZdhDataSourcesController extends BaseController{

    @Autowired
    private ZdhDataSourcesService zdhDataSourcesService;
    /**
     * 数据源列表首页
     * @return
     */
    @RequestMapping("/data_sources_index")
    public String data_sources_index() {

        return "etl/data_sources_index";
    }

    /**
     * 数
     * v5.6.0+版本废弃组标识权限
     * @return
     */
    @SentinelResource(value = "data_sources_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/data_sources_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<DataSourcesInfo>> data_sources_list(String product_code, String dim_group) {
        //获取数据权限
        try{
            List<DataSourcesInfo> list = zdhDataSourcesService.list(userContext(), product_code, dim_group);
            return ReturnInfo.buildSuccess(list);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("数据源列表查询失败",e);
        }

    }

    /**
     * 数据源列表(带参数)
     * @param data_source_context 数据源说明
     * @param data_source_type 数据源类型
     * @param url 连接串
     * @return
     */
    @OperateLog(ignore = true)
    @SentinelResource(value = "data_sources_list2", blockHandler = "handleReturn")
    @RequestMapping(value = "/data_sources_list2", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<DataSourcesInfo>> data_sources_list2(String data_source_context, String data_source_type, String url, String product_code, String dim_group) {

        try{
            List<DataSourcesInfo> list = zdhDataSourcesService.list2(userContext(), data_source_context, data_source_type, url, product_code, dim_group);
            return ReturnInfo.buildSuccess(list);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("数据源列表2查询失败",e);
        }

    }

    /**
     * 根据数据源id(主键)获取数据源
     * @param id id
     * @return
     */
    @SentinelResource(value = "data_sources_info", blockHandler = "handleReturn")
    @RequestMapping(value = "/data_sources_info", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<DataSourcesInfo> data_sources_info(String id) {
        try{
            DataSourcesInfo dataSourcesInfo = zdhDataSourcesService.info(userContext(), id);
            return ReturnInfo.buildSuccess(dataSourcesInfo);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("数据源信息查询失败",e);
        }
    }

    /**
     * 批量删除数据源
     * @param ids id数组
     * @return
     */
    @SentinelResource(value = "data_sources_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/data_sources_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<Object> deleteIds(String[] ids) {
        try{
            zdhDataSourcesService.deleteIds(userContext(), ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(),"删除成功", null);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(),"删除失败", e);
        }
    }

    /**
     * 数据源新增页面
     * @return
     */
    @RequestMapping("/data_sources_add_index")
    public String data_sources_add_index() {

        return "etl/data_sources_add_index";
    }

    /**
     * 新增数据源
     * @param dataSourcesInfo
     * @return
     */
    @SentinelResource(value = "data_sources_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/data_sources_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<Object> data_sources_add(DataSourcesInfo dataSourcesInfo, String check_password) {
        try{
            zdhDataSourcesService.add(userContext(), dataSourcesInfo, check_password);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(),"新增成功", null);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(),"新增失败", e);
        }
    }

    /**
     * 更新数据源
     * @param dataSourcesInfo
     * @return
     */
    @SentinelResource(value = "data_sources_update", blockHandler = "handleReturn")
    @RequestMapping(value="/data_sources_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<Object> data_sources_update(DataSourcesInfo dataSourcesInfo, String check_password) {
        try{
            zdhDataSourcesService.update(userContext(), dataSourcesInfo, check_password);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(),"更新成功", null);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(),"更新失败", e);
        }

    }

    /**
     * 获取所有的数据源类型
     * @return
     */
    @SentinelResource(value = "data_sources_type", blockHandler = "handleReturn")
    @RequestMapping(value = "/data_sources_type", method = RequestMethod.GET)
    @ResponseBody
    public ReturnInfo<List<String>> data_sources_type() {
        try{
            List<String> result = zdhDataSourcesService.selectTypes();
            return ReturnInfo.buildSuccess(result);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError(e);
        }
    }


    /**
     * 测试数据源联通性
     * @param dataSourcesInfo
     * @return
     */
    @SentinelResource(value = "test_connect", blockHandler = "handleReturn")
    @RequestMapping(value = "/test_connect", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<Object> test_connect(DataSourcesInfo dataSourcesInfo) {
        try{
            String failData = zdhDataSourcesService.testConnect(userContext(), dataSourcesInfo);
            if(failData != null){
                return ReturnInfo.build(RETURN_CODE.FAIL.getCode(),"测试连接失败", failData);
            }
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(),"测试连接成功", null);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(),"测试连接失败", e);
        }
    }
}
