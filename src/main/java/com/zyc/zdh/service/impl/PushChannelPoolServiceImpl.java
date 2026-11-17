package com.zyc.zdh.service.impl;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.PushChannelPoolMapper;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.PushChannelPoolInfo;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.service.PushChannelPoolService;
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
 * push通道池配置业务服务实现
 */
@Service
public class PushChannelPoolServiceImpl implements PushChannelPoolService {

    @Autowired
    private PushChannelPoolMapper pushChannelPoolMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;

    @Override
    public List<PushChannelPoolInfo> list(UserContext ctx, String context, String product_code, String dim_group) throws Exception {
        Example example=new Example(PushChannelPoolInfo.class);
        Example.Criteria criteria=example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        dynamicPermissionByProductAndGroup(ctx, criteria);

        if(!StringUtils.isEmpty(product_code)){
            criteria.andEqualTo("product_code", product_code);
        }
        if(!StringUtils.isEmpty(dim_group)){
            criteria.andEqualTo("dim_group", dim_group);
        }
        Example.Criteria criteria2=example.createCriteria();
        if(!StringUtils.isEmpty(context)){
            criteria2.orLike("pool_name", getLikeCondition(context));
            criteria.orLike("pool_code", getLikeCondition(context));
            criteria.orLike("pool_config", getLikeCondition(context));
            example.and(criteria2);
        }
        example.setOrderByClause("id desc");
        List<PushChannelPoolInfo> pushChannelPoolInfos = pushChannelPoolMapper.selectByExample(example);
        zdhPermissionService.dynamicAuth(ctx, pushChannelPoolInfos);

        return pushChannelPoolInfos;
    }

    @Override
    public PageResult<List<PushChannelPoolInfo>> listByPage(UserContext ctx, String context, String product_code,
                                                            String dim_group, int limit, int offset) throws Exception {
        Example example=new Example(PushChannelPoolInfo.class);
        Example.Criteria criteria=example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);

        dynamicPermissionByProductAndGroup(ctx, criteria);

        if(!StringUtils.isEmpty(product_code)){
            criteria.andEqualTo("product_code", product_code);
        }
        if(!StringUtils.isEmpty(dim_group)){
            criteria.andEqualTo("dim_group", dim_group);
        }

        Example.Criteria criteria2=example.createCriteria();
        if(!StringUtils.isEmpty(context)){
            criteria2.orLike("context", getLikeCondition(context));
            example.and(criteria2);
        }
        example.setOrderByClause("id desc");
        RowBounds rowBounds=new RowBounds(offset,limit);
        int total = pushChannelPoolMapper.selectCountByExample(example);

        List<PushChannelPoolInfo> pushChannelPoolInfos = pushChannelPoolMapper.selectByExampleAndRowBounds(example, rowBounds);
        zdhPermissionService.dynamicAuth(ctx, pushChannelPoolInfos);

        PageResult<List<PushChannelPoolInfo>> pageResult=new PageResult<>();
        pageResult.setTotal(total);
        pageResult.setRows(pushChannelPoolInfos);

        return pageResult;
    }

    @Override
    public PushChannelPoolInfo detail(UserContext ctx, String id) throws Exception {
        PushChannelPoolInfo pushChannelPoolInfo = pushChannelPoolMapper.selectByPrimaryKey(id);
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx,  pushChannelPoolInfo.getProduct_code(),  pushChannelPoolInfo.getDim_group(), Const.ATTR_ACTIONS_SELECT);
        return pushChannelPoolInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void update(UserContext ctx, PushChannelPoolInfo pushChannelPoolInfo) throws Exception {

        PushChannelPoolInfo oldPushChannelPoolInfo = pushChannelPoolMapper.selectByPrimaryKey(pushChannelPoolInfo.getId());

        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, pushChannelPoolInfo.getProduct_code(), pushChannelPoolInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, oldPushChannelPoolInfo.getProduct_code(), oldPushChannelPoolInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);


        pushChannelPoolInfo.setCreate_time(oldPushChannelPoolInfo.getCreate_time());
        pushChannelPoolInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        pushChannelPoolInfo.setIs_delete(Const.NOT_DELETE);
        pushChannelPoolMapper.updateByPrimaryKeySelective(pushChannelPoolInfo);
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void add(UserContext ctx, PushChannelPoolInfo pushChannelPoolInfo) throws Exception {
        pushChannelPoolInfo.setId(SnowflakeIdWorker.getInstance().nextId()+"");
        pushChannelPoolInfo.setOwner(ctx.getOwner());
        pushChannelPoolInfo.setIs_delete(Const.NOT_DELETE);
        pushChannelPoolInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
        pushChannelPoolInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));

        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, pushChannelPoolInfo.getProduct_code(), pushChannelPoolInfo.getDim_group(), Const.ATTR_ACTIONS_ADD);
        pushChannelPoolMapper.insertSelective(pushChannelPoolInfo);
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void delete(UserContext ctx, String[] ids) throws Exception {
        zdhPermissionService.checkAttrPermissionByIds(ctx, pushChannelPoolMapper, pushChannelPoolMapper.getTable(), ids, Const.ATTR_ACTIONS_DEL);
        pushChannelPoolMapper.deleteLogicByIds(pushChannelPoolMapper.getTable(),ids, new Timestamp(System.currentTimeMillis()));
    }

    /**
     * 返回 %conditon% 格式
     * @param condition
     * @return
     */
    private String getLikeCondition(String condition){
        return "%"+condition+"%";
    }

    /**
     * 通过归属产品+归属组双重控制数据权限(dim_group in 可见归属组, product_code in 可见产品集合)
     * @param ctx 用户上下文
     * @param criteria
     * @throws Exception
     */
    private void dynamicPermissionByProductAndGroup(UserContext ctx, Example.Criteria criteria) throws Exception {
        Map<String, List<String>> dimMap = zdhPermissionService.dynamicPermissionByProductAndGroup(ctx);
        criteria.andIn("dim_group", dimMap.get("dim_groups"));
        criteria.andIn("product_code", dimMap.get("product_codes"));
    }
}
