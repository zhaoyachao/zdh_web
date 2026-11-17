package com.zyc.zdh.service.impl;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.DataSourcesMapper;
import com.zyc.zdh.dao.primary.EtlTaskMapper;
import com.zyc.zdh.dao.primary.EtlTaskUpdateLogsMapper;
import com.zyc.zdh.dao.primary.ZdhNginxMapper;
import com.zyc.zdh.entity.DataSourcesInfo;
import com.zyc.zdh.entity.EtlTaskInfo;
import com.zyc.zdh.entity.EtlTaskUpdateLogs;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.ZdhNginx;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.service.ZdhEtlService;
import com.zyc.zdh.service.ZdhPermissionService;
import com.zyc.zdh.util.Const;
import com.zyc.zdh.util.DBUtil;
import com.zyc.zdh.util.LogUtil;
import com.zyc.zdh.util.MultipartFileUtil;
import com.zyc.zdh.util.SFTPUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.FileCopyUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.nio.file.Files;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 单源ETL任务业务服务实现
 */
@Service
public class ZdhEtlServiceImpl implements ZdhEtlService {

    @Autowired
    private EtlTaskMapper etlTaskMapper;
    @Autowired
    private EtlTaskUpdateLogsMapper etlTaskUpdateLogsMapper;
    @Autowired
    private ZdhNginxMapper zdhNginxMapper;
    @Autowired
    private DataSourcesMapper dataSourcesMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;

    @Override
    public EtlTaskInfo selectById(UserContext ctx, String id) throws Exception {
        EtlTaskInfo eti = etlTaskMapper.selectByPrimaryKey(id);
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, eti.getProduct_code(), eti.getDim_group(), Const.ATTR_ACTIONS_SELECT);
        return eti;
    }

    @Override
    public List<EtlTaskInfo> selectByParams(UserContext ctx, String etl_context, String file_name,
                                            String product_code, String dim_group) throws Exception {
        String likeEtlContext = getLikeCondition(etl_context);
        String likeFileName = getLikeCondition(file_name);
        Map<String, List<String>> dimMap = zdhPermissionService.dynamicPermissionByProductAndGroup(ctx);
        List<EtlTaskInfo> list = etlTaskMapper.selectByParams(ctx.getOwner(), likeEtlContext, likeFileName,
                product_code, dim_group, dimMap.get("product_codes"), dimMap.get("dim_groups"));
        zdhPermissionService.dynamicAuth(ctx, list);
        return list;
    }

    @Override
    public PageResult<List<EtlTaskInfo>> selectByParamsByPage(UserContext ctx, String etl_context, String file_name,
                                                               String product_code, String dim_group,
                                                               Integer limit, Integer offset) throws Exception {
        String likeEtlContext = getLikeCondition(etl_context);
        String likeFileName = getLikeCondition(file_name);
        Map<String, List<String>> dimMap = zdhPermissionService.dynamicPermissionByProductAndGroup(ctx);

        Integer total = etlTaskMapper.selectCountByParams(ctx.getOwner(), likeEtlContext, likeFileName,
                product_code, dim_group, dimMap.get("product_codes"), dimMap.get("dim_groups"));

        List<EtlTaskInfo> list = etlTaskMapper.selectByParamsAndByPage(ctx.getOwner(), likeEtlContext, likeFileName,
                product_code, dim_group, dimMap.get("product_codes"), dimMap.get("dim_groups"), limit, offset);
        zdhPermissionService.dynamicAuth(ctx, list);

        PageResult<List<EtlTaskInfo>> pageResult = new PageResult<>();
        pageResult.setTotal(total);
        pageResult.setRows(list);
        return pageResult;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public int deleteTasks(UserContext ctx, String[] ids) throws Exception {
        zdhPermissionService.checkAttrPermissionByIds(ctx, etlTaskMapper, etlTaskMapper.getTable(), ids, Const.ATTR_ACTIONS_DEL);
        return etlTaskMapper.deleteLogicByIds(etlTaskMapper.getTable(), ids, new Timestamp(System.currentTimeMillis()));
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public int addTask(UserContext ctx, EtlTaskInfo etlTaskInfo) throws Exception {
        etlTaskInfo.setOwner(ctx.getOwner());
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, etlTaskInfo.getProduct_code(), etlTaskInfo.getDim_group(), Const.ATTR_ACTIONS_ADD);

        etlTaskInfo.setId(SnowflakeIdWorker.getInstance().nextId() + "");
        etlTaskInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
        etlTaskInfo.setUpdate_time(etlTaskInfo.getCreate_time());
        etlTaskInfo.setIs_delete(Const.NOT_DELETE);

        if (Const.DATA_SOURCE_TYPE_EXTERNAL_UPLOAD.equals(etlTaskInfo.getData_source_type_input())) {
            fillExternalUploadPath(etlTaskInfo, etlTaskInfo.getData_sources_file_name_input());
        }

        int rows = etlTaskMapper.insertSelective(etlTaskInfo);
        insertUpdateLogs(etlTaskInfo.getId(), etlTaskInfo.getOwner(), etlTaskInfo.getUpdate_context(), etlTaskInfo.getCreate_time());
        return rows;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public int updateTask(UserContext ctx, EtlTaskInfo etlTaskInfo) throws Exception {
        etlTaskInfo.setOwner(ctx.getOwner());

        //获取旧数据用于权限校验与更新说明对比
        EtlTaskInfo oldEtlTaskInfo = etlTaskMapper.selectByPrimaryKey(etlTaskInfo.getId());

        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, etlTaskInfo.getProduct_code(), etlTaskInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, oldEtlTaskInfo.getProduct_code(), oldEtlTaskInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);

        etlTaskInfo.setIs_delete(Const.NOT_DELETE);
        etlTaskInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));

        if (Const.DATA_SOURCE_TYPE_EXTERNAL_UPLOAD.equals(etlTaskInfo.getData_source_type_input())) {
            String[] file_name_ary = etlTaskInfo.getData_sources_file_name_input().split("/");
            String file_name = file_name_ary[0];
            if (file_name_ary.length > 0) {
                file_name = file_name_ary[file_name_ary.length - 1];
            }
            fillExternalUploadPath(etlTaskInfo, file_name);
        }

        int rows = etlTaskMapper.updateByPrimaryKeySelective(etlTaskInfo);

        if (!StringUtils.isEmpty(etlTaskInfo.getUpdate_context())
                && !StringUtils.equals(etlTaskInfo.getUpdate_context(),
                oldEtlTaskInfo == null ? null : oldEtlTaskInfo.getUpdate_context())) {
            insertUpdateLogs(etlTaskInfo.getId(), etlTaskInfo.getOwner(), etlTaskInfo.getUpdate_context(), etlTaskInfo.getUpdate_time());
        }
        return rows;
    }

    @Override
    public void uploadExternalFile(UserContext ctx, MultipartFile up_file) throws Exception {
        if (up_file == null) {
            return;
        }
        String owner = ctx.getOwner();
        String fileName = MultipartFileUtil.getFileName(up_file);
        ZdhNginx zdhNginx = zdhNginxMapper.selectByOwner(owner);
        String localDir = zdhNginx.getTmp_dir() + "/" + owner;
        LogUtil.info(this.getClass(), "fileName: {}, fileDir: {}", fileName, localDir);
        File tempFile = new File(localDir + "/" + fileName);
        File fileDir = new File(localDir);
        if (!fileDir.exists()) {
            fileDir.mkdirs();
        }
        String nginx_dir = zdhNginx.getNginx_dir();

        FileCopyUtils.copy(up_file.getInputStream(), Files.newOutputStream(tempFile.toPath()));
        if (!StringUtils.isEmpty(zdhNginx.getHost())) {
            SFTPUtil sftp = new SFTPUtil(zdhNginx.getUsername(), zdhNginx.getPassword(),
                    zdhNginx.getHost(), new Integer(zdhNginx.getPort()));
            sftp.login();
            InputStream is = new FileInputStream(tempFile);
            sftp.upload(nginx_dir + "/" + owner + "/", fileName, is);
            sftp.logout();
        }
    }

    @Override
    public List<String> listTables(String dataSourceId) {
        try {
            DataSourcesInfo dataSourcesInfo = dataSourcesMapper.selectByPrimaryKey(dataSourceId);
            return new DBUtil().R3(dataSourcesInfo.getDriver(), dataSourcesInfo.getUrl(),
                    dataSourcesInfo.getUsername(), dataSourcesInfo.getPassword(), "");
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return new ArrayList<>();
        }
    }

    @Override
    public List<String> listSchema(String dataSourceId, String table_name) {
        try {
            if (!DBUtil.validTableName(table_name)) {
                throw new Exception("表名不合法");
            }
            DataSourcesInfo dataSourcesInfo = dataSourcesMapper.selectByPrimaryKey(dataSourceId);
            return new DBUtil().R4(dataSourcesInfo.getDriver(), dataSourcesInfo.getUrl(),
                    dataSourcesInfo.getUsername(), dataSourcesInfo.getPassword(),
                    "select * from " + table_name + " where 1=2 limit 1", table_name);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return new ArrayList<>();
        }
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

    /**
     * 外部上传类型输入数据源补全文件服务器路径
     */
    private void fillExternalUploadPath(EtlTaskInfo etlTaskInfo, String fileName) {
        String owner = etlTaskInfo.getOwner();
        ZdhNginx zdhNginx = zdhNginxMapper.selectByOwner(owner);
        if (zdhNginx != null && !zdhNginx.getHost().equals("")) {
            etlTaskInfo.setData_sources_file_name_input(zdhNginx.getNginx_dir() + "/" + owner + "/" + fileName);
        } else {
            etlTaskInfo.setData_sources_file_name_input(zdhNginx.getTmp_dir() + "/" + owner + "/" + fileName);
        }
    }

    /**
     * 插入更新日志
     */
    private void insertUpdateLogs(String id, String owner, String update_context, Timestamp update_time) {
        if (StringUtils.isEmpty(update_context)) {
            return;
        }
        EtlTaskUpdateLogs etlTaskUpdateLogs = new EtlTaskUpdateLogs();
        etlTaskUpdateLogs.setId(id);
        etlTaskUpdateLogs.setUpdate_context(update_context);
        etlTaskUpdateLogs.setUpdate_time(update_time);
        etlTaskUpdateLogs.setOwner(owner);
        etlTaskUpdateLogsMapper.insertSelective(etlTaskUpdateLogs);
    }
}
