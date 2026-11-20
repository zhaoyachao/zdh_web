package com.zyc.zdh.service.impl;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.DataTagGroupMapper;
import com.zyc.zdh.entity.DataTagGroupInfo;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.service.DataTagGroupService;
import com.zyc.zdh.service.ZdhPermissionService;
import com.zyc.zdh.util.Const;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;

import java.sql.Timestamp;
import java.util.List;

/**
 * 数据标识组业务服务实现
 * 2024-12-31 v5.6.0+版本废弃
 */
@Service
public class DataTagGroupServiceImpl implements DataTagGroupService {

    @Autowired
    private DataTagGroupMapper dataTagGroupMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;

    @Override
    public List<DataTagGroupInfo> selectByParams(UserContext ctx, String tag_context, String product_code) throws Exception {
        checkParam(product_code, "product_code");
        Example example = new Example(DataTagGroupInfo.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        criteria.andEqualTo("product_code", product_code);

        zdhPermissionService.dynamicPermissionByProduct(ctx, criteria);

        Example.Criteria criteria2 = example.createCriteria();
        if (!StringUtils.isEmpty(tag_context)) {
            criteria2.orLike("tag_codes", getLikeCondition(tag_context));
            criteria2.orLike("tag_group_name", getLikeCondition(tag_context));
            criteria2.orLike("tag_group_code", getLikeCondition(tag_context));
            criteria2.orLike("product_code", getLikeCondition(tag_context));
            example.and(criteria2);
        }

        List<DataTagGroupInfo> dataTagGroupInfos = dataTagGroupMapper.selectByExample(example);
        zdhPermissionService.dynamicAuth(ctx, dataTagGroupInfos);
        return dataTagGroupInfos;
    }

    @Override
    public DataTagGroupInfo selectById(String id) throws Exception {
        return dataTagGroupMapper.selectByPrimaryKey(id);
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public int update(UserContext ctx, DataTagGroupInfo dataTagGroupInfo) throws Exception {
        DataTagGroupInfo oldDataTagGroupInfo = dataTagGroupMapper.selectByPrimaryKey(dataTagGroupInfo.getId());

        zdhPermissionService.checkAttrPermissionByProduct(ctx, dataTagGroupInfo.getProduct_code(), Const.ATTR_ACTIONS_EDIT);
        zdhPermissionService.checkAttrPermissionByProduct(ctx, oldDataTagGroupInfo.getProduct_code(), Const.ATTR_ACTIONS_EDIT);

        dataTagGroupInfo.setOwner(oldDataTagGroupInfo.getOwner());
        dataTagGroupInfo.setCreate_time(oldDataTagGroupInfo.getCreate_time());
        dataTagGroupInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        dataTagGroupInfo.setIs_delete(Const.NOT_DELETE);
        dataTagGroupMapper.updateByPrimaryKeySelective(dataTagGroupInfo);

        return 1;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public int add(UserContext ctx, DataTagGroupInfo dataTagGroupInfo) throws Exception {
        dataTagGroupInfo.setId(SnowflakeIdWorker.getInstance().nextId() + "");
        dataTagGroupInfo.setOwner(ctx.getOwner());
        dataTagGroupInfo.setIs_delete(Const.NOT_DELETE);
        dataTagGroupInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
        dataTagGroupInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));

        zdhPermissionService.checkAttrPermissionByProduct(ctx, dataTagGroupInfo.getProduct_code(), Const.ATTR_ACTIONS_ADD);
        return dataTagGroupMapper.insertSelective(dataTagGroupInfo);
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public int delete(UserContext ctx, String[] ids) throws Exception {
        zdhPermissionService.checkAttrPermissionByIds(ctx, dataTagGroupMapper, dataTagGroupMapper.getTable(), ids, Const.ATTR_ACTIONS_DEL);
        return dataTagGroupMapper.deleteLogicByIds(dataTagGroupMapper.getTable(), ids, new Timestamp(System.currentTimeMillis()));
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
