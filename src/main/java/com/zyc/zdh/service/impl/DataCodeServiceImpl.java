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

        dynamicPermissionByProductAndGroup(ctx, criteria);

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
        checkPermissionByProductAndDimGroup(ctx, dataCodeInfo.getProduct_code(), dataCodeInfo.getDim_group());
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
            return null;
        }


        checkPermissionByProductAndDimGroup(ctx, dataCodeInfo.getProduct_code(), dataCodeInfo.getDim_group());
        checkPermissionByProductAndDimGroup(ctx, oldDataCodeInfo.getProduct_code(), oldDataCodeInfo.getDim_group());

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
            return null;
        }

        dataCodeInfo.setId(SnowflakeIdWorker.getInstance().nextId()+"");
        dataCodeInfo.setOwner(ctx.getOwner());
        dataCodeInfo.setIs_delete(Const.NOT_DELETE);
        dataCodeInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
        dataCodeInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));

        checkPermissionByProductAndDimGroup(ctx, dataCodeInfo.getProduct_code(), dataCodeInfo.getDim_group());
        dataCodeMapper.insertSelective(dataCodeInfo);
        return dataCodeInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void delete(UserContext ctx, String[] ids) throws Exception {
        checkPermissionByIds(ctx, dataCodeMapper, dataCodeMapper.getTable(), ids);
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

    /**
     * 通过指定产品和用户组校验是否有对应权限(不含动作校验)
     * @param ctx 用户上下文
     * @param product_code
     * @param dim_group
     * @throws Exception
     */
    private void checkPermissionByProductAndDimGroup(UserContext ctx, String product_code, String dim_group) throws Exception {
        if(StringUtils.isEmpty(product_code)){
            throw new Exception("产品code为空");
        }
        if(StringUtils.isEmpty(dim_group)){
            throw new Exception("维度-归属组为空");
        }
        Map<String, List<String>> dims = zdhPermissionService.dynamicPermissionByProductAndGroup(ctx);
        if(!dims.get("product_codes").contains(product_code)){
            throw new Exception("无产品权限,产品code: "+product_code);
        }
        if(!dims.get("dim_groups").contains(dim_group)){
            throw new Exception("无归属组权限,归属组code: "+dim_group);
        }
    }

    /**
     * 通过主键查询信息,并验证是否有产品和用户组权限(不含动作校验)
     * @param ctx 用户上下文
     * @param baseMapper
     * @param table
     * @param ids
     * @throws Exception
     */
    private void checkPermissionByIds(UserContext ctx, BaseMapper baseMapper, String table, String[] ids) throws Exception {
        Map<String, List<String>> dims = zdhPermissionService.dynamicPermissionByProductAndGroup(ctx);
        List<Map<String,Object>> list = baseMapper.selectListMapByIds(table, ids);
        if(list == null || list.size() == 0){
            throw new Exception("权限验证,未找到相关数据信息");
        }
        for(Map<String, Object> objectMap : list){
            if(objectMap.containsKey("product_code")){
                String product_code = objectMap.getOrDefault("product_code", "").toString();
                if(!dims.get("product_codes").contains(product_code)){
                    throw new Exception("无产品权限,产品code: "+product_code);
                }
            }
            if(objectMap.containsKey("dim_group")){
                String dim_group = objectMap.getOrDefault("dim_group", "").toString();
                if(!dims.get("dim_groups").contains(dim_group)){
                    throw new Exception("无归属组权限,归属组code: "+dim_group);
                }
            }
        }
    }
}
