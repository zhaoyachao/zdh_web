package com.zyc.zdh.controller;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.entity.EnumInfo;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.service.ZdhEnumService;
import com.zyc.zdh.util.LogUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * 枚举服务
 * 负责会话信息构建与请求转发, 数据权限校验与业务逻辑下沉至ZdhEnumService
 */
@Controller
public class ZdhEnumController extends BaseController{

    @Autowired
    private ZdhEnumService zdhEnumService;


    /**
     * 枚举首页
     * @return
     */
    @RequestMapping("enum_index")
    public String enum_index() {

        return "service/enum_index";
    }

    /**
     * 获取枚举详情
     * @param id 主键
     * @return
     */
    @SentinelResource(value = "enum_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/enum_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<EnumInfo> enum_detail(String id) {
        try{
            EnumInfo enumInfo = zdhEnumService.selectById(userContext(), id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", enumInfo);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }

    }

    /**
     * 获取枚举列表
     * @param enum_context 关键字
     * @return
     */
    @SentinelResource(value = "enum_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/enum_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<EnumInfo>> enum_list(String enum_context, String product_code) {
        try{
            List<EnumInfo> list = zdhEnumService.selectByParams(userContext(), enum_context, product_code);
            return ReturnInfo.buildSuccess(list);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("枚举列表查询失败", e);
        }
    }

    /**
     * 批量删除枚举信息
     * @param ids 主键数组
     * @return
     */
    @SentinelResource(value = "enum_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/enum_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo enum_delete(String[] ids) {
        try{
            zdhEnumService.deleteTasks(userContext(), ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(),RETURN_CODE.SUCCESS.getDesc(), null);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(),e.getMessage(), null);
        }
    }

    /**
     * 枚举新增首页
     * @return
     */
    @RequestMapping("/enum_add_index")
    public String enum_add() {

        return "service/enum_add_index";
    }


    /**
     * 新增枚举
     * @param enumInfo
     * @param enum_value 枚举code
     * @param enum_value_context 枚举code说明
     * @return
     */
    @SentinelResource(value = "enum_add", blockHandler = "handleReturn")
    @RequestMapping(value="/enum_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo enum_add(EnumInfo enumInfo,String[] enum_value, String[] enum_value_context) {

        try{
            boolean duplicated = zdhEnumService.addEnum(userContext(), enumInfo, enum_value, enum_value_context);
            if(duplicated){
                return ReturnInfo.build(RETURN_CODE.FAIL.getCode(),"枚举code不唯一", enumInfo);
            }
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(),RETURN_CODE.SUCCESS.getDesc(), null);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(),e.getMessage(), null);
        }
    }




    /**
     * 枚举更新
     * @param enumInfo
     * @param enum_value 枚举code
     * @param enum_value_context 枚举code说明
     * @return
     */
    @SentinelResource(value = "enum_update", blockHandler = "handleReturn")
    @RequestMapping(value="/enum_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo enum_update(EnumInfo enumInfo,String[] enum_value, String[] enum_value_context) {
        try{
            zdhEnumService.updateEnum(userContext(), enumInfo, enum_value, enum_value_context);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(),RETURN_CODE.SUCCESS.getDesc(), null);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(),e.getMessage(), null);
        }
    }

    /**
     * 查询枚举
     * @param enum_code 枚举code
     * @return
     */
    @SentinelResource(value = "enum_by_code", blockHandler = "handleReturn")
    @RequestMapping(value = "/enum_by_code", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<EnumInfo> enum_by_code(String enum_code, String product_code) {
        try{
            if(StringUtils.isEmpty(enum_code)){
                return ReturnInfo.build(RETURN_CODE.FAIL.getCode(),"枚举code不可为空", null);
            }

            EnumInfo enumInfo = zdhEnumService.selectByCode(userContext(), enum_code, product_code);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(),"查询成功", enumInfo);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(),"查询失败", e);
        }

    }

}
