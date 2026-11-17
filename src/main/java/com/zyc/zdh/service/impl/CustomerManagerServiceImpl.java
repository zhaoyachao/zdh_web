package com.zyc.zdh.service.impl;

import cn.hutool.core.util.StrUtil;
import com.google.common.collect.Lists;
import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.CustomerManagerMapper;
import com.zyc.zdh.entity.CustomerManagerInfo;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.UserAndGroupPermissionDimensionValueInfo;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.service.CustomerManagerService;
import com.zyc.zdh.service.ZdhPermissionService;
import com.zyc.zdh.util.Const;
import com.zyc.zdh.util.JsonUtil;
import com.zyc.zdh.util.ResoveExcel;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.session.RowBounds;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import tk.mybatis.mapper.entity.Example;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 客户信息表业务服务实现
 */
@Service
public class CustomerManagerServiceImpl implements CustomerManagerService {

    private static final String PERM_FILTER_NONE = "-1";

    @Autowired
    private CustomerManagerMapper customerManagerMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;

    @Override
    public List<CustomerManagerInfo> selectByParams(UserContext ctx, String context, String product_code) throws Exception {
        Example example=new Example(CustomerManagerInfo.class);
        Example.Criteria criteria=example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        dynamicPermissionByProduct(ctx, criteria);

        if(!StringUtils.isEmpty(product_code)){
            criteria.andEqualTo("product_code", product_code);
        }

        Example.Criteria criteria2=example.createCriteria();
        if(!StringUtils.isEmpty(context)){
            criteria2.orLike("context", getLikeCondition(context));
            example.and(criteria2);
        }

        example.setOrderByClause("id desc");

        List<CustomerManagerInfo> customerManagerInfos = customerManagerMapper.selectByExample(example);
        zdhPermissionService.dynamicAuth(ctx, customerManagerInfos);

        return customerManagerInfos;
    }

    @Override
    public PageResult<List<CustomerManagerInfo>> selectByParamsByPage(UserContext ctx, String context, String product_code,
                                                                      int limit, int offset) throws Exception {
        Example example=new Example(CustomerManagerInfo.class);
        Example.Criteria criteria=example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);

        dynamicPermissionByProduct(ctx, criteria);

        if(!StringUtils.isEmpty(product_code)){
            criteria.andEqualTo("product_code", product_code);
        }

        Example.Criteria criteria2=example.createCriteria();
        if(!StringUtils.isEmpty(context)){
            criteria2.orLike("context", getLikeCondition(context));
            example.and(criteria2);
        }
        example.setOrderByClause("id desc");

        RowBounds rowBounds=new RowBounds(offset,limit);
        int total = customerManagerMapper.selectCountByExample(example);

        List<CustomerManagerInfo> customerManagerInfos = customerManagerMapper.selectByExampleAndRowBounds(example, rowBounds);
        zdhPermissionService.dynamicAuth(ctx, customerManagerInfos);

        PageResult<List<CustomerManagerInfo>> pageResult=new PageResult<>();
        pageResult.setTotal(total);
        pageResult.setRows(customerManagerInfos);

        return pageResult;
    }

    @Override
    public CustomerManagerInfo selectById(UserContext ctx, String id) throws Exception {
        CustomerManagerInfo customerManagerInfo = customerManagerMapper.selectByPrimaryKey(id);
        checkAttrPermissionByProduct(ctx, customerManagerInfo.getProduct_code(), Const.ATTR_ACTIONS_SELECT);
        return customerManagerInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public CustomerManagerInfo update(UserContext ctx, CustomerManagerInfo customerManagerInfo) throws Exception {

        CustomerManagerInfo oldCustomerManagerInfo = customerManagerMapper.selectByPrimaryKey(customerManagerInfo.getId());

        checkAttrPermissionByProduct(ctx, customerManagerInfo.getProduct_code(), Const.ATTR_ACTIONS_EDIT);
        checkAttrPermissionByProduct(ctx, oldCustomerManagerInfo.getProduct_code(), Const.ATTR_ACTIONS_EDIT);


        customerManagerInfo.setCreate_time(oldCustomerManagerInfo.getCreate_time());
        customerManagerInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        customerManagerInfo.setIs_delete(Const.NOT_DELETE);
        customerManagerMapper.updateByPrimaryKeySelective(customerManagerInfo);

        return customerManagerInfo;
    }


    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public CustomerManagerInfo add(UserContext ctx, CustomerManagerInfo customerManagerInfo) throws Exception {
        customerManagerInfo.setId(SnowflakeIdWorker.getInstance().nextId()+"");
        customerManagerInfo.setOwner(ctx.getOwner());
        customerManagerInfo.setIs_delete(Const.NOT_DELETE);
        customerManagerInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
        customerManagerInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));

        checkAttrPermissionByProduct(ctx, customerManagerInfo.getProduct_code(), Const.ATTR_ACTIONS_ADD);
        customerManagerMapper.insertSelective(customerManagerInfo);
        return customerManagerInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void delete(UserContext ctx, String[] ids) throws Exception {
        zdhPermissionService.checkAttrPermissionByIds(ctx, customerManagerMapper, customerManagerMapper.getTable(), ids, Const.ATTR_ACTIONS_DEL);
        customerManagerMapper.deleteLogicByIds(customerManagerMapper.getTable(),ids, new Timestamp(System.currentTimeMillis()));
    }


    @Override
    public CustomerManagerInfo batchAdd(UserContext ctx, String product_code, MultipartFile jar_files) throws Exception {

        checkAttrPermissionByProduct(ctx, product_code, Const.ATTR_ACTIONS_ADD);
        List<String> cols = Lists.newArrayList("uid", "uid_type", "source", "param_code", "param_context", "param_type", "param_value", "param_return_type");
        List<Map<String, Object>> maps = ResoveExcel.importExcel(jar_files, cols);
        CustomerManagerInfo customerManagerInfo = new CustomerManagerInfo();
        customerManagerInfo.setProduct_code(product_code);
        customerManagerInfo.setIs_delete(Const.NOT_DELETE);

        //同账号合并
        Map<String, List<Map<String, Object>>> merge = new HashMap<>();
        for (Map<String, Object> rec: maps){
            Object uid = rec.get("uid");
            Object uid_type = rec.get("uid_type");
            Object source = rec.get("source");
            Object param_type = rec.get("param_type");
            if(uid == null || StringUtils.isEmpty(uid.toString())){
                continue;
            }
            if(uid_type == null || StringUtils.isEmpty(uid_type.toString())){
                continue;
            }
            if(source == null || StringUtils.isEmpty(source.toString())){
                continue;
            }

            if(param_type == null || StringUtils.isEmpty(param_type.toString())){
                continue;
            }

            if(!Lists.newArrayList("string,int,long,double,boolean,date,timestamp").contains(param_type.toString().toLowerCase())){
                throw new Exception("错误的参数类型值: "+param_type.toString());
            }

            String key = StrUtil.format("{}&_&{}&_&{}", uid, uid_type, source);
            rec.remove("uid");
            rec.remove("uid_type");
            rec.remove("source");
            rec.put("param_operate", "=");

            if(merge.containsKey(key)){
                merge.get(key).add(rec);
            }else{
                ArrayList<Map<String, Object>> maps1 = Lists.newArrayList(rec);
                merge.put(key, maps1);
            }
        }

        if(merge.isEmpty()){
            throw new Exception("解析内容为空");
        }

        List<CustomerManagerInfo> customerManagerInfos = customerManagerMapper.select(customerManagerInfo);
        Map<String, CustomerManagerInfo> customerManagerInfoMaps = customerManagerInfos.stream()
                .collect(Collectors.toMap(c->c.getUid()+"_"+c.getUid_type()+"_"+c.getSource(), Function.identity()));

        List<CustomerManagerInfo> updates = new ArrayList<>(maps.size());
        List<CustomerManagerInfo> inserts = new ArrayList<>(maps.size());

        for (String key: merge.keySet()){
            String uid = key.split("&_&")[0];
            String uid_type = key.split("&_&")[1];
            String source = key.split("&_&")[2];
            List<Map<String, Object>> maps1 = merge.get(key);
            if(customerManagerInfoMaps.containsKey(key)){
                CustomerManagerInfo update = customerManagerInfoMaps.get(key);
                List<Map<String, Object>> param_json_object = update.getParam_json_object();

                param_json_object.addAll(maps1);
                update.setConfig(JsonUtil.formatJsonString(param_json_object));
                update.setUpdate_time(new Timestamp(System.currentTimeMillis()));
                updates.add(update);
            }else{
                CustomerManagerInfo insert = new CustomerManagerInfo();
                insert.setId(SnowflakeIdWorker.getInstance().nextId()+"");
                insert.setProduct_code(product_code);
                insert.setUid(uid);
                insert.setUid_type(uid_type);
                insert.setSource(source);
                insert.setIs_delete(Const.NOT_DELETE);
                insert.setOwner(ctx.getOwner());
                insert.setConfig(JsonUtil.formatJsonString(maps1));
                insert.setCreate_time(new Timestamp(System.currentTimeMillis()));
                insert.setUpdate_time(new Timestamp(System.currentTimeMillis()));
                inserts.add(insert);
            }
        }

        for (CustomerManagerInfo update: updates){
            customerManagerMapper.updateByPrimaryKeySelective(update);
        }
        for (CustomerManagerInfo insert: inserts){
            customerManagerMapper.insertSelective(insert);
        }

        return customerManagerInfo;
    }

    /**
     * 模糊查询条件, 返回 %condition% 格式
     * @param condition
     * @return
     */
    private String getLikeCondition(String condition){
        return "%"+condition+"%";
    }

    /**
     * 通过归属产品控制数据权限(product_code in 可见产品集合)
     * @param ctx 用户上下文
     * @param criteria
     * @throws Exception
     */
    private void dynamicPermissionByProduct(UserContext ctx, Example.Criteria criteria) throws Exception {

        //根据账号,查询归属产品
        UserAndGroupPermissionDimensionValueInfo dim_permission = zdhPermissionService.get_dim_permission(ctx.getProductCode(), ctx.getOwner(), ctx.getUserGroup());

        List<String> dim_products = dim_permission.getDim_products();
        if(dim_products != null && dim_products.size() == 0){
            dim_products.add(PERM_FILTER_NONE);
        }
        criteria.andIn("product_code", dim_products);
    }

    /**
     * 通过指定产品校验是否有对应(增,删,改,查)权限
     * @param ctx 用户上下文
     * @param product_code
     * @param actions
     * @throws Exception
     */
    private void checkAttrPermissionByProduct(UserContext ctx, String product_code, String[] actions) throws Exception {
        if(StringUtils.isEmpty(product_code)){
            throw new Exception("产品code为空");
        }
        Map<String, List<String>> dims = zdhPermissionService.dynamicPermissionByProductAndGroup(ctx);
        if(!dims.get("product_codes").contains(product_code)){
            throw new Exception("无产品权限,产品code: "+product_code);
        }


        //检查是否有维度对应自定义权限(增,删,改,审批等)
        Map<String, Map<String, String>> dim_product_attrs = zdhPermissionService.get_dim_value_attr_by_user_account(ctx.getProductCode(),ctx.getOwner(),ctx.getUserGroup(), "dim_product");
        for (String action: actions){
            if(action.equalsIgnoreCase("select")){
                continue;
            }
            if(!dim_product_attrs.containsKey(product_code)){
                throw new Exception("无归属产品权限,归属产品code: "+product_code);
            }
            if(!dim_product_attrs.get(product_code).containsKey(action) || !dim_product_attrs.get(product_code).get(action).equalsIgnoreCase("true")){
                throw new Exception("归属产品code: "+product_code+", 无"+action+"权限");
            }
        }

    }
}
