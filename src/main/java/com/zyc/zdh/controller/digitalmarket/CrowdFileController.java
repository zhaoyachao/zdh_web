package com.zyc.zdh.controller.digitalmarket;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.controller.BaseController;
import com.zyc.zdh.entity.CrowdFileInfo;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.service.CrowdFileService;
import com.zyc.zdh.util.Const;
import com.zyc.zdh.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.util.List;

/**
 * 智能营销-人群文件服务
 * 负责会话信息构建与请求转发, 数据权限校验与业务逻辑下沉至CrowdFileService
 */
@Controller
public class CrowdFileController extends BaseController {

    @Autowired
    private CrowdFileService crowdFileService;


    /**
     * 人群文件列表首页
     * @return
     */
    @RequestMapping(value = "/crowd_file_index", method = RequestMethod.GET)
    public String crowd_file_index() {

        return "digitalmarket/crowd_file_index";
    }

    /**
     * 过滤列表
     * @param file_name 关键字
     * @return
     */
    @SentinelResource(value = "crowd_file_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/crowd_file_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public  ReturnInfo<PageResult<List<CrowdFileInfo>>> crowd_file_list(String file_name,String product_code, String dim_group, int limit, int offset) {
        try{
            PageResult<List<CrowdFileInfo>> pageResult = crowdFileService.selectByParams(userContext(), file_name, product_code, dim_group, limit, offset);

            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", pageResult);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }

    }

    /**
     * 过滤新增首页
     * @return
     */
    @RequestMapping(value = "/crowd_file_add_index", method = RequestMethod.GET)
    public String crowd_file_add_index() {

        return "digitalmarket/crowd_file_add_index";
    }


    /**
     * 过滤明细
     * @param id 主键ID
     * @return
     */
    @SentinelResource(value = "crowd_file_detail2", blockHandler = "handleReturn")
    @RequestMapping(value = "/crowd_file_detail2", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<CrowdFileInfo> crowd_file_detail(String id) {
        try {
            CrowdFileInfo crowdFileInfo = crowdFileService.selectById(userContext(), id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", crowdFileInfo);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 过滤更新
     * @param crowdFileInfo
     * @return
     */
    @SentinelResource(value = "crowd_file_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/crowd_file_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<CrowdFileInfo> crowd_file_update(CrowdFileInfo crowdFileInfo) {
        try {
            CrowdFileInfo result = crowdFileService.update(userContext(), crowdFileInfo);

            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", result);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }


    /**
     * 过滤新增
     * 文件通过统一文件上传接口/file/upload上传,此处仅接收file_token
     * @param crowdFile
     * @param jar_file_token 文件token(由/file/upload接口返回)
     * @return
     */
    @SentinelResource(value = "crowd_file_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/crowd_file_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo crowd_file_add(CrowdFileInfo crowdFile, String jar_file_token) {
        try {
            crowdFileService.add(userContext(), crowdFile, jar_file_token);

            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "新增成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "新增失败", e);
        }
    }

    /**
     * 过滤删除
     * @param ids id数组
     * @return
     */
    @SentinelResource(value = "crowd_file_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/crowd_file_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo crowd_file_delete(String[] ids) {
        try {
            crowdFileService.delete(userContext(), ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e.getMessage());
        }
    }

    @SentinelResource(value = "crowd_file_refash2redis", blockHandler = "handleReturn")
    @RequestMapping(value = "/crowd_file_refash2redis", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo crowd_file_refash2redis(String id) {
        try {
            crowdFileService.refash2redis(userContext(), id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "同步成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "同步失败", e.getMessage());
        }
    }


    /**
     * 下载模板
     * @param response
     */
    @RequestMapping(value = "/crowd_file_document_download", method = RequestMethod.GET, produces = "text/html;charset=UTF-8")
    @ResponseBody
    public void download_file(HttpServletResponse response) {

        String fileName = "人群文件模板.xlsx";

        Resource resource = new ClassPathResource(fileName);

        File path = null;
        response.setHeader("content-type", "text/html;charset=UTF-8");
        response.setContentType("text/html;charset=UTF-8");
        try {
            response.setHeader("Content-Disposition", "attachment;filename=" + java.net.URLEncoder.encode(fileName, Const.UTF_8));
        } catch (UnsupportedEncodingException e2) {
            e2.printStackTrace();
        }
        byte[] buff = new byte[]{(byte) 0xEF, (byte) 0xBB, (byte) 0xBF};
        BufferedInputStream bis = null;
        OutputStream os = null;
        try {
            //本地文件
            path = resource.getFile();
            os = response.getOutputStream();
            bis = new BufferedInputStream(new FileInputStream(path));
            int i = bis.read(buff);
            while (i != -1) {
                os.write(buff, 0, buff.length);
                os.flush();
                i = bis.read(buff);
            }

        } catch (FileNotFoundException e) {
            LogUtil.error(this.getClass(), e);
        } catch (IOException e) {
            LogUtil.error(this.getClass(), e);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
        } finally {
            if (bis != null) {
                try {
                    bis.close();
                } catch (IOException e) {
                    LogUtil.error(this.getClass(), e);
                }
            }
        }
    }

}
