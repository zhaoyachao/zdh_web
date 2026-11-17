package com.zyc.zdh.service.impl;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.EtlTaskDataxMapper;
import com.zyc.zdh.dao.primary.EtlTaskUpdateLogsMapper;
import com.zyc.zdh.entity.EtlTaskDataxInfo;
import com.zyc.zdh.entity.EtlTaskUpdateLogs;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.service.ZdhDataxService;
import com.zyc.zdh.service.ZdhPermissionService;
import com.zyc.zdh.util.Const;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.session.RowBounds;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;

import java.sql.Timestamp;
import java.util.List;
import java.util.Map;

/**
 * ETL-datax任务业务服务实现
 */
@Service
public class ZdhDataxServiceImpl implements ZdhDataxService {

    @Autowired
    private EtlTaskUpdateLogsMapper etlTaskUpdateLogsMapper;
    @Autowired
    private EtlTaskDataxMapper etlTaskDataxMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;

    @Override
    public List<EtlTaskDataxInfo> list(UserContext ctx, String datax_context, String id) throws Exception {
        EtlTaskDataxInfo etlTaskDataxInfo=new EtlTaskDataxInfo();
        Example example= new Example(etlTaskDataxInfo.getClass());
        Example.Criteria cri=example.createCriteria();
        if(!StringUtils.isEmpty(datax_context)){
            cri.andLike("datax_context", getLikeCondition(datax_context));
        }
        if(!StringUtils.isEmpty(id)){
            cri.andEqualTo("id", id);
        }
        cri.andEqualTo("is_delete", Const.NOT_DELETE);

        dynamicPermissionByProductAndGroup(ctx, cri);
        example.setOrderByClause("id desc");
        List<EtlTaskDataxInfo> etlTaskDataxInfos = etlTaskDataxMapper.selectByExample(example);
        zdhPermissionService.dynamicAuth(ctx, etlTaskDataxInfos);

        return etlTaskDataxInfos;
    }

    @Override
    public PageResult<List<EtlTaskDataxInfo>> listByPage(UserContext ctx, String datax_context, String id,
                                                         Integer limit, Integer offset) throws Exception {
        EtlTaskDataxInfo etlTaskDataxInfo=new EtlTaskDataxInfo();
        Example example= new Example(etlTaskDataxInfo.getClass());
        Example.Criteria cri=example.createCriteria();
        if(!StringUtils.isEmpty(datax_context)){
            cri.andLike("datax_context", getLikeCondition(datax_context));
        }
        if(!StringUtils.isEmpty(id)){
            cri.andEqualTo("id", id);
        }
        cri.andEqualTo("is_delete", Const.NOT_DELETE);

        dynamicPermissionByProductAndGroup(ctx, cri);
        example.setOrderByClause("id desc");

        Integer total = etlTaskDataxMapper.selectCountByExample(example);
        List<EtlTaskDataxInfo> etlTaskDataxInfos = etlTaskDataxMapper.selectByExampleAndRowBounds(example, new RowBounds(offset, limit));

        zdhPermissionService.dynamicAuth(ctx, etlTaskDataxInfos);

        PageResult<List<EtlTaskDataxInfo>> pageResult=new PageResult<>();
        pageResult.setTotal(total);
        pageResult.setRows(etlTaskDataxInfos);

        return pageResult;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public int delete(UserContext ctx, String[] ids) throws Exception {
        zdhPermissionService.checkAttrPermissionByIds(ctx, etlTaskDataxMapper, etlTaskDataxMapper.getTable(), ids, Const.ATTR_ACTIONS_DEL);
        return etlTaskDataxMapper.deleteLogicByIds("etl_task_datax_info", ids, new Timestamp(System.currentTimeMillis()));
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void add(UserContext ctx, EtlTaskDataxInfo etlTaskDataxInfo) throws Exception {
        String owner = ctx.getOwner();
        etlTaskDataxInfo.setOwner(owner);
        String id=SnowflakeIdWorker.getInstance().nextId()+"";
        etlTaskDataxInfo.setId(id);
        etlTaskDataxInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
        etlTaskDataxInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        etlTaskDataxInfo.setIs_delete(Const.NOT_DELETE);

        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, etlTaskDataxInfo.getProduct_code(), etlTaskDataxInfo.getDim_group(), Const.ATTR_ACTIONS_ADD);

        etlTaskDataxMapper.insertSelective(etlTaskDataxInfo);

        if (etlTaskDataxInfo.getUpdate_context() != null && !etlTaskDataxInfo.getUpdate_context().equals("")) {
            //插入更新日志表
            EtlTaskUpdateLogs etlTaskUpdateLogs = new EtlTaskUpdateLogs();
            etlTaskUpdateLogs.setId(etlTaskDataxInfo.getId().toString());
            etlTaskUpdateLogs.setUpdate_context(etlTaskDataxInfo.getUpdate_context());
            etlTaskUpdateLogs.setUpdate_time(new Timestamp(System.currentTimeMillis()));
            etlTaskUpdateLogs.setOwner(owner);
            etlTaskUpdateLogsMapper.insertSelective(etlTaskUpdateLogs);
        }
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void update(UserContext ctx, EtlTaskDataxInfo etlTaskDataxInfo) throws Exception {
        String owner = ctx.getOwner();
        etlTaskDataxInfo.setOwner(owner);
        etlTaskDataxInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        etlTaskDataxInfo.setIs_delete(Const.NOT_DELETE);

        //获取旧数据用于权限校验与更新说明对比
        EtlTaskDataxInfo oldEtlTaskDataxInfo = etlTaskDataxMapper.selectByPrimaryKey(etlTaskDataxInfo.getId());

        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, etlTaskDataxInfo.getProduct_code(), etlTaskDataxInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, oldEtlTaskDataxInfo.getProduct_code(), oldEtlTaskDataxInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);

        etlTaskDataxMapper.updateByPrimaryKeySelective(etlTaskDataxInfo);

        if (etlTaskDataxInfo.getUpdate_context() != null && !etlTaskDataxInfo.getUpdate_context().equals("")
                && !etlTaskDataxInfo.getUpdate_context().equals(oldEtlTaskDataxInfo.getUpdate_context())) {
            //插入更新日志表
            EtlTaskUpdateLogs etlTaskUpdateLogs = new EtlTaskUpdateLogs();
            etlTaskUpdateLogs.setId(etlTaskDataxInfo.getId());
            etlTaskUpdateLogs.setUpdate_context(etlTaskDataxInfo.getUpdate_context());
            etlTaskUpdateLogs.setUpdate_time(new Timestamp(System.currentTimeMillis()));
            etlTaskUpdateLogs.setOwner(owner);
            etlTaskUpdateLogsMapper.insertSelective(etlTaskUpdateLogs);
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
     * 通过归属产品+归属组双重控制数据权限(dim_group in 可见归属组, product_code in 可见产品集合)
     */
    private void dynamicPermissionByProductAndGroup(UserContext ctx, Example.Criteria criteria) throws Exception {
        Map<String, List<String>> dimMap = zdhPermissionService.dynamicPermissionByProductAndGroup(ctx);
        criteria.andIn("dim_group", dimMap.get("dim_groups"));
        criteria.andIn("product_code", dimMap.get("product_codes"));
    }
}
