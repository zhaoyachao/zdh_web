package com.zyc.zdh.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.google.common.collect.Sets;
import com.zyc.notscan.BaseMapper;
import com.zyc.notscan.ExampleBuilder;
import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.*;
import com.zyc.zdh.entity.*;
import com.zyc.zdh.service.BaseService;
import com.zyc.zdh.service.ZdhPermissionService;
import com.zyc.zdh.shiro.RedisUtil;
import com.zyc.zdh.util.Const;
import com.zyc.zdh.util.JsonUtil;
import com.zyc.zdh.util.SpringContext;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tk.mybatis.mapper.entity.Example;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * zdh 数据权限控制
 */
@Service
public class ZdhPermissionServiceImpl extends BaseService implements ZdhPermissionService {

    private static final String ZDH_PERMISSION_PRODUCT_DIM_GROUP_SELECT = "zdh_permission_product_dim_group_select";
    private static final String ZDH_PERMISSION_PRODUCT_ATTR = "zdh_permission_product_attr";
    private static final String ZDH_PERMISSION_DIM_GROUP_ATTR = "zdh_permission_dim_group_attr";
    private static final String ZDH_PERMISSION_WECHAT_CHANNEL = "zdh_permission_wechat_channel";

    /**
     * 数据权限过滤:无权限时用于占位过滤的值(不存在的维度值,保证查询结果为空)
     */
    private static final String PERM_FILTER_NONE = "-1";

    @Autowired
    private ProductTagMapper productTagMapper;
    @Autowired
    private PermissionMapper permissionMapper;
    @Autowired
    private PermissionDimensionValueMapper permissionDimensionValueMapper;
    @Autowired
    private PermissionUserDimensionValueMapper permissionUserDimensionValueMapper;
    @Autowired
    private PermissionUserGroupDimensionValueMapper permissionUserGroupDimensionValueMapper;

    @Autowired
    private WechatMapper wechatMapper;


    /**
     * 根据账号和维度 获取维度值包含的属性
     * @param user_account
     * @param dim_code
     * @return
     * @throws Exception
     */
    @Override
    public Map<String, Map<String,String>> get_dim_value_attr_by_user_account(String product_code, String user_account, String user_group, String dim_code) throws Exception {
        Map<String, Map<String,String>> dim_value_attrs = new HashMap<>();
        UserAndGroupPermissionDimensionValueInfo dim_permission = get_dim_permission(product_code, user_account, user_group);

        for (PermissionUserGroupDimensionValueInfo permissionUserGroupDimensionValueInfo: dim_permission.getPermissionUserGroupDimensionValueInfosByDimCode(dim_code)){
            //组维度绑定属性
            dim_value_attrs.put(permissionUserGroupDimensionValueInfo.getDim_value_code(), permissionUserGroupDimensionValueInfo.getExtMap()==null?new HashMap<>():permissionUserGroupDimensionValueInfo.getExtMap());
        }
        for (PermissionUserDimensionValueInfo permissionUserDimensionValueInfo: dim_permission.getPermissionUserDimensionValueInfosByDimCode(dim_code)){
            //用户维度绑定属性
            if(dim_value_attrs.containsKey(permissionUserDimensionValueInfo.getDim_value_code())){
                Map<String,String> atrts = dim_value_attrs.get(permissionUserDimensionValueInfo.getDim_value_code());
                if(permissionUserDimensionValueInfo.getExtMap()!=null){
                    for(Map.Entry<String, String> entry: permissionUserDimensionValueInfo.getExtMap().entrySet()){
                        atrts.put(entry.getKey(), entry.getValue());
                    }
                }
            }else{
                if(permissionUserDimensionValueInfo.getExtMap()!=null){
                    dim_value_attrs.put(permissionUserDimensionValueInfo.getDim_value_code(), permissionUserDimensionValueInfo.getExtMap()==null?new HashMap<>():permissionUserDimensionValueInfo.getExtMap());
                }
            }
        }
        return dim_value_attrs;
    }


    @Override
    public List<PermissionDimensionValueInfo> get_dim_value_list(String product_code,String dim_code) throws Exception {

        PermissionDimensionValueInfo permissionDimensionValueInfo = new PermissionDimensionValueInfo();
        permissionDimensionValueInfo.setProduct_code(product_code);
        permissionDimensionValueInfo.setDim_code(dim_code);
        permissionDimensionValueInfo.setIs_delete(Const.NOT_DELETE);

        List<PermissionDimensionValueInfo> permissionDimensionValueInfos = permissionDimensionValueMapper.select(permissionDimensionValueInfo);

        return permissionDimensionValueInfos;
    }

    /**
     * 查询维度通用
     * 目前会查询当前账号及对应的组绑定的维度信息
     * tips: 如果维度以树形结构构造,建议只选择最后一级节点(目前不返回树形结构-后续待优化)
     * @param user_account
     * @param dim_code
     * @return
     * @throws Exception
     */
    @Override
    public List<PermissionDimensionValueInfo> get_dim_value_list_by_user(String product_code,String user_account, String user_group, String dim_code) throws Exception {

        Set<String> dim_value_codes = Sets.newHashSet();

        UserAndGroupPermissionDimensionValueInfo dim_permission = get_dim_permission(product_code, user_account, user_group);

        dim_value_codes.addAll(dim_permission.getDimValueCodeByDimCode(dim_code));

        //根据维度code查询维度值
        List<PermissionDimensionValueInfo> permissionDimensionValueInfoList = get_dim_value_list(product_code, dim_code);

        Map<String,PermissionDimensionValueInfo> dimValMap = new HashMap<>();
        for (PermissionDimensionValueInfo permissionDimensionValueInfo: permissionDimensionValueInfoList){
            dimValMap.put(permissionDimensionValueInfo.getDim_value_code(), permissionDimensionValueInfo);
        }

        List<PermissionDimensionValueInfo> result = new ArrayList<>();
        for (String dim_value_code: dim_value_codes){
            result.add(dimValMap.get(dim_value_code));
        }

        return result;
    }


    /**
     * 查询归属组维度
     * 目前会查询当前账号及对应的组绑定的维度信息
     *
     * @param user_account
     * @return
     * @throws Exception
     */
    @Override
    public List<PermissionDimensionValueInfo> get_dim_group(String product_code,String user_account, String user_group) throws Exception {
        return get_dim_value_list_by_user(product_code, user_account,user_group, Const.PERMISSION_DIM_GROUP_CODE);
    }

    /**
     * 查询归属产品维度
     * 目前会查询当前账号及对应的组绑定的维度信息
     *
     * @param user_account
     * @return
     * @throws Exception
     */
    @Override
    public List<PermissionDimensionValueInfo> get_dim_product(String product_code,String user_account, String user_group) throws Exception {
        return get_dim_value_list_by_user(product_code, user_account,user_group, Const.PERMISSION_DIM_PRODUCT_CODE);
    }

    @Override
    public List<String> dim_value2code(List<PermissionDimensionValueInfo> permissionDimensionValueInfos) throws Exception {
        List<String> dim_value_codes = new ArrayList<>();
        if(permissionDimensionValueInfos != null){
            for (PermissionDimensionValueInfo permissionDimensionValueInfo: permissionDimensionValueInfos){
                dim_value_codes.add(permissionDimensionValueInfo.getDim_value_code());
            }
        }
        return dim_value_codes;
    }

    /**
     * 根据账号查询所在组
     * @param user_account
     * @return
     * @throws Exception
     */
    @Override
    public String get_user_group_by_user(String product_code, String user_account) throws Exception {

        PermissionUserInfo permissionUserInfo = new PermissionUserInfo();
        permissionUserInfo.setProduct_code(product_code);
        permissionUserInfo.setUser_account(user_account);
        permissionUserInfo.setEnable(Const.TRUR);
        permissionUserInfo = permissionMapper.selectOne(permissionUserInfo);

        if(permissionUserInfo == null || StringUtils.isEmpty(permissionUserInfo.getUser_group())){
            return "";
        }
        return permissionUserInfo.getUser_group();
    }

    /**
     * 根据账号和用户组获取绑定维度信息
     * @param user_account
     * @param user_group
     * @return
     * @throws Exception
     */
    @Override
    public UserAndGroupPermissionDimensionValueInfo get_dim_permission(String product_code, String user_account, String user_group) throws Exception {

        //获取账号上绑定的所有维度
        PermissionUserDimensionValueInfo permissionUserDimensionValueInfo = new PermissionUserDimensionValueInfo();
        permissionUserDimensionValueInfo.setProduct_code(product_code);
        permissionUserDimensionValueInfo.setUser_account(user_account);
        permissionUserDimensionValueInfo.setIs_delete(Const.NOT_DELETE);
        List<PermissionUserDimensionValueInfo> dim_value_by_user_account = permissionUserDimensionValueMapper.select(permissionUserDimensionValueInfo);

        //获取用户组上绑定的所有维度
        PermissionUserGroupDimensionValueInfo permissionUserGroupDimensionValueInfo = new PermissionUserGroupDimensionValueInfo();
        permissionUserGroupDimensionValueInfo.setProduct_code(product_code);
        permissionUserGroupDimensionValueInfo.setGroup_code(user_group);
        permissionUserGroupDimensionValueInfo.setIs_delete(Const.NOT_DELETE);
        List<PermissionUserGroupDimensionValueInfo> dim_value_by_user_group = permissionUserGroupDimensionValueMapper.select(permissionUserGroupDimensionValueInfo);

        return UserAndGroupPermissionDimensionValueInfo.build(product_code, user_account, user_group, dim_value_by_user_account, dim_value_by_user_group);
    }

    private String getProductCodeByWechatChannel(String wechat_channel) {

        WechatInfo wechatInfo = new WechatInfo();
        wechatInfo.setWechat_channel(wechat_channel);
        wechatInfo.setIs_delete(Const.NOT_DELETE);

        wechatInfo = wechatMapper.selectOne(wechatInfo);
        return wechatInfo.getProduct_code();
    }

    /**
     * 获取有权限的服务号列表
     * @param ctx 用户上下文
     * @return
     * @throws Exception
     */
    public List<String> getWechatChannelList(UserContext ctx) throws Exception {
        //根据账号,查询归属产品
        UserAndGroupPermissionDimensionValueInfo dim_permission = get_dim_permission(ctx.getProductCode(), ctx.getOwner(), ctx.getUserGroup());

        List<String> dim_products = dim_permission.getDim_products();
        if(dim_products != null && dim_products.size() == 0){
            dim_products.add(PERM_FILTER_NONE);
        }

        //根据产品code查询所有的服务号
        Example example = ExampleBuilder.forEntity(WechatInfo.class)
                .andEqualTo("is_delete", Const.NOT_DELETE)
                .andIn("product_code", dim_products)
                .build();
        List<WechatInfo> wechatInfos = wechatMapper.selectByExample(example);
        List<String> collect = wechatInfos.stream().map(wechatInfo -> wechatInfo.getWechat_channel()).collect(Collectors.toList());
        if(collect.isEmpty()){
            collect.add("");
        }
        return collect;
    }

    /* ==================== 以下为基于UserContext的数据权限校验实现(从BaseController权限逻辑迁移) ==================== */

    @Override
    public Map<String, List<String>> dynamicPermissionByProductAndGroup(UserContext ctx) throws Exception {
        Map<String, List<String>> dimMap = new HashMap<>();

        String cacheKey = ZDH_PERMISSION_PRODUCT_DIM_GROUP_SELECT + "-" + ctx.getOwner();
        //检查缓存
        String cache = getCache(cacheKey);
        if (!StringUtils.isEmpty(cache)) {
            return JsonUtil.toJavaObj(cache, new TypeReference<Map<String, List<String>>>() {
            });
        }

        //查询用户是否有所在组
        UserAndGroupPermissionDimensionValueInfo dim_permission = get_dim_permission(
                ctx.getProductCode(), ctx.getOwner(), ctx.getUserGroup());

        List<String> dim_groups = dim_permission.getDim_groups();

        if (dim_groups != null && dim_groups.size() == 0) {
            dim_groups.add(PERM_FILTER_NONE);
        }

        List<String> dim_products = dim_permission.getDim_products();

        if (dim_products != null && dim_products.size() == 0) {
            dim_products.add(PERM_FILTER_NONE);
        }

        dimMap.put("dim_groups", dim_groups);
        dimMap.put("product_codes", dim_products);

        setCache(cacheKey, JsonUtil.formatJsonString(dimMap));
        return dimMap;
    }

    @Override
    public void checkAttrPermissionByProductAndDimGroup(UserContext ctx, String product_code, String dim_group, String[] actions) throws Exception {
        if (StringUtils.isEmpty(product_code)) {
            throw new Exception("产品code为空");
        }
        if (StringUtils.isEmpty(dim_group)) {
            throw new Exception("维度-归属组为空");
        }
        Map<String, List<String>> dims = dynamicPermissionByProductAndGroup(ctx);
        if (!dims.get("product_codes").contains(product_code)) {
            throw new Exception("无产品权限,产品code: " + product_code);
        }
        if (!dims.get("dim_groups").contains(dim_group)) {
            throw new Exception("无归属组权限,归属组code: " + dim_group);
        }

        //检查是否有维度对应自定义权限(增,删,改,审批等)
        Map<String, Map<String, String>> dim_group_attrs = get_dim_value_attr_by_user_account(
                ctx.getProductCode(), ctx.getOwner(), ctx.getUserGroup(), Const.PERMISSION_DIM_GROUP_CODE);
        for (String action : actions) {
            if (action.equalsIgnoreCase(Const.ATTR_ACTION_SELECT)) {
                continue;
            }
            if (!dim_group_attrs.containsKey(dim_group)) {
                throw new Exception("无归属组权限,归属组code: " + dim_group);
            }
            if (!dim_group_attrs.get(dim_group).containsKey(action) || !dim_group_attrs.get(dim_group).get(action).equalsIgnoreCase("true")) {
                throw new Exception("归属组code: " + dim_group + ", 无" + action + "权限");
            }
        }
    }

    /**
     * 通过指定产品校验是否有对应(增,删,改,查)权限(内联自BaseController.checkAttrPermissionByProduct, 语义不变)
     */
    @Override
    public void checkAttrPermissionByProduct(UserContext ctx, String product_code, String[] actions) throws Exception {
        if(StringUtils.isEmpty(product_code)){
            throw new Exception("产品code为空");
        }
        Map<String, List<String>> dims = dynamicPermissionByProductAndGroup(ctx);
        if(!dims.get("product_codes").contains(product_code)){
            throw new Exception("无产品权限,产品code: "+product_code);
        }

        //检查是否有维度对应自定义权限(增,删,改,审批等)
        Map<String, Map<String, String>> dim_product_attrs = get_dim_value_attr_by_user_account(
                ctx.getProductCode(), ctx.getOwner(), ctx.getUserGroup(), "dim_product");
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


    @Override
    public void checkAttrPermissionByIds(UserContext ctx, BaseMapper baseMapper, String table, String[] ids, String[] actions) throws Exception {
        Map<String, List<String>> dims = dynamicPermissionByProductAndGroup(ctx);
        List<Map<String, Object>> list = baseMapper.selectListMapByIds(table, ids);
        if (list == null || list.size() == 0) {
            throw new Exception("权限验证,未找到相关数据信息");
        }
        for (Map<String, Object> objectMap : list) {
            if (objectMap.containsKey("product_code")) {
                String product_code = objectMap.getOrDefault("product_code", "").toString();
                if (!dims.get("product_codes").contains(product_code)) {
                    throw new Exception("无产品权限,产品code: " + product_code);
                }
            }
            if (objectMap.containsKey("dim_group")) {
                String dim_group = objectMap.getOrDefault("dim_group", "").toString();
                if (!dims.get("dim_groups").contains(dim_group)) {
                    throw new Exception("无归属组权限,归属组code: " + dim_group);
                }

                //检查是否有维度对应自定义权限(增,删,改,审批等)
                Map<String, Map<String, String>> dim_group_attrs = get_dim_value_attr_by_user_account(
                        ctx.getProductCode(), ctx.getOwner(), ctx.getUserGroup(), Const.PERMISSION_DIM_GROUP_CODE);
                for (String action : actions) {
                    if (action.equalsIgnoreCase(Const.ATTR_ACTION_SELECT)) {
                        continue;
                    }
                    if (!dim_group_attrs.containsKey(dim_group)) {
                        throw new Exception("无归属组权限,归属组code: " + dim_group);
                    }
                    if (!dim_group_attrs.get(dim_group).containsKey(action) || !dim_group_attrs.get(dim_group).get(action).equalsIgnoreCase("true")) {
                        throw new Exception("归属组code: " + dim_group + ", 无" + action + "权限");
                    }
                }

            }
        }
    }

    /**
     * 通过归属产品控制数据权限(内联自BaseController.dynamicPermissionByProduct, 语义不变)
     */
    public void dynamicPermissionByProduct(UserContext ctx, Example.Criteria criteria) throws Exception {
        //根据账号,查询归属产品
        UserAndGroupPermissionDimensionValueInfo dim_permission = get_dim_permission(
                ctx.getProductCode(), ctx.getOwner(), ctx.getUserGroup());

        List<String> dim_products = dim_permission.getDim_products();
        if(dim_products != null && dim_products.size() == 0){
            dim_products.add(PERM_FILTER_NONE);
        }
        criteria.andIn("product_code", dim_products);
    }

    @Override
    public void dynamicPermissionByProductAndDimGroup(UserContext ctx, Example.Criteria criteria) throws Exception {
        //根据账号,查询归属产品
        UserAndGroupPermissionDimensionValueInfo dim_permission = get_dim_permission(
                ctx.getProductCode(), ctx.getOwner(), ctx.getUserGroup());

        List<String> dim_products = dim_permission.getDim_products();
        if(dim_products != null && dim_products.size() == 0){
            dim_products.add(PERM_FILTER_NONE);
        }
        criteria.andIn("product_code", dim_products);
        List<String> dim_groups = dim_permission.getDim_groups();
        if(dim_groups != null && dim_groups.size() == 0){
            dim_groups.add(PERM_FILTER_NONE);
        }
        criteria.andIn("dim_group", dim_groups);
    }

    @Override
    public void dynamicAuth(UserContext ctx, List list) throws Exception {
        dynamicAuthByProduct(ctx, list);
        dynamicAuthByProductAndDimGroup(ctx, list);
        //微信服务号专属权限
        dynamicAuthByWechatChannel(ctx, list);
    }

    @Override
    public void checkAdminPermission(UserContext ctx, String product_code) throws Exception {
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
            throw new Exception("无产品权限,产品code: "+product_code);
        }
    }

    /**
     * 根据产品线生成动态权限
     */
    private void dynamicAuthByProduct(UserContext ctx, List list) throws Exception {
        if (list == null || list.size() <= 0) {
            return;
        }
        for (Object o : list) {
            if (o instanceof BaseProductAuthInfo) {
                BaseProductAuthInfo baseProductAuthInfo = getAttrPermissionByProduct(ctx, ((BaseProductAuthInfo) o).getProduct_code());
                baseProductAuthInfo.getAuth().setIs_manager(String.valueOf(ctx.isAdmin()));
                ((BaseProductAuthInfo) o).setAuth(baseProductAuthInfo.getAuth());
            }
        }
    }

    /**
     * 根据产品线+归属组生成动态权限
     */
    private void dynamicAuthByProductAndDimGroup(UserContext ctx, List list) throws Exception {
        if (list == null || list.size() <= 0) {
            return;
        }
        // 检查属性权限
        for (Object o : list) {
            if (o instanceof BaseProductAndDimGroupAuthInfo) {
                BaseProductAndDimGroupAuthInfo attrPermissionByProductAndDimGroup = getAttrPermissionByProductAndDimGroup(ctx,
                        ((BaseProductAndDimGroupAuthInfo) o).getProduct_code(), ((BaseProductAndDimGroupAuthInfo) o).getDim_group());
                attrPermissionByProductAndDimGroup.getAuth().setIs_manager(String.valueOf(ctx.isAdmin()));
                ((BaseProductAndDimGroupAuthInfo) o).setAuth(attrPermissionByProductAndDimGroup.getAuth());
            }
        }
    }

    /**
     * 根据微信服务号生成动态权限
     */
    private void dynamicAuthByWechatChannel(UserContext ctx, List list) throws Exception {
        if (list == null || list.size() <= 0) {
            return;
        }
        for (Object o : list) {
            if (o instanceof BaseWechatChannelAuthInfo) {
                BaseWechatChannelAuthInfo baseWechatChannelAuthInfo = getBaseWechatChannelAuthInfoByChannel(ctx, ((BaseWechatChannelAuthInfo) o).getWechat_channel());
                baseWechatChannelAuthInfo.getAuth().setIs_manager(String.valueOf(ctx.isAdmin()));
                ((BaseWechatChannelAuthInfo) o).setAuth(baseWechatChannelAuthInfo.getAuth());
            }
        }
    }

    /**
     * 获取指定产品和用户组的属性权限(增,删,改,审批等), 支持缓存
     */
    private BaseProductAndDimGroupAuthInfo getAttrPermissionByProductAndDimGroup(UserContext ctx, String product_code, String dim_group) throws Exception {
        BaseProductAndDimGroupAuthInfo baseProductAndDimGroupAuthInfo = new BaseProductAndDimGroupAuthInfo();
        BaseProductAndDimGroupAuthInfo.Auth auth = new BaseProductAndDimGroupAuthInfo.Auth();
        baseProductAndDimGroupAuthInfo.setAuth(auth);

        if (StringUtils.isEmpty(product_code)) {
            return baseProductAndDimGroupAuthInfo;
        }
        if (StringUtils.isEmpty(dim_group)) {
            return baseProductAndDimGroupAuthInfo;
        }

        String key = ZDH_PERMISSION_DIM_GROUP_ATTR + "_" + product_code + "_" + dim_group + "_" + ctx.getOwner();

        String cache = getCache(key);
        if (!StringUtils.isEmpty(cache)) {
            return JsonUtil.toJavaBean(cache, BaseProductAndDimGroupAuthInfo.class);
        }

        //检查是否有维度对应自定义权限(增,删,改,审批等)
        Map<String, Map<String, String>> dim_group_attrs = get_dim_value_attr_by_user_account(
                product_code, ctx.getOwner(), ctx.getUserGroup(), Const.PERMISSION_DIM_GROUP_CODE);

        if (dim_group_attrs.containsKey(dim_group)) {
            auth.setActions(dim_group_attrs.get(dim_group));
        }
        setCache(key, JsonUtil.formatJsonString(baseProductAndDimGroupAuthInfo));

        return baseProductAndDimGroupAuthInfo;
    }

    /**
     * 获取指定产品的属性权限(增,删,改,审批等), 支持缓存
     */
    private BaseProductAuthInfo getAttrPermissionByProduct(UserContext ctx, String product_code) throws Exception {
        BaseProductAuthInfo baseProductAuthInfo = new BaseProductAuthInfo();
        BaseProductAuthInfo.Auth auth = new BaseProductAuthInfo.Auth();
        baseProductAuthInfo.setAuth(auth);
        if (StringUtils.isEmpty(product_code)) {
            return baseProductAuthInfo;
        }

        String key = ZDH_PERMISSION_PRODUCT_ATTR + "_" + product_code + "_" + ctx.getOwner();

        String cache = getCache(key);
        if (!StringUtils.isEmpty(cache)) {
            return JsonUtil.toJavaBean(cache, BaseProductAuthInfo.class);
        }

        //检查是否有维度对应自定义权限(增,删,改,审批等)
        Map<String, Map<String, String>> dim_product_attrs = get_dim_value_attr_by_user_account(
                product_code, ctx.getOwner(), ctx.getUserGroup(), Const.PERMISSION_DIM_PRODUCT_CODE);
        if (dim_product_attrs.containsKey(product_code)) {
            auth.setActions(dim_product_attrs.get(product_code));
        }

        setCache(key, JsonUtil.formatJsonString(baseProductAuthInfo));
        return baseProductAuthInfo;
    }

    /**
     * 获取微信服务号对应产品的属性权限, 支持缓存
     */
    public BaseWechatChannelAuthInfo getBaseWechatChannelAuthInfoByChannel(UserContext ctx, String wechat_channel) throws Exception {
        String product_code = getProductCodeByWechatChannel(wechat_channel);

        BaseWechatChannelAuthInfo baseWechatChannelAuthInfo = new BaseWechatChannelAuthInfo();
        BaseWechatChannelAuthInfo.Auth auth = new BaseWechatChannelAuthInfo.Auth();
        baseWechatChannelAuthInfo.setProduct_code(product_code);
        baseWechatChannelAuthInfo.setAuth(auth);
        if (StringUtils.isEmpty(product_code)) {
            return baseWechatChannelAuthInfo;
        }

        String key = ZDH_PERMISSION_WECHAT_CHANNEL + "_" + product_code + "_" + ctx.getOwner();

        String cache = getCache(key);
        if (!StringUtils.isEmpty(cache)) {
            return JsonUtil.toJavaBean(cache, BaseWechatChannelAuthInfo.class);
        }

        //检查是否有维度对应自定义权限(增,删,改,审批等)
        Map<String, Map<String, String>> dim_product_attrs = get_dim_value_attr_by_user_account(
                product_code, ctx.getOwner(), ctx.getUserGroup(), Const.PERMISSION_DIM_PRODUCT_CODE);
        if (dim_product_attrs.containsKey(product_code)) {
            auth.setActions(dim_product_attrs.get(product_code));
        }

        setCache(key, JsonUtil.formatJsonString(baseWechatChannelAuthInfo));
        return baseWechatChannelAuthInfo;
    }

    private void setCache(String key, String data) {
        RedisUtil redisUtil = (RedisUtil) SpringContext.getBean("redisUtil");
        redisUtil.set(key, data, 300L, TimeUnit.SECONDS);
    }

    private String getCache(String key) {
        RedisUtil redisUtil = (RedisUtil) SpringContext.getBean("redisUtil");
        return redisUtil.get(key, "").toString();
    }
}
