package com.zyc.zdh.service.impl;

import com.jcraft.jsch.SftpException;
import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.DataSourcesMapper;
import com.zyc.zdh.dao.primary.EtlTaskUnstructureLogMapper;
import com.zyc.zdh.dao.primary.EtlTaskUnstructureMapper;
import com.zyc.zdh.dao.primary.EtlTaskUpdateLogsMapper;
import com.zyc.zdh.dao.primary.JarFileMapper;
import com.zyc.zdh.dao.primary.ZdhNginxMapper;
import com.zyc.zdh.entity.Dsi_Info;
import com.zyc.zdh.entity.DataSourcesInfo;
import com.zyc.zdh.entity.EtlTaskUnstructureInfo;
import com.zyc.zdh.entity.EtlTaskUnstructureLogInfo;
import com.zyc.zdh.entity.EtlTaskUpdateLogs;
import com.zyc.zdh.entity.JarFileInfo;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.TaskLogInstance;
import com.zyc.zdh.entity.ZdhNginx;
import com.zyc.zdh.job.JobCommon2;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.service.ZdhPermissionService;
import com.zyc.zdh.service.ZdhUnstructureService;
import com.zyc.zdh.util.Const;
import com.zyc.zdh.util.DBUtil;
import com.zyc.zdh.util.DateUtil;
import com.zyc.zdh.util.JsonUtil;
import com.zyc.zdh.util.LogUtil;
import com.zyc.zdh.util.MapStructMapper;
import com.zyc.zdh.util.MultipartFileUtil;
import com.zyc.zdh.util.SFTPUtil;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.session.RowBounds;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import org.springframework.util.FileCopyUtils;
import org.springframework.web.multipart.MultipartFile;
import tk.mybatis.mapper.entity.Example;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 非结构化任务业务服务实现
 */
@Service
public class ZdhUnstructureServiceImpl implements ZdhUnstructureService {

    /** 数据权限过滤:无权限时用于占位过滤的值(不存在的维度值,保证查询结果为空) */
    private static final String PERM_FILTER_NONE = "-1";

    @Autowired
    private ZdhNginxMapper zdhNginxMapper;
    @Autowired
    private EtlTaskUpdateLogsMapper etlTaskUpdateLogsMapper;
    @Autowired
    private JarFileMapper jarFileMapper;
    @Autowired
    private EtlTaskUnstructureMapper etlTaskUnstructureMapper;
    @Autowired
    private DataSourcesMapper dataSourcesMapper;
    @Autowired
    private EtlTaskUnstructureLogMapper etlTaskUnstructureLogMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;

    @Override
    public List<EtlTaskUnstructureInfo> listTasks(UserContext ctx, String unstructure_context, String id, String product_code, String dim_group) throws Exception {
        List<EtlTaskUnstructureInfo> etlTaskUnstructureInfos = new ArrayList<>();

        Example example = new Example(EtlTaskUnstructureInfo.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        //动态增加数据权限控制
        addProductAndDimGroupPermission(ctx, criteria);

        if (!StringUtils.isEmpty(product_code)) {
            criteria.andEqualTo("product_code", product_code);
        }
        if (!StringUtils.isEmpty(dim_group)) {
            criteria.andEqualTo("dim_group", dim_group);
        }

        if (!StringUtils.isEmpty(id)) {
            criteria.andEqualTo("id", id);
        }
        if (!StringUtils.isEmpty(unstructure_context)) {
            criteria.andLike("unstructure_context", getLikeCondition(unstructure_context));
        }
        example.setOrderByClause("id desc");
        etlTaskUnstructureInfos = etlTaskUnstructureMapper.selectByExample(example);
        zdhPermissionService.dynamicAuth(ctx, etlTaskUnstructureInfos);

        return etlTaskUnstructureInfos;
    }

    @Override
    public PageResult<List<EtlTaskUnstructureInfo>> listTasksByPage(UserContext ctx, String unstructure_context, String id, String product_code, String dim_group,
                                                                    Integer limit, Integer offset) throws Exception {
        List<EtlTaskUnstructureInfo> etlTaskUnstructureInfos = new ArrayList<>();

        Example example = new Example(EtlTaskUnstructureInfo.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        //动态增加数据权限控制
        addProductAndDimGroupPermission(ctx, criteria);

        if (!StringUtils.isEmpty(product_code)) {
            criteria.andEqualTo("product_code", product_code);
        }
        if (!StringUtils.isEmpty(dim_group)) {
            criteria.andEqualTo("dim_group", dim_group);
        }

        if (!StringUtils.isEmpty(id)) {
            criteria.andEqualTo("id", id);
        }
        if (!StringUtils.isEmpty(unstructure_context)) {
            criteria.andLike("unstructure_context", getLikeCondition(unstructure_context));
        }
        example.setOrderByClause("id desc");

        Integer total = etlTaskUnstructureMapper.selectCountByExample(example);
        etlTaskUnstructureInfos = etlTaskUnstructureMapper.selectByExampleAndRowBounds(example, new RowBounds(offset, limit));
        zdhPermissionService.dynamicAuth(ctx, etlTaskUnstructureInfos);

        PageResult<List<EtlTaskUnstructureInfo>> pageResult = new PageResult<>();
        pageResult.setTotal(total);
        pageResult.setRows(etlTaskUnstructureInfos);

        return pageResult;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public int deleteTasks(UserContext ctx, String[] ids) throws Exception {
        zdhPermissionService.checkAttrPermissionByIds(ctx, etlTaskUnstructureMapper, etlTaskUnstructureMapper.getTable(), ids, Const.ATTR_ACTIONS_DEL);
        return etlTaskUnstructureMapper.deleteLogicByIds("etl_task_unstructure_info", ids, new Timestamp(System.currentTimeMillis()));
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public int addTask(UserContext ctx, EtlTaskUnstructureInfo etlTaskUnstructureInfo) throws Exception {
        String owner = ctx.getOwner();
        etlTaskUnstructureInfo.setOwner(owner);
        String id = SnowflakeIdWorker.getInstance().nextId() + "";
        etlTaskUnstructureInfo.setId(id);
        etlTaskUnstructureInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
        etlTaskUnstructureInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        etlTaskUnstructureInfo.setIs_delete(Const.NOT_DELETE);

        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, etlTaskUnstructureInfo.getProduct_code(), etlTaskUnstructureInfo.getDim_group(), Const.ATTR_ACTIONS_ADD);

        int rows = etlTaskUnstructureMapper.insertSelective(etlTaskUnstructureInfo);


        if (etlTaskUnstructureInfo.getUpdate_context() != null && !etlTaskUnstructureInfo.getUpdate_context().equals("")) {
            //插入更新日志表
            EtlTaskUpdateLogs etlTaskUpdateLogs = new EtlTaskUpdateLogs();
            etlTaskUpdateLogs.setId(etlTaskUnstructureInfo.getId());
            etlTaskUpdateLogs.setUpdate_context(etlTaskUnstructureInfo.getUpdate_context());
            etlTaskUpdateLogs.setUpdate_time(new Timestamp(System.currentTimeMillis()));
            etlTaskUpdateLogs.setOwner(owner);
            etlTaskUpdateLogsMapper.insertSelective(etlTaskUpdateLogs);
        }

        return rows;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public int updateTask(UserContext ctx, EtlTaskUnstructureInfo etlTaskUnstructureInfo) throws Exception {
        String owner = ctx.getOwner();
        etlTaskUnstructureInfo.setOwner(owner);
        etlTaskUnstructureInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        etlTaskUnstructureInfo.setIs_delete(Const.NOT_DELETE);

        EtlTaskUnstructureInfo oldEtlTaskUnstructureInfo = etlTaskUnstructureMapper.selectByPrimaryKey(etlTaskUnstructureInfo.getId());

        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, etlTaskUnstructureInfo.getProduct_code(), etlTaskUnstructureInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, oldEtlTaskUnstructureInfo.getProduct_code(), oldEtlTaskUnstructureInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);

        int rows = etlTaskUnstructureMapper.updateByPrimaryKeySelective(etlTaskUnstructureInfo);


        if (etlTaskUnstructureInfo.getUpdate_context() != null && !etlTaskUnstructureInfo.getUpdate_context().equals("")
                && !etlTaskUnstructureInfo.getUpdate_context().equals(oldEtlTaskUnstructureInfo.getUpdate_context())) {
            //插入更新日志表
            EtlTaskUpdateLogs etlTaskUpdateLogs = new EtlTaskUpdateLogs();
            etlTaskUpdateLogs.setId(etlTaskUnstructureInfo.getId());
            etlTaskUpdateLogs.setUpdate_context(etlTaskUnstructureInfo.getUpdate_context());
            etlTaskUpdateLogs.setUpdate_time(new Timestamp(System.currentTimeMillis()));
            etlTaskUpdateLogs.setOwner(owner);
            etlTaskUpdateLogsMapper.insertSelective(etlTaskUpdateLogs);
        }

        return rows;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public String uploadTask(UserContext ctx, EtlTaskUnstructureInfo etlTaskUnstructureInfoParam, MultipartFile[] files) throws Exception {
        String owner = ctx.getOwner();

        String id = etlTaskUnstructureInfoParam.getId();
        EtlTaskUnstructureInfo etlTaskUnstructureInfo = etlTaskUnstructureMapper.selectByPrimaryKey(id);
        EtlTaskUnstructureLogInfo etlTaskUnstructureLogInfo = new EtlTaskUnstructureLogInfo();
        try {
            if (!StringUtils.isEmpty(etlTaskUnstructureInfo.getUnstructure_params_output())) {
                //此处当做校验参数是否正常json格式
                if (!JsonUtil.isJsonValid(etlTaskUnstructureInfo.getUnstructure_params_output())) {
                    throw new Exception("参数格式异常");
                }
            }
            etlTaskUnstructureLogInfo = MapStructMapper.INSTANCE.etlTaskUnstructureInfoToEtlTaskUnstructureLogInfo(etlTaskUnstructureInfo);
            etlTaskUnstructureLogInfo.setId(SnowflakeIdWorker.getInstance().nextId() + "");
            etlTaskUnstructureLogInfo.setUnstructure_id(etlTaskUnstructureInfo.getId());
            etlTaskUnstructureLogInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
            etlTaskUnstructureLogInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
            etlTaskUnstructureLogInfo.setIs_delete(Const.NOT_DELETE);
            etlTaskUnstructureLogInfo.setOwner(owner);
        } catch (Exception e) {
            throw e;
        }
        try {
            //获取元数据输出源
            String data_sources_choose_jdbc_output = etlTaskUnstructureInfo.getData_sources_choose_jdbc_output();
            String data_sources_choose_file_output = etlTaskUnstructureInfo.getData_sources_choose_file_output();

            DataSourcesInfo dataSourcesInfo = dataSourcesMapper.selectByPrimaryKey(data_sources_choose_jdbc_output);
            DataSourcesInfo fileDataSourcesInfo = dataSourcesMapper.selectByPrimaryKey(data_sources_choose_file_output);

            List<String> etl_sqls = new ArrayList<>();
            if (files != null && files.length > 0) {
                for (MultipartFile jar_file : files) {
                    String fileName = MultipartFileUtil.getFileName(jar_file);
                    if (fileName == null || fileName.trim().equalsIgnoreCase("")) {
                        continue;
                    }
                    System.out.println("上传文件不为空:" + fileName);
                    JarFileInfo jarFileInfo = new JarFileInfo();
                    jarFileInfo.setId(SnowflakeIdWorker.getInstance().nextId() + "");
                    jarFileInfo.setJar_etl_id(id);
                    jarFileInfo.setFile_name(fileName);
                    jarFileInfo.setCreate_time(DateUtil.formatTime(new Timestamp(System.currentTimeMillis())));
                    jarFileInfo.setOwner(owner);
                    etlTaskUnstructureInfo.setInput_path(fileName);
                    ZdhNginx zdhNginx = zdhNginxMapper.selectByOwner(owner);

                    File tempFile = new File(zdhNginx.getTmp_dir() + "/" + owner + "/" + fileName);
                    File fileDir = new File(zdhNginx.getTmp_dir() + "/" + owner);
                    if (!fileDir.exists()) {
                        fileDir.mkdirs();
                    }
                    try {
                        FileCopyUtils.copy(jar_file.getInputStream(), Files.newOutputStream(tempFile.toPath()));
                        Dsi_Info dsiInfo = new Dsi_Info();
                        dsiInfo.setData_source_context(fileDataSourcesInfo.getData_source_context());
                        dsiInfo.setId(fileDataSourcesInfo.getId());
                        dsiInfo.setData_source_type(fileDataSourcesInfo.getData_source_type());
                        dsiInfo.setDriver(fileDataSourcesInfo.getDriver());
                        dsiInfo.setUrl(fileDataSourcesInfo.getUrl());
                        dsiInfo.setUser(fileDataSourcesInfo.getUsername());
                        dsiInfo.setPassword(fileDataSourcesInfo.getPassword());
                        if (fileDataSourcesInfo.getData_source_type().equalsIgnoreCase("sftp")) {
                            InputStream is = new FileInputStream(tempFile);
                            JobCommon2.writeSftp(dsiInfo, etlTaskUnstructureInfo, IOUtils.toByteArray(is));
                        }
                        if (fileDataSourcesInfo.getData_source_type().equalsIgnoreCase("ftp")) {
                            InputStream is = new FileInputStream(tempFile);
                            JobCommon2.writeFtp(dsiInfo, etlTaskUnstructureInfo, IOUtils.toByteArray(is));
                        }
                        if (fileDataSourcesInfo.getData_source_type().equalsIgnoreCase("hdfs")) {
                            InputStream is = new FileInputStream(tempFile);
                            JobCommon2.writeHdfs(dsiInfo, etlTaskUnstructureInfo, IOUtils.toByteArray(is));
                        }

                    } catch (IOException e) {
                        LogUtil.error(this.getClass(), e);
                        throw e;
                    } catch (SftpException e) {
                        LogUtil.error(this.getClass(), e);
                        throw e;
                    }

                    //解析etl模板,目前先支持当前时间
                    TaskLogInstance tli = new TaskLogInstance();
                    tli.setCur_time(new Timestamp(System.currentTimeMillis()));
                    tli.setOwner(ctx.getOwner());
                    etl_sqls = JobCommon2.getUnstructureEtlSql(tli, etlTaskUnstructureInfo);

                }
            }
            //入库
            String[] result = new DBUtil().CUD(dataSourcesInfo.getDriver(), dataSourcesInfo.getUrl(), dataSourcesInfo.getUsername(), dataSourcesInfo.getPassword(),
                    etl_sqls.toArray(new String[]{}));

            String msg = "目前支持以下参数,zdh_user:当前执行人,zdh_create_time:任务生成时间,zdh_date_time:调度ETL基准时间,file_name:上传文件名,file_path:文件写入路径";

            etlTaskUnstructureLogInfo.setMsg(msg + Const.LINE_SEPARATOR + StringUtils.join(etl_sqls, ';'));
            if (result[0].equalsIgnoreCase("false")) {
                etlTaskUnstructureLogInfo.setStatus(Const.FALSE);
                TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                etlTaskUnstructureLogMapper.insertSelective(etlTaskUnstructureLogInfo);
                return result[1];
            }
            etlTaskUnstructureLogInfo.setStatus(Const.TRUR);
            etlTaskUnstructureLogMapper.insertSelective(etlTaskUnstructureLogInfo);
            return null;
        } catch (Exception e) {
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            etlTaskUnstructureLogInfo.setStatus(Const.FALSE);
            etlTaskUnstructureLogInfo.setMsg(e.getMessage());
            etlTaskUnstructureLogMapper.insertSelective(etlTaskUnstructureLogInfo);
            throw e;
        }
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void deleteFiles(UserContext ctx, String[] ids) throws Exception {
        String owner = ctx.getOwner();

        List<JarFileInfo> jarFileInfos = jarFileMapper.selectByParams(owner, ids);
        ZdhNginx zdhNginx = zdhNginxMapper.selectByOwner(owner);
        String nginx_dir = zdhNginx.getNginx_dir();
        for (JarFileInfo jarFileInfo : jarFileInfos) {
            String fileName = jarFileInfo.getFile_name();
            if (!zdhNginx.getHost().equals("")) {
                System.out.println("通过sftp删除文件");
                SFTPUtil sftp = new SFTPUtil(zdhNginx.getUsername(), zdhNginx.getPassword(),
                        zdhNginx.getHost(), new Integer(zdhNginx.getPort()));
                sftp.login();

                try {
                    sftp.delete(nginx_dir + "/" + owner + "/", fileName);
                } catch (SftpException e) {
                    LogUtil.error(this.getClass(), e);
                }
                sftp.logout();
            } else {
                File tempFile = new File(zdhNginx.getTmp_dir() + "/" + owner + "/" + fileName);
                if (tempFile.exists()) {
                    tempFile.delete();
                }
            }
            jarFileMapper.deleteByPrimaryKey(jarFileInfo.getId());
        }
    }

    @Override
    public List<JarFileInfo> listFiles(UserContext ctx, String id) throws Exception {
        String owner = ctx.getOwner();
        JarFileInfo jarFileInfo = new JarFileInfo();
        jarFileInfo.setOwner(owner);
        jarFileInfo.setJar_etl_id(id);
        List<JarFileInfo> jarFileInfos = jarFileMapper.select(jarFileInfo);

        return jarFileInfos;
    }

    @Override
    public List<EtlTaskUnstructureLogInfo> listLogs(UserContext ctx, String id, String unstructure_id) throws Exception {
        List<EtlTaskUnstructureLogInfo> etlTaskUnstructureInfos = new ArrayList<>();

        Example example = new Example(EtlTaskUnstructureLogInfo.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("owner", ctx.getOwner());
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        if (!StringUtils.isEmpty(id)) {
            criteria.andEqualTo("id", id);
        }
        if (!StringUtils.isEmpty(unstructure_id)) {
            criteria.andEqualTo("unstructure_id", unstructure_id);
        }
        etlTaskUnstructureInfos = etlTaskUnstructureLogMapper.selectByExample(example);

        return etlTaskUnstructureInfos;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public int deleteLogs(UserContext ctx, String[] ids) throws Exception {
        zdhPermissionService.checkAttrPermissionByIds(ctx, etlTaskUnstructureLogMapper, etlTaskUnstructureLogMapper.getTable(), ids, Const.ATTR_ACTIONS_DEL);
        return etlTaskUnstructureLogMapper.deleteLogicByIds("etl_task_unstructure_log_info", ids, new Timestamp(System.currentTimeMillis()));
    }

    /**
     * 通过归属产品+归属组双重控制数据权限
     * @param ctx 用户上下文
     * @param criteria 查询条件
     */
    private void addProductAndDimGroupPermission(UserContext ctx, Example.Criteria criteria) throws Exception {
        Map<String, List<String>> dimMap = zdhPermissionService.dynamicPermissionByProductAndGroup(ctx);
        criteria.andIn("dim_group", dimMap.getOrDefault("dim_groups", Collections.singletonList(PERM_FILTER_NONE)));
        criteria.andIn("product_code", dimMap.getOrDefault("product_codes", Collections.singletonList(PERM_FILTER_NONE)));
    }

    /**
     * 模糊查询条件, 返回 %condition% 格式
     */
    private String getLikeCondition(String condition) {
        if (StringUtils.isEmpty(condition)) {
            return condition;
        }
        return "%" + condition + "%";
    }
}
