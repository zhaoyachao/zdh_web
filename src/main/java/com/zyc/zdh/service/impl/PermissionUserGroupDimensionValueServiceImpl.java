package com.zyc.zdh.service.impl;

import com.google.common.collect.Sets;
import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.PermissionDimensionMapper;
import com.zyc.zdh.dao.primary.PermissionUserGroupDimensionValueMapper;
import com.zyc.zdh.dao.primary.ProductTagMapper;
import com.zyc.zdh.entity.PermissionDimensionInfo;
import com.zyc.zdh.entity.PermissionUserGroupDimensionValueInfo;
import com.zyc.zdh.entity.ProductTagInfo;
import com.zyc.zdh.service.PermissionUserGroupDimensionValueService;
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
 * 用户组维度关系信息业务服务实现
 */
@Service
public class PermissionUserGroupDimensionValueServiceImpl implements PermissionUserGroupDimensionValueService {

    @Autowired
    private PermissionUserGroupDimensionValueMapper permissionUserGroupDimensionValueMapper;
    @Autowired
    private PermissionDimensionMapper permissionDimensionMapper;
    @Autowired
    private ProductTagMapper productTagMapper;

    @Override
    public List<PermissionDimensionInfo> dimensionList(UserContext ctx, String context, String product_code, String group_code) throws Exception {
        checkPermissionByOwner(ctx, product_code);
        checkParam(group_code, "用户组");

        List<PermissionDimensionInfo> permissionUserDimensionValueInfos = permissionUserGroupDimensionValueMapper.selectDimByGroup(product_code, group_code);

        return permissionUserDimensionValueInfos;
    }

    @Override
    public List<PermissionUserGroupDimensionValueInfo> list(UserContext ctx, String context, String product_code, String group_code, String dim_code) throws Exception {
        checkPermissionByOwner(ctx, product_code);
        checkParam(group_code, "用户组");


        Example example=new Example(PermissionUserGroupDimensionValueInfo.class);
        Example.Criteria criteria=example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        criteria.andEqualTo("product_code", product_code);
        criteria.andEqualTo("group_code", group_code);
        criteria.andEqualTo("dim_code", dim_code);
        Example.Criteria criteria2=example.createCriteria();
        if(!StringUtils.isEmpty(context)){
            criteria2.orLike("context", getLikeCondition(context));
            example.and(criteria2);
        }

        List<PermissionUserGroupDimensionValueInfo> permissionUserGroupDimensionValueInfos = permissionUserGroupDimensionValueMapper.selectByExample(example);

        return permissionUserGroupDimensionValueInfos;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void updateBinding(UserContext ctx, String product_code, String dim_code, String group_code, String[] dim_value_codes) throws Exception {
        checkPermissionByOwner(ctx, product_code);

        Example example=new Example(PermissionUserGroupDimensionValueInfo.class);
        Example.Criteria criteria=example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        criteria.andEqualTo("product_code", product_code);
        criteria.andEqualTo("group_code", group_code);
        criteria.andEqualTo("dim_code", dim_code);


        if(dim_value_codes==null && dim_value_codes.length==0){
            permissionUserGroupDimensionValueMapper.deleteByPrimaryKey(example);
            return;
        }


        List<PermissionUserGroupDimensionValueInfo> permissionUserGroupDimensionValueInfos = permissionUserGroupDimensionValueMapper.selectByExample(example);

        List<PermissionUserGroupDimensionValueInfo> updatePermissionUserGroupDimensionValueInfos = new ArrayList<>();
        List<PermissionUserGroupDimensionValueInfo> delPermissionUserGroupDimensionValueInfos = new ArrayList<>();

        Set<String> dim_value_code_set = Sets.newHashSet(dim_value_codes);
        for(PermissionUserGroupDimensionValueInfo permissionUserGroupDimensionValueInfo: permissionUserGroupDimensionValueInfos){
            if(dim_value_code_set.contains(permissionUserGroupDimensionValueInfo.getDim_value_code())){
                updatePermissionUserGroupDimensionValueInfos.add(permissionUserGroupDimensionValueInfo);
                dim_value_code_set.remove(permissionUserGroupDimensionValueInfo.getDim_value_code());
            }else{
                delPermissionUserGroupDimensionValueInfos.add(permissionUserGroupDimensionValueInfo);
                dim_value_code_set.remove(permissionUserGroupDimensionValueInfo.getDim_value_code());
            }
        }


        if(dim_value_code_set.size()>0){
            for(String dim_value_code: dim_value_code_set){
                PermissionUserGroupDimensionValueInfo permissionUserGroupDimensionValueInfo = new PermissionUserGroupDimensionValueInfo();
                permissionUserGroupDimensionValueInfo.setProduct_code(product_code);
                permissionUserGroupDimensionValueInfo.setDim_code(dim_code);
                permissionUserGroupDimensionValueInfo.setGroup_code(group_code);
                permissionUserGroupDimensionValueInfo.setDim_value_code(dim_value_code);
                permissionUserGroupDimensionValueInfo.setOwner(ctx.getOwner());
                permissionUserGroupDimensionValueInfo.setIs_delete(Const.NOT_DELETE);
                permissionUserGroupDimensionValueInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
                permissionUserGroupDimensionValueInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
                permissionUserGroupDimensionValueMapper.insertSelective(permissionUserGroupDimensionValueInfo);
            }
        }


        for (PermissionUserGroupDimensionValueInfo permissionUserGroupDimensionValueInfo:delPermissionUserGroupDimensionValueInfos){
            permissionUserGroupDimensionValueMapper.deleteByPrimaryKey(permissionUserGroupDimensionValueInfo);
        }

        for (PermissionUserGroupDimensionValueInfo permissionUserGroupDimensionValueInfo:updatePermissionUserGroupDimensionValueInfos){
            permissionUserGroupDimensionValueInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
            permissionUserGroupDimensionValueMapper.updateByPrimaryKeySelective(permissionUserGroupDimensionValueInfo);
        }
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void deleteBinding(UserContext ctx, String[] ids, String group_code) throws Exception {
        //根据ids 查询维度信息
        List<PermissionDimensionInfo> permissionDimensionInfos = permissionDimensionMapper.selectObjectByIds(permissionDimensionMapper.getTable(), ids);

        for (PermissionDimensionInfo permissionDimensionInfo: permissionDimensionInfos){
            checkPermissionByOwner(ctx, permissionDimensionInfo.getProduct_code());

            Example example=new Example(PermissionUserGroupDimensionValueInfo.class);
            Example.Criteria criteria=example.createCriteria();
            criteria.andEqualTo("is_delete", Const.NOT_DELETE);
            criteria.andEqualTo("product_code", permissionDimensionInfo.getProduct_code());
            criteria.andEqualTo("group_code", group_code);
            criteria.andEqualTo("dim_code", permissionDimensionInfo.getDim_code());
            permissionUserGroupDimensionValueMapper.deleteByExample(example);
        }
    }

    @Override
    public PermissionUserGroupDimensionValueInfo attr(UserContext ctx, String dim_value_code, String product_code, String group_code, String dim_code) throws Exception {
        checkPermissionByOwner(ctx, product_code);
        checkParam(group_code, "用户组");

        Example example=new Example(PermissionUserGroupDimensionValueInfo.class);
        Example.Criteria criteria=example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        criteria.andEqualTo("product_code", product_code);
        criteria.andEqualTo("group_code", group_code);
        criteria.andEqualTo("dim_code", dim_code);
        criteria.andEqualTo("dim_value_code", dim_value_code);

        List<PermissionUserGroupDimensionValueInfo> permissionUserGroupDimensionValueInfos = permissionUserGroupDimensionValueMapper.selectByExample(example);

        if(permissionUserGroupDimensionValueInfos != null && permissionUserGroupDimensionValueInfos.size()>=1){
            return permissionUserGroupDimensionValueInfos.get(0);
        }
        return null;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public PermissionUserGroupDimensionValueInfo attrUpdate(UserContext ctx, String product_code, String dim_code, String group_code, String dim_value_code,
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

        Example example=new Example(PermissionUserGroupDimensionValueInfo.class);
        Example.Criteria criteria=example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        criteria.andEqualTo("product_code", product_code);
        criteria.andEqualTo("group_code", group_code);
        criteria.andEqualTo("dim_code", dim_code);
        criteria.andEqualTo("dim_value_code", dim_value_code);

        PermissionUserGroupDimensionValueInfo permissionUserGroupDimensionValueInfo = new PermissionUserGroupDimensionValueInfo();
        permissionUserGroupDimensionValueInfo.setProduct_code(product_code);
        permissionUserGroupDimensionValueInfo.setDim_code(dim_code);
        permissionUserGroupDimensionValueInfo.setGroup_code(group_code);
        permissionUserGroupDimensionValueInfo.setDim_value_code(dim_value_code);
        permissionUserGroupDimensionValueInfo.setIs_delete(Const.NOT_DELETE);


        PermissionUserGroupDimensionValueInfo oldPermissionUserGroupDimensionValueInfo = permissionUserGroupDimensionValueMapper.selectOne(permissionUserGroupDimensionValueInfo);
        if(oldPermissionUserGroupDimensionValueInfo==null){
            //新增
            permissionUserGroupDimensionValueInfo.setOwner(ctx.getOwner());
            permissionUserGroupDimensionValueInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
            permissionUserGroupDimensionValueInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
            permissionUserGroupDimensionValueInfo.setExt(JsonUtil.formatJsonString(ext));
            permissionUserGroupDimensionValueMapper.insertSelective(permissionUserGroupDimensionValueInfo);

        }else{
            //更新
            oldPermissionUserGroupDimensionValueInfo.setExt(JsonUtil.formatJsonString(ext));
            oldPermissionUserGroupDimensionValueInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
            permissionUserGroupDimensionValueMapper.updateByPrimaryKeySelective(oldPermissionUserGroupDimensionValueInfo);
        }

        return permissionUserGroupDimensionValueInfo;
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
     * 返回 %conditon% 格式
     * @param condition
     * @return
     */
    private String getLikeCondition(String condition){
        return "%"+condition+"%";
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
