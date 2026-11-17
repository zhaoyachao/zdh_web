package com.zyc.zdh.service.impl;

import com.google.common.collect.Sets;
import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.PermissionDimensionMapper;
import com.zyc.zdh.dao.primary.PermissionUserDimensionValueMapper;
import com.zyc.zdh.dao.primary.ProductTagMapper;
import com.zyc.zdh.entity.PermissionDimensionInfo;
import com.zyc.zdh.entity.PermissionUserDimensionValueInfo;
import com.zyc.zdh.entity.ProductTagInfo;
import com.zyc.zdh.service.PermissionUserDimensionValueService;
import com.zyc.zdh.util.Const;
import com.zyc.zdh.util.JsonUtil;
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
import java.util.Map;
import java.util.Set;

/**
 * 用户维度关系信息业务服务实现
 */
@Service
public class PermissionUserDimensionValueServiceImpl implements PermissionUserDimensionValueService {

    @Autowired
    private PermissionUserDimensionValueMapper permissionUserDimensionValueMapper;

    @Autowired
    private PermissionDimensionMapper permissionDimensionMapper;

    @Autowired
    private ProductTagMapper productTagMapper;

    @Override
    public List<PermissionDimensionInfo> dimensionList(UserContext ctx, String context, String product_code, String user_account) throws Exception {
        checkPermissionByOwner(ctx, product_code);
        checkParam(user_account, "用户账户");

        List<PermissionDimensionInfo> permissionUserDimensionValueInfos = permissionUserDimensionValueMapper.selectDimByUser(product_code, user_account);

        return permissionUserDimensionValueInfos;
    }

    @Override
    public List<PermissionUserDimensionValueInfo> list(UserContext ctx, String context, String product_code, String user_account, String dim_code) throws Exception {
        checkPermissionByOwner(ctx, product_code);
        checkParam(user_account, "用户账户");

        Example example=new Example(PermissionUserDimensionValueInfo.class);
        Example.Criteria criteria=example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        criteria.andEqualTo("product_code", product_code);
        criteria.andEqualTo("user_account", user_account);
        criteria.andEqualTo("dim_code", dim_code);

        List<PermissionUserDimensionValueInfo> permissionUserDimensionValueInfos = permissionUserDimensionValueMapper.selectByExample(example);

        return permissionUserDimensionValueInfos;
    }

    @Override
    public PermissionUserDimensionValueInfo detail(UserContext ctx, String id) throws Exception {
        PermissionUserDimensionValueInfo permissionUserDimensionValueInfo = permissionUserDimensionValueMapper.selectByPrimaryKey(id);
        checkPermissionByOwner(ctx, permissionUserDimensionValueInfo.getProduct_code());
        return permissionUserDimensionValueInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void deleteBinding(UserContext ctx, String[] ids, String user_account) throws Exception {
        //根据ids 查询维度信息
        List<PermissionDimensionInfo> permissionDimensionInfos = permissionDimensionMapper.selectObjectByIds(permissionDimensionMapper.getTable(), ids);

        for (PermissionDimensionInfo permissionDimensionInfo: permissionDimensionInfos){
            checkPermissionByOwner(ctx, permissionDimensionInfo.getProduct_code());

            Example example=new Example(PermissionUserDimensionValueInfo.class);
            Example.Criteria criteria=example.createCriteria();
            criteria.andEqualTo("is_delete", Const.NOT_DELETE);
            criteria.andEqualTo("product_code", permissionDimensionInfo.getProduct_code());
            criteria.andEqualTo("user_account", user_account);
            criteria.andEqualTo("dim_code", permissionDimensionInfo.getDim_code());
            permissionUserDimensionValueMapper.deleteByExample(example);
        }
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void updateBinding(UserContext ctx, String product_code, String dim_code, String user_account, String[] dim_value_codes) throws Exception {
        checkPermissionByOwner(ctx, product_code);
        Example example=new Example(PermissionUserDimensionValueInfo.class);
        Example.Criteria criteria=example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        criteria.andEqualTo("product_code", product_code);
        criteria.andEqualTo("user_account", user_account);
        criteria.andEqualTo("dim_code", dim_code);

        if(dim_value_codes==null && dim_value_codes.length==0){
            permissionUserDimensionValueMapper.deleteByPrimaryKey(example);
            return;
        }

        List<PermissionUserDimensionValueInfo> permissionUserDimensionValueInfos = permissionUserDimensionValueMapper.selectByExample(example);

        List<PermissionUserDimensionValueInfo> updatePermissionUserDimensionValueInfos = new ArrayList<>();
        List<PermissionUserDimensionValueInfo> delPermissionUserDimensionValueInfos = new ArrayList<>();

        Set<String> dim_value_code_set = Sets.newHashSet(dim_value_codes);
        for(PermissionUserDimensionValueInfo permissionUserDimensionValueInfo: permissionUserDimensionValueInfos){
            if(dim_value_code_set.contains(permissionUserDimensionValueInfo.getDim_value_code())){
                updatePermissionUserDimensionValueInfos.add(permissionUserDimensionValueInfo);
                dim_value_code_set.remove(permissionUserDimensionValueInfo.getDim_value_code());
            }else{
                delPermissionUserDimensionValueInfos.add(permissionUserDimensionValueInfo);
                dim_value_code_set.remove(permissionUserDimensionValueInfo.getDim_value_code());
            }
        }

        if(dim_value_code_set.size()>0){
            for(String dim_value_code: dim_value_code_set){
                PermissionUserDimensionValueInfo permissionUserDimensionValueInfo = new PermissionUserDimensionValueInfo();
                permissionUserDimensionValueInfo.setProduct_code(product_code);
                permissionUserDimensionValueInfo.setDim_code(dim_code);
                permissionUserDimensionValueInfo.setUser_account(user_account);
                permissionUserDimensionValueInfo.setDim_value_code(dim_value_code);
                permissionUserDimensionValueInfo.setOwner(ctx.getOwner());
                permissionUserDimensionValueInfo.setIs_delete(Const.NOT_DELETE);
                permissionUserDimensionValueInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
                permissionUserDimensionValueInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
                permissionUserDimensionValueMapper.insertSelective(permissionUserDimensionValueInfo);
            }
        }

        for (PermissionUserDimensionValueInfo permissionUserDimensionValueInfo:delPermissionUserDimensionValueInfos){
            permissionUserDimensionValueMapper.deleteByPrimaryKey(permissionUserDimensionValueInfo);
        }

        for (PermissionUserDimensionValueInfo permissionUserDimensionValueInfo:updatePermissionUserDimensionValueInfos){
            permissionUserDimensionValueInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
            permissionUserDimensionValueMapper.updateByPrimaryKeySelective(permissionUserDimensionValueInfo);
        }
    }

    @Override
    public PermissionUserDimensionValueInfo attr(UserContext ctx, String dim_value_code, String product_code, String user_account, String dim_code) throws Exception {
        checkPermissionByOwner(ctx, product_code);
        checkParam(user_account, "用户账户");

        Example example=new Example(PermissionUserDimensionValueInfo.class);
        Example.Criteria criteria=example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        criteria.andEqualTo("product_code", product_code);
        criteria.andEqualTo("user_account", user_account);
        criteria.andEqualTo("dim_code", dim_code);
        criteria.andEqualTo("dim_value_code", dim_value_code);

        List<PermissionUserDimensionValueInfo> permissionUserDimensionValueInfos = permissionUserDimensionValueMapper.selectByExample(example);

        if(permissionUserDimensionValueInfos != null && permissionUserDimensionValueInfos.size()>=1){
            return permissionUserDimensionValueInfos.get(0);
        }
        return null;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public PermissionUserDimensionValueInfo attrUpdate(UserContext ctx, String product_code, String dim_code, String user_account, String dim_value_code,
                                                       String add,String edit,String del,String approve, String auto_attr) throws Exception {
        checkPermissionByOwner(ctx, product_code);

        Map<String, Object> ext = JsonUtil.createEmptyMap();

        if(!StringUtils.isEmpty(add)){
            add=add.equalsIgnoreCase(Const.SWITCH_ON)?"true":"";
            ext.put("add",add);
        }
        if(!StringUtils.isEmpty(edit)){
            edit=edit.equalsIgnoreCase(Const.SWITCH_ON)?"true":"";
            ext.put("edit",edit);
        }
        if(!StringUtils.isEmpty(del)){
            del=del.equalsIgnoreCase(Const.SWITCH_ON)?"true":"";
            ext.put("del",del);
        }
        if(!StringUtils.isEmpty(approve)){
            approve=approve.equalsIgnoreCase(Const.SWITCH_ON)?"true":"";
            ext.put("approve",approve);
        }
        if(!StringUtils.isEmpty(auto_attr)){
            String[] auto_attrs = auto_attr.split(";");
            for (int i=0;i<auto_attrs.length;i++){
                String[] kv = auto_attrs[i].split(":");
                ext.put(kv[0],kv[1]);
            }
        }

        Example example=new Example(PermissionUserDimensionValueInfo.class);
        Example.Criteria criteria=example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        criteria.andEqualTo("product_code", product_code);
        criteria.andEqualTo("user_account", user_account);
        criteria.andEqualTo("dim_code", dim_code);
        criteria.andEqualTo("dim_value_code", dim_value_code);

        PermissionUserDimensionValueInfo permissionUserDimensionValueInfo = new PermissionUserDimensionValueInfo();
        permissionUserDimensionValueInfo.setProduct_code(product_code);
        permissionUserDimensionValueInfo.setDim_code(dim_code);
        permissionUserDimensionValueInfo.setUser_account(user_account);
        permissionUserDimensionValueInfo.setDim_value_code(dim_value_code);
        permissionUserDimensionValueInfo.setIs_delete(Const.NOT_DELETE);


        PermissionUserDimensionValueInfo oldPermissionUserDimensionValueInfo = permissionUserDimensionValueMapper.selectOne(permissionUserDimensionValueInfo);
        if(oldPermissionUserDimensionValueInfo==null){
            //新增
            permissionUserDimensionValueInfo.setOwner(ctx.getOwner());
            permissionUserDimensionValueInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
            permissionUserDimensionValueInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
            permissionUserDimensionValueInfo.setExt(JsonUtil.formatJsonString(ext));
            permissionUserDimensionValueMapper.insertSelective(permissionUserDimensionValueInfo);

        }else{
            //更新
            oldPermissionUserDimensionValueInfo.setExt(JsonUtil.formatJsonString(ext));
            oldPermissionUserDimensionValueInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
            permissionUserDimensionValueMapper.updateByPrimaryKeySelective(oldPermissionUserDimensionValueInfo);
        }

        return permissionUserDimensionValueInfo;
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

    /**
     * 检查参数是否为空,为空直接抛出异常
     * @param param
     * @param name
     * @return
     * @throws Exception
     */
    private boolean checkParam(String param, String name) throws Exception {
        if(StringUtils.isEmpty(param)){
            throw  new Exception(name+"参数不可为空");
        }
        return true;
    }
}
