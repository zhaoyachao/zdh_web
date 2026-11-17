package com.zyc.zdh.service.impl;

import com.jcraft.jsch.SftpException;
import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.EtlTaskUpdateLogsMapper;
import com.zyc.zdh.dao.primary.JarFileMapper;
import com.zyc.zdh.dao.primary.SshTaskMapper;
import com.zyc.zdh.dao.primary.ZdhNginxMapper;
import com.zyc.zdh.entity.EtlTaskUpdateLogs;
import com.zyc.zdh.entity.JarFileInfo;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.SshTaskInfo;
import com.zyc.zdh.entity.ZdhNginx;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.service.ZdhPermissionService;
import com.zyc.zdh.service.ZdhSshService;
import com.zyc.zdh.util.Const;
import com.zyc.zdh.util.DateUtil;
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
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * SSH任务业务服务实现
 */
@Service
public class ZdhSshServiceImpl implements ZdhSshService {

    @Autowired
    private ZdhNginxMapper zdhNginxMapper;
    @Autowired
    private EtlTaskUpdateLogsMapper etlTaskUpdateLogsMapper;
    @Autowired
    private JarFileMapper jarFileMapper;
    @Autowired
    private SshTaskMapper sshTaskMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;

    @Override
    public List<SshTaskInfo> listTasks(UserContext ctx, String ssh_context, String id, String product_code, String dim_group) throws Exception {
        List<SshTaskInfo> sshTaskInfos = new ArrayList<>();
        if (!StringUtils.isEmpty(ssh_context)) {
            ssh_context = getLikeCondition(ssh_context);
        }
        Map<String, List<String>> dimMap = zdhPermissionService.dynamicPermissionByProductAndGroup(ctx);
        sshTaskInfos = sshTaskMapper.selectByParams(ctx.getOwner(), ssh_context, id, product_code, dim_group, dimMap.get("product_codes"), dimMap.get("dim_groups"));
        zdhPermissionService.dynamicAuth(ctx, sshTaskInfos);

        return sshTaskInfos;
    }

    @Override
    public PageResult<List<SshTaskInfo>> listTasksByPage(UserContext ctx, String ssh_context, String id, String product_code, String dim_group,
                                                         Integer limit, Integer offset) throws Exception {
        List<SshTaskInfo> sshTaskInfos = new ArrayList<>();
        if (!StringUtils.isEmpty(ssh_context)) {
            ssh_context = getLikeCondition(ssh_context);
        }
        Map<String, List<String>> dimMap = zdhPermissionService.dynamicPermissionByProductAndGroup(ctx);

        Integer total = sshTaskMapper.selectCountByParams(ctx.getOwner(), ssh_context, id, product_code, dim_group, dimMap.get("product_codes"), dimMap.get("dim_groups"));

        sshTaskInfos = sshTaskMapper.selectByParamsAndByPage(ctx.getOwner(), ssh_context, id, product_code, dim_group, dimMap.get("product_codes"), dimMap.get("dim_groups"), limit, offset);
        zdhPermissionService.dynamicAuth(ctx, sshTaskInfos);

        PageResult<List<SshTaskInfo>> pageResult = new PageResult<>();
        pageResult.setTotal(total);
        pageResult.setRows(sshTaskInfos);

        return pageResult;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public int deleteTasks(UserContext ctx, String[] ids) throws Exception {
        zdhPermissionService.checkAttrPermissionByIds(ctx, sshTaskMapper, sshTaskMapper.getTable(), ids, Const.ATTR_ACTIONS_DEL);
        return sshTaskMapper.deleteLogicByIds(sshTaskMapper.getTable(), ids, new Timestamp(System.currentTimeMillis()));
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public int addTask(UserContext ctx, SshTaskInfo sshTaskInfo, MultipartFile[] jar_files) throws Exception {
        String owner = ctx.getOwner();
        sshTaskInfo.setOwner(owner);
        String id = SnowflakeIdWorker.getInstance().nextId() + "";
        sshTaskInfo.setId(id);
        sshTaskInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
        sshTaskInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        sshTaskInfo.setIs_delete(Const.NOT_DELETE);

        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, sshTaskInfo.getProduct_code(), sshTaskInfo.getDim_group(), Const.ATTR_ACTIONS_ADD);

        int rows = sshTaskMapper.insertSelective(sshTaskInfo);


        if (sshTaskInfo.getUpdate_context() != null && !sshTaskInfo.getUpdate_context().equals("")) {
            //插入更新日志表
            EtlTaskUpdateLogs etlTaskUpdateLogs = new EtlTaskUpdateLogs();
            etlTaskUpdateLogs.setId(sshTaskInfo.getId());
            etlTaskUpdateLogs.setUpdate_context(sshTaskInfo.getUpdate_context());
            etlTaskUpdateLogs.setUpdate_time(new Timestamp(System.currentTimeMillis()));
            etlTaskUpdateLogs.setOwner(owner);
            etlTaskUpdateLogsMapper.insertSelective(etlTaskUpdateLogs);
        }

        if (jar_files != null && jar_files.length > 0) {
            for (MultipartFile jar_file : jar_files) {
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
                jarFileMapper.insertSelective(jarFileInfo);

                ZdhNginx zdhNginx = zdhNginxMapper.selectByOwner(owner);
                File tempFile = new File(zdhNginx.getTmp_dir() + "/" + owner + "/" + fileName);
                File fileDir = new File(zdhNginx.getTmp_dir() + "/" + owner);
                if (!fileDir.exists()) {
                    fileDir.mkdirs();
                }
                String nginx_dir = zdhNginx.getNginx_dir();
                try {
                    FileCopyUtils.copy(jar_file.getInputStream(), Files.newOutputStream(tempFile.toPath()));
                    if (!zdhNginx.getHost().equals("")) {
                        System.out.println("通过sftp上传文件");
                        SFTPUtil sftp = new SFTPUtil(zdhNginx.getUsername(), zdhNginx.getPassword(),
                                zdhNginx.getHost(), new Integer(zdhNginx.getPort()));
                        sftp.login();
                        InputStream is = new FileInputStream(tempFile);
                        sftp.upload(nginx_dir + "/" + owner + "/", fileName, is);
                        sftp.logout();
                    }
                    jarFileInfo.setStatus("success");
                    jarFileMapper.updateByPrimaryKeySelective(jarFileInfo);
                } catch (IOException e) {
                    LogUtil.error(this.getClass(), e);
                    throw e;
                } catch (SftpException e) {
                    LogUtil.error(this.getClass(), e);
                    throw e;
                }
            }
        }
        return rows;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public int updateTask(UserContext ctx, SshTaskInfo sshTaskInfo, MultipartFile[] jar_files) throws Exception {
        String owner = ctx.getOwner();
        sshTaskInfo.setOwner(owner);
        sshTaskInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        sshTaskInfo.setIs_delete(Const.NOT_DELETE);

        String id = sshTaskInfo.getId();

        SshTaskInfo oldSshTaskInfo = sshTaskMapper.selectByPrimaryKey(sshTaskInfo.getId());

        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, sshTaskInfo.getProduct_code(), sshTaskInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, oldSshTaskInfo.getProduct_code(), oldSshTaskInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);

        int rows = sshTaskMapper.updateByPrimaryKeySelective(sshTaskInfo);



        if (sshTaskInfo.getUpdate_context() != null && !sshTaskInfo.getUpdate_context().equals("")
                && !sshTaskInfo.getUpdate_context().equals(oldSshTaskInfo.getUpdate_context())) {
            //插入更新日志表
            EtlTaskUpdateLogs etlTaskUpdateLogs = new EtlTaskUpdateLogs();
            etlTaskUpdateLogs.setId(sshTaskInfo.getId());
            etlTaskUpdateLogs.setUpdate_context(sshTaskInfo.getUpdate_context());
            etlTaskUpdateLogs.setUpdate_time(new Timestamp(System.currentTimeMillis()));
            etlTaskUpdateLogs.setOwner(owner);
            etlTaskUpdateLogsMapper.insertSelective(etlTaskUpdateLogs);
        }

        if (jar_files != null && jar_files.length > 0) {
            for (MultipartFile jar_file : jar_files) {
                String fileName = MultipartFileUtil.getFileName(jar_file);
                if (fileName == null || fileName.isEmpty()) {
                    System.out.println("上传文件名称为空" + fileName);
                    continue;
                }
                System.out.println("上传文件不为空" + fileName);
                JarFileInfo jarFileInfo = new JarFileInfo();
                jarFileInfo.setId(SnowflakeIdWorker.getInstance().nextId() + "");
                jarFileInfo.setJar_etl_id(id);
                jarFileInfo.setFile_name(fileName);
                jarFileInfo.setCreate_time(DateUtil.formatTime(new Timestamp(System.currentTimeMillis())));
                jarFileInfo.setOwner(owner);
                jarFileMapper.insertSelective(jarFileInfo);

                ZdhNginx zdhNginx = zdhNginxMapper.selectByOwner(owner);
                File tempFile = new File(zdhNginx.getTmp_dir() + "/" + owner + "/" + fileName);
                File fileDir = new File(zdhNginx.getTmp_dir() + "/" + owner);
                if (!fileDir.exists()) {
                    fileDir.mkdirs();
                }
                System.out.println("==================" + tempFile.getAbsolutePath());
                String nginx_dir = zdhNginx.getNginx_dir();
                try {
                    FileCopyUtils.copy(jar_file.getInputStream(), Files.newOutputStream(tempFile.toPath()));
                    if (!zdhNginx.getHost().equals("")) {
                        System.out.println("通过sftp上传文件");
                        SFTPUtil sftp = new SFTPUtil(zdhNginx.getUsername(), zdhNginx.getPassword(),
                                zdhNginx.getHost(), new Integer(zdhNginx.getPort()));
                        sftp.login();
                        InputStream is = new FileInputStream(tempFile);
                        sftp.upload(nginx_dir + "/" + owner + "/", fileName, is);
                        sftp.logout();
                    }
                    jarFileInfo.setStatus("success");
                    jarFileMapper.updateByPrimaryKeySelective(jarFileInfo);
                } catch (IOException e) {
                    LogUtil.error(this.getClass(), e);
                    throw e;
                } catch (SftpException e) {
                    LogUtil.error(this.getClass(), e);
                    throw e;
                }
            }
        }
        return rows;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void deleteFiles(UserContext ctx, String[] ids) throws Exception {
        String owner = ctx.getOwner();

        List<JarFileInfo> jarFileInfos = jarFileMapper.selectByParams(owner, ids);

        List<String> collect = jarFileInfos.stream().map(jarFileInfo -> jarFileInfo.getJar_etl_id()).collect(Collectors.toList());

        List<SshTaskInfo> sshTaskInfos = sshTaskMapper.selectByIds(collect.toArray(new String[]{}));
        //校验权限
        for (SshTaskInfo sshTaskInfo : sshTaskInfos) {
            zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, sshTaskInfo.getProduct_code(), sshTaskInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);
        }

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
