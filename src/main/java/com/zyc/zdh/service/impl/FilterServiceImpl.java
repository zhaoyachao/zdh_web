package com.zyc.zdh.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.google.common.collect.Lists;
import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.FilterMapper;
import com.zyc.zdh.entity.FilterInfo;
import com.zyc.zdh.entity.UserAndGroupPermissionDimensionValueInfo;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.service.FilterService;
import com.zyc.zdh.service.ZdhPermissionService;
import com.zyc.zdh.shiro.RedisUtil;
import com.zyc.zdh.util.Const;
import com.zyc.zdh.util.JsonUtil;
import com.zyc.zdh.util.SpringContext;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;

import java.sql.Timestamp;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 智能营销-过滤规则业务服务实现
 */
@Service
public class FilterServiceImpl implements FilterService {

    /**
     * 数据权限过滤:无权限时用于占位过滤的值(不存在的维度值,保证查询结果为空)
     */
    private static final String PERM_FILTER_NONE = "-1";

    @Autowired
    private FilterMapper filterMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;
    @Autowired
    private RedisUtil redisUtil;

    @Override
    public List<FilterInfo> selectByParams(UserContext ctx, String filter_name, String product_code, String dim_group) throws Exception {
        Example example=new Example(FilterInfo.class);
        Example.Criteria criteria=example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);

        //动态增加数据权限控制
        zdhPermissionService.dynamicPermissionByProductAndDimGroup(ctx, criteria);

        if(!StringUtils.isEmpty(product_code)){
            criteria.andEqualTo("product_code", product_code);
        }
        if(!StringUtils.isEmpty(dim_group)){
            criteria.andEqualTo("dim_group", dim_group);
        }

        Example.Criteria criteria2=example.createCriteria();
        if(!StringUtils.isEmpty(filter_name)){
            criteria2.orLike("filter_name", getLikeCondition(filter_name));
            criteria2.orLike("filter_code", getLikeCondition(filter_name));
            example.and(criteria2);
        }
        example.setOrderByClause("id desc");

        List<FilterInfo> filterInfos = filterMapper.selectByExample(example);
        zdhPermissionService.dynamicAuth(ctx, filterInfos);

        return filterInfos;
    }

    @Override
    public FilterInfo selectById(UserContext ctx, String id) throws Exception {
        FilterInfo filterInfo = filterMapper.selectByPrimaryKey(id);
        zdhPermissionService.checkAttrPermissionByProduct(ctx, filterInfo.getProduct_code(), Const.ATTR_ACTIONS_SELECT);
        return filterInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public FilterInfo update(UserContext ctx, FilterInfo filterInfo) throws Exception {

        FilterInfo oldFilterInfo = filterMapper.selectByPrimaryKey(filterInfo.getId());

        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, filterInfo.getProduct_code(), filterInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, oldFilterInfo.getProduct_code(), oldFilterInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);

        //strategyGroupInfo.setRule_json(jsonArray.toJSONString());
        filterInfo.setOwner(oldFilterInfo.getOwner());
        filterInfo.setCreate_time(oldFilterInfo.getCreate_time());
        filterInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        filterInfo.setIs_delete(Const.NOT_DELETE);
        filterMapper.updateByPrimaryKeySelective(filterInfo);

        return filterInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public int add(UserContext ctx, FilterInfo filterInfo) throws Exception {

        filterInfo.setId(SnowflakeIdWorker.getInstance().nextId()+"");
        filterInfo.setOwner(ctx.getOwner());
        filterInfo.setIs_delete(Const.NOT_DELETE);
        filterInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
        filterInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));

        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, filterInfo.getProduct_code(), filterInfo.getDim_group(), Const.ATTR_ACTIONS_ADD);

        return filterMapper.insertSelective(filterInfo);
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public int delete(UserContext ctx, String[] ids) throws Exception {
        zdhPermissionService.checkAttrPermissionByIds(ctx, filterMapper, filterMapper.getTable(), ids, Const.ATTR_ACTIONS_DEL);
        return filterMapper.deleteLogicByIds(filterMapper.getTable(),ids, new Timestamp(System.currentTimeMillis()));
    }

    @Override
    public void addValue(UserContext ctx, String id, String filter_value, String filter_operate) throws Exception {
        if(StringUtils.isEmpty(filter_value)){
            throw new Exception("过滤值不可为空");
        }
        if(StringUtils.isEmpty(filter_operate)){
            throw new Exception("过滤操作不可为空");
        }
        zdhPermissionService.checkAttrPermissionByIds(ctx, filterMapper, filterMapper.getTable(), new String[]{id}, Const.ATTR_ACTIONS_ADD);
        FilterInfo filterInfo = filterMapper.selectByPrimaryKey(id);
        if(!filterInfo.getEngine_type().equalsIgnoreCase("redis")){
            throw new Exception("过滤值新增当前仅支持redis引擎的过滤规则");
        }

        if(filter_operate.equalsIgnoreCase(Const.FILTER_OPERATE_ADD)){
            redisUtil.getRedisTemplate().opsForValue().set(filterInfo.getProduct_code()+"_filter:"+filterInfo.getFilter_code()+":"+filter_value, filter_value);
        }
        if(filter_operate.equalsIgnoreCase(Const.FILTER_OPERATE_DEL)){
            redisUtil.getRedisTemplate().delete(filterInfo.getProduct_code()+"_filter:"+filterInfo.getFilter_code()+":"+filter_value);
        }
    }

    /**
     * 返回 %conditon% 格式
     * @param condition
     * @return
     */
    private String getLikeCondition(String condition){
        return "%"+condition+"%";
    }
}
