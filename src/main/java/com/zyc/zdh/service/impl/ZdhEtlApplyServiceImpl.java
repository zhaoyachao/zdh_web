package com.zyc.zdh.service.impl;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.EtlApplyTaskMapper;
import com.zyc.zdh.dao.primary.EtlTaskUpdateLogsMapper;
import com.zyc.zdh.dao.primary.ZdhNginxMapper;
import com.zyc.zdh.entity.EtlApplyTaskInfo;
import com.zyc.zdh.entity.EtlTaskInfo;
import com.zyc.zdh.entity.EtlTaskUpdateLogs;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.ZdhNginx;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.service.ZdhEtlApplyService;
import com.zyc.zdh.service.ZdhPermissionService;
import com.zyc.zdh.util.Const;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.util.List;
import java.util.Map;

/**
 * 申请源ETL任务业务服务实现
 */
@Service
public class ZdhEtlApplyServiceImpl implements ZdhEtlApplyService {

    @Autowired
    private EtlApplyTaskMapper etlApplyTaskMapper;
    @Autowired
    private EtlTaskUpdateLogsMapper etlTaskUpdateLogsMapper;
    @Autowired
    private ZdhNginxMapper zdhNginxMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;

    @Override
    public EtlApplyTaskInfo selectById(UserContext ctx, String id) throws Exception {
        EtlApplyTaskInfo etlApplyTaskInfo = etlApplyTaskMapper.selectByPrimaryKey(id);
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, etlApplyTaskInfo.getProduct_code(),
                etlApplyTaskInfo.getDim_group(), Const.ATTR_ACTIONS_SELECT);
        return etlApplyTaskInfo;
    }

    @Override
    public List<EtlTaskInfo> selectByParams(UserContext ctx, String etl_context, String file_name,
                                            String product_code, String dim_group) throws Exception {
        String likeEtlContext = getLikeCondition(etl_context);
        String likeFileName = getLikeCondition(file_name);
        Map<String, List<String>> dimMap = zdhPermissionService.dynamicPermissionByProductAndGroup(ctx);
        List<EtlTaskInfo> list = etlApplyTaskMapper.selectByParams(ctx.getOwner(), likeEtlContext, likeFileName,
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

        Integer total = etlApplyTaskMapper.selectCountByParams(ctx.getOwner(), likeEtlContext, likeFileName,
                product_code, dim_group, dimMap.get("product_codes"), dimMap.get("dim_groups"));

        List<EtlTaskInfo> list = etlApplyTaskMapper.selectByParamsAndByPage(ctx.getOwner(), likeEtlContext, likeFileName,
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
        zdhPermissionService.checkAttrPermissionByIds(ctx, etlApplyTaskMapper, etlApplyTaskMapper.getTable(), ids, Const.ATTR_ACTIONS_DEL);
        return etlApplyTaskMapper.deleteLogicByIds("etl_apply_task_info", ids, new Timestamp(System.currentTimeMillis()));
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public int addTask(UserContext ctx, EtlApplyTaskInfo etlApplyTaskInfo) throws Exception {
        String owner = ctx.getOwner();
        etlApplyTaskInfo.setOwner(owner);

        etlApplyTaskInfo.setId(SnowflakeIdWorker.getInstance().nextId() + "");
        etlApplyTaskInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
        etlApplyTaskInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        etlApplyTaskInfo.setIs_delete(Const.NOT_DELETE);

        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, etlApplyTaskInfo.getProduct_code(),
                etlApplyTaskInfo.getDim_group(), Const.ATTR_ACTIONS_ADD);

        int rows = etlApplyTaskMapper.insertSelective(etlApplyTaskInfo);
        insertUpdateLogs(etlApplyTaskInfo.getId(), owner, etlApplyTaskInfo.getUpdate_context(), new Timestamp(System.currentTimeMillis()));
        return rows;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public int updateTask(UserContext ctx, EtlApplyTaskInfo etlApplyTaskInfo) throws Exception {
        String owner = ctx.getOwner();
        etlApplyTaskInfo.setOwner(owner);
        etlApplyTaskInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        etlApplyTaskInfo.setIs_delete(Const.NOT_DELETE);

        //获取旧数据用于权限校验与更新说明对比
        EtlApplyTaskInfo oldEtlApplyTaskInfo = etlApplyTaskMapper.selectByPrimaryKey(etlApplyTaskInfo.getId());

        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, etlApplyTaskInfo.getProduct_code(),
                etlApplyTaskInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, oldEtlApplyTaskInfo.getProduct_code(),
                oldEtlApplyTaskInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);

        if (etlApplyTaskInfo.getData_source_type_input().equals(Const.DATA_SOURCE_TYPE_EXTERNAL_UPLOAD)) {
            fillExternalUploadPath(etlApplyTaskInfo, owner);
        }

        int rows = etlApplyTaskMapper.updateByPrimaryKeySelective(etlApplyTaskInfo);

        if (etlApplyTaskInfo.getUpdate_context() != null && !etlApplyTaskInfo.getUpdate_context().equals("")
                && !StringUtils.equals(etlApplyTaskInfo.getUpdate_context(),
                oldEtlApplyTaskInfo == null ? null : oldEtlApplyTaskInfo.getUpdate_context())) {
            //插入更新日志表
            insertUpdateLogs(etlApplyTaskInfo.getId(), owner, etlApplyTaskInfo.getUpdate_context(), new Timestamp(System.currentTimeMillis()));
        }
        return rows;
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
    private void fillExternalUploadPath(EtlApplyTaskInfo etlApplyTaskInfo, String owner) {
        ZdhNginx zdhNginx = zdhNginxMapper.selectByOwner(owner);
        String[] file_name_ary = etlApplyTaskInfo.getData_sources_file_name_input().split("/");
        String file_name = file_name_ary[0];
        if (file_name_ary.length > 0) {
            file_name = file_name_ary[file_name_ary.length - 1];
        }

        if (zdhNginx != null && !zdhNginx.getHost().equals("")) {
            etlApplyTaskInfo.setData_sources_file_name_input(zdhNginx.getNginx_dir() + "/" + owner + "/" + file_name);
        } else {
            etlApplyTaskInfo.setData_sources_file_name_input(zdhNginx.getTmp_dir() + "/" + owner + "/" + file_name);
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
