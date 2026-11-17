package com.zyc.zdh.controller.zdhpush;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.controller.BaseController;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.entity.WechatMenuInfo;
import com.zyc.zdh.service.WechatMenuService;
import com.zyc.zdh.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * 微信菜单信息表服务
 *
 * 使用权限控制需要WechatMenuInfo 继承BaseProductAuthInfo 或者 BaseProductAndDimGroupAuthInfo
 */
@Controller
public class WechatMenuController extends BaseController {

    @Autowired
    private WechatMenuService wechatMenuService;

    private static final String MENU_TYPE_CUSTOM = "1";
    private static final String MENU_TYPE_CONDITIONAL = "2";
    /**
     * 微信菜单信息表列表首页
     * @return
     */
    @RequestMapping(value = "/wechat_menu_index", method = RequestMethod.GET)
    public String wechat_menu_index() {

        return "push/wechat_menu_index";
    }

    /**
     * 微信菜单信息表列表
     * @param context 关键字
     * @param product_code 产品
     * @return
     */
    @SentinelResource(value = "wechat_menu_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_menu_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<WechatMenuInfo>> wechat_menu_list(String context, String product_code) {
        try{
            List<WechatMenuInfo> wechatMenuInfos = wechatMenuService.list(userContext(), context, product_code);
            return ReturnInfo.buildSuccess(wechatMenuInfos);
        }catch(Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("微信菜单信息表列表查询失败", e);
        }

    }


    /**
    * 微信菜单信息表分页列表
    * @param context 关键字
    * @param product_code 产品code
    * @param limit 分页大小
    * @param offset 分页下标
    * @return
    */
    @SentinelResource(value = "wechat_menu_list_by_page", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_menu_list_by_page", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PageResult<List<WechatMenuInfo>>> wechat_menu_list_by_page(String context,String product_code, int limit, int offset) {
        try{
            PageResult<List<WechatMenuInfo>> pageResult = wechatMenuService.listByPage(userContext(), context, product_code, limit, offset);
            return ReturnInfo.buildSuccess(pageResult);
        }catch(Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("微信菜单信息表列表分页查询失败", e);
        }

    }

    /**
     * 微信菜单信息表新增首页
     * @return
     */
    @RequestMapping(value = "/wechat_menu_add_index", method = RequestMethod.GET)
    public String wechat_menu_add_index() {

        return "push/wechat_menu_add_index";
    }

    /**
     * 微信菜单信息配置页面
     * @return
     */
    @RequestMapping(value = "/wechat_menu_add_index2", method = RequestMethod.GET)
    public String wechat_menu_add_index2() {

        return "push/wechat_menu_add_index2";
    }

    /**
     * 微信菜单信息配置页面
     * @return
     */
    @RequestMapping(value = "/wechat_menu_add_index3", method = RequestMethod.GET)
    public String wechat_menu_add_index3() {

        return "push/wechat_menu_add_index3";
    }

    /**
     * 微信菜单信息表明细
     * @param id 主键ID
     * @return
     */
    @SentinelResource(value = "wechat_menu_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_menu_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<WechatMenuInfo> wechat_menu_detail(String id) {
        try {
            WechatMenuInfo wechatMenuInfo = wechatMenuService.detail(userContext(), id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", wechatMenuInfo);
        } catch (Exception e) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 微信菜单信息表更新
     * @param wechatMenuInfo
     * @return
     */
    @SentinelResource(value = "wechat_menu_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_menu_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<WechatMenuInfo> wechat_menu_update(WechatMenuInfo wechatMenuInfo) {
        try {
            WechatMenuInfo oldWechatMenuInfo = wechatMenuService.update(userContext(), wechatMenuInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", oldWechatMenuInfo);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }

    /**
     * 微信菜单信息表新增
     * @param wechatMenuInfo
     * @return
     */
    @SentinelResource(value = "wechat_menu_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_menu_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<WechatMenuInfo> wechat_menu_add(WechatMenuInfo wechatMenuInfo) {
        try {
            return wechatMenuService.add(userContext(), wechatMenuInfo);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "新增失败", e);
        }
    }


    /**
     * 微信菜单信息表删除
     * 删除微信自定义菜单,会同时删除所有的个性化菜单
     * 删除逻辑可不开放给用户,菜单可直接更新
     * @param ids
     * @return
     */
    @SentinelResource(value = "wechat_menu_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_menu_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo wechat_menu_delete(String[] ids) {
        try {
            return wechatMenuService.delete(userContext(), ids);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e.getMessage());
        }
    }

    /**
     * 微信菜单信息表更新
     * @param buttionTree
     * @return
     */
    @SentinelResource(value = "wechat_menu_add_node", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_menu_add_node", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<WechatMenuInfo> wechat_menu_add_node(WechatMenuInfo.ButtionTree buttionTree) {
        try {
            WechatMenuInfo oldWechatMenuInfo = wechatMenuService.addNode(userContext(), buttionTree);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", oldWechatMenuInfo);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }

    /**
     * 微信菜单信息表更新
     * @param buttionTree
     * @return
     */
    @SentinelResource(value = "wechat_menu_update_node", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_menu_update_node", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<WechatMenuInfo> wechat_menu_update_node(WechatMenuInfo.ButtionTree buttionTree, String node_id) {
        try {
            WechatMenuInfo oldWechatMenuInfo = wechatMenuService.updateNode(userContext(), buttionTree, node_id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", oldWechatMenuInfo);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }

    /**
     * 微信菜单信息表删除
     * @param id
     * @return
     */
    @SentinelResource(value = "wechat_menu_del_node", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_menu_del_node", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<WechatMenuInfo> wechat_menu_del_node(String id, String node_id) {
        try {
            WechatMenuInfo oldWechatMenuInfo = wechatMenuService.delNode(userContext(), id, node_id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", oldWechatMenuInfo);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }


    @SentinelResource(value = "wechat_menu_upload", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_menu_upload", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo wechat_menu_upload(String id) {
        try {
            return wechatMenuService.upload(userContext(), id);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "同步失败", e.getMessage());
        }
    }
}
