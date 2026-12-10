package com.zyc.zdh.controller;


import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.ProjectInfo;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.service.ProjectService;
import com.zyc.zdh.util.LogUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * 项目信息服务
 * 负责会话信息构建与请求转发, 数据权限校验与业务逻辑下沉至ProjectService
 */
@Controller
public class ProjectController extends BaseController {

    @Autowired
    private ProjectService projectService;

    /**
     * 项目信息列表首页
     * @return
     */
    @RequestMapping(value = "/project_index", method = RequestMethod.GET)
    public String project_index() {

        return "service/project_index";
    }

    /**
     * 项目信息列表
     * @param context 关键字
     * @param product_code 产品
     * @param dim_group 归属组
     * @return
     */
    @SentinelResource(value = "project_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/project_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<ProjectInfo>> project_list(String context, String product_code, String dim_group) {
        try{
            List<ProjectInfo> projectInfos = projectService.selectByParams(userContext(), context, product_code, dim_group);
            return ReturnInfo.buildSuccess(projectInfos);
        }catch(Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("项目信息列表查询失败", e);
        }

    }


    /**
    * 项目信息列表
    * @param context 关键字
    * @param product_code 产品code
    * @param dim_group 归属组code
    * @param limit 分页大小
    * @param offset 分页下标
    * @return
    */
    @SentinelResource(value = "project_list_by_page", blockHandler = "handleReturn")
    @RequestMapping(value = "/project_list_by_page", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PageResult<List<ProjectInfo>>> project_list_by_page(String context,String product_code, String dim_group, int limit, int offset) {
        try{
            PageResult<List<ProjectInfo>> pageResult = projectService.selectByParamsByPage(userContext(), context, product_code, dim_group, limit, offset);
            return ReturnInfo.buildSuccess(pageResult);
        }catch(Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("烽火台信息列表查询失败", e);
        }

    }

    /**
     * 项目信息新增首页
     * @return
     */
    @RequestMapping(value = "/project_add_index", method = RequestMethod.GET)
    public String project_add_index() {

        return "service/project_add_index";
    }

    /**
     * xx明细
     * @param id 主键ID
     * @return
     */
    @SentinelResource(value = "project_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/project_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<ProjectInfo> project_detail(String id) {
        try {
            if(StringUtils.isEmpty(id)){
                return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "项目信息为空", null);
            }
            ProjectInfo projectInfo = projectService.selectById(userContext(), id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", projectInfo);
        } catch (Exception e) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 项目信息更新
     * @param projectInfo
     * @param enum_value
     * @param enum_value_context
     * @return
     */
    @SentinelResource(value = "project_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/project_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<ProjectInfo> project_update(ProjectInfo projectInfo,String[] enum_value, String[] enum_value_context) {
        try {
            projectService.updateProject(userContext(), projectInfo, enum_value, enum_value_context);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", projectInfo);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }


    /**
     * 项目信息新增
     * @param projectInfo
     * @param enum_value
     * @param enum_value_context
     * @return
     */
    @SentinelResource(value = "project_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/project_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<ProjectInfo> project_add(ProjectInfo projectInfo,String[] enum_value, String[] enum_value_context) {
        try {
            projectService.addProject(userContext(), projectInfo, enum_value, enum_value_context);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "新增成功", projectInfo);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "新增失败", e);
        }
    }

    /**
     * 项目信息删除
     * @param ids
     * @return
     */
    @SentinelResource(value = "project_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/project_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo project_delete(String[] ids) {
        try {
            projectService.deleteProjects(userContext(), ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e.getMessage());
        }
    }
}
