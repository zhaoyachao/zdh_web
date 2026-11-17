package com.zyc.zdh.controller;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.entity.ZdhDownloadInfo;
import com.zyc.zdh.service.ZdhDownService;
import com.zyc.zdh.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 文件下载服务
 * 负责会话信息构建与请求转发, 数据权限校验与业务逻辑下沉至ZdhDownService
 */
@Controller
public class ZdhDownController extends BaseController{

    @Autowired
    private ZdhDownService zdhDownService;

    /**
     * 文件下载首页
     * @return
     */
    @RequestMapping(value = "/download_index", method = RequestMethod.GET)
    public String download_index() {

        return "etl/download_index";
    }

    /**
     * 文件下载列表
     * @param file_name 文件名
     * @return
     */
    @SentinelResource(value = "download_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/download_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<ZdhDownloadInfo>> download_list(String file_name) {
        try{
            List<ZdhDownloadInfo> list = zdhDownService.listDownloads(userContext(), file_name);
            return ReturnInfo.buildSuccess(list);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("文件下载列表查询失败", e);
        }

    }

    /**
     * 删除下载
     * @param ids
     * @return
     */
    @SentinelResource(value = "download_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/download_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo download_delete(String[] ids) {

        try{
            zdhDownService.deleteDownloads(userContext(), ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(),"删除成功", null);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(),"删除失败", e);
        }

    }


    /**
     * 下载文件
     * @param response
     * @param id 下载任务ID
     */
    @RequestMapping(value = "/download_file", method = RequestMethod.GET, produces = "text/html;charset=UTF-8")
    @ResponseBody
    public void download_file(HttpServletResponse response, String id) {
        try{
            zdhDownService.downloadFile(userContext(), response, id);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
        }
    }

}
