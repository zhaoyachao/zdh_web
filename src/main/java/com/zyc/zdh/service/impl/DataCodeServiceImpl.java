package com.zyc.zdh.service.impl;

import com.zyc.notscan.BaseMapper;
import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.DataCodeMapper;
import com.zyc.zdh.entity.DataCodeInfo;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.service.DataCodeService;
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
 * data节点配置业务服务实现
 */
@Service
public class DataCodeServiceImpl implements DataCodeService {

    @Autowired
    private DataCodeMapper dataCodeMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;

    @Override
    public List<DataCodeInfo> selectByParams(UserContext ctx, String context, String product_code, String dim_group) throws Exception {
        Example example=new Example(DataCodeInfo.class);
        Example.Criteria criteria=example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        zdhPermissionService.dynamicPermissionByProductAndDimGroup(ctx, criteria);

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
        List<DataCodeInfo> dataCodeInfos = dataCodeMapper.selectByExample(example);
        zdhPermissionService.dynamicAuth(ctx, dataCodeInfos);

        return dataCodeInfos;
    }


    @Override
    public PageResult<List<DataCodeInfo>> selectByParamsByPage(UserContext ctx, String context, String product_code,
                                                               String dim_group, int limit, int offset) throws Exception {
        Example example=new Example(DataCodeInfo.class);
        Example.Criteria criteria=example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);

        zdhPermissionService.dynamicPermissionByProductAndDimGroup(ctx, criteria);

        if(!StringUtils.isEmpty(product_code)){
            criteria.andEqualTo("product_code", product_code);
        }
        if(!StringUtils.isEmpty(dim_group)){
            criteria.andEqualTo("dim_group", dim_group);
        }

        Example.Criteria criteria2=example.createCriteria();
        if(!StringUtils.isEmpty(context)){
            criteria2.orLike("code_desc", getLikeCondition(context));
            criteria2.orLike("code_name", getLikeCondition(context));
            criteria2.orLike("code", getLikeCondition(context));
            example.and(criteria2);
        }
        example.setOrderByClause("id desc");
        RowBounds rowBounds=new RowBounds(offset,limit);
        int total = dataCodeMapper.selectCountByExample(example);

        List<DataCodeInfo> dataCodeInfos = dataCodeMapper.selectByExampleAndRowBounds(example, rowBounds);
        zdhPermissionService.dynamicAuth(ctx, dataCodeInfos);

        PageResult<List<DataCodeInfo>> pageResult=new PageResult<>();
        pageResult.setTotal(total);
        pageResult.setRows(dataCodeInfos);

        return pageResult;
    }

    @Override
    public DataCodeInfo selectById(UserContext ctx, String id) throws Exception {
        DataCodeInfo dataCodeInfo = dataCodeMapper.selectByPrimaryKey(id);
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, dataCodeInfo.getProduct_code(), dataCodeInfo.getDim_group(), Const.ATTR_ACTIONS_SELECT);
        return dataCodeInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public DataCodeInfo update(UserContext ctx, DataCodeInfo dataCodeInfo) throws Exception {

        DataCodeInfo oldDataCodeInfo = dataCodeMapper.selectByPrimaryKey(dataCodeInfo.getId());

        //校验code是否唯一
        Example example=new Example(DataCodeInfo.class);
        Example.Criteria criteria=example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        criteria.andEqualTo("code", dataCodeInfo.getCode());
        criteria.andNotEqualTo("id", dataCodeInfo.getId());

        List<DataCodeInfo> dcis = dataCodeMapper.selectByExample(example);
        if(dcis!=null && dcis.size()>0){
            throw new Exception("code已存在");
        }

        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, dataCodeInfo.getProduct_code(), dataCodeInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, oldDataCodeInfo.getProduct_code(), oldDataCodeInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);

        dataCodeInfo.setCreate_time(oldDataCodeInfo.getCreate_time());
        dataCodeInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        dataCodeInfo.setIs_delete(Const.NOT_DELETE);
        dataCodeMapper.updateByPrimaryKeySelective(dataCodeInfo);

        return dataCodeInfo;
    }


    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public DataCodeInfo add(UserContext ctx, DataCodeInfo dataCodeInfo) throws Exception {

        //校验code是否唯一
        Example example=new Example(DataCodeInfo.class);
        Example.Criteria criteria=example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        criteria.andEqualTo("code", dataCodeInfo.getCode());

        List<DataCodeInfo> dcis = dataCodeMapper.selectByExample(example);
        if(dcis!=null && dcis.size()>0){
            throw new Exception("code已存在");
        }
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, dataCodeInfo.getProduct_code(), dataCodeInfo.getDim_group(), Const.ATTR_ACTIONS_ADD);

        dataCodeInfo.setId(SnowflakeIdWorker.getInstance().nextId()+"");
        dataCodeInfo.setOwner(ctx.getOwner());
        dataCodeInfo.setIs_delete(Const.NOT_DELETE);
        dataCodeInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
        dataCodeInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));


        dataCodeMapper.insertSelective(dataCodeInfo);
        return dataCodeInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void delete(UserContext ctx, String[] ids) throws Exception {
        zdhPermissionService.checkAttrPermissionByIds(ctx, dataCodeMapper, dataCodeMapper.getTable(), ids, Const.ATTR_ACTIONS_DEL);
        dataCodeMapper.deleteLogicByIds(dataCodeMapper.getTable(),ids, new Timestamp(System.currentTimeMillis()));
    }

    /**
     * 模糊查询条件, 返回 %condition% 格式
     * @param condition
     * @return
     */
    private String getLikeCondition(String condition){
        return "%"+condition+"%";
    }
}
