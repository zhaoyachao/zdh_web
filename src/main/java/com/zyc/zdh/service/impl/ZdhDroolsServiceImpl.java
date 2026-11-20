package com.zyc.zdh.service.impl;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.EtlDroolsTaskMapper;
import com.zyc.zdh.entity.EtlDroolsTaskInfo;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.service.ZdhDroolsService;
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
 * drools任务业务服务实现
 */
@Deprecated
@Service
public class ZdhDroolsServiceImpl implements ZdhDroolsService {

    @Autowired
    private EtlDroolsTaskMapper etlDroolsTaskMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;

    @Override
    public EtlDroolsTaskInfo selectById(UserContext ctx, String id) throws Exception {
        EtlDroolsTaskInfo etlDroolsTaskInfo = etlDroolsTaskMapper.selectByPrimaryKey(id);
        //校验产品与归属组数据权限
        checkPermissionByProductAndDimGroup(ctx, etlDroolsTaskInfo.getProduct_code(), etlDroolsTaskInfo.getDim_group());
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

    /**
     * 通过指定产品和用户组校验是否有对应权限(内联自BaseController.checkPermissionByProductAndDimGroup, 语义不变)
     */
    private void checkPermissionByProductAndDimGroup(UserContext ctx, String product_code, String dim_group) throws Exception {
        if (StringUtils.isEmpty(product_code)) {
            throw new Exception("产品code为空");
        }
        if (StringUtils.isEmpty(dim_group)) {
            throw new Exception("维度-归属组为空");
        }
        Map<String, List<String>> dims = zdhPermissionService.dynamicPermissionByProductAndGroup(ctx);
        if (!dims.get("product_codes").contains(product_code)) {
            throw new Exception("无产品权限,产品code: " + product_code);
        }
        if (!dims.get("dim_groups").contains(dim_group)) {
            throw new Exception("无归属组权限,归属组code: " + dim_group);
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
}
