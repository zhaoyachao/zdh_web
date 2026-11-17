package com.zyc.zdh.service.impl;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.PermissionDimensionValueMapper;
import com.zyc.zdh.dao.primary.ProductTagMapper;
import com.zyc.zdh.entity.PermissionDimensionValueInfo;
import com.zyc.zdh.entity.PermissionDimensionValueNodeInfo;
import com.zyc.zdh.entity.ProductTagInfo;
import com.zyc.zdh.service.PermissionDimensionValueService;
import com.zyc.zdh.util.Const;
import com.zyc.zdh.util.LogUtil;
import org.apache.commons.lang3.StringUtils;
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
    private ProductTagMapper productTagMapper;

    @Override
    public List<PermissionDimensionValueNodeInfo> nodeList(UserContext ctx, String product_code, String dim_code) throws Exception {
        checkPermissionByOwner(ctx, product_code);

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
        checkPermissionByOwner(ctx, product_code);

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
        checkPermissionByOwner(ctx, product_code);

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
        checkPermissionByOwner(ctx, permissionDimensionValueInfo.getProduct_code());
        return permissionDimensionValueInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public PermissionDimensionValueInfo update(UserContext ctx, PermissionDimensionValueInfo permissionDimensionValueInfo) throws Exception {
        checkPermissionByOwner(ctx, permissionDimensionValueInfo.getProduct_code());
        PermissionDimensionValueInfo oldPermissionDimensionValueInfo = permissionDimensionValueMapper.selectByPrimaryKey(permissionDimensionValueInfo.getId());
        checkPermissionByOwner(ctx, oldPermissionDimensionValueInfo.getProduct_code());

        oldPermissionDimensionValueInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        oldPermissionDimensionValueInfo.setIs_delete(Const.NOT_DELETE);
        permissionDimensionValueMapper.updateByPrimaryKeySelective(permissionDimensionValueInfo);

        return oldPermissionDimensionValueInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public PermissionDimensionValueInfo updateParent(UserContext ctx, PermissionDimensionValueInfo permissionDimensionValueInfo) throws Exception {
        PermissionDimensionValueInfo oldPermissionDimensionValueInfo = permissionDimensionValueMapper.selectByPrimaryKey(permissionDimensionValueInfo.getId());
        checkPermissionByOwner(ctx, oldPermissionDimensionValueInfo.getProduct_code());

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
        checkPermissionByOwner(ctx, permissionDimensionValueInfo.getProduct_code());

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
                checkPermissionByOwner(ctx, permissionDimensionValueInfo.getProduct_code());
            }
        }
        permissionDimensionValueMapper.deleteLogicByIds(permissionDimensionValueMapper.getTable(),new String[]{id}, new Timestamp(System.currentTimeMillis()));
    }

    /**
     * 当前登录用户操作产品权限(仅产品管理员)
     * @param ctx 用户上下文
     * @param product_code
     * @return
     */
    private void checkPermissionByOwner(UserContext ctx, String product_code) throws Exception {
        boolean isPermission = checkPermission(ctx, product_code);
        if(!isPermission){
            throw new Exception("产品code: "+product_code+" ,无权限");
        }
    }

    /**
     * 用户操作产品权限(仅产品管理员)
     * @param ctx 用户上下文
     * @param product_code
     * @param owner
     * @return
     */
    private boolean checkPermission(UserContext ctx, String product_code){
        try{

            if(StringUtils.isEmpty(product_code) || StringUtils.isEmpty(ctx.getOwner())){
                throw new Exception("产品code或者用户账号为空");
            }

            Example example=new Example(ProductTagInfo.class);
            Example.Criteria criteria=example.createCriteria();
            criteria.andEqualTo("is_delete", Const.NOT_DELETE);
            criteria.andCondition("find_in_set('"+ctx.getOwner()+"', product_admin)");
            criteria.andEqualTo("product_code", product_code);
            int count = productTagMapper.selectCountByExample(example);

            if(count != 1){
                return false;
            }
            return true;
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
        }

        return false;
    }
}
