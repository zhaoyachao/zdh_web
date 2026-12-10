package com.zyc.zdh.controller.digitalmarket;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.controller.BaseController;
import com.zyc.zdh.entity.FunctionInfo;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.service.FunctionService;
import com.zyc.zdh.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * 函数信息服务
 * 负责会话信息构建与请求转发, 数据权限校验与业务逻辑下沉至FunctionService
 */
@Controller
public class FunctionController extends BaseController {

    @Autowired
    private FunctionService functionService;

    /**
     * 函数信息列表首页
     * @return
     */
    @RequestMapping(value = "/function_index", method = RequestMethod.GET)
    public String function_index() {

        return "digitalmarket/function_index";
    }

    /**
     * 函数表达式demo
     * @return
     */
    @RequestMapping(value = "/function_demo_index", method = RequestMethod.GET)
    public String function_demo_index() {

        return "digitalmarket/function_demo_index";
    }


    /**
     * 函数信息列表
     * @param context 关键字
     * @return
     */
    @SentinelResource(value = "function_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/function_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<FunctionInfo>> function_list(String context, String product_code) {
        try{
            List<FunctionInfo> functionInfos = functionService.selectByParams(userContext(), context, product_code);
            return ReturnInfo.buildSuccess(functionInfos);
        }catch(Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("函数信息列表查询失败", e);
        }

    }


    /**
    * 函数信息列表
    * @param context 关键字
    * @param product_code 产品code
    * @param limit 分页大小
    * @param offset 分页下标
    * @return
    */
    @SentinelResource(value = "function_list_by_page", blockHandler = "handleReturn")
    @RequestMapping(value = "/function_list_by_page", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PageResult<List<FunctionInfo>>> function_list_by_page(String context,String product_code, int limit, int offset) {
        try{
            PageResult<List<FunctionInfo>> pageResult = functionService.selectByParamsByPage(userContext(), context, product_code, limit, offset);
            return ReturnInfo.buildSuccess(pageResult);
        }catch(Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("烽火台信息列表查询失败", e);
        }

    }

    /**
     * 函数信息新增首页
     * @return
     */
    @RequestMapping(value = "/function_add_index", method = RequestMethod.GET)
    public String function_add_index() {

        return "digitalmarket/function_add_index";
    }

    /**
     * 函数测试首页
     * @return
     */
    @RequestMapping(value = "/function_execute_index", method = RequestMethod.GET)
    public String function_execute_index() {

        return "digitalmarket/function_execute_index";
    }

    /**
     * 函数明细页面
     * @return
     */
    @RequestMapping(value = "/function_detail2", method = RequestMethod.GET)
    public String function_detail2() {

        return "digitalmarket/function_detail2";
    }

    /**
     * xx明细
     * @param id 主键ID
     * @return
     */
    @RequestMapping(value = "/function_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<FunctionInfo> function_detail(String id) {
        try {
            FunctionInfo functionInfo = functionService.selectById(userContext(), id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", functionInfo);
        } catch (Exception e) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 函数信息更新
     * @param functionInfo
     * @return
     */
    @RequestMapping(value = "/function_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<FunctionInfo> function_update(FunctionInfo functionInfo, String[] param_code, String[] param_context, String[] param_type, String[] param_value) {
        try {
            FunctionInfo updated = functionService.update(userContext(), functionInfo, param_code, param_context, param_type, param_value);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", updated);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }


    /**
     * 函数信息新增
     * @param functionInfo
     * @return
     */
    @RequestMapping(value = "/function_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<FunctionInfo> function_add(FunctionInfo functionInfo, String[] param_code, String[] param_context, String[] param_type, String[] param_value) {
        try {
            FunctionInfo added = functionService.add(userContext(), functionInfo, param_code, param_context, param_type, param_value);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "新增成功", added);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "新增失败", e);
        }
    }

    /**
     * 函数信息删除
     * @param ids
     * @return
     */
    @RequestMapping(value = "/function_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo function_delete(String[] ids) {
        try {
            functionService.delete(userContext(), ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e.getMessage());
        }
    }


    /**
     * 根据code查询插件明细
     * @param function_name
     * @return
     */
    @SentinelResource(value = "function_detail_by_code", blockHandler = "handleReturn")
    @RequestMapping(value = "/function_detail_by_code", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<FunctionInfo> function_detail_by_code(String function_name, String product_code) {
        try {
            FunctionInfo functionInfo = functionService.selectByCode(userContext(), function_name, product_code);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", functionInfo);
        } catch (Exception e) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 函数测试
     * @param id
     * @return
     */
    @RequestMapping(value = "/function_execute", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo function_execute(String id, String[] param_value) {
        try {
            Object ret = functionService.execute(userContext(), id, param_value);
            return ReturnInfo.buildSuccess(ret);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "执行失败", e.getMessage());
        }
    }

}
