package com.zyc.zdh.controller;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.entity.ParamInfo;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.service.ZdhParamService;
import com.zyc.zdh.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * 参数配置服务
 * 负责会话信息构建与请求转发, 数据权限校验与业务逻辑下沉至ZdhParamService
 */
@Controller
public class ZdhParamController extends BaseController {

    @Autowired
    private ZdhParamService zdhParamService;

    /**
     * 系统参数首页
     * @return
     */
    @RequestMapping("/param_index")
    public String param_index() {

        return "service/param_index";
    }

    /**
     * 系统参数新增首页
     * @return
     */
    @RequestMapping("/param_add_index")
    public String param_add_index() {

        return "service/param_add_index";
    }

    /**
     * 系统参数列表
     * @param param_context 关键字
     * @param version 版本号
     * @return
     */
    @SentinelResource(value = "param_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/param_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<ParamInfo>> param_list(String product_code, String param_context, String version) {
        try{
            List<ParamInfo> paramInfos = zdhParamService.list(userContext(), product_code, param_context, version);
            return ReturnInfo.buildSuccess(paramInfos);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("系统参数列表查询失败", e);
        }

    }

    /**
     * 系统参数明细
     * @param id id主键
     * @return
     */
    @SentinelResource(value = "param_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/param_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<ParamInfo> param_detail(String id) {
        try{
            ParamInfo paramInfo = zdhParamService.detail(userContext(), id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", paramInfo);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 系统参数新增
     * @param paramInfo
     * @return
     */
    @SentinelResource(value = "param_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/param_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo param_add(ParamInfo paramInfo) {
        try{
            zdhParamService.add(userContext(), paramInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "新增成功", null);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "新增失败", e);
        }
    }

    /**
     * 系统参数更新
     * @param paramInfo
     * @return
     */
    @SentinelResource(value = "param_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/param_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo param_update(ParamInfo paramInfo) {
        try{
            zdhParamService.update(userContext(), paramInfo);
            //改动后邮件通知
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", null);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }

    /**
     * 系统参数删除
     * @param ids id数组
     * @return
     */
    @SentinelResource(value = "param_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/param_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo param_delete(String[] ids) {
        try {
            zdhParamService.delete(userContext(), ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e);
        }
    }

    /**
     * 系统参数写入缓存
     * @param ids id数组
     * @return
     */
    @SentinelResource(value = "param_to_redis", blockHandler = "handleReturn")
    @RequestMapping(value = "/param_to_redis", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo param_to_redis(String[] ids) {
        try{
            zdhParamService.toRedis(userContext(), ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", null);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }

    /**
     * 参数合并
     * 用于多版本参数上线后使用 比如 把默认版本参数同步到指定版本
     * @param id
     * @param version
     * @param is_delete
     * @return
     */
    @SentinelResource(value = "param_merge", blockHandler = "handleReturn")
    @RequestMapping(value = "/param_merge", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo param_merge(String id, String version, String is_delete) {
        try{
            zdhParamService.merge(userContext(), id, version, is_delete);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", null);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }

}
