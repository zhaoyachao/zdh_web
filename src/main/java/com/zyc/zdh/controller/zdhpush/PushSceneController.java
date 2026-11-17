package com.zyc.zdh.controller.zdhpush;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.controller.BaseController;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.PushSceneInfo;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.service.PushSceneService;
import com.zyc.zdh.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * 场景推送管理服务
 * 负责会话信息构建与请求转发, 数据权限校验与业务逻辑下沉至PushSceneService
 */
@Controller
public class PushSceneController extends BaseController {

    @Autowired
    private PushSceneService pushSceneService;

    /**
     * 场景推送列表首页
     */
    @RequestMapping(value = "/push_scene_index", method = RequestMethod.GET)
    public String push_scene_index() {
        return "push/push_scene_index";
    }

    /**
     * 场景推送新增/编辑首页(新标签页打开)
     */
    @RequestMapping(value = "/push_scene_add_index", method = RequestMethod.GET)
    public String push_scene_add_index() {
        return "push/push_scene_add_index";
    }

    /**
     * 场景推送列表
     */
    @SentinelResource(value = "push_scene_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_scene_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<PushSceneInfo>> push_scene_list(String context, String product_code, String scene_type) {
        try {
            List<PushSceneInfo> pushSceneInfos = pushSceneService.selectByParams(userContext(), context, product_code, scene_type);
            return ReturnInfo.buildSuccess(pushSceneInfos);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("场景推送列表查询失败", e);
        }
    }

    /**
     * 场景推送分页列表
     */
    @SentinelResource(value = "push_scene_list_by_page", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_scene_list_by_page", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PageResult<List<PushSceneInfo>>> push_scene_list_by_page(String context, String product_code, String scene_type, int limit, int offset) {
        try {
            PageResult<List<PushSceneInfo>> pageResult = pushSceneService.selectByParamsByPage(userContext(), context, product_code, scene_type, limit, offset);
            return ReturnInfo.buildSuccess(pageResult);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("场景推送列表分页查询失败", e);
        }
    }

    /**
     * 场景推送明细
     */
    @SentinelResource(value = "push_scene_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_scene_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PushSceneInfo> push_scene_detail(String id) {
        try {
            PushSceneInfo pushSceneInfo = pushSceneService.selectById(userContext(), id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", pushSceneInfo);
        } catch (Exception e) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 场景推送新增
     */
    @SentinelResource(value = "push_scene_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_scene_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PushSceneInfo> push_scene_add(PushSceneInfo pushSceneInfo) {
        try {
            return pushSceneService.addScene(userContext(), pushSceneInfo);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "新增失败", e);
        }
    }

    /**
     * 场景推送更新
     */
    @SentinelResource(value = "push_scene_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_scene_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PushSceneInfo> push_scene_update(PushSceneInfo pushSceneInfo) {
        try {
            return pushSceneService.updateScene(userContext(), pushSceneInfo);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }

    /**
     * 场景推送删除
     */
    @SentinelResource(value = "push_scene_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_scene_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo push_scene_delete(String[] ids) {
        try {
            pushSceneService.deleteScenes(userContext(), ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e.getMessage());
        }
    }
}
