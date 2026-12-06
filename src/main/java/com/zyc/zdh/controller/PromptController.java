package com.zyc.zdh.controller;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.PromptTemplateInfo;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.service.PromptService;
import com.zyc.zdh.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * Prompt提示词管理服务
 * 负责提示词模板与标签的请求转发, 数据权限校验与业务逻辑下沉至PromptService
 */
@Controller
public class PromptController extends BaseController{

    @Autowired
    private PromptService promptService;


    /**
     * 提示词管理首页
     * @return
     */
    @RequestMapping("/prompt_index")
    public String prompt_index() {

        return "prompt/prompt_index";
    }

    /**
     * 提示词新增/编辑页面
     * @return
     */
    @RequestMapping("/prompt_add_index")
    public String prompt_add_index() {

        return "prompt/prompt_add_index";
    }


    /**
     * 新增提示词
     * @param promptTemplateInfo 提示词信息
     * @return
     */
    @SentinelResource(value = "prompt_add", blockHandler = "handleReturn")
    @RequestMapping(value="/prompt_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PromptTemplateInfo> prompt_add(PromptTemplateInfo promptTemplateInfo) {
        try{
            PromptTemplateInfo info = promptService.addPrompt(userContext(), promptTemplateInfo);
            return ReturnInfo.buildSuccess(info);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("提示词新增失败", e);
        }
    }

    /**
     * 更新提示词
     * @param promptTemplateInfo 提示词信息
     * @return
     */
    @SentinelResource(value = "prompt_update", blockHandler = "handleReturn")
    @RequestMapping(value="/prompt_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo prompt_update(PromptTemplateInfo promptTemplateInfo) {
        try{
            promptService.updatePrompt(userContext(), promptTemplateInfo);
            return ReturnInfo.buildSuccess();
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("提示词更新失败", e);
        }
    }

    /**
     * 批量删除提示词
     * @param ids id数组
     * @return
     */
    @SentinelResource(value = "prompt_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/prompt_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo prompt_delete(String[] ids) {
        try{
            promptService.deletePrompts(userContext(), ids);
            return ReturnInfo.buildSuccess();
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("提示词删除失败", e);
        }
    }

    /**
     * 获取提示词明细
     * @param id 主键ID
     * @return
     */
    @SentinelResource(value = "prompt_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/prompt_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PromptTemplateInfo> prompt_detail(String id) {
        try{
            PromptTemplateInfo info = promptService.detailPrompt(userContext(), id);
            return ReturnInfo.buildSuccess(info);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("提示词明细查询失败", e);
        }
    }

    /**
     * 根据条件分页查询提示词
     * @param prompt_name 提示词名称关键字
     * @param scene 场景
     * @param status 状态
     * @param tag_id 标签id
     * @param limit 分页大小
     * @param offset 偏移量
     * @return
     */
    @SentinelResource(value = "prompt_list_by_page", blockHandler = "handleReturn")
    @RequestMapping(value = "/prompt_list_by_page", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PageResult<List<PromptTemplateInfo>>> prompt_list_by_page(String prompt_name, String scene, String status, String tag_id, Integer limit, Integer offset) {
        try{
            PageResult<List<PromptTemplateInfo>> pageResult = promptService.listPromptByPage(userContext(), prompt_name, scene, status, tag_id, limit, offset);
            return ReturnInfo.buildSuccess(pageResult);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("提示词列表查询失败", e);
        }
    }

    /**
     * 根据编码查询启用状态且未删除的提示词(供调度系统取用)
     * @param prompt_code 提示词编码
     * @return
     */
    @SentinelResource(value = "prompt_select_by_code", blockHandler = "handleReturn")
    @RequestMapping(value = "/prompt_select_by_code", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PromptTemplateInfo> prompt_select_by_code(String prompt_code) {
        try{
            PromptTemplateInfo info = promptService.selectByCode(userContext(), prompt_code);
            return ReturnInfo.buildSuccess(info);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("提示词编码查询失败", e);
        }
    }
}
