package com.zyc.zdh.service.impl;

import cn.hutool.core.lang.JarClassLoader;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.ClassLoaderUtil;
import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.FunctionMapper;
import com.zyc.zdh.entity.FunctionInfo;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.UserAndGroupPermissionDimensionValueInfo;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.service.FunctionService;
import com.zyc.zdh.service.ZdhPermissionService;
import com.zyc.zdh.util.Const;
import com.zyc.zdh.util.GroovyFactory;
import com.zyc.zdh.util.JsonUtil;
import com.zyc.zdh.util.LogUtil;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.session.RowBounds;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;

import java.io.File;
import java.sql.Timestamp;
import java.util.*;

/**
 * 函数信息业务服务实现
 */
@Service
public class FunctionServiceImpl implements FunctionService {

    /**
     * 数据权限过滤:无权限时用于占位过滤的值(不存在的维度值,保证查询结果为空)
     */
    private static final String PERM_FILTER_NONE = "-1";

    @Autowired
    private FunctionMapper functionMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;

    @Override
    public List<FunctionInfo> selectByParams(UserContext ctx, String context) throws Exception {
        Example example=new Example(FunctionInfo.class);
        Example.Criteria criteria=example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);

        dynamicPermissionByProduct(ctx, criteria);

        Example.Criteria criteria2=example.createCriteria();
        if(!StringUtils.isEmpty(context)){
            criteria2.orLike("context", getLikeCondition(context));
            example.and(criteria2);
        }
        example.setOrderByClause("id desc");
        List<FunctionInfo> functionInfos = functionMapper.selectByExample(example);
        zdhPermissionService.dynamicAuth(ctx, functionInfos);

        return functionInfos;
    }

    @Override
    public PageResult<List<FunctionInfo>> selectByParamsByPage(UserContext ctx, String context, String product_code, int limit, int offset) throws Exception {
        Example example=new Example(FunctionInfo.class);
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
        int total = functionMapper.selectCountByExample(example);

        List<FunctionInfo> functionInfos = functionMapper.selectByExampleAndRowBounds(example, rowBounds);
        zdhPermissionService.dynamicAuth(ctx, functionInfos);

        PageResult<List<FunctionInfo>> pageResult=new PageResult<>();
        pageResult.setTotal(total);
        pageResult.setRows(functionInfos);

        return pageResult;
    }

    @Override
    public FunctionInfo selectById(UserContext ctx, String id) throws Exception {
        FunctionInfo functionInfo = functionMapper.selectByPrimaryKey(id);
        checkPermissionByProduct(ctx, functionInfo.getProduct_code());
        return functionInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public FunctionInfo update(UserContext ctx, FunctionInfo functionInfo, String[] param_code, String[] param_context, String[] param_type, String[] param_value) throws Exception {

        FunctionInfo oldFunctionInfo = functionMapper.selectByPrimaryKey(functionInfo.getId());

        List<Map<String, Object>> jsonArray = JsonUtil.createEmptyListMap();
        if(param_code != null && param_code.length>0){
            for (int i=0;i<param_code.length;i++){
                Map<String, Object> jsonObject = JsonUtil.createEmptyMap();
                jsonObject.put("param_code", param_code[i]);
                jsonObject.put("param_context", param_context[i]);
                jsonObject.put("param_type", param_type[i]);
                jsonObject.put("param_value", param_value[i]);
                jsonArray.add(jsonObject);
            }
        }

        functionInfo.setParam_json(JsonUtil.formatJsonString(jsonArray));

        functionInfo.setCreate_time(oldFunctionInfo.getCreate_time());
        functionInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        functionInfo.setIs_delete(Const.NOT_DELETE);
        functionMapper.updateByPrimaryKeySelective(functionInfo);

        return functionInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public FunctionInfo add(UserContext ctx, FunctionInfo functionInfo, String[] param_code, String[] param_context, String[] param_type, String[] param_value) throws Exception {
        List<Map<String, Object>> jsonArray = JsonUtil.createEmptyListMap();
        if(param_code != null && param_code.length>0){
            for (int i=0;i<param_code.length;i++){
                Map<String, Object> jsonObject = JsonUtil.createEmptyMap();
                jsonObject.put("param_code", param_code[i]);
                jsonObject.put("param_context", param_context[i]);
                jsonObject.put("param_type", param_type[i]);
                jsonObject.put("param_value", param_value[i]);
                jsonArray.add(jsonObject);
            }
        }

        functionInfo.setParam_json(JsonUtil.formatJsonString(jsonArray));

        functionInfo.setId(SnowflakeIdWorker.getInstance().nextId()+"");
        functionInfo.setOwner(ctx.getOwner());
        functionInfo.setIs_delete(Const.NOT_DELETE);
        functionInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
        functionInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        functionMapper.insertSelective(functionInfo);
        return functionInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public int delete(UserContext ctx, String[] ids) throws Exception {
        zdhPermissionService.checkAttrPermissionByIds(ctx, functionMapper, functionMapper.getTable(), ids, Const.ATTR_ACTIONS_DEL);
        return functionMapper.deleteLogicByIds(functionMapper.getTable(),ids, new Timestamp(System.currentTimeMillis()));
    }

    @Override
    public FunctionInfo selectByCode(UserContext ctx, String function_name) throws Exception {

        FunctionInfo functionInfo = new FunctionInfo();
        functionInfo.setFunction_name(function_name);
        functionInfo.setIs_delete(Const.NOT_DELETE);
        functionInfo = functionMapper.selectOne(functionInfo);
        checkPermissionByProduct(ctx, functionInfo.getProduct_code());
        return functionInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public Object execute(UserContext ctx, String id, String[] param_value) throws Exception {
        FunctionInfo functionInfo = functionMapper.selectByPrimaryKey(id);
        String function_name = functionInfo.getFunction_name();
        String function_class = functionInfo.getFunction_class();
        String function_load_path = functionInfo.getFunction_load_path();
        String function_script = functionInfo.getFunction_script();
        List<Map<String, Object>> jsonArray = functionInfo.getParam_json_object();

        Map<String, Object> objectMap = new LinkedHashMap<>();
        List<String> params = new ArrayList<>();
        for(int i=0;i<jsonArray.size();i++){
            String param_code = jsonArray.get(i).getOrDefault("param_code", "").toString();
            String param_type = jsonArray.get(i).getOrDefault("param_type", "").toString();
            if(param_type.equalsIgnoreCase("int")){
                objectMap.put(param_code, Integer.valueOf(param_value[i]));
            }else if(param_type.equalsIgnoreCase("long")){
                objectMap.put(param_code, Long.valueOf(param_value[i]));
            }else if(param_type.equalsIgnoreCase("boolean")){
                objectMap.put(param_code, Boolean.valueOf(param_value[i]));
            }else if(param_type.equalsIgnoreCase("array")){
                objectMap.put(param_code, param_value[i].split(","));
            }else if(param_type.equalsIgnoreCase("map")){
                objectMap.put(param_code, JsonUtil.toJavaMap(param_value[i]));
            }else if(param_type.equalsIgnoreCase("object")){
                objectMap.put(param_code, (Object)param_value[i]);
            }else if(param_type.equalsIgnoreCase("list")){
                objectMap.put(param_code, JsonUtil.toJavaList(param_value[i]));
            }else if(param_type.equalsIgnoreCase("set")){
                objectMap.put(param_code, JsonUtil.toJavaBean(param_value[i], Set.class));
            }else{
                objectMap.put(param_code, param_value[i]);
            }

            params.add(param_code);
        }

        if(!StringUtils.isEmpty(function_class)){
            String[] function_packages = function_class.split("\\.");
            String clsName = ArrayUtil.get(function_packages, function_packages.length-1);
            String clsInstanceName = StringUtils.uncapitalize(clsName);

            //加载三方工具类
            if(!StringUtils.isEmpty(function_load_path)){
                JarClassLoader jarClassLoader = JarClassLoader.loadJar(new File(function_load_path));
                Class cls = jarClassLoader.loadClass(function_class);
                Object clsInstance = cls.newInstance();
                objectMap.put(clsInstanceName, clsInstance);
                function_script = clsInstanceName+"."+function_name+"("+StringUtils.join(params, ",")+")";
                LogUtil.info(this.getClass(), "function_script: {}, param: {}", function_script, JsonUtil.formatJsonString(objectMap));
                Object ret = GroovyFactory.execExpress(function_script, objectMap);
                return ret;
            }else{
                Object clsInstance = ClassLoaderUtil.loadClass(function_class).newInstance();
                objectMap.put(clsInstanceName, clsInstance);
                function_script = clsInstanceName+"."+function_name+"("+StringUtils.join(params, ",")+")";
                LogUtil.info(this.getClass(), "function_script: {}, param: {}", function_script, JsonUtil.formatJsonString(objectMap));
                Object ret = GroovyFactory.execExpress(function_script, objectMap);
                return ret;
            }
        }
        if(!StringUtils.isEmpty(function_script)){
            LogUtil.info(this.getClass(), "function_script: {}, param: {}", function_script, JsonUtil.formatJsonString(objectMap));
            Object ret = GroovyFactory.execExpress(function_script, function_name, objectMap);
            return ret;
        }
        return null;
    }

    /**
     * 通过归属产品控制数据权限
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
     * 通过产品校验权限
     * @param ctx 用户上下文
     * @param product_code
     * @throws Exception
     */
    private void checkPermissionByProduct(UserContext ctx, String product_code) throws Exception {
        if(StringUtils.isEmpty(product_code)){
            throw new Exception("产品code为空");
        }
        Map<String, List<String>> dims = zdhPermissionService.dynamicPermissionByProductAndGroup(ctx);
        if(!dims.get("product_codes").contains(product_code)){
            throw new Exception("无产品权限,产品code: "+product_code);
        }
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
