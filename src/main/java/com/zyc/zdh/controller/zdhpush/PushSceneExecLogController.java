package com.zyc.zdh.controller.zdhpush;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.controller.BaseController;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.PushSceneExecLog;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.service.PushSceneExecLogService;
import com.zyc.zdh.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * 场景推送配置表服务
 *
 * 使用权限控制需要PushSceneExecLog 继承BaseProductAuthInfo 或者 BaseProductAndDimGroupAuthInfo
 * 负责会话信息构建与请求转发, 数据权限校验与业务逻辑下沉至PushSceneExecLogService
 */
@Controller
public class PushSceneExecLogController extends BaseController {

    @Autowired
    private PushSceneExecLogService pushSceneExecLogService;

    /**
     * 场景推送配置表列表首页
     * @return
     */
    @RequestMapping(value = "/push_scene_exec_log_index", method = RequestMethod.GET)
    public String push_scene_exec_log_index() {

        return "push/push_scene_exec_log_index";
    }

    /**
     * 场景推送配置表列表
     * @param context 关键字
     * @param product_code 产品
     * @return
     */
    @SentinelResource(value = "push_scene_exec_log_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_scene_exec_log_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<PushSceneExecLog>> push_scene_exec_log_list(String context, String product_code) {
        try{
            List<PushSceneExecLog> pushSceneExecLogs = pushSceneExecLogService.selectByParams(userContext(), context, product_code);
            return ReturnInfo.buildSuccess(pushSceneExecLogs);
        }catch(Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("场景推送配置表列表查询失败", e);
        }

    }


    /**
    * 场景推送配置表分页列表
    * @param context 关键字
    * @param product_code 产品code
    * @param limit 分页大小
    * @param offset 分页下标
    * @return
    */
    @SentinelResource(value = "push_scene_exec_log_list_by_page", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_scene_exec_log_list_by_page", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PageResult<List<PushSceneExecLog>>> push_scene_exec_log_list_by_page(String context,String product_code, int limit, int offset) {
        try{
            PageResult<List<PushSceneExecLog>> pageResult = pushSceneExecLogService.selectByParamsByPage(userContext(), context, product_code, limit, offset);
            return ReturnInfo.buildSuccess(pageResult);
        }catch(Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("场景推送配置表列表分页查询失败", e);
        }

    }

    /**
     * 场景推送配置表新增首页
     * @return
     */
    @RequestMapping(value = "/push_scene_exec_log_add_index", method = RequestMethod.GET)
    public String push_scene_exec_log_add_index() {

        return "push/push_scene_exec_log_add_index";
    }

    /**
     * 场景推送配置表明细
     * @param id 主键ID
     * @return
     */
    @SentinelResource(value = "push_scene_exec_log_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_scene_exec_log_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PushSceneExecLog> push_scene_exec_log_detail(String id) {
        try {
            PushSceneExecLog pushSceneExecLog = pushSceneExecLogService.selectById(userContext(), id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", pushSceneExecLog);
        } catch (Exception e) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 场景推送配置表更新
     * @param pushSceneExecLog
     * @return
     */
    @SentinelResource(value = "push_scene_exec_log_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_scene_exec_log_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PushSceneExecLog> push_scene_exec_log_update(PushSceneExecLog pushSceneExecLog) {
        try {
            pushSceneExecLog = pushSceneExecLogService.update(userContext(), pushSceneExecLog);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", pushSceneExecLog);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }


    /**
     * 场景推送配置表新增
     * @param pushSceneExecLog
     * @return
     */
    @SentinelResource(value = "push_scene_exec_log_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_scene_exec_log_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PushSceneExecLog> push_scene_exec_log_add(PushSceneExecLog pushSceneExecLog) {
        try {
            pushSceneExecLog = pushSceneExecLogService.add(userContext(), pushSceneExecLog);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "新增成功", pushSceneExecLog);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "新增失败", e);
        }
    }

    /**
     * 场景推送配置表删除
     * @param ids
     * @return
     */
    @SentinelResource(value = "push_scene_exec_log_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_scene_exec_log_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo push_scene_exec_log_delete(String[] ids) {
        try {
            pushSceneExecLogService.delete(userContext(), ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e.getMessage());
        }
    }
}
