package com.zyc.zdh.controller;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.annotation.White;
import com.zyc.zdh.entity.EveryDayNotice;
import com.zyc.zdh.entity.LoginBaseInfo;
import com.zyc.zdh.entity.NoticeInfo;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.entity.ZdhNginx;
import com.zyc.zdh.service.SystemService;
import com.zyc.zdh.util.ConfigUtil;
import com.zyc.zdh.util.Const;
import com.zyc.zdh.util.LogUtil;
import org.quartz.TriggerUtils;
import org.quartz.impl.triggers.CronTriggerImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 系统服务
 * 负责会话信息构建与请求转发, 数据权限校验与业务逻辑下沉至SystemService
 */
@Controller
public class SystemController extends BaseController{

    @Autowired
    private SystemService systemService;

//    @RequestMapping(value = "/{url}", method = RequestMethod.GET, produces = "text/html;charset=UTF-8")
//    public String dynApiDemo2(@PathVariable("url") String url) {
//        System.out.println(url);
//        return "404";
//    }

    /**
     * 获取平台名称
     * @return
     */
    @SentinelResource(value = "get_platform_name", blockHandler = "handleReturn")
    @RequestMapping(value = "/get_platform_name", method = RequestMethod.GET, produces = "application/json;charset=UTF-8")
    @ResponseBody
    @White
    public ReturnInfo<LoginBaseInfo> get_platform_name() {
        LoginBaseInfo loginBaseInfo=new LoginBaseInfo();
        loginBaseInfo.setPlatform_name("ZDH数据平台");
        loginBaseInfo.setBackground_image("img/b7.jpeg");
        try{
            Object o = ConfigUtil.getParamUtil().getValue(ConfigUtil.getProductCode(), Const.ZDH_PLATFORM_NAME);
            if(o!=null){
                loginBaseInfo.setPlatform_name(o.toString());
            }
            Object o1 = ConfigUtil.getParamUtil().getValue(ConfigUtil.getProductCode(), Const.ZDH_BACKGROUND_IMAGE);
            if(o1!=null){
                loginBaseInfo.setBackground_image(o1.toString());
            }
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", loginBaseInfo);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "异常,返回默认配置", loginBaseInfo);
        }

    }


    /**
     * 帮助页
     * @return
     */
    @RequestMapping(value = "/zdh_help", method = RequestMethod.GET)
    public String zdh_help() {

        return "etl/zdh_help";
    }

    /**
     * quartz表达式页面
     * @return
     */
    @RequestMapping(value = "/cron", method = RequestMethod.GET)
    public String cron() {

        return "cron/cron";
    }

    /**
     * 文件服务器设置页面
     * @return
     */
    @RequestMapping(value = "/file_manager", method = RequestMethod.GET)
    public String file_manager() {

        return "file_manager";
    }

    /**
     * 获取文件服务器
     * @return
     * @throws Exception
     */
    @SentinelResource(value = "getFileManager", blockHandler = "handleReturn")
    @RequestMapping(value = "/getFileManager", method = RequestMethod.POST , produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<ZdhNginx> getFileManager() throws Exception {
        try{
            ZdhNginx zdhNginx = systemService.getFileManager(userContext());
            return ReturnInfo.buildSuccess(zdhNginx);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError(e);
        }
    }

    /**
     * 文件服务器信息更新
     * @param zdhNginx
     * @return
     * @throws Exception
     */
    @SentinelResource(value = "file_manager_up", blockHandler = "handleReturn")
    @RequestMapping(value = "/file_manager_up", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<String> file_manager_up(ZdhNginx zdhNginx) throws Exception {
        try{
            systemService.updateFileManager(userContext(), zdhNginx);
            return ReturnInfo.buildSuccess("200");
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError(e);
        }
    }

    /**
     * 系统通知信息
     * @return
     * @throws Exception
     */
    @SentinelResource(value = "notice_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/notice_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<Map<String,Object>> notice() throws Exception {
        Map<String,Object> map = systemService.listNotice(userContext());
        return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(),"查询完成", map);
    }

    /**
     * 删除系统任务
     * @return
     */
    @SentinelResource(value = "del_system_job", blockHandler = "handleReturn")
    @RequestMapping(value = "/del_system_job", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    @Deprecated
    public ReturnInfo<String> del_system_job(){
        return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "当前功能已废弃,可使用调度管理=>调度器功能代替", "当前功能已废弃");
    }

    /**
     * 通知信息详情页面
     * @return
     */
    @RequestMapping(value = "/notice_detail_index", method = RequestMethod.GET)
    public String notice_detail_index() {

        return "admin/notice_detail_index";
    }

    /**
     * 通知信息明细
     * @param id 主键ID
     * @return
     */
    @SentinelResource(value = "notice_message", blockHandler = "handleReturn")
    @RequestMapping(value = "/notice_message", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<NoticeInfo> notice_message(String id) {
        try{
            NoticeInfo ni = systemService.noticeMessage(id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", ni);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }

    }

    /**
     * 通知首页
     * @return
     */
    @RequestMapping(value = "/notice_index", method = RequestMethod.GET)
    public String notice_index() {

        return "admin/notice_index";
    }

    /**
     * 通知信息列表
     * @param message 关键字
     * @param limit 分页大小
     * @param offset 分页开始下标
     * @return
     * @throws Exception
     */
    @SentinelResource(value = "notice_list2", blockHandler = "handleReturn")
    @RequestMapping(value = "/notice_list2", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PageResult<List<NoticeInfo>>> notice2(String message, int limit, int offset) throws Exception {
        try{
            PageResult<List<NoticeInfo>> pageResult = systemService.selectNoticeByPage(userContext(), message, limit, offset);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", pageResult);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 删除通知信息
     * @param ids id数组
     * @return
     */
    @SentinelResource(value = "notice_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/notice_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<Object> notice_delete(String[] ids) {
        try{
            systemService.deleteNotices(ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e);
        }
    }

    /**
     * 通知信息标记已读
     * @param ids id数组
     * @param is_see 是否已读 true/false
     * @return
     */
    @SentinelResource(value = "notice_update_see", blockHandler = "handleReturn")
    @RequestMapping(value = "/notice_update_see", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<Object> notice_update_see(String[] ids) {
        try{
            systemService.updateNoticeSee(ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", null);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }


    /**
     * 使用帮助
     * @return
     */
    @RequestMapping("/readme")
    public String read_me() {

        return "read_me";
    }

    /**
     * 微智客 - 微信运营平台
     * @return
     */
    @RequestMapping("/weizhike")
    public String weizhike() {

        return "weizhike";
    }

    /**
     * PushX - 消息推送平台
     * @return
     */
    @RequestMapping("/pushx")
    public String pushx() {

        return "pushx";
    }

    /**
     * 数字化经营平台
     * @return
     */
    @RequestMapping("/jingying")
    public String jingying() {

        return "jingying";
    }

    /**
     * 问卷调研平台
     * @return
     */
    @RequestMapping("/wenjuan")
    public String wenjuan() {

        return "wenjuan";
    }


    /**
     * 解析quartz表达式
     * @param crontab
     * @return
     * @throws ParseException
     */
    @SentinelResource(value = "quartz-cron", blockHandler = "handleReturn")
    @RequestMapping(value = "quartz-cron", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<String>> cronExpression2executeDates(String crontab) throws ParseException {
        try{
            List<String> resultList = new ArrayList<String>() ;
            CronTriggerImpl cronTriggerImpl = new CronTriggerImpl();
            cronTriggerImpl.setCronExpression(crontab);//这里写要准备猜测的cron表达式
            List<Date> dates = TriggerUtils.computeFireTimes(cronTriggerImpl, null, 10);
            SimpleDateFormat dateFormat = new SimpleDateFormat(Const.DATE_TIME_FORMAT);
            for (Date date : dates) {
                resultList.add(dateFormat.format(date));
            }
            return ReturnInfo.buildSuccess(resultList);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError(e);
        }
    }


    /**
     * 系统登录通知页面
     * @return
     */
    @RequestMapping("/notice_update_index")
    public String notice_update_index() {

        return "admin/notice_update_index";
    }

    /**
     * 系统登录通知
     * @return
     */
    @SentinelResource(value = "every_day_notice", blockHandler = "handleReturn")
    @RequestMapping(value = "/every_day_notice", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<EveryDayNotice> every_day_notice(String product_code) {

        try{
            EveryDayNotice everyDayNotice = systemService.getEveryDayNotice(userContext(), product_code);
            if(everyDayNotice != null){
                return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "", everyDayNotice);
            }
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "暂无通知", null);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询通知失败", e);
        }
    }


    /**
     * 更新系统登录通知
     * @param product_code 产品code
     * @param msg 通知内容
     * @param show_type 1弹框,2文字,3不展示
     * @return
     */
    @SentinelResource(value = "notice_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/notice_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<String> notice_update(String product_code, String msg, String show_type) {
        try{
            systemService.updateEveryDayNotice(userContext(), product_code, msg, show_type);
            return ReturnInfo.buildSuccess("");
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError(e);
        }
    }


    /**
     * 获取当前系统版本
     * @return
     */
    @SentinelResource(value = "version", blockHandler = "handleReturn")
    @RequestMapping(value = "/version", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<String> version() {
        String version= ConfigUtil.getValue(ConfigUtil.VERSION,"");
        return  ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", "当前版本:"+version);
    }

}
