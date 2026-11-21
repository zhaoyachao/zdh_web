package com.zyc.zdh.service.impl;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.EtlDroolsTaskMapper;
import com.zyc.zdh.entity.EtlDroolsTaskInfo;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.service.BaseService;
import com.zyc.zdh.service.ZdhDroolsService;
import com.zyc.zdh.service.ZdhPermissionService;
import com.zyc.zdh.util.Const;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.util.List;
import java.util.Map;

/**
 * drools任务业务服务实现
 */
@Deprecated
@Service
public class ZdhDroolsServiceImpl extends BaseService implements ZdhDroolsService {

    @Autowired
    private EtlDroolsTaskMapper etlDroolsTaskMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;

    @Override
    public EtlDroolsTaskInfo selectById(UserContext ctx, String id) throws Exception {
        EtlDroolsTaskInfo etlDroolsTaskInfo = etlDroolsTaskMapper.selectByPrimaryKey(id);
        //校验产品与归属组数据权限
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, etlDroolsTaskInfo.getProduct_code(), etlDroolsTaskInfo.getDim_group(), Const.ATTR_ACTIONS_SELECT);
        return etlDroolsTaskInfo;
    }

    @Override
    public List<EtlDroolsTaskInfo> selectByParams(UserContext ctx, String etl_context, String file_name,
                                                  String product_code, String dim_group) throws Exception {
        String likeEtlContext = getLikeCondition(etl_context);
        String likeFileName = getLikeCondition(file_name);
        Map<String, List<String>> dimMap = zdhPermissionService.dynamicPermissionByProductAndGroup(ctx);
        List<EtlDroolsTaskInfo> etlDroolsTaskInfos = etlDroolsTaskMapper.selectByParams(ctx.getOwner(), likeEtlContext, likeFileName,
                product_code, dim_group, dimMap.get("product_codes"), dimMap.get("dim_groups"));
        zdhPermissionService.dynamicAuth(ctx, etlDroolsTaskInfos);
        return etlDroolsTaskInfos;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public int addTask(UserContext ctx, EtlDroolsTaskInfo etlDroolsTaskInfo) throws Exception {
        String id = SnowflakeIdWorker.getInstance().nextId() + "";
        etlDroolsTaskInfo.setId(id);
        etlDroolsTaskInfo.setOwner(ctx.getOwner());
        etlDroolsTaskInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));

        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, etlDroolsTaskInfo.getProduct_code(),
                etlDroolsTaskInfo.getDim_group(), Const.ATTR_ACTIONS_ADD);
        return etlDroolsTaskMapper.insertSelective(etlDroolsTaskInfo);
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void deleteTasks(UserContext ctx, String[] ids) throws Exception {
        zdhPermissionService.checkAttrPermissionByIds(ctx, etlDroolsTaskMapper, etlDroolsTaskMapper.getTable(), ids, Const.ATTR_ACTIONS_DEL);
        if (ids != null) {
            for (String id : ids) {
                etlDroolsTaskMapper.deleteBatchById(id);
            }
        }
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public int updateTask(UserContext ctx, EtlDroolsTaskInfo etlDroolsTaskInfo) throws Exception {
        etlDroolsTaskInfo.setOwner(ctx.getOwner());
        EtlDroolsTaskInfo oldEtlDroolsTaskInfo = etlDroolsTaskMapper.selectByPrimaryKey(etlDroolsTaskInfo.getId());

        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, etlDroolsTaskInfo.getProduct_code(),
                etlDroolsTaskInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, oldEtlDroolsTaskInfo.getProduct_code(),
                oldEtlDroolsTaskInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);

        return etlDroolsTaskMapper.updateByPrimaryKeySelective(etlDroolsTaskInfo);
    }
}
