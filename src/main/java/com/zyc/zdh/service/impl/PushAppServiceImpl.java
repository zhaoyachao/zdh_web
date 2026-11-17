package com.zyc.zdh.service.impl;

import com.zyc.notscan.BaseMapper;
import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.PushAppMapper;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.PushAppInfo;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.service.PushAppService;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * push app 配置业务服务实现
 */
@Service
public class PushAppServiceImpl implements PushAppService {

    @Autowired
    private PushAppMapper pushAppMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;

    @Override
    public List<PushAppInfo> list(UserContext ctx, String context, String product_code, String dim_group) throws Exception {
        Example example=new Example(PushAppInfo.class);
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
            criteria2.orLike("app_name", getLikeCondition(context));
            criteria.orLike("app", getLikeCondition(context));
            criteria.orLike("config", getLikeCondition(context));
            example.and(criteria2);
        }
        example.setOrderByClause("id desc");
        List<PushAppInfo> pushAppInfos = pushAppMapper.selectByExample(example);
        zdhPermissionService.dynamicAuth(ctx, pushAppInfos);

        return pushAppInfos;
    }

    @Override
    public PageResult<List<PushAppInfo>> listByPage(UserContext ctx, String context, String product_code,
                                                    String dim_group, int limit, int offset) throws Exception {
        Example example=new Example(PushAppInfo.class);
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
            criteria2.orLike("app_name", getLikeCondition(context));
            criteria.orLike("app", getLikeCondition(context));
            criteria.orLike("config", getLikeCondition(context));
            example.and(criteria2);
        }
        example.setOrderByClause("id desc");
        RowBounds rowBounds=new RowBounds(offset,limit);
        int total = pushAppMapper.selectCountByExample(example);

        List<PushAppInfo> pushAppInfos = pushAppMapper.selectByExampleAndRowBounds(example, rowBounds);
        zdhPermissionService.dynamicAuth(ctx, pushAppInfos);

        PageResult<List<PushAppInfo>> pageResult=new PageResult<>();
        pageResult.setTotal(total);
        pageResult.setRows(pushAppInfos);

        return pageResult;
    }

    @Override
    public PushAppInfo detail(UserContext ctx, String id) throws Exception {
        PushAppInfo pushAppInfo = pushAppMapper.selectByPrimaryKey(id);
        checkPermissionByProductAndDimGroup(ctx, pushAppInfo.getProduct_code(), pushAppInfo.getDim_group());
        return pushAppInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void update(UserContext ctx, PushAppInfo pushAppInfo) throws Exception {
        check_push_app(pushAppInfo.getApp(), pushAppInfo.getId());

        PushAppInfo oldPushAppInfo = pushAppMapper.selectByPrimaryKey(pushAppInfo.getId());

        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, pushAppInfo.getProduct_code(), pushAppInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, oldPushAppInfo.getProduct_code(), oldPushAppInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);

        pushAppInfo.setCreate_time(oldPushAppInfo.getCreate_time());
        pushAppInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        pushAppInfo.setIs_delete(Const.NOT_DELETE);
        pushAppMapper.updateByPrimaryKeySelective(pushAppInfo);
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void add(UserContext ctx, PushAppInfo pushAppInfo) throws Exception {

        check_push_app(pushAppInfo.getApp(), "");
        pushAppInfo.setId(SnowflakeIdWorker.getInstance().nextId()+"");
        pushAppInfo.setOwner(ctx.getOwner());
        pushAppInfo.setIs_delete(Const.NOT_DELETE);
        pushAppInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
        pushAppInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));

        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, pushAppInfo.getProduct_code(), pushAppInfo.getDim_group(), Const.ATTR_ACTIONS_ADD);
        pushAppMapper.insertSelective(pushAppInfo);
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void delete(UserContext ctx, String[] ids) throws Exception {
        checkPermissionByIds(ctx, pushAppMapper, pushAppMapper.getTable(), ids);
        pushAppMapper.deleteLogicByIds(pushAppMapper.getTable(),ids, new Timestamp(System.currentTimeMillis()));
    }

    /**
     * 校验app唯一性
     * @param app
     * @param id
     * @throws Exception
     */
    private void check_push_app(String app,String id) throws Exception {

        Map<String, Object> params = new HashMap<>();
        params.put("app", app);
        List<PushAppInfo> pushAppInfos = pushAppMapper.selectListByMap(pushAppMapper.getTable(), params);
        if(StringUtils.isEmpty(id)){
            if(pushAppInfos != null && pushAppInfos.size()>0){
                throw new Exception("app已经存在,使用信息的app英文名");
            }
        }else{
            if(pushAppInfos != null && pushAppInfos.size()>0){
                //遍历app
                for(PushAppInfo pushAppInfo: pushAppInfos){
                    if(pushAppInfo.getId().equalsIgnoreCase(id)){
                        continue;
                    }else{
                        throw new Exception("app已经存在,使用信息的app英文名");
                    }
                }

            }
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
