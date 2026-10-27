package com.zyc.zdh.controller.digitalmarket;

import cn.hutool.core.io.FileUtil;
import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.google.common.collect.Lists;
import com.zyc.zdh.controller.BaseController;
import com.zyc.zdh.dao.primary.CrowdFileMapper;
import com.zyc.zdh.entity.*;
import com.zyc.zdh.service.FileStorageFactory;
import com.zyc.zdh.service.ZdhPermissionService;
import com.zyc.zdh.shiro.RedisUtil;
import com.zyc.zdh.util.ConfigUtil;
import com.zyc.zdh.util.Const;
import com.zyc.zdh.util.LogUtil;
import com.zyc.zdh.util.ResoveExcel;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.session.RowBounds;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import tk.mybatis.mapper.entity.Example;

import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 智能营销-人群文件服务
 */
@Controller
public class CrowdFileController extends BaseController {

    @Autowired
    private CrowdFileMapper crowdFileMapper;

    @Autowired
    private ZdhPermissionService zdhPermissionService;

    @Autowired
    private RedisUtil redisUtil;

    @Autowired
    private FileStorageFactory fileStorageFactory;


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
            Example example=new Example(CrowdFileInfo.class);
            Example.Criteria criteria=example.createCriteria();
            criteria.andEqualTo("is_delete", Const.NOT_DELETE);

            //动态增加数据权限控制
            dynamicPermissionByProductAndGroup(zdhPermissionService, criteria);

            if(!StringUtils.isEmpty(product_code)){
                criteria.andEqualTo("product_code", product_code);
            }
            if(!StringUtils.isEmpty(dim_group)){
                criteria.andEqualTo("dim_group", dim_group);
            }

            Example.Criteria criteria2=example.createCriteria();
            if(!StringUtils.isEmpty(file_name)){
                criteria2.orLike("file_name", getLikeCondition(file_name));
                criteria2.orLike("file_url", getLikeCondition(file_name));
                example.and(criteria2);
            }

            example.setOrderByClause("id desc");

            RowBounds rowBounds=new RowBounds(offset,limit);
            int total = crowdFileMapper.selectCountByExample(example);

            List<CrowdFileInfo> crowdFileInfos = crowdFileMapper.selectByExampleAndRowBounds(example, rowBounds);
            dynamicAuth(zdhPermissionService, crowdFileInfos);

            PageResult<List<CrowdFileInfo>> pageResult=new PageResult<>();
            pageResult.setTotal(total);
            pageResult.setRows(crowdFileInfos);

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
            CrowdFileInfo crowdFileInfo = crowdFileMapper.selectByPrimaryKey(id);
            checkPermissionByProductAndDimGroup(zdhPermissionService, crowdFileInfo.getProduct_code(), crowdFileInfo.getDim_group());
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
    @Transactional(propagation= Propagation.NESTED)
    public ReturnInfo<CrowdFileInfo> crowd_file_update(CrowdFileInfo crowdFileInfo) {
        try {

            CrowdFileInfo oldCrowdFileInfo = crowdFileMapper.selectByPrimaryKey(crowdFileInfo.getId());

            checkAttrPermissionByProductAndDimGroup(zdhPermissionService, crowdFileInfo.getProduct_code(), crowdFileInfo.getDim_group(), getAttrEdit());
            checkAttrPermissionByProductAndDimGroup(zdhPermissionService, oldCrowdFileInfo.getProduct_code(), oldCrowdFileInfo.getDim_group(), getAttrEdit());

            //strategyGroupInfo.setRule_json(jsonArray.toJSONString());
            crowdFileInfo.setOwner(oldCrowdFileInfo.getOwner());
            crowdFileInfo.setCreate_time(oldCrowdFileInfo.getCreate_time());
            crowdFileInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
            crowdFileInfo.setIs_delete(Const.NOT_DELETE);
            crowdFileMapper.updateByPrimaryKeySelective(crowdFileInfo);

            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", crowdFileInfo);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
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
    @Transactional(propagation= Propagation.NESTED)
    public ReturnInfo crowd_file_add(CrowdFileInfo crowdFile, String jar_file_token) {
        try {

            crowdFile.setOwner(getOwner());
            crowdFile.setIs_delete(Const.NOT_DELETE);
            crowdFile.setCreate_time(new Timestamp(System.currentTimeMillis()));
            crowdFile.setUpdate_time(new Timestamp(System.currentTimeMillis()));

            checkAttrPermissionByProductAndDimGroup(zdhPermissionService, crowdFile.getProduct_code(), crowdFile.getDim_group(), getAttrAdd());

            if (StringUtils.isNotEmpty(jar_file_token)) {
                //通过token获取文件信息及内容
                FileStorageInfo storageInfo = fileStorageFactory.getByType(ConfigUtil.getValue(ConfigUtil.FILE_STORAGE_TYPE)).getByToken(jar_file_token);
                if (storageInfo == null) {
                    throw new Exception("文件不存在,请重新上传");
                }

                crowdFile.setFile_url(jar_file_token);
                crowdFileMapper.insertSelective(crowdFile);
            }else{
                throw new Exception("文件token不可为空");
            }

            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "新增成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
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
    @Transactional(propagation= Propagation.NESTED)
    public ReturnInfo crowd_file_delete(String[] ids) {
        try {
            checkAttrPermissionByProductAndDimGroup(zdhPermissionService, crowdFileMapper, crowdFileMapper.getTable(), ids, getAttrDel());
            crowdFileMapper.deleteLogicByIds(crowdFileMapper.getTable(),ids, new Timestamp(System.currentTimeMillis()));
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e.getMessage());
        }
    }

    @SentinelResource(value = "crowd_file_refash2redis", blockHandler = "handleReturn")
    @RequestMapping(value = "/crowd_file_refash2redis", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    @Transactional(propagation= Propagation.NESTED)
    public ReturnInfo crowd_file_refash2redis(String id) {
        try {
            CrowdFileInfo oldCrowdFileInfo = crowdFileMapper.selectByPrimaryKey(id);
            checkAttrPermissionByProductAndDimGroup(zdhPermissionService, oldCrowdFileInfo.getProduct_code(), oldCrowdFileInfo.getDim_group(), getAttrEdit());

            String tmpDir = System.getProperty("java.io.tmpdir");
            String tmpFilePath = tmpDir + "/crowd_file/" +oldCrowdFileInfo.getFile_name();
            fileStorageFactory.getByType(ConfigUtil.getValue(ConfigUtil.FILE_STORAGE_TYPE)).downloadToLocal(oldCrowdFileInfo.getFile_url(), tmpFilePath);
            List<List<String>> lines = new ArrayList<>();

            if(oldCrowdFileInfo.getFile_name().endsWith("xlsx")){
                //excel 文件
                lines = ResoveExcel.readExcel2List(new FileInputStream(tmpFilePath), 1);
            }else if(oldCrowdFileInfo.getFile_name().endsWith("xls")){
                lines = ResoveExcel.readExcel2List(new FileInputStream(tmpFilePath), 1);
            }else{
                List<String> tmp = FileUtil.readLines(tmpFilePath, "utf-8");
                lines = tmp.parallelStream().map(s -> Lists.newArrayList(s.split("\t"))).collect(Collectors.toList());
            }

            //遍历lines 写入redis
            if(lines.size() > 100000){
                throw new Exception("人群文件量级超过100000,禁止同步redis");
            }

            for (List<String> row: lines){
                redisUtil.set(oldCrowdFileInfo.getProduct_code()+"_crowd_file_"+oldCrowdFileInfo.getId()+"_"+row.get(0), row.get(0));
            }
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "同步成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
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
