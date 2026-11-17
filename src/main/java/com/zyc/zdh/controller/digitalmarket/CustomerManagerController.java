package com.zyc.zdh.controller.digitalmarket;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.controller.BaseController;
import com.zyc.zdh.entity.CustomerManagerInfo;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.service.CustomerManagerService;
import com.zyc.zdh.util.Const;
import com.zyc.zdh.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.util.List;

/**
 * 客户信息表服务
 * 负责会话信息构建与请求转发, 数据权限校验与业务逻辑下沉至CustomerManagerService
 */
@Controller
public class CustomerManagerController extends BaseController {

    @Autowired
    private CustomerManagerService customerManagerService;

    /**
     * 客户信息表列表首页
     * @return
     */
    @RequestMapping(value = "/customer_manager_index", method = RequestMethod.GET)
    public String customer_manager_index() {

        return "digitalmarket/customer_manager_index";
    }

    /**
     * 客户信息表列表
     * @param context 关键字
     * @param product_code 产品
     * @return
     */
    @SentinelResource(value = "customer_manager_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/customer_manager_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<CustomerManagerInfo>> customer_manager_list(String context, String product_code) {
        try{
            List<CustomerManagerInfo> customerManagerInfos = customerManagerService.selectByParams(userContext(), context, product_code);

            return ReturnInfo.buildSuccess(customerManagerInfos);
        }catch(Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("客户信息表列表查询失败", e);
        }

    }


    /**
    * 客户信息表分页列表
    * @param context 关键字
    * @param product_code 产品code
    * @param limit 分页大小
    * @param offset 分页下标
    * @return
    */
    @SentinelResource(value = "customer_manager_list_by_page", blockHandler = "handleReturn")
    @RequestMapping(value = "/customer_manager_list_by_page", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PageResult<List<CustomerManagerInfo>>> customer_manager_list_by_page(String context,String product_code, int limit, int offset) {
        try{
            PageResult<List<CustomerManagerInfo>> pageResult = customerManagerService.selectByParamsByPage(userContext(), context, product_code, limit, offset);

            return ReturnInfo.buildSuccess(pageResult);
        }catch(Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("客户信息表列表分页查询失败", e);
        }

    }

    /**
     * 客户信息表新增首页
     * @return
     */
    @RequestMapping(value = "/customer_manager_add_index", method = RequestMethod.GET)
    public String customer_manager_add_index() {

        return "digitalmarket/customer_manager_add_index";
    }

    /**
     * 客户信息表明细
     * @param id 主键ID
     * @return
     */
    @SentinelResource(value = "customer_manager_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/customer_manager_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<CustomerManagerInfo> customer_manager_detail(String id) {
        try {
            CustomerManagerInfo customerManagerInfo = customerManagerService.selectById(userContext(), id);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", customerManagerInfo);
        } catch (Exception e) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 客户信息表更新
     * @param customerManagerInfo
     * @return
     */
    @SentinelResource(value = "customer_manager_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/customer_manager_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<CustomerManagerInfo> customer_manager_update(CustomerManagerInfo customerManagerInfo) {
        try {
            CustomerManagerInfo result = customerManagerService.update(userContext(), customerManagerInfo);

            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", result);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }


    /**
     * 客户信息表新增
     * @param customerManagerInfo
     * @return
     */
    @SentinelResource(value = "customer_manager_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/customer_manager_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<CustomerManagerInfo> customer_manager_add(CustomerManagerInfo customerManagerInfo) {
        try {
            CustomerManagerInfo result = customerManagerService.add(userContext(), customerManagerInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "新增成功", result);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "新增失败", e);
        }
    }

    /**
     * 客户信息表删除
     * @param ids
     * @return
     */
    @SentinelResource(value = "customer_manager_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/customer_manager_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo customer_manager_delete(String[] ids) {
        try {
            customerManagerService.delete(userContext(), ids);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e.getMessage());
        }
    }


    /**
     * 客户信息表批量新增首页
     * @return
     */
    @RequestMapping(value = "/customer_manager_batchadd_index", method = RequestMethod.GET)
    public String customer_manager_batchadd_index() {

        return "digitalmarket/customer_manager_batchadd_index";
    }

    /**
     * 客户信息表批量新增
     * @param product_code
     * @param jar_files
     * @return
     */
    @SentinelResource(value = "customer_manager_batchadd", blockHandler = "handleReturn")
    @RequestMapping(value = "/customer_manager_batchadd", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<CustomerManagerInfo> customer_manager_batchadd(String product_code, MultipartFile jar_files) {
        try {
            CustomerManagerInfo result = customerManagerService.batchAdd(userContext(), product_code, jar_files);

            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "新增成功", result);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "新增失败", e);
        }
    }

    private void syncUpdate(){

    }

    /**
     * 下载模板
     * @param response
     */
    @RequestMapping(value = "/customer_manager_document_download", method = RequestMethod.GET, produces = "text/html;charset=UTF-8")
    @ResponseBody
    public void download_file(HttpServletResponse response) {

        String fileName = "客户批量上传模板.xlsx";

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
