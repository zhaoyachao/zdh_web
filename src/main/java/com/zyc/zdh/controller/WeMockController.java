package com.zyc.zdh.controller;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.entity.*;
import com.zyc.zdh.service.WeMockService;
import com.zyc.zdh.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;
import java.util.Map;

/**
 * mock数据服务
 * 负责会话信息构建与请求转发, 数据权限校验与业务逻辑下沉至WeMockService
 */
@Controller
public class WeMockController extends BaseController{

    @Autowired
    private WeMockService weMockService;

    /**
     * mock数据首页
     * @return
     */
    @RequestMapping("/wemock_index")
    public String wemock_index() {
        return "wemock/wemock_index";
    }

    /**
     * mock数据新增页面
     * @return
     */
    @RequestMapping("/wemock_jstree_add_index")
    public String wemock_add_index() {

        return "wemock/wemock_jstree_add_index";
    }


    /**
     * wemock获取树形节点
     * @param product_code 产品code
     * @return
     */
    @SentinelResource(value = "wemock_jstree_node", blockHandler = "handleReturn")
    @RequestMapping(value = "/wemock_jstree_node", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<WeMockTreeInfo>> wemock_jstree_node(String product_code) {

        try{
            List<WeMockTreeInfo> weMockTreeInfos = weMockService.selectTreeNodes(userContext(), product_code);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", weMockTreeInfos);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * wemock增加根
     * @param wmti mock树形信息
     * @return
     */
    @SentinelResource(value = "wemock_add_root_node", blockHandler = "handleReturn")
    @RequestMapping(value = "/wemock_add_root_node", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<Object> wemock_add_root_node(WeMockTreeInfo wmti) {
        try {
            return weMockService.addRootNode(userContext(), wmti);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), e.getMessage(), getBaseException(e));
        }

    }


    /**
     * 根据主键获取mock资源信息
     * @param id 主键ID
     * @return
     */
    @SentinelResource(value = "wemock_jstree_get_node", blockHandler = "handleReturn")
    @RequestMapping(value = "/wemock_jstree_get_node",method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<WeMockTreeInfo> wemock_jstree_get_node(String id) {
        try{
            WeMockTreeInfo weMockTreeInfo = weMockService.selectNodeById(userContext(), id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", weMockTreeInfo);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }

    }

    /**
     * mock数据更新
     * @param wmti
     * @return
     */
    @SentinelResource(value = "wemock_update_node", blockHandler = "handleReturn")
    @RequestMapping(value = "/wemock_update_node", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<WeMockTreeInfo> wemock_update_node(WeMockTreeInfo wmti) {

        try{
            return weMockService.updateNode(userContext(), wmti);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }

    /**
     * mock数据新增
     * @param wmti
     * @return
     */
    @SentinelResource(value = "wemock_add_node", blockHandler = "handleReturn")
    @RequestMapping(value = "/wemock_add_node", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<WeMockTreeInfo> wemock_add_node(WeMockTreeInfo wmti) {

        try{
            return weMockService.addNode(userContext(), wmti);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "新增失败", e);
        }
    }

    /**
     * mock数据删除
     * @param id 主键ID
     * @return
     */
    @SentinelResource(value = "wemock_del_node", blockHandler = "handleReturn")
    @RequestMapping(value = "/wemock_del_node", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo wemock_del_node(String id) {

        try {
            weMockService.deleteNode(userContext(), id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", "");
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), e.getMessage(), getBaseException(e));
        }

    }

    /**
     * 更新资源层级
     * @param id 资源ID
     * @param parent_id 资源父ID
     * @param level 资源层级
     * @return
     */
    @SentinelResource(value = "wemock_update_parent", blockHandler = "handleReturn")
    @RequestMapping(value = "/wemock_update_parent", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<Object> wemock_update_parent(String id, String parent_id, String level) {
        try {
            weMockService.updateParent(userContext(), id, parent_id, level);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), RETURN_CODE.SUCCESS.getDesc(), getBaseException());
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), e.getMessage(), getBaseException(e));
        }
    }


    /**
     * wemock获取mock数据明细 todo 待改造
     * @param mock_tree_id 树形节点,部门ID
     * @param limit 分页大小
     * @param offset 起始下标
     * @return
     */
    @SentinelResource(value = "wemock_data_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/wemock_data_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PageResult<List<WeMockDataInfo>>> wemock_data_list(String mock_tree_id, int limit, int offset, String wemock_context) {

        try{
            PageResult<List<WeMockDataInfo>> pageResult = weMockService.selectDataByParams(userContext(), mock_tree_id, limit, offset, wemock_context);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", pageResult);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }


    /**
     * mock数据-配置信息页面
     * @return
     */
    @RequestMapping("/wemock_data_add_index")
    public String wemock_data_add_index() {

        return "wemock/wemock_data_add_index";
    }


    /**
     * mock数据-信息明细
     * @param id 主键
     * @return
     */
    @SentinelResource(value = "wemock_data_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/wemock_data_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<WeMockDataInfo> wemock_data_detail(String id) {

        try{
            WeMockDataInfo weMockDataInfo = weMockService.selectDataById(userContext(), id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", weMockDataInfo);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * mock数据-新增配置
     * @param weMockDataInfo
     * @return
     */
    @SentinelResource(value = "wemock_data_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/wemock_data_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<WeMockDataInfo> wemock_data_add(WeMockDataInfo weMockDataInfo) {

        try{
            WeMockDataInfo result = weMockService.addData(userContext(), weMockDataInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", result);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }


    /**
     * mock数据-更新配置
     * @param weMockDataInfo
     * @return
     */
    @SentinelResource(value = "wemock_data_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/wemock_data_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<WeMockDataInfo> wemock_data_update(WeMockDataInfo weMockDataInfo) {

        try{
            WeMockDataInfo result = weMockService.updateData(userContext(), weMockDataInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", result);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * mock数据-删除配置
     * @param ids
     * @return
     */
    @SentinelResource(value = "wemock_data_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/wemock_data_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<String> wemock_data_delete(String[] ids) {

        try{
            weMockService.deleteData(userContext(), ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", "");
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e);
        }
    }


    /**
     * mock数据-短链生成页面
     * @return
     */
    @RequestMapping("/short_url_index")
    public String short_url_generator() {
        return "wemock/short_url_index";
    }

    /**
     * 短链生成
     * @param param 参数，可以是URL链接或文本内容
     * @param content 内容参数，当param不是URL时使用此参数
     * @param use_cache 是否使用缓存
     * @return
     */
    @SentinelResource(value = "short_url_generator", blockHandler = "handleReturn")
    @RequestMapping(value = "/short_url_generator", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<Map<String, Object>> short_url_generator(String param, String content, String use_cache) {
        try{
            Map<String, Object> map = weMockService.shortUrlGenerator(param, content, use_cache);
            return ReturnInfo.buildSuccess(map);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError(e);
        }
    }
}
