package com.zyc.zdh.service.impl;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.PermissionDimensionValueMapper;
import com.zyc.zdh.entity.PermissionDimensionValueInfo;
import com.zyc.zdh.entity.PermissionDimensionValueNodeInfo;
import com.zyc.zdh.service.PermissionDimensionValueService;
import com.zyc.zdh.service.ZdhPermissionService;
import com.zyc.zdh.util.Const;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * 维度值信息业务服务实现
 */
@Service
public class PermissionDimensionValueServiceImpl implements PermissionDimensionValueService {

    @Autowired
    private PermissionDimensionValueMapper permissionDimensionValueMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;

    @Override
    public List<PermissionDimensionValueNodeInfo> nodeList(UserContext ctx, String product_code, String dim_code) throws Exception {
        zdhPermissionService.checkAdminPermission(ctx, product_code);

        Example example=new Example(PermissionDimensionValueInfo.class);
        Example.Criteria criteria=example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        criteria.andEqualTo("product_code", product_code);
        criteria.andEqualTo("dim_code", dim_code);

        List<PermissionDimensionValueInfo> permissionDimensionValueInfos = permissionDimensionValueMapper.selectByExample(example);
        List<PermissionDimensionValueNodeInfo> permissionDimensionValueNodeInfos=new ArrayList<>();
        for (PermissionDimensionValueInfo permissionDimensionValueInfo: permissionDimensionValueInfos){
            permissionDimensionValueNodeInfos.add(PermissionDimensionValueNodeInfo.build(permissionDimensionValueInfo));
        }

        return permissionDimensionValueNodeInfos;
    }

    @Override
    public List<PermissionDimensionValueInfo> list(UserContext ctx, String product_code, String dim_code) throws Exception {
        zdhPermissionService.checkAdminPermission(ctx, product_code);

        Example example=new Example(PermissionDimensionValueInfo.class);
        Example.Criteria criteria=example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        criteria.andEqualTo("product_code", product_code);
        criteria.andEqualTo("dim_code", dim_code);

        List<PermissionDimensionValueInfo> permissionDimensionValueInfos = permissionDimensionValueMapper.selectByExample(example);

        return permissionDimensionValueInfos;
    }

    @Override
    public PermissionDimensionValueInfo detailByCode(UserContext ctx, String product_code, String dim_code, String dim_value_code) throws Exception {
        zdhPermissionService.checkAdminPermission(ctx, product_code);

        PermissionDimensionValueInfo permissionDimensionValueInfo=new PermissionDimensionValueInfo();
        permissionDimensionValueInfo.setProduct_code(product_code);
        permissionDimensionValueInfo.setDim_code(dim_code);
        permissionDimensionValueInfo.setDim_value_code(dim_value_code);
        permissionDimensionValueInfo.setIs_delete(Const.NOT_DELETE);
        permissionDimensionValueInfo = permissionDimensionValueMapper.selectOne(permissionDimensionValueInfo);
        return permissionDimensionValueInfo;
    }

    @Override
    public PermissionDimensionValueInfo detail(UserContext ctx, String id) throws Exception {
        PermissionDimensionValueInfo permissionDimensionValueInfo = permissionDimensionValueMapper.selectByPrimaryKey(id);
        zdhPermissionService.checkAdminPermission(ctx, permissionDimensionValueInfo.getProduct_code());
        return permissionDimensionValueInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public PermissionDimensionValueInfo update(UserContext ctx, PermissionDimensionValueInfo permissionDimensionValueInfo) throws Exception {
        zdhPermissionService.checkAdminPermission(ctx, permissionDimensionValueInfo.getProduct_code());
        PermissionDimensionValueInfo oldPermissionDimensionValueInfo = permissionDimensionValueMapper.selectByPrimaryKey(permissionDimensionValueInfo.getId());
        zdhPermissionService.checkAdminPermission(ctx, oldPermissionDimensionValueInfo.getProduct_code());

        oldPermissionDimensionValueInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        oldPermissionDimensionValueInfo.setIs_delete(Const.NOT_DELETE);
        permissionDimensionValueMapper.updateByPrimaryKeySelective(permissionDimensionValueInfo);

        return oldPermissionDimensionValueInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public PermissionDimensionValueInfo updateParent(UserContext ctx, PermissionDimensionValueInfo permissionDimensionValueInfo) throws Exception {
        PermissionDimensionValueInfo oldPermissionDimensionValueInfo = permissionDimensionValueMapper.selectByPrimaryKey(permissionDimensionValueInfo.getId());
        zdhPermissionService.checkAdminPermission(ctx, oldPermissionDimensionValueInfo.getProduct_code());
        zdhPermissionService.checkAdminPermission(ctx, permissionDimensionValueInfo.getProduct_code());

        oldPermissionDimensionValueInfo.setDim_value_name(permissionDimensionValueInfo.getDim_value_name());
        oldPermissionDimensionValueInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        oldPermissionDimensionValueInfo.setIs_delete(Const.NOT_DELETE);
        oldPermissionDimensionValueInfo.setParent_dim_value_code(permissionDimensionValueInfo.getParent_dim_value_code());
        permissionDimensionValueMapper.updateByPrimaryKeySelective(oldPermissionDimensionValueInfo);

        return oldPermissionDimensionValueInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public PermissionDimensionValueInfo add(UserContext ctx, PermissionDimensionValueInfo permissionDimensionValueInfo) throws Exception {
        zdhPermissionService.checkAdminPermission(ctx, permissionDimensionValueInfo.getProduct_code());

        permissionDimensionValueInfo.setId(null);
        permissionDimensionValueInfo.setOwner(ctx.getOwner());
        permissionDimensionValueInfo.setIs_delete(Const.NOT_DELETE);
        permissionDimensionValueInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
        permissionDimensionValueInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        permissionDimensionValueMapper.insertSelective(permissionDimensionValueInfo);
        return permissionDimensionValueInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void delete(UserContext ctx, String id) throws Exception {
        List<PermissionDimensionValueInfo> permissionDimensionValueInfos = permissionDimensionValueMapper.selectObjectByIds(permissionDimensionValueMapper.getTable(), new String[]{id});
        if(permissionDimensionValueInfos != null){
            for (PermissionDimensionValueInfo permissionDimensionValueInfo: permissionDimensionValueInfos){
                zdhPermissionService.checkAdminPermission(ctx, permissionDimensionValueInfo.getProduct_code());
            }
        }
        permissionDimensionValueMapper.deleteLogicByIds(permissionDimensionValueMapper.getTable(),new String[]{id}, new Timestamp(System.currentTimeMillis()));
    }
}
