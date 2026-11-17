package com.zyc.zdh.service.impl;

import com.zyc.notscan.BaseMapper;
import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.PushChannelMapper;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.PushChannelInfo;
import com.zyc.zdh.service.PushChannelService;
import com.zyc.zdh.service.ZdhPermissionService;
import com.zyc.zdh.shiro.RedisUtil;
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
 * push通道配置业务服务实现
 */
@Service
public class PushChannelServiceImpl implements PushChannelService {

    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private PushChannelMapper pushChannelMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;

    @Override
    public List<PushChannelInfo> list(UserContext ctx, String context, String product_code,
                                      String dim_group, String channel_type) throws Exception {
        Example example=new Example(PushChannelInfo.class);
        Example.Criteria criteria=example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        dynamicPermissionByProductAndGroup(ctx, criteria);

        if(!StringUtils.isEmpty(product_code)){
            criteria.andEqualTo("product_code", product_code);
        }
        if(!StringUtils.isEmpty(dim_group)){
            criteria.andEqualTo("dim_group", dim_group);
        }

        if(!StringUtils.isEmpty(channel_type)){
            criteria.andEqualTo("channel_type", channel_type);
        }

        Example.Criteria criteria2=example.createCriteria();
        if(!StringUtils.isEmpty(context)){
            criteria.orLike("channel_name", getLikeCondition(context));
            criteria.orLike("channel_code", getLikeCondition(context));
            criteria.orLike("config", getLikeCondition(context));
            example.and(criteria2);
        }
        example.setOrderByClause("id desc");
        List<PushChannelInfo> pushChannelInfos = pushChannelMapper.selectByExample(example);
        zdhPermissionService.dynamicAuth(ctx, pushChannelInfos);

        return pushChannelInfos;
    }

    @Override
    public PageResult<List<PushChannelInfo>> listByPage(UserContext ctx, String context, String product_code,
                                                        String dim_group, int limit, int offset) throws Exception {
        Example example=new Example(PushChannelInfo.class);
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
            criteria.orLike("channel_name", getLikeCondition(context));
            criteria.orLike("channel_code", getLikeCondition(context));
            criteria.orLike("config", getLikeCondition(context));
            example.and(criteria2);
        }
        example.setOrderByClause("id desc");

        RowBounds rowBounds=new RowBounds(offset,limit);
        int total = pushChannelMapper.selectCountByExample(example);

        List<PushChannelInfo> pushChannelInfos = pushChannelMapper.selectByExampleAndRowBounds(example, rowBounds);
        zdhPermissionService.dynamicAuth(ctx, pushChannelInfos);

        PageResult<List<PushChannelInfo>> pageResult=new PageResult<>();
        pageResult.setTotal(total);
        pageResult.setRows(pushChannelInfos);

        return pageResult;
    }

    @Override
    public PushChannelInfo detail(UserContext ctx, String id) throws Exception {
        PushChannelInfo pushChannelInfo = pushChannelMapper.selectByPrimaryKey(id);
        checkPermissionByProductAndDimGroup(ctx, pushChannelInfo.getProduct_code(), pushChannelInfo.getDim_group());
        return pushChannelInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public String update(UserContext ctx, PushChannelInfo pushChannelInfo) throws Exception {

        PushChannelInfo oldPushChannelInfo = pushChannelMapper.selectByPrimaryKey(pushChannelInfo.getId());

        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, pushChannelInfo.getProduct_code(), pushChannelInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, oldPushChannelInfo.getProduct_code(), oldPushChannelInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);

        Example example=new Example(PushChannelInfo.class);
        Example.Criteria criteria=example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        criteria.andNotEqualTo("id", pushChannelInfo.getId());
        criteria.andEqualTo("channel_code", pushChannelInfo.getChannel_code());
        int count = pushChannelMapper.selectCountByExample(example);
        if (count > 0) {
            return "通道编码已存在";
        }

        pushChannelInfo.setCreate_time(oldPushChannelInfo.getCreate_time());
        pushChannelInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        pushChannelInfo.setIs_delete(Const.NOT_DELETE);
        pushChannelMapper.updateByPrimaryKeySelective(pushChannelInfo);

        return null;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public String add(UserContext ctx, PushChannelInfo pushChannelInfo) throws Exception {
        pushChannelInfo.setOwner(ctx.getOwner());
        pushChannelInfo.setIs_delete(Const.NOT_DELETE);
        pushChannelInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
        pushChannelInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));

        PushChannelInfo oldPushChannelInfo = new PushChannelInfo();
        oldPushChannelInfo.setChannel_code(pushChannelInfo.getChannel_code());
        oldPushChannelInfo.setIs_delete(Const.NOT_DELETE);
        int count = pushChannelMapper.selectCount(oldPushChannelInfo);
        if(count>0){
            return "通道编码已存在";
        }

        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, pushChannelInfo.getProduct_code(), pushChannelInfo.getDim_group(), Const.ATTR_ACTIONS_ADD);

        pushChannelMapper.insertSelective(pushChannelInfo);
        return null;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void delete(UserContext ctx, String[] ids) throws Exception {
        checkPermissionByIds(ctx, pushChannelMapper, pushChannelMapper.getTable(), ids);

        pushChannelMapper.deleteLogicByIds("push_channel_info",ids, new Timestamp(System.currentTimeMillis()));
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public PushChannelInfo updateStatus(UserContext ctx, String id, String status) throws Exception {

        PushChannelInfo oldPushChannelInfo = pushChannelMapper.selectByPrimaryKey(id);
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, oldPushChannelInfo.getProduct_code(), oldPushChannelInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);

        oldPushChannelInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        oldPushChannelInfo.setIs_delete(Const.NOT_DELETE);
        oldPushChannelInfo.setStatus(status);
        pushChannelMapper.updateByPrimaryKeySelective(oldPushChannelInfo);

        return oldPushChannelInfo;
    }

    @Override
    public Map<String, String> executeDetail(UserContext ctx, String id) throws Exception {
        PushChannelInfo pushChannelInfo = pushChannelMapper.selectByPrimaryKey(id);
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, pushChannelInfo.getProduct_code(), pushChannelInfo.getDim_group(), Const.ATTR_ACTIONS_ADD);

        //查询redis 获取转发策略
        String forward = (String)redisUtil.get("FORWARD_"+pushChannelInfo.getChannel_code());
        Map<String, String> forwardMap = new HashMap<>();
        forwardMap.put("product_code", pushChannelInfo.getProduct_code());
        forwardMap.put("channel_type", pushChannelInfo.getChannel_type());
        forwardMap.put("channel_code", forward);

        return forwardMap;
    }

    @Override
    public String executeUpdate(UserContext ctx, String id, String channel_code) throws Exception {
        PushChannelInfo pushChannelInfo = pushChannelMapper.selectByPrimaryKey(id);
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, pushChannelInfo.getProduct_code(), pushChannelInfo.getDim_group(), Const.ATTR_ACTIONS_ADD);

        if(pushChannelInfo.getChannel_code().equalsIgnoreCase(channel_code)){
            return "请勿选择当前渠道";
        }

        //查询redis 获取转发策略
        redisUtil.set("FORWARD_"+pushChannelInfo.getChannel_code(), channel_code);

        return null;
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
