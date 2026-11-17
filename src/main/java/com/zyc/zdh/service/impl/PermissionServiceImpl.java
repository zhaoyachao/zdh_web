package com.zyc.zdh.service.impl;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.DataTagGroupMapper;
import com.zyc.zdh.dao.primary.EnumMapper;
import com.zyc.zdh.dao.primary.PermissionApplyMapper;
import com.zyc.zdh.dao.primary.PermissionBigdataMapper;
import com.zyc.zdh.dao.primary.PermissionMapper;
import com.zyc.zdh.dao.primary.ProductTagMapper;
import com.zyc.zdh.dao.primary.ResourceTreeMapper;
import com.zyc.zdh.dao.primary.RoleDao;
import com.zyc.zdh.dao.primary.UserGroupMapper;
import com.zyc.zdh.entity.*;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.service.PermissionService;
import com.zyc.zdh.service.ProcessFlowService;
import com.zyc.zdh.service.ZdhPermissionService;
import com.zyc.zdh.shiro.RedisUtil;
import com.zyc.zdh.util.ConfigUtil;
import com.zyc.zdh.util.Const;
import com.zyc.zdh.util.JsonUtil;
import com.zyc.zdh.util.LogUtil;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.session.RowBounds;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * 权限业务服务实现
 */
@Service
public class PermissionServiceImpl implements PermissionService {

    @Autowired
    private RedisUtil redisUtil;

    @Autowired
    private PermissionMapper permissionMapper;
    @Autowired
    private ResourceTreeMapper resourceTreeMapper;

    @Autowired
    private RoleDao roleDao;

    @Autowired
    private UserGroupMapper userGroupMapper;

    @Autowired
    private DataTagGroupMapper dataTagGroupMapper;
    @Autowired
    private PermissionApplyMapper permissionApplyMapper;
    @Autowired
    private ProcessFlowService processFlowService;
    @Autowired
    private PermissionBigdataMapper permissionBigdataMapper;

    @Autowired
    private ProductTagMapper productTagMapper;

    @Autowired
    private EnumMapper enumMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;

    @Override
    public List<PermissionUserInfo> userList(UserContext ctx, String product_code, String user_context) throws Exception {
        checkPermissionByOwner(ctx, product_code);
        Example example=new Example(PermissionUserInfo.class);
        Example.Criteria criteria=example.createCriteria();

        criteria.andEqualTo("product_code", product_code);

        if(!StringUtils.isEmpty(user_context)){
            user_context = getLikeCondition(user_context);
            Example.Criteria criteria2=example.createCriteria();
            criteria2.andLike("user_account", user_context);
            criteria2.orLike("user_name", user_context);
            criteria2.orLike("email", user_context);
            criteria2.orLike("phone", user_context);
            criteria2.orLike("signature", user_context);
            criteria2.orLike("tag_group_code", user_context);
            example.and(criteria2);
        }
        example.setOrderByClause("id desc");
        List<PermissionUserInfo> users = permissionMapper.selectByExample(example);

        return users;
    }

    @Override
    public List<String> userAccountList(UserContext ctx, String product_code) throws Exception {
        checkPermissionByOwner(ctx, product_code);

        List<String> users = permissionMapper.selectAccountByProduct(product_code,null);

        return users;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void userEnable(UserContext ctx, String[] ids, String enable) throws Exception {

        List<PermissionUserInfo> permissionUserInfos = null;
        try {

            //检查权限
            permissionUserInfos = permissionMapper.selectObjectByIds(permissionMapper.getTable(), ids);
            if(permissionUserInfos!=null){
                for (PermissionUserInfo permissionUserInfo: permissionUserInfos){
                    checkPermissionByOwner(ctx, permissionUserInfo.getProduct_code());
                }
            }

            int result = permissionMapper.updateEnable(ids, enable);

            for (PermissionUserInfo permissionUserInfo: permissionUserInfos){
                checkPermissionByOwner(ctx, permissionUserInfo.getProduct_code());
                String unable_key = permissionUserInfo.getProduct_code()+"_"+Const.ZDH_USER_UNENABLE+"_"+permissionUserInfo.getUser_account();
                if(enable.equalsIgnoreCase(Const.FALSE)){
                    //禁用用户,redis中写禁用标志
                    redisUtil.set(unable_key, "");
                }else{
                    if(redisUtil.exists(unable_key)){
                        redisUtil.remove(unable_key);
                    }
                }
            }
        } catch (Exception e) {
            if(permissionUserInfos!=null){
                for (PermissionUserInfo permissionUserInfo: permissionUserInfos){
                    String unable_key =permissionUserInfo.getProduct_code()+"_"+ Const.ZDH_USER_UNENABLE+"_"+permissionUserInfo.getUser_account();
                    if(enable.equalsIgnoreCase(Const.TRUR)){
                        //启用失败,重新添加用户禁用到redis
                        redisUtil.set(unable_key, "");
                    }else{
                        //禁用失败
                        if(redisUtil.exists(unable_key)){
                            redisUtil.remove(unable_key);
                        }
                    }
                }
            }
            throw e;
        }

    }

    @Override
    public PermissionUserInfo userDetail(UserContext ctx, String id) throws Exception {
        PermissionUserInfo user = permissionMapper.selectByPrimaryKey(id);
        if(!user.getUser_account().equals(ctx.getOwner()) && !checkPermission(ctx, user.getProduct_code())){
            throw new Exception("无权限操作");
        }
        user.setUser_password("");
        return user;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void userUpdate(UserContext ctx, PermissionUserInfo user) throws Exception {
        checkPermissionByOwner(ctx, user.getProduct_code());
        if (user.getId().equalsIgnoreCase("-1")) {
            //新增用户
            if (StringUtils.isEmpty(user.getUser_password())) {
                throw new Exception("新增用户密码不可为空");
            }
            user.setEnable(Const.FALSE);
            user.setId(null);
            user.setCreate_time(new Timestamp(System.currentTimeMillis()));
            user.setUpdate_time(new Timestamp(System.currentTimeMillis()));
            permissionMapper.insertSelective(user);
        } else {
            PermissionUserInfo pui = permissionMapper.selectByPrimaryKey(user.getId());
            if (user.getUser_password().equalsIgnoreCase("")) {
                user.setUser_password(pui.getUser_password());
                user.setEnable(pui.getEnable());
                user.setUpdate_time(new Timestamp(System.currentTimeMillis()));
            }
            permissionMapper.updateByPrimaryKeySelective(user);
            //
        }
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void userGroupAdd(UserContext ctx, UserGroupInfo ugi) throws Exception {
        checkParam(ugi.getProduct_code(), "product_code");
        checkPermissionByOwner(ctx, ugi.getProduct_code());

        List<UserGroupInfo> ugis = userGroupMapper.select(ugi);
        if (ugis != null && ugis.size() > 0) {
            throw new Exception("组名已经存在");
        }
        if(ugi.getId().equalsIgnoreCase("-1")){
            ugi.setId(null);
        }
        ugi.setEnable("true");
        ugi.setCreate_time(new Timestamp(System.currentTimeMillis()));
        ugi.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        userGroupMapper.insertSelective(ugi);
    }

    @Override
    public List<UserGroupInfo> userGroupList(UserContext ctx, String enable, String product_code) throws Exception {
        checkParam(product_code, "product_code");
        checkPermissionByOwner(ctx, product_code);
        UserGroupInfo ugi = new UserGroupInfo();
        ugi.setEnable(enable);
        ugi.setProduct_code(product_code);
        List<UserGroupInfo> ugis = userGroupMapper.select(ugi);
        return ugis;
    }

    @Override
    public List<RoleInfo> roleList(UserContext ctx, String role_context, String enable, String product_code) throws Exception {
        if(!StringUtils.isEmpty(role_context)){
            role_context = getLikeCondition(role_context);
        }

        checkPermissionByOwner(ctx, product_code);
        List<RoleInfo> users = roleDao.selectByContext(role_context, enable, product_code);
        return users;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void roleEnable(UserContext ctx, String[] ids, String enable) throws Exception {
        List<RoleInfo> roleInfos = roleDao.selectObjectByIds(roleDao.getTable(), ids);
        for (RoleInfo role : roleInfos) {
            checkPermissionByOwner(ctx, role.getProduct_code());
        }
        int result = roleDao.updateEnable(ids, enable);
    }

    @Override
    public RoleInfo roleDetail(UserContext ctx, String id) throws Exception {
        RoleInfo role = roleDao.selectByPrimaryKey(id);
        checkPermissionByOwner(ctx, role.getProduct_code());
        return role;
    }

    @Override
    public RoleInfo roleByCode(String code, String product_code) throws Exception {
        RoleInfo roleInfo=new RoleInfo();
        roleInfo.setProduct_code(product_code);
        roleInfo.setCode(code);
        roleInfo = roleDao.selectOne(roleInfo);
        return roleInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void jstreeQuickAddNodes(UserContext ctx, ResourceTreeInfo rti) throws Exception {
        //{ "id" : "ajson1", "parent" : "#", "text" : "Simple root node" },
        ResourceTreeInfo parent = resourceTreeMapper.selectByPrimaryKey(rti.getParent());

        if(!parent.getUrl().endsWith("_index")){
            throw new BizCheckException("当前仅支持_index结尾的菜单子节点生成");
        }

        checkPermissionByOwner(ctx, parent.getProduct_code());

        List<ResourceTreeInfo> list = new ArrayList<>();
        //列表资源
        list.add(quickResourceTreeInfo(ctx, parent, "list", "列表", Const.RESOURCE_TYPE_INTERFACE));
        list.add(quickResourceTreeInfo(ctx, parent, "list_by_page", "分页列表", Const.RESOURCE_TYPE_INTERFACE));
        list.add(quickResourceTreeInfo(ctx, parent, "add_index", "新增页面", Const.RESOURCE_TYPE_PAGE));
        list.add(quickResourceTreeInfo(ctx, parent, "detail", "明细", Const.RESOURCE_TYPE_INTERFACE));
        list.add(quickResourceTreeInfo(ctx, parent, "add", "新增", Const.RESOURCE_TYPE_INTERFACE));
        list.add(quickResourceTreeInfo(ctx, parent, "update", "更新", Const.RESOURCE_TYPE_INTERFACE));
        list.add(quickResourceTreeInfo(ctx, parent, "delete", "删除", Const.RESOURCE_TYPE_INTERFACE));
        int order = 0;
        for (ResourceTreeInfo r : list) {
            order++;
            Example example=new Example(ResourceTreeInfo.class);
            Example.Criteria criteria = example.createCriteria();
            criteria.andEqualTo("product_code", r.getProduct_code());
            criteria.andEqualTo("url", r.getUrl());

            int count = resourceTreeMapper.selectCountByExample(example);
            if(count > 0){
                throw new BizCheckException("当前url已存在"+r.getUrl());
            }
            r.setOrder(String.valueOf(order));
            resourceTreeMapper.insertSelective(r);
        }
    }

    private ResourceTreeInfo quickResourceTreeInfo(UserContext ctx, ResourceTreeInfo parent, String suffix, String textSuffix, String resourceType) throws Exception {
        ResourceTreeInfo rti = new ResourceTreeInfo();
        rti.setId(SnowflakeIdWorker.getInstance().nextId() + "");
        rti.setParent(parent.getId());
        rti.setText(parent.getText()+"-"+textSuffix);
        rti.setLevel(String.valueOf(Integer.valueOf(parent.getLevel())+1));
        rti.setOwner(ctx.getOwner());
        rti.setProduct_code(parent.getProduct_code());
        rti.setResource_type(resourceType);
        rti.setIcon("fa fa-coffee");
        rti.setUrl(parent.getUrl().replaceAll("_index", "")+"_"+suffix);
        rti.setCreate_time(new Timestamp(System.currentTimeMillis()));
        rti.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        rti.setIs_enable(Const.ENABLE);
        rti.setResource_desc("");
        rti.setNotice_title("");
        rti.setEvent_code("");
        rti.setQps("");
        return rti;
    }

    @Override
    public void jstreeAddNode(UserContext ctx, ResourceTreeInfo rti) throws Exception {
        //{ "id" : "ajson1", "parent" : "#", "text" : "Simple root node" },
        checkAttrPermissionByProduct(ctx, rti.getProduct_code(), Const.ATTR_ACTIONS_ADD);
        //校验url是否重复
        //资源类型1:目录,2:页面,3:方法,4:接口
        if(Integer.valueOf(rti.getResource_type()) > 1 && Integer.valueOf(rti.getLevel()) > 1){
            if(StringUtils.isEmpty(rti.getUrl())){
                throw new BizCheckException("当前资源必须填写url");
            }

            Example example=new Example(ResourceTreeInfo.class);
            Example.Criteria criteria = example.createCriteria();
            criteria.andEqualTo("product_code", rti.getProduct_code());
            criteria.andEqualTo("url", rti.getUrl());

            int count = resourceTreeMapper.selectCountByExample(example);
            if(count > 0){
                throw new BizCheckException("当前url已存在");
            }
        }

        String id = SnowflakeIdWorker.getInstance().nextId() + "";
        rti.setId(id);
        rti.setCreate_time(new Timestamp(System.currentTimeMillis()));
        rti.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        rti.setIs_enable(Const.ENABLE);
        rti.setOwner(ctx.getOwner());
        if(StringUtils.isEmpty(rti.getResource_desc())){
            rti.setResource_desc("");
        }
        if(StringUtils.isEmpty(rti.getNotice_title())){
            rti.setNotice_title("");
        }
        if(StringUtils.isEmpty(rti.getEvent_code())){
            rti.setEvent_code("");
        }
        if(StringUtils.isEmpty(rti.getQps())){
            rti.setQps("");
        }

        resourceTreeMapper.insertSelective(rti);
    }

    @Override
    public void jstreeAddRootNode(UserContext ctx, ResourceTreeInfo rti) throws Exception {
        //{ "id" : "ajson1", "parent" : "#", "text" : "Simple root node" },
        checkAttrPermissionByProduct(ctx, rti.getProduct_code(), Const.ATTR_ACTIONS_ADD);
        //校验是否当前产品下已经存在根
        ResourceTreeInfo resourceTreeInfo=new ResourceTreeInfo();
        resourceTreeInfo.setProduct_code(rti.getProduct_code());
        resourceTreeInfo.setParent("#");
        resourceTreeInfo.setIcon(null);
        resourceTreeInfo.setOrder(null);
        resourceTreeInfo.setUrl(null);
        resourceTreeInfo = resourceTreeMapper.selectOne(resourceTreeInfo);
        if(resourceTreeInfo != null){
            throw new BizCheckException("当前产品下已存在根");
        }

        String id = SnowflakeIdWorker.getInstance().nextId() + "";
        rti.setId(id);
        rti.setCreate_time(new Timestamp(System.currentTimeMillis()));
        rti.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        rti.setIs_enable(Const.ENABLE);
        rti.setOwner(ctx.getOwner());
        if(StringUtils.isEmpty(rti.getResource_desc())){
            rti.setResource_desc("");
        }
        if(StringUtils.isEmpty(rti.getNotice_title())){
            rti.setNotice_title("");
        }
        if(StringUtils.isEmpty(rti.getEvent_code())){
            rti.setEvent_code("");
        }
        if(StringUtils.isEmpty(rti.getIcon())){
            rti.setIcon("fa fa-folder");
        }
        if(StringUtils.isEmpty(rti.getQps())){
            rti.setQps("");
        }

        resourceTreeMapper.insertSelective(rti);
    }

    @Override
    public List<ResourceTreeInfo> jstreeNode(UserContext ctx, String product_code) throws Exception {
        //{ "id" : "ajson1", "parent" : "#", "text" : "Simple root node" },
        checkAttrPermissionByProduct(ctx, product_code, Const.ATTR_ACTIONS_SELECT);

        Example example=new Example(ResourceTreeInfo.class);
        Example.Criteria criteria=example.createCriteria();
        criteria.andEqualTo("product_code", product_code);

        List<ResourceTreeInfo> rtis = resourceTreeMapper.selectByExample(example);
        rtis.sort(Comparator.comparing(ResourceTreeInfo::getOrderN));
        return rtis;
    }

    @Override
    public ResourceTreeInfo jstreeGetNode(UserContext ctx, String id) throws Exception {
        //{ "id" : "ajson1", "parent" : "#", "text" : "Simple root node" },
        ResourceTreeInfo resourceTreeInfo = resourceTreeMapper.selectByPrimaryKey(id);
        checkAttrPermissionByProduct(ctx, resourceTreeInfo.getProduct_code(), Const.ATTR_ACTIONS_SELECT);
        return resourceTreeInfo;
    }

    @Override
    public void jstreeUpdateNode(UserContext ctx, ResourceTreeInfo rti) throws Exception {
        //{ "id" : "ajson1", "parent" : "#", "text" : "Simple root node" },
        checkAttrPermissionByProduct(ctx, rti.getProduct_code(), Const.ATTR_ACTIONS_EDIT);
        //校验是否根节点
        //校验url是否重复
        //资源类型1:目录,2:页面,3:方法,4:接口
        if(Integer.valueOf(rti.getResource_type()) > 1 && Integer.valueOf(rti.getLevel()) > 1){
            if(StringUtils.isEmpty(rti.getUrl())){
                throw new BizCheckException("当前资源必须填写url");
            }
            Example example=new Example(ResourceTreeInfo.class);
            Example.Criteria criteria = example.createCriteria();
            criteria.andEqualTo("product_code", rti.getProduct_code());
            criteria.andEqualTo("url", rti.getUrl());
            criteria.andNotEqualTo("id", rti.getId());
            int count = resourceTreeMapper.selectCountByExample(example);

            if(count > 0){
                throw new BizCheckException("当前url已存在");
            }
        }

        rti.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        rti.setCreate_time(null);
        rti.setOwner(ctx.getOwner());
        rti.setIs_enable(Const.ENABLE);
        if(StringUtils.isEmpty(rti.getResource_desc())){
            rti.setResource_desc("");
        }
        if(StringUtils.isEmpty(rti.getEvent_code())){
            rti.setEvent_code("");
        }
        if(StringUtils.isEmpty(rti.getQps())){
            rti.setQps("");
        }

        resourceTreeMapper.updateByPrimaryKeySelective(rti);
    }

    @Override
    public void jstreeDelNode(UserContext ctx, String id) throws Exception {
        //{ "id" : "ajson1", "parent" : "#", "text" : "Simple root node" },
        zdhPermissionService.checkAttrPermissionByIds(ctx, dataTagGroupMapper, dataTagGroupMapper.getTable(), new String[]{id}, Const.ATTR_ACTIONS_DEL);
        //校验是否根节点
        ResourceTreeInfo rti = resourceTreeMapper.selectByPrimaryKey(id);
        if(rti.getLevel().equalsIgnoreCase("1")){
            throw new Exception("根节点不可删除");
        }
        resourceTreeMapper.deleteByPrimaryKey(id);
    }

    @Override
    public void jstreeUpdateParent(UserContext ctx, String id, String parent_id, String level) throws Exception {
        //{ "id" : "ajson1", "parent" : "#", "text" : "Simple root node" },
        ResourceTreeInfo rti = resourceTreeMapper.selectByPrimaryKey(id);
        checkAttrPermissionByProduct(ctx, rti.getProduct_code(), Const.ATTR_ACTIONS_SELECT);
        resourceTreeMapper.updateParentById(id, parent_id, level);
        //递归修改层级
        update_level(id, Integer.parseInt(level));
    }

    private void update_level(String id, int level){
        Example example=new Example(ResourceTreeInfo.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("parent", id);
        List<ResourceTreeInfo> resourceTreeInfos = resourceTreeMapper.selectByExample(example);
        if(resourceTreeInfos!=null && resourceTreeInfos.size()>0){
            for (ResourceTreeInfo rti:resourceTreeInfos){
                int next_level = level+1;
                resourceTreeMapper.updateParentById(rti.getId(), id, String.valueOf(next_level));
                update_level(rti.getId(), next_level);
            }
        }


    }

    @Override
    public String jstreeGetDesc(UserContext ctx, String url) throws Exception {
        Example example=new Example(ResourceTreeInfo.class);
        Example.Criteria criteria = example.createCriteria();
        String urlStr = url;
        if(url.contains(".")){
            urlStr = url.split("\\.")[0];
        }
        criteria.andEqualTo("product_code", ctx.getProductCode());
        Example.Criteria criteria2 = example.createCriteria();
        criteria2.andEqualTo("url", url);
        criteria2.orEqualTo("url", urlStr);

        example.and(criteria2);

        List<ResourceTreeInfo> resourceTreeInfos = resourceTreeMapper.selectByExample(example);

        if(resourceTreeInfos != null && resourceTreeInfos.size() >= 1){
            return resourceTreeInfos.get(0).getResource_desc();
        }
        return "未找到相关说明";
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void jstreeAddPermission(UserContext ctx, String id, String[] resource_id, String code, String name, String product_code) throws Exception {
        //{ "id" : "ajson1", "parent" : "#", "text" : "Simple root node" },
        checkAttrPermissionByProduct(ctx, product_code, Const.ATTR_ACTIONS_ADD);
        if (id.equalsIgnoreCase("-1")) {
            //检查code是否已经存在
            RoleInfo roleInfo=new RoleInfo();
            roleInfo.setProduct_code(product_code);
            roleInfo.setCode(code);
            roleInfo = roleDao.selectOne(roleInfo);
            if(roleInfo != null){
                throw new Exception("角色code已经存在");
            }

            id = SnowflakeIdWorker.getInstance().nextId() + "";
            //新增角色
            RoleInfo role = new RoleInfo();
            role.setCode(code);
            role.setName(name);
            role.setId(id);
            role.setProduct_code(product_code);
            role.setCreate_time(new Timestamp(System.currentTimeMillis()));
            role.setUpdate_time(new Timestamp(System.currentTimeMillis()));
            roleDao.insert(role);
        }else{
            //获取旧角色信息
            RoleInfo roleInfo=roleDao.selectByPrimaryKey(id);
            roleInfo.setName(name);
            if(!roleInfo.getProduct_code().equalsIgnoreCase(product_code)){
                throw new Exception("无法更新产品");
            }
            roleDao.updateByPrimaryKeySelective(roleInfo);
        }

        List<RoleResourceInfo> rris = new ArrayList<>();
        for (String rid : resource_id) {
            RoleResourceInfo rri = new RoleResourceInfo();
            //rri.setRole_id(id);
            rri.setResource_id(rid);
            rri.setRole_code(code);
            rri.setCreate_time(new Timestamp(System.currentTimeMillis()));
            rri.setUpdate_time(new Timestamp(System.currentTimeMillis()));
            rri.setProduct_code(product_code);
            rris.add(rri);
        }
        resourceTreeMapper.deleteByRoleCode(code, product_code);
        resourceTreeMapper.updateUserResource(rris);
    }

    @Override
    public List<RoleResourceInfo> jstreePermissionList(UserContext ctx, String id, String code, String product_code) throws Exception {
        //{ "id" : "ajson1", "parent" : "#", "text" : "Simple root node" },
        checkAttrPermissionByProduct(ctx, product_code, Const.ATTR_ACTIONS_SELECT);
        List<RoleResourceInfo> uris = new ArrayList<>();

        uris = resourceTreeMapper.selectByRoleCode(code, product_code);
        return uris;
    }

    @Override
    public List<UserResourceInfo2> jstreePermissionList2(UserContext ctx, List<String> roles) throws Exception {
        //{ "id" : "ajson1", "parent" : "#", "text" : "Simple root node" },
        List<UserResourceInfo2> uris = new ArrayList<>();
        String user_account = ctx.getOwner();
        String product_code = ctx.getProductCode();
        if(StringUtils.isEmpty(user_account)){
            throw new Exception("用户账号不能为空");
        }
        uris = resourceTreeMapper.selectResourceByRoleCodes(roles, product_code);
        uris.sort(Comparator.comparing(UserResourceInfo2::getOrderN));
        return uris;
    }

    @Override
    public List<DataTagGroupInfo> userTagGroupCode(UserContext ctx) throws Exception {
        String tag_group_code = "";

        PermissionUserInfo permissionUserInfo=new PermissionUserInfo();
        permissionUserInfo.setUser_account(ctx.getOwner());
        Example example2=new Example(PermissionUserInfo.class);
        Example.Criteria criteria2 = example2.createCriteria();
        criteria2.andEqualTo("user_account",ctx.getOwner());
        criteria2.andEqualTo("product_code", ConfigUtil.getValue(ConfigUtil.ZDP_PRODUCT, "zdh"));
        criteria2.andEqualTo("enable",Const.TRUR);
        List<PermissionUserInfo> permissionUserInfos = permissionMapper.selectByExample(example2);

        if(permissionUserInfos!=null && permissionUserInfos.size()>=1){
            tag_group_code = permissionUserInfos.get(0).getTag_group_code();
        }

        if(StringUtils.isEmpty(tag_group_code)){
            return new ArrayList<DataTagGroupInfo>();
        }
        Example example=new Example(DataTagGroupInfo.class);
        Example.Criteria criteria=example.createCriteria();
        criteria.andEqualTo("is_delete",Const.NOT_DELETE);
        criteria.andIn("tag_group_code", Arrays.asList(tag_group_code.split(",")));

        List<DataTagGroupInfo> dataTagGroupInfos = dataTagGroupMapper.selectByExample(example);

        return dataTagGroupInfos;
    }

    @Override
    public Object applyByProductCode(String product_code, String apply_type) throws Exception {
        Object result=null;
        if(apply_type.equalsIgnoreCase(Const.PERMISSION_APPLY_TYPE_ROLE)){
            //请求角色
            result = get_role_by_product_code(product_code);
        }else if(apply_type.equalsIgnoreCase(Const.PERMISSION_APPLY_TYPE_USER_GROUP)){
            result = get_user_group_by_product_code(product_code);
        }else if(apply_type.equalsIgnoreCase(Const.PERMISSION_APPLY_TYPE_DATA_GROUP)){
            result = get_group_by_product_code(product_code);
        }else if(apply_type.equalsIgnoreCase(Const.PERMISSION_APPLY_TYPE_PRODUCT_ADMIN)){
            result = get_productadmin_by_product_code(product_code);
        }else{

        }
        return result;
    }

    private List<Map<String, Object>> get_role_by_product_code(String product_code){
        RoleInfo roleInfo=new RoleInfo();
        roleInfo.setProduct_code(product_code);
        roleInfo.setEnable(Const.TRUR);
        List<RoleInfo> roleInfos = roleDao.select(roleInfo);
        List<Map<String, Object>> jsonArray= JsonUtil.createEmptyListMap();
        if(roleInfos != null){
            for (RoleInfo ri: roleInfos){
                Map<String, Object> jsonObject= JsonUtil.createEmptyMap();
                jsonObject.put("code", ri.getCode());
                jsonObject.put("name", ri.getName());
                jsonArray.add(jsonObject);
            }
        }
        return jsonArray;
    }

    private List<Map<String, Object>> get_user_group_by_product_code(String product_code){
        UserGroupInfo userGroupInfo=new UserGroupInfo();
        userGroupInfo.setProduct_code(product_code);
        userGroupInfo.setEnable(Const.TRUR);

        List<UserGroupInfo> userGroupInfos = userGroupMapper.select(userGroupInfo);
        List<Map<String, Object>> jsonArray= JsonUtil.createEmptyListMap();
        if(userGroupInfos != null){
            for (UserGroupInfo ri: userGroupInfos){
                Map<String, Object> jsonObject= JsonUtil.createEmptyMap();
                jsonObject.put("code", ri.getId());
                jsonObject.put("name", ri.getName());
                jsonArray.add(jsonObject);
            }
        }
        return jsonArray;
    }

    private List<Map<String, Object>> get_group_by_product_code(String product_code){
        DataTagGroupInfo dataTagGroupInfo=new DataTagGroupInfo();
        dataTagGroupInfo.setProduct_code(product_code);
        dataTagGroupInfo.setIs_delete(Const.NOT_DELETE);
        List<DataTagGroupInfo> dataTagGroupInfos = dataTagGroupMapper.select(dataTagGroupInfo);
        List<Map<String, Object>> jsonArray= JsonUtil.createEmptyListMap();
        if(dataTagGroupInfos != null){
            for (DataTagGroupInfo ri: dataTagGroupInfos){
                Map<String, Object> jsonObject= JsonUtil.createEmptyMap();
                jsonObject.put("code", ri.getTag_group_code());
                jsonObject.put("name", ri.getTag_group_name());
                jsonArray.add(jsonObject);
            }
        }
        return jsonArray;
    }

    private List<Map<String, Object>> get_productadmin_by_product_code(String product_code){
        List<Map<String, Object>> jsonArray= JsonUtil.createEmptyListMap();
        Map<String, Object> jsonObject= JsonUtil.createEmptyMap();
        jsonObject.put("code", "product_admin");
        jsonObject.put("name", "产品管理员");
        jsonArray.add(jsonObject);
        return jsonArray;
    }

    @Override
    public List<PermissionApplyInfo> applyList(UserContext ctx, String permission_context) throws Exception {
        Example example=new Example(PermissionApplyInfo.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        criteria.andEqualTo("owner", ctx.getOwner());

        if(!StringUtils.isEmpty(permission_context)){
            Example.Criteria criteria2 = example.createCriteria();
            criteria2.andLike("product_code", getLikeCondition(permission_context));
            criteria2.orLike("apply_type", getLikeCondition(permission_context));
            criteria2.orLike("apply_code", getLikeCondition(permission_context));
            criteria2.orLike("reason", getLikeCondition(permission_context));

            example.and(criteria2);
        }

        List<PermissionApplyInfo> permissionApplyInfos = permissionApplyMapper.selectByExample(example);
        return permissionApplyInfos;
    }

    @Override
    public PageResult<List<PermissionApplyInfo>> applyListByPage(UserContext ctx, String permission_context, Integer limit, Integer offset) throws Exception {
        Example example=new Example(PermissionApplyInfo.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        criteria.andEqualTo("owner", ctx.getOwner());

        if(!StringUtils.isEmpty(permission_context)){
            Example.Criteria criteria2 = example.createCriteria();
            criteria2.andLike("product_code", getLikeCondition(permission_context));
            criteria2.orLike("apply_type", getLikeCondition(permission_context));
            criteria2.orLike("apply_code", getLikeCondition(permission_context));
            criteria2.orLike("reason", getLikeCondition(permission_context));

            example.and(criteria2);
        }

        example.setOrderByClause("create_time DESC");

        RowBounds rowBounds = new RowBounds(offset, limit);
        int total = permissionApplyMapper.selectCountByExample(example);

        List<PermissionApplyInfo> permissionApplyInfos = permissionApplyMapper.selectByExampleAndRowBounds(example, rowBounds);

        PageResult<List<PermissionApplyInfo>> pageResult = new PageResult<>();
        pageResult.setTotal(total);
        pageResult.setRows(permissionApplyInfos);

        return pageResult;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PermissionApplyInfo applyAdd(UserContext ctx, PermissionApplyInfo permissionApplyInfo, String apply_context) throws Exception {
        permissionApplyInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
        permissionApplyInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        permissionApplyInfo.setOwner(ctx.getOwner());
        permissionApplyInfo.setIs_delete(Const.NOT_DELETE);
        permissionApplyInfo.setStatus(Const.PERMISSION_APPLY_INIT);
        permissionApplyInfo.setFlow_id("0");
        int result = permissionApplyMapper.insertSelective(permissionApplyInfo);

        String event_code=EventCode.PERMISSION_APPLY.getCode();
        String event_context="权限申请-"+permissionApplyInfo.getApply_type()+'-'+apply_context;
        String event_id=permissionApplyInfo.getId();

        //开始审批流
        //校验账号是否有效
        PermissionUserInfo pui=new PermissionUserInfo();
        if(Const.PERMISSION_APPLY_TYPE_PRODUCT_ADMIN.equalsIgnoreCase(permissionApplyInfo.getApply_type())){
            pui.setProduct_code(permissionApplyInfo.getProduct_code());
            pui.setUser_group("");
            //申请产品管理员
            ProductTagInfo productTagInfo=new ProductTagInfo();
            productTagInfo.setProduct_code(permissionApplyInfo.getProduct_code());
            productTagInfo.setIs_delete(Const.NOT_DELETE);
            productTagInfo = productTagMapper.selectOne(productTagInfo);

            String flow_id = processFlowService.createProcessByAuditor(ctx.getOwner(),productTagInfo.getProduct_admin(),event_code, event_context, event_id, pui.getProduct_code());
            permissionApplyInfo.setFlow_id(flow_id);
            permissionApplyMapper.updateByPrimaryKeySelective(permissionApplyInfo);
        }else{
            pui.setUser_account(ctx.getOwner());
            pui.setProduct_code(permissionApplyInfo.getProduct_code());
            pui=permissionMapper.selectOne(pui);
            if(pui == null){
                throw new Exception("user_account无效,请检查user_account是否正确,若无user_account可在权限管理->用户配置模块增加用户信息");
            }
            if(StringUtils.isEmpty(pui.getUser_group())){
                throw new Exception("无法找到用户对应的组信息,请检查权限管理->用户配置模块中,用户组信息是否未配置");
            }

            String flow_id = processFlowService.createProcess(ctx.getOwner(),pui.getUser_group(),pui.getProduct_code(),event_code, event_context, event_id, "");
            permissionApplyInfo.setFlow_id(flow_id);
            permissionApplyMapper.updateByPrimaryKeySelective(permissionApplyInfo);
        }

        return permissionApplyInfo;
    }

    @Override
    public List<PermissionApplyInfo> applyDelete(String[] ids) throws Exception {
        Example example=new Example(PermissionApplyInfo.class);
        Example.Criteria criteria=example.createCriteria();
        criteria.andIn("id", Arrays.asList(ids));
        List<PermissionApplyInfo> permissionApplyInfos=permissionApplyMapper.selectByExample(example);
        int result = permissionApplyMapper.deleteLogicByIds("permission_apply_info",ids,new Timestamp(System.currentTimeMillis()));
        //取消流程
        for (PermissionApplyInfo pai:permissionApplyInfos){
            ProcessFlowInfo pfi=new ProcessFlowInfo();
            pfi.setFlow_id(pai.getFlow_id());
            pfi.setStatus(Const.STATUS_RECALL);
            processFlowService.revokeProcess(pai.getFlow_id(), Const.STATUS_RECALL);
        }
        return permissionApplyInfos;
    }

    @Override
    public PermissionApplyInfo applyDetail(String id) throws Exception {
        PermissionApplyInfo pai = permissionApplyMapper.selectByPrimaryKey(id);
        return pai;
    }

    @Override
    public PageResult<List<UserGroupInfo>> userGroupList2(UserContext ctx, String product_code, String group_context, int limit, int offset) throws Exception {
        checkPermissionByOwner(ctx, product_code);

        Example example=new Example(UserGroupInfo.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("product_code", product_code);
        Example.Criteria criteria2=example.createCriteria();
        if(!StringUtils.isEmpty(group_context)){
            criteria2.andLike("product_code", getLikeCondition(group_context));
            criteria2.orLike("name", getLikeCondition(group_context));
            criteria2.orLike("code", getLikeCondition(group_context));
            example.and(criteria2);
        }

        example.setOrderByClause("create_time desc");
        RowBounds rowBounds=new RowBounds(offset,limit);
        List<UserGroupInfo> userGroupInfos = userGroupMapper.selectByExampleAndRowBounds(example, rowBounds);

        int total = userGroupMapper.selectCountByExample(example);
        PageResult<List<UserGroupInfo>> pageResult=new PageResult<>();
        pageResult.setTotal(total);
        pageResult.setRows(userGroupInfos);
        return pageResult;
    }

    @Override
    public UserGroupInfo userGroupDetail(UserContext ctx, String id) throws Exception {
        UserGroupInfo userGroupInfo = userGroupMapper.selectByPrimaryKey(id);
        checkPermissionByOwner(ctx, userGroupInfo.getProduct_code());
        return userGroupInfo;
    }

    @Override
    public PageResult<List<PermissionBigdataInfo>> bigdataList(UserContext ctx, String permission_context, int limit, int offset) throws Exception {
        Example example=new Example(PermissionBigdataInfo.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        criteria.andEqualTo("owner", ctx.getOwner());

        if(!StringUtils.isEmpty(permission_context)){
            Example.Criteria criteria2 = example.createCriteria();
            criteria2.andLike("product_code", getLikeCondition(permission_context));
            criteria2.orLike("apply_type", getLikeCondition(permission_context));
            criteria2.orLike("apply_code", getLikeCondition(permission_context));
            criteria2.orLike("reason", getLikeCondition(permission_context));

            example.and(criteria2);
        }

        RowBounds rowBounds=new RowBounds(offset,limit);
        int total = permissionBigdataMapper.selectCountByExample(example);
        List<PermissionBigdataInfo> permissionBigdataInfos = permissionBigdataMapper.selectByExampleAndRowBounds(example, rowBounds);

        PageResult<List<PermissionBigdataInfo>> pageResult=new PageResult<>();
        pageResult.setRows(permissionBigdataInfos);
        pageResult.setTotal(total);
        return pageResult;
    }

    @Override
    public PermissionBigdataInfo bigdataDetail(String id) throws Exception {
        PermissionBigdataInfo permissionBigdataInfo= permissionBigdataMapper.selectByPrimaryKey(id);
        return permissionBigdataInfo;
    }

    @Override
    public PermissionBigdataInfo bigdataAdd(UserContext ctx, PermissionBigdataInfo permissionBigdataInfo) throws Exception {
        permissionBigdataInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
        permissionBigdataInfo.setOwner(ctx.getOwner());
        permissionBigdataInfo.setIs_delete(Const.NOT_DELETE);
        permissionBigdataInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));

        int result = permissionBigdataMapper.insertSelective(permissionBigdataInfo);
        return permissionBigdataInfo;
    }

    @Override
    public PermissionBigdataInfo bigdataUpdate(PermissionBigdataInfo permissionBigdataInfo) throws Exception {
        PermissionBigdataInfo oldPermissionBigdataInfo = permissionBigdataMapper.selectByPrimaryKey(permissionBigdataInfo.getId());
        permissionBigdataInfo.setCreate_time(oldPermissionBigdataInfo.getCreate_time());
        permissionBigdataInfo.setOwner(oldPermissionBigdataInfo.getOwner());
        permissionBigdataInfo.setIs_delete(Const.NOT_DELETE);
        permissionBigdataInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));

        int result = permissionBigdataMapper.updateByPrimaryKeySelective(permissionBigdataInfo);
        return permissionBigdataInfo;
    }

    @Override
    public void bigdataDelete(String[] ids) throws Exception {
        permissionBigdataMapper.deleteLogicByIds("permission_bigdata_info", ids, new Timestamp(System.currentTimeMillis()));
    }

    @Override
    public List<Map<String, Object>> ruleList(String product_code) throws Exception {
        //获取产品类型
        ProductTagInfo productTagInfo=new ProductTagInfo();
        productTagInfo.setProduct_code(product_code);
        productTagInfo.setIs_delete(Const.NOT_DELETE);
        productTagInfo = productTagMapper.selectOne(productTagInfo);

        //根据产品类型,获取权限规则
        if(productTagInfo == null || StringUtils.isEmpty(productTagInfo.getProduct_type())){
            throw new Exception("获取产品异常,或者产品类型为空");
        }
        List<Map<String, Object>> permissionRuleList=new ArrayList<>();
        String product_type = productTagInfo.getProduct_type();

        //根据type获取枚举信息
        EnumInfo enumInfo=new EnumInfo();
        enumInfo.setEnum_code("bigdata_"+product_type.toLowerCase());
        enumInfo = enumMapper.selectOne(enumInfo);
        List<Map<String, Object>> enumJson =  enumInfo.getEnum_json_object();
        if(enumJson != null){
            for (Map<String, Object> jsonObject: enumJson){
                permissionRuleList.add(jsonObject);
            }
        }
        return permissionRuleList;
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
