package com.zyc.zdh.service.impl;

import com.zyc.notscan.ExampleBuilder;
import com.zyc.zdh.dao.primary.*;
import com.zyc.zdh.entity.*;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.service.AccountService;
import com.zyc.zdh.service.BaseService;
import com.zyc.zdh.service.JemailService;
import com.zyc.zdh.service.QuickSetupService;
import com.zyc.zdh.util.ConfigUtil;
import com.zyc.zdh.util.Const;
import com.zyc.zdh.util.Encrypt;
import com.zyc.zdh.util.ShortCodeUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;
import tk.mybatis.mapper.entity.Example;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class QuickSetupServiceImpl extends BaseService implements QuickSetupService {

    @Autowired
    private ProductTagMapper productTagMapper;

    @Autowired
    private ResourceTreeMapper resourceTreeMapper;

    @Autowired
    private RoleDao roleDao;

    @Autowired
    private RoleResourceMapper roleResourceMapper;

    @Autowired
    private PermissionDimensionMapper permissionDimensionMapper;

    @Autowired
    private PermissionDimensionValueMapper permissionDimensionValueMapper;

    @Autowired
    private UserGroupMapper userGroupMapper;

    @Autowired
    private PermissionMapper permissionMapper;

    @Autowired
    private AccountService accountService;
    @Autowired
    private PermissionUserGroupDimensionValueMapper permissionUserGroupDimensionValueMapper;

    @Autowired
    private ApprovalEventMapper approvalEventMapper;
    @Autowired
    private BpmDefinitionMapper bpmDefinitionMapper;
    @Autowired
    private BpmNodeConfigMapper bpmNodeConfigMapper;

    @Autowired
    private JemailService jemailService;

    @Override
    public String quickCreateAccount(String email) throws Exception {

        if(StringUtils.isEmpty(email)){
            throw new Exception("邮箱为空");
        }

        String product_code = "wx"+ ShortCodeUtil.generate6ShortCode().toLowerCase();
        String user_account = "ux"+ ShortCodeUtil.generate6ShortCode().toLowerCase();

        // 2. 检查产品code是否已存在
        ProductTagInfo checkPt = new ProductTagInfo();
        checkPt.setProduct_code(product_code);
        List<ProductTagInfo> existProducts = productTagMapper.select(checkPt);
        if (existProducts != null && existProducts.size() > 0) {
            throw new Exception("自动生成异常,请再次重试");
        }

        // 3. 检查用户账号是否已存在
        PermissionUserInfo checkUser = new PermissionUserInfo();
        checkUser.setUser_account(user_account);
        List<PermissionUserInfo> existUsers = permissionMapper.select(checkUser);
        if (existUsers != null && existUsers.size() > 0) {
            throw new Exception("自动生成异常,请再次重试");
        }

        Timestamp now = new Timestamp(System.currentTimeMillis());
        String owner = user_account;

        // ========== 4. 创建产品 ==========
        ProductTagInfo productTagInfo = new ProductTagInfo();
        productTagInfo.setId(SnowflakeIdWorker.getInstance().nextId() + "");
        productTagInfo.setProduct_code(product_code);
        productTagInfo.setProduct_name(product_code);
        productTagInfo.setProduct_type("wxfwh");
        productTagInfo.setStatus(Const.PRODUCT_ENABLE);
        productTagInfo.setAk(DigestUtils.md5DigestAsHex((SnowflakeIdWorker.getInstance().nextId() + "").getBytes()));
        productTagInfo.setSk(DigestUtils.md5DigestAsHex((SnowflakeIdWorker.getInstance().nextId() + "").getBytes()));
        productTagInfo.setOwner(owner);
        productTagInfo.setIs_delete(Const.NOT_DELETE);
        productTagInfo.setProduct_admin("zyc,"+user_account);
        productTagInfo.setCreate_time(now);
        productTagInfo.setUpdate_time(now);
        productTagMapper.insertSelective(productTagInfo);


        // ========== 5. 复制默认产品(zdh)的资源树 ==========
        String defaultProductCode = "zdh";
        String defaultUser = "zyc";
        Map<String, String> idMap = new HashMap<>();

        Example exampleRes = new Example(ResourceTreeInfo.class);
        exampleRes.createCriteria().andEqualTo("product_code", defaultProductCode);
        List<ResourceTreeInfo> resourceTreeInfos = resourceTreeMapper.selectByExample(exampleRes);
        for (ResourceTreeInfo r : resourceTreeInfos) {
            idMap.put(r.getId(), String.valueOf(SnowflakeIdWorker.getInstance().nextId()));
            r.setProduct_code(product_code);
        }
        for (ResourceTreeInfo r : resourceTreeInfos) {
            r.setId(idMap.get(r.getId()));
            if (!r.getLevel().equalsIgnoreCase("1")) {
                r.setParent(idMap.get(r.getParent()));
            } else {
                r.setText(product_code);
            }
            r.setCreate_time(now);
            r.setUpdate_time(now);
            resourceTreeMapper.insertSelective(r);
        }

        // ========== 6. 复制默认产品的角色 ==========
        Example exampleRole = new Example(RoleInfo.class);
        exampleRole.createCriteria().andEqualTo("product_code", defaultProductCode);
        List<RoleInfo> roleInfos = roleDao.selectByExample(exampleRole);
        List<String> newRoleCodes = new ArrayList<>();
        for (RoleInfo r : roleInfos) {
            idMap.put(r.getId(), String.valueOf(SnowflakeIdWorker.getInstance().nextId()));
            r.setProduct_code(product_code);
            r.setId(idMap.get(r.getId()));
            r.setCreate_time(now);
            r.setUpdate_time(now);
            roleDao.insertSelective(r);
            newRoleCodes.add(r.getCode());
        }


        // ========== 7. 复制角色与资源的关联 ==========
        Example exampleRR = new Example(RoleResourceInfo.class);
        exampleRR.createCriteria().andEqualTo("product_code", defaultProductCode);
        List<RoleResourceInfo> roleResourceInfos = roleResourceMapper.selectByExample(exampleRR);
        for (RoleResourceInfo rr : roleResourceInfos) {
            rr.setProduct_code(product_code);
            rr.setId(String.valueOf(SnowflakeIdWorker.getInstance().nextId()));
            rr.setResource_id(idMap.get(rr.getResource_id()));
            rr.setCreate_time(now);
            rr.setUpdate_time(now);
            roleResourceMapper.insertSelective(rr);
        }


        // ========== 8. 复制维度信息 ==========
        Example exampleDim = new Example(PermissionDimensionInfo.class);
        exampleDim.createCriteria().andEqualTo("product_code", defaultProductCode);
        List<PermissionDimensionInfo> dimensionInfos = permissionDimensionMapper.selectByExample(exampleDim);
        for (PermissionDimensionInfo d : dimensionInfos) {
            d.setId(null);
            d.setProduct_code(product_code);
            d.setCreate_time(now);
            d.setUpdate_time(now);
            permissionDimensionMapper.insertSelective(d);
        }

        // ========== 9. 创建基础维度值（产品维度、用户组维度） ==========
        // 产品维度根节点
        PermissionDimensionValueInfo prodRoot = newDimensionValue(
                Const.PERMISSION_DIM_PRODUCT_CODE, product_code,
                Const.PERMISSION_DIM_PRODUCT_CODE, "#", product_code, owner, now);
        permissionDimensionValueMapper.insertSelective(prodRoot);

        // 产品维度值（产品code本身）
        PermissionDimensionValueInfo prodVal = newDimensionValue(
                Const.PERMISSION_DIM_PRODUCT_CODE,product_code,
                product_code, Const.PERMISSION_DIM_PRODUCT_CODE,
                product_code, owner, now);
        permissionDimensionValueMapper.insertSelective(prodVal);

        // 用户组维度根节点
        PermissionDimensionValueInfo groupRoot = newDimensionValue(
                Const.PERMISSION_DIM_GROUP_CODE, product_code,
                Const.PERMISSION_DIM_GROUP_CODE, "#", Const.PERMISSION_DIM_GROUP_CODE, owner, now);
        permissionDimensionValueMapper.insertSelective(groupRoot);

        // 用户组
        String groupName = "运营组";
        String groupCode = "group_oper";

        //增加默认运营组
        PermissionDimensionValueInfo groupVal = newDimensionValue(
                Const.PERMISSION_DIM_GROUP_CODE,product_code,
                groupCode, Const.PERMISSION_DIM_GROUP_CODE,
                groupName, owner, now);
        permissionDimensionValueMapper.insertSelective(groupVal);


        // ========== 10. 创建用户组记录 ==========
        UserGroupInfo userGroupInfo = new UserGroupInfo();
        userGroupInfo.setGroup_code(groupCode);
        userGroupInfo.setName(groupName);
        userGroupInfo.setEnable("true");
        userGroupInfo.setProduct_code(product_code);
        userGroupInfo.setCreate_time(now);
        userGroupInfo.setUpdate_time(now);
        userGroupMapper.insertSelective(userGroupInfo);

        // ========== 11. 创建账号并绑定角色 ==========
        // 解析角色code：未传则绑定全部新复制的角色
        String rolesToBind = "role_base,role_pushx";

        String password = ShortCodeUtil.generate6ShortCode().toLowerCase();
        // 密码加密：与现有系统保持一致
        String encryptedPwd = Encrypt.AESencrypt(password);

        PermissionUserInfo user = new PermissionUserInfo();
        user.setUser_account(user_account);
        user.setUser_name(user_account);
        user.setUser_password(encryptedPwd);
        user.setEmail(email);
        user.setIs_use_email(Const.SWITCH_ON);
        user.setPhone("");
        user.setIs_use_phone(Const.SWITCH_OFF);
        user.setUser_group(groupCode);
        user.setEnable("true");
        user.setRoles(rolesToBind);
        user.setProduct_code(product_code);
        user.setCreate_time(now);
        user.setUpdate_time(now);
        permissionMapper.insertSelective(user);


        // ========== 12. 创建用户account ==========
        User user1 = new User();
        user1.setUserName(defaultUser);
        user1 = accountService.findByUserName(user1).get(0);

        user1.setUserName(user_account);
        user1.setPassword(encryptedPwd);
        user1.setProduct_code(product_code);
        user1.setEmail(email);
        user1.setEnable("true");
        accountService.insert(user1);

        // ========== 13. 创建用户组维度绑定 ==========
        PermissionUserGroupDimensionValueInfo userGroupDimensionValueInfo = new PermissionUserGroupDimensionValueInfo();

        userGroupDimensionValueInfo.setGroup_code(groupCode);
        userGroupDimensionValueInfo.setDim_code(Const.PERMISSION_DIM_GROUP_CODE);
        userGroupDimensionValueInfo.setDim_value_code(groupCode);
        userGroupDimensionValueInfo.setProduct_code(product_code);
        userGroupDimensionValueInfo.setOwner(user_account);
        userGroupDimensionValueInfo.setEnable("2");
        userGroupDimensionValueInfo.setIs_delete(Const.NOT_DELETE);
        userGroupDimensionValueInfo.setExt("{\"add\":\"true\",\"edit\":\"true\",\"approve\":\"true\",\"del\":\"true\"}");
        userGroupDimensionValueInfo.setUpdate_time(now);
        userGroupDimensionValueInfo.setCreate_time(now);
        permissionUserGroupDimensionValueMapper.insertSelective(userGroupDimensionValueInfo);

        userGroupDimensionValueInfo.setId(null);
        userGroupDimensionValueInfo.setGroup_code(groupCode);
        userGroupDimensionValueInfo.setDim_code(Const.PERMISSION_DIM_PRODUCT_CODE);
        userGroupDimensionValueInfo.setDim_value_code(product_code);
        userGroupDimensionValueInfo.setProduct_code(product_code);
        userGroupDimensionValueInfo.setOwner(user_account);
        userGroupDimensionValueInfo.setEnable("2");
        userGroupDimensionValueInfo.setIs_delete(Const.NOT_DELETE);
        userGroupDimensionValueInfo.setExt("{\"add\":\"true\",\"edit\":\"true\",\"approve\":\"true\",\"del\":\"true\"}");
        userGroupDimensionValueInfo.setUpdate_time(now);
        userGroupDimensionValueInfo.setCreate_time(now);

        permissionUserGroupDimensionValueMapper.insertSelective(userGroupDimensionValueInfo);

        //创建审批事件
        Example example1 = ExampleBuilder.forEntity(ApprovalEventInfo.class)
                .andEqualTo("product_code", defaultProductCode)
                .build();
        List<ApprovalEventInfo> approvalEventInfos = approvalEventMapper.selectByExample(example1);
        for (ApprovalEventInfo approvalEventInfo : approvalEventInfos) {
            approvalEventInfo.setId(null);
            approvalEventInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
            approvalEventInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
            approvalEventInfo.setProduct_code(productTagInfo.getProduct_code());
            approvalEventMapper.insertSelective(approvalEventInfo);
        }

        //生成审批流程信息
        BpmDefinitionInfo bpmDefinitionInfo = new BpmDefinitionInfo();
        bpmDefinitionInfo.setProduct_code(ConfigUtil.getProductCode());
        bpmDefinitionInfo.setIs_delete(Const.NOT_DELETE);
        bpmDefinitionInfo.setDeploy_status(Const.BPM_DEPLAY_RUNNING_STATUS);
        List<BpmDefinitionInfo> bpmDefinitionInfos = bpmDefinitionMapper.select(bpmDefinitionInfo);

        List<String> oldBpmDefinitionId = new ArrayList<>();
        for(BpmDefinitionInfo bpmDefinitionInfo1: bpmDefinitionInfos){
            String newId = SnowflakeIdWorker.getInstance().nextIdStr();
            idMap.put(bpmDefinitionInfo1.getId(), SnowflakeIdWorker.getInstance().nextIdStr());
            oldBpmDefinitionId.add(bpmDefinitionInfo1.getId());
            bpmDefinitionInfo1.setId(newId);
            bpmDefinitionInfo1.setProduct_code(productTagInfo.getProduct_code());
            bpmDefinitionInfo1.setCreate_time(new Timestamp(System.currentTimeMillis()));
            bpmDefinitionInfo1.setUpdate_time(new Timestamp(System.currentTimeMillis()));
            bpmDefinitionMapper.insertSelective(bpmDefinitionInfo1);
        }

        //生成审批节点信息
        Example exampleBpmNodeConfig=new Example(BpmNodeConfigInfo.class);

        Example.Criteria criteriaBpmNodeConfig=exampleBpmNodeConfig.createCriteria();
        criteriaBpmNodeConfig.andIn("definition_id", oldBpmDefinitionId);

        List<BpmNodeConfigInfo> bpmNodeConfigInfos = bpmNodeConfigMapper.selectByExample(exampleBpmNodeConfig);
        for(BpmNodeConfigInfo bpmNodeConfigInfo1: bpmNodeConfigInfos){
            bpmNodeConfigInfo1.setAuditor_id(user_account);
            bpmNodeConfigInfo1.setSkip_account("");
            bpmNodeConfigInfo1.setDefinition_id(idMap.get(bpmNodeConfigInfo1.getDefinition_id()));
            bpmNodeConfigInfo1.setId(SnowflakeIdWorker.getInstance().nextIdStr());
            bpmNodeConfigMapper.insertSelective(bpmNodeConfigInfo1);
        }

        // ========== 14. 账号,产品,密码发送邮箱 ==========
        jemailService.sendEmail(new String[]{email}, "微智客账号", "产品:" + product_code + " 账号:" + user_account + " 密码:" + password);
        return "";
    }

    /**
     * 构造维度值对象
     */
    private PermissionDimensionValueInfo newDimensionValue(String dimCode, String productCode,
                                                           String dimValueCode, String parentCode,
                                                           String dimValueName, String owner, Timestamp now) {
        PermissionDimensionValueInfo v = new PermissionDimensionValueInfo();
        v.setIs_delete(Const.NOT_DELETE);
        v.setDim_code(dimCode);
        v.setProduct_code(productCode);
        v.setDim_value_code(dimValueCode);
        v.setDim_value_name(dimValueName);
        v.setParent_dim_value_code(parentCode);
        v.setOwner(owner);
        v.setCreate_time(now);
        v.setUpdate_time(now);
        return v;
    }
}
