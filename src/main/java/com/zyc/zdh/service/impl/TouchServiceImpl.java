package com.zyc.zdh.service.impl;

import com.google.common.collect.Lists;
import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.TouchConfigMapper;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.TouchConfigInfo;
import com.zyc.zdh.service.TouchService;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 智能营销-过滤规则(触达配置)业务实现
 */
@Service
public class TouchServiceImpl implements TouchService {

    /**
     * 数据权限过滤:无权限时用于占位过滤的值(不存在的维度值,保证查询结果为空)
     */
    private static final String PERM_FILTER_NONE = "-1";

    @Autowired
    private TouchConfigMapper touchConfigMapper;

    @Autowired
    private ZdhPermissionService zdhPermissionService;

    @Override
    public PageResult<List<TouchConfigInfo>> touchList(UserContext ctx, String touch_context, String product_code, String dim_group, int limit, int offset) throws Exception {
        Example example=new Example(TouchConfigInfo.class);
        List<TouchConfigInfo> touchConfigInfos = new ArrayList<>();
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);

        //动态增加数据权限控制
        dynamicPermissionByProductAndGroup(ctx, criteria);

        if(!StringUtils.isEmpty(product_code)){
            criteria.andEqualTo("product_code", product_code);
        }
        if(!StringUtils.isEmpty(dim_group)){
            criteria.andEqualTo("dim_group", dim_group);
        }

        //criteria.andEqualTo("owner",getOwner());
        if (!StringUtils.isEmpty(touch_context)) {
            Example.Criteria cri2 = example.and();
            cri2.andLike("touch_context", getLikeCondition(touch_context));
            cri2.orLike("touch_config", getLikeCondition(touch_context));
        }

        example.setOrderByClause("id asc");
        RowBounds rowBounds=new RowBounds(offset,limit);
        int total = touchConfigMapper.selectCountByExample(example);

        touchConfigInfos = touchConfigMapper.selectByExampleAndRowBounds(example, rowBounds);
        zdhPermissionService.dynamicAuth(ctx, touchConfigInfos);

        PageResult<List<TouchConfigInfo>> pageResult=new PageResult<>();
        pageResult.setTotal(total);
        pageResult.setRows(touchConfigInfos);

        return pageResult;
    }

    @Override
    public TouchConfigInfo touchDetail(UserContext ctx, String id) throws Exception {
        TouchConfigInfo touchConfigInfo = touchConfigMapper.selectByPrimaryKey(id);
        checkPermissionByProductAndDimGroup(ctx, touchConfigInfo.getProduct_code(), touchConfigInfo.getDim_group());
        return touchConfigInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public TouchConfigInfo touchUpdate(UserContext ctx, TouchConfigInfo touchConfigInfo) throws Exception {
        if(StringUtils.isEmpty(touchConfigInfo.getTouch_context())){
            throw new Exception("触达说明参数不可为空");
        }
        if(StringUtils.isEmpty(touchConfigInfo.getTouch_task())){
            throw new Exception("触达类型参数不可为空");
        }

        TouchConfigInfo oldTouchConfigInfo = touchConfigMapper.selectByPrimaryKey(touchConfigInfo.getId());

        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, touchConfigInfo.getProduct_code(), touchConfigInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, oldTouchConfigInfo.getProduct_code(), oldTouchConfigInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);

        touchConfigInfo.setOwner(oldTouchConfigInfo.getOwner());
        touchConfigInfo.setCreate_time(oldTouchConfigInfo.getCreate_time());
        touchConfigInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        touchConfigInfo.setIs_delete(Const.NOT_DELETE);
        touchConfigMapper.updateByPrimaryKeySelective(touchConfigInfo);

        return touchConfigInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void touchAdd(UserContext ctx, TouchConfigInfo touchConfigInfo) throws Exception {
        if(StringUtils.isEmpty(touchConfigInfo.getTouch_context())){
            throw new Exception("触达说明参数不可为空");
        }
        if(StringUtils.isEmpty(touchConfigInfo.getTouch_task())){
            throw new Exception("触达类型参数不可为空");
        }

        touchConfigInfo.setOwner(ctx.getOwner());
        touchConfigInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
        touchConfigInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        touchConfigInfo.setIs_delete(Const.NOT_DELETE);

        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, touchConfigInfo.getProduct_code(), touchConfigInfo.getDim_group(), Const.ATTR_ACTIONS_ADD);

        touchConfigMapper.insertSelective(touchConfigInfo);
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void touchDelete(UserContext ctx, String[] ids) throws Exception {
        zdhPermissionService.checkAttrPermissionByIds(ctx, touchConfigMapper, touchConfigMapper.getTable(), ids, Const.ATTR_ACTIONS_DEL);
        touchConfigMapper.deleteLogicByIds(touchConfigMapper.getTable(),ids, new Timestamp(System.currentTimeMillis()));
    }

    @Override
    public List<TouchConfigInfo> touchListByTask(UserContext ctx, String touch_task) throws Exception {
        Example example=new Example(TouchConfigInfo.class);
        Example.Criteria criteria=example.createCriteria();
        criteria.andEqualTo("touch_task", touch_task);
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        criteria.andEqualTo("owner", ctx.getOwner());

        List<TouchConfigInfo> touchConfigInfos = touchConfigMapper.selectByExample(example);
        return touchConfigInfos;
    }

    /**
     * 通过归属产品+归属组校验权限(按BaseController.checkPermissionByProductAndDimGroup原语义复刻)
     * @param ctx 用户上下文
     * @param product_code 产品code
     * @param dim_group 维度-归属组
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
     * 动态增加数据权限控制(按BaseController.dynamicPermissionByProductAndGroup原语义复刻)
     * @param ctx 用户上下文
     * @param criteria 查询条件
     * @throws Exception
     */
    private void dynamicPermissionByProductAndGroup(UserContext ctx, Example.Criteria criteria) throws Exception {
        Map<String, List<String>> dimMap = zdhPermissionService.dynamicPermissionByProductAndGroup(ctx);
        criteria.andIn("dim_group", dimMap.getOrDefault("dim_groups", Lists.newArrayList(PERM_FILTER_NONE)));
        criteria.andIn("product_code", dimMap.getOrDefault("product_codes", Lists.newArrayList(PERM_FILTER_NONE)));
    }

    /**
     * 返回 %conditon% 格式(按BaseController.getLikeCondition原语义复刻)
     * @param condition
     * @return
     */
    private String getLikeCondition(String condition){
        return "%"+condition+"%";
    }
}
