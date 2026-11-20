package com.zyc.zdh.service.impl;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.DataTagMapper;
import com.zyc.zdh.entity.DataTagInfo;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.service.DataTagService;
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
 * 数据标识业务服务实现
 * 2024-12-31 v5.6.0+版本废弃
 */
@Service
public class DataTagServiceImpl implements DataTagService {

    @Autowired
    private DataTagMapper dataTagMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;

    @Override
    public PageResult<List<DataTagInfo>> selectByParamsByPage(UserContext ctx, String tag_context, String product_code,
                                                              int limit, int offset) throws Exception {
        checkParam(product_code, "产品代码");
        Example example = new Example(DataTagInfo.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        criteria.andEqualTo("product_code", product_code);

        zdhPermissionService.dynamicPermissionByProduct(ctx, criteria);

        Example.Criteria criteria2 = example.createCriteria();
        if (!StringUtils.isEmpty(tag_context)) {
            criteria2.orLike("tag_code", getLikeCondition(tag_context));
            criteria2.orLike("tag_name", getLikeCondition(tag_context));
            criteria2.orLike("product_code", getLikeCondition(tag_context));
            example.and(criteria2);
        }

        example.setOrderByClause("id desc");
        RowBounds rowBounds = new RowBounds(offset, limit);
        int total = dataTagMapper.selectCountByExample(example);

        List<DataTagInfo> dataTagInfos = dataTagMapper.selectByExampleAndRowBounds(example, rowBounds);
        zdhPermissionService.dynamicAuth(ctx, dataTagInfos);

        PageResult<List<DataTagInfo>> pageResult = new PageResult<>();
        pageResult.setTotal(total);
        pageResult.setRows(dataTagInfos);
        return pageResult;
    }

    @Override
    public List<DataTagInfo> selectByProductCode(UserContext ctx, String product_code) throws Exception {
        Example example = new Example(DataTagInfo.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        criteria.andEqualTo("product_code", product_code);
        zdhPermissionService.dynamicPermissionByProduct(ctx, criteria);
        return dataTagMapper.selectByExample(example);
    }

    @Override
    public DataTagInfo selectById(UserContext ctx, String id) throws Exception {
        DataTagInfo dataTagInfo = dataTagMapper.selectByPrimaryKey(id);
        zdhPermissionService.checkAttrPermissionByProduct(ctx, dataTagInfo.getProduct_code(), Const.ATTR_ACTIONS_SELECT);
        return dataTagInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public DataTagInfo update(UserContext ctx, DataTagInfo dataTagInfo) throws Exception {
        DataTagInfo oldDataTagInfo = dataTagMapper.selectByPrimaryKey(dataTagInfo.getId());

        checkPermissionByProduct(ctx, dataTagInfo.getProduct_code());
        checkPermissionByProduct(ctx, oldDataTagInfo.getProduct_code());

        dataTagInfo.setOwner(oldDataTagInfo.getOwner());
        dataTagInfo.setCreate_time(oldDataTagInfo.getCreate_time());
        dataTagInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        dataTagInfo.setIs_delete(Const.NOT_DELETE);
        dataTagMapper.updateByPrimaryKeySelective(dataTagInfo);

        return dataTagInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public int add(UserContext ctx, DataTagInfo dataTagInfo) throws Exception {
        dataTagInfo.setId(SnowflakeIdWorker.getInstance().nextId() + "");
        dataTagInfo.setOwner(ctx.getOwner());
        dataTagInfo.setIs_delete(Const.NOT_DELETE);
        dataTagInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
        dataTagInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        checkPermissionByProduct(ctx, dataTagInfo.getProduct_code());
        return dataTagMapper.insertSelective(dataTagInfo);
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public int delete(UserContext ctx, String[] ids) throws Exception {
        zdhPermissionService.checkAttrPermissionByIds(ctx, dataTagMapper, dataTagMapper.getTable(), ids, Const.ATTR_ACTIONS_DEL);
        return dataTagMapper.deleteLogicByIds(dataTagMapper.getTable(), ids, new Timestamp(System.currentTimeMillis()));
    }

    /**
     * 通过归属产品校验数据权限(通过产品code为空校验与产品权限校验)
     */
    private void checkPermissionByProduct(UserContext ctx, String product_code) throws Exception {
        if (StringUtils.isEmpty(product_code)) {
            throw new Exception("产品code为空");
        }
        Map<String, List<String>> dims = zdhPermissionService.dynamicPermissionByProductAndGroup(ctx);
        if (!dims.get("product_codes").contains(product_code)) {
            throw new Exception("无产品权限,产品code: " + product_code);
        }
    }

    /**
     * 检查参数是否为空,为空直接抛出异常
     */
    private void checkParam(String param, String name) throws Exception {
        if (StringUtils.isEmpty(param)) {
            throw new Exception(name + "参数不可为空");
        }
    }

    /**
     * 模糊查询条件, 返回 %condition% 格式
     */
    private String getLikeCondition(String condition) {
        return "%" + condition + "%";
    }
}
