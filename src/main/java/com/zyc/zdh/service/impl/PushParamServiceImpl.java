package com.zyc.zdh.service.impl;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.PushParamMapper;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.PushParamInfo;
import com.zyc.zdh.entity.UserAndGroupPermissionDimensionValueInfo;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.service.PushParamService;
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
 * 模版参数配置业务服务实现
 */
@Service
public class PushParamServiceImpl implements PushParamService {

    /** 数据权限过滤:无权限时用于占位过滤的值(不存在的维度值,保证查询结果为空) */
    private static final String PERM_FILTER_NONE = "-1";

    @Autowired
    private PushParamMapper pushParamMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;

    @Override
    public List<PushParamInfo> list(UserContext ctx, String context, String product_code) throws Exception {
        Example example = new Example(PushParamInfo.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        zdhPermissionService.dynamicPermissionByProduct(ctx, criteria);

        if (!StringUtils.isEmpty(product_code)) {
            criteria.andEqualTo("product_code", product_code);
        }

        Example.Criteria criteria2 = example.createCriteria();
        if (!StringUtils.isEmpty(context)) {
            criteria2.orLike("param_code", getLikeCondition(context));
            criteria2.orLike("param_name", getLikeCondition(context));
            criteria2.orLike("param_value", getLikeCondition(context));
            example.and(criteria2);
        }
        example.setOrderByClause("id desc");
        List<PushParamInfo> pushParamInfos = pushParamMapper.selectByExample(example);
        zdhPermissionService.dynamicAuth(ctx, pushParamInfos);

        return pushParamInfos;
    }

    @Override
    public PageResult<List<PushParamInfo>> listByPage(UserContext ctx, String context, String product_code,
                                                      int limit, int offset) throws Exception {
        Example example = new Example(PushParamInfo.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        zdhPermissionService.dynamicPermissionByProduct(ctx, criteria);

        if (!StringUtils.isEmpty(product_code)) {
            criteria.andEqualTo("product_code", product_code);
        }

        Example.Criteria criteria2 = example.createCriteria();
        if (!StringUtils.isEmpty(context)) {
            criteria2.orLike("param_code", getLikeCondition(context));
            criteria2.orLike("param_name", getLikeCondition(context));
            criteria2.orLike("param_value", getLikeCondition(context));
            example.and(criteria2);
        }
        example.setOrderByClause("id desc");
        RowBounds rowBounds = new RowBounds(offset, limit);
        int total = pushParamMapper.selectCountByExample(example);

        List<PushParamInfo> pushParamInfos = pushParamMapper.selectByExampleAndRowBounds(example, rowBounds);
        zdhPermissionService.dynamicAuth(ctx, pushParamInfos);

        PageResult<List<PushParamInfo>> pageResult = new PageResult<>();
        pageResult.setTotal(total);
        pageResult.setRows(pushParamInfos);

        return pageResult;
    }

    @Override
    public PushParamInfo detail(UserContext ctx, String id) throws Exception {
        PushParamInfo pushParamInfo = pushParamMapper.selectByPrimaryKey(id);
        zdhPermissionService.checkAttrPermissionByProduct(ctx, pushParamInfo.getProduct_code(), Const.ATTR_ACTIONS_SELECT);
        return pushParamInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public String add(UserContext ctx, PushParamInfo pushParamInfo) throws Exception {
        pushParamInfo.setId(SnowflakeIdWorker.getInstance().nextId() + "");
        pushParamInfo.setOwner(ctx.getOwner());
        pushParamInfo.setIs_delete(Const.NOT_DELETE);
        pushParamInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
        pushParamInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));

        zdhPermissionService.checkAttrPermissionByProduct(ctx, pushParamInfo.getProduct_code(), Const.ATTR_ACTIONS_ADD);

        // 检查param_code是否重复
        if (checkParamCode(pushParamInfo.getParam_code())) {
            return "参数编码[" + pushParamInfo.getParam_code() + "]已存在";
        }

        pushParamMapper.insertSelective(pushParamInfo);
        return null;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public String update(UserContext ctx, PushParamInfo pushParamInfo) throws Exception {
        PushParamInfo oldPushParamInfo = pushParamMapper.selectByPrimaryKey(pushParamInfo.getId());

        zdhPermissionService.checkAttrPermissionByProduct(ctx, pushParamInfo.getProduct_code(), Const.ATTR_ACTIONS_EDIT);
        zdhPermissionService.checkAttrPermissionByProduct(ctx, oldPushParamInfo.getProduct_code(), Const.ATTR_ACTIONS_EDIT);

        // 检查param_code是否重复(排除自身)
        if (checkParamCodeExcludeId(pushParamInfo.getParam_code(), pushParamInfo.getId())) {
            return "参数编码[" + pushParamInfo.getParam_code() + "]已存在";
        }

        pushParamInfo.setCreate_time(oldPushParamInfo.getCreate_time());
        pushParamInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        pushParamInfo.setIs_delete(Const.NOT_DELETE);
        pushParamMapper.updateByPrimaryKeySelective(pushParamInfo);

        return null;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void delete(UserContext ctx, String[] ids) throws Exception {
        zdhPermissionService.checkAttrPermissionByIds(ctx, pushParamMapper, pushParamMapper.getTable(), ids, Const.ATTR_ACTIONS_DEL);
        pushParamMapper.deleteLogicByIds(pushParamMapper.getTable(), ids, new Timestamp(System.currentTimeMillis()));
    }

    /**
     * 检查参数编码是否已存在
     */
    private boolean checkParamCode(String paramCode) {
        Example example = new Example(PushParamInfo.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("param_code", paramCode);
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        int count = pushParamMapper.selectCountByExample(example);
        return count > 0;
    }

    /**
     * 检查参数编码是否已存在(排除指定ID)
     */
    private boolean checkParamCodeExcludeId(String paramCode, String excludeId) {
        Example example = new Example(PushParamInfo.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("param_code", paramCode);
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        criteria.andNotEqualTo("id", excludeId);
        int count = pushParamMapper.selectCountByExample(example);
        return count > 0;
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
