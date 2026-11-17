package com.zyc.zdh.service.impl;

import com.google.common.collect.Lists;
import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.WechatMenuMapper;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.entity.WechatMenuInfo;
import com.zyc.zdh.entity.UserAndGroupPermissionDimensionValueInfo;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.pushx.PushxWechatMenuService;
import com.zyc.zdh.pushx.entity.WechatMenuResponse;
import com.zyc.zdh.service.WechatMenuService;
import com.zyc.zdh.service.ZdhPermissionService;
import com.zyc.zdh.util.Const;
import com.zyc.zdh.util.JsonUtil;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.session.RowBounds;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 微信菜单信息表业务服务实现
 */
@Service
public class WechatMenuServiceImpl implements WechatMenuService {

    /** 数据权限过滤:无权限时用于占位过滤的值(不存在的维度值,保证查询结果为空) */
    private static final String PERM_FILTER_NONE = "-1";

    @Autowired
    private WechatMenuMapper wechatMenuMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;
    @Autowired
    private PushxWechatMenuService pushxWechatMenuService;

    @Override
    public List<WechatMenuInfo> list(UserContext ctx, String context, String product_code) throws Exception {
        Example example=new Example(WechatMenuInfo.class);
        Example.Criteria criteria=example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        dynamicPermissionByProduct(ctx, criteria);

        if(!StringUtils.isEmpty(product_code)){
            criteria.andEqualTo("product_code", product_code);
        }

        Example.Criteria criteria2=example.createCriteria();
        if(!StringUtils.isEmpty(context)){
            criteria2.orLike("name", getLikeCondition(context));
            criteria2.orLike("config", getLikeCondition(context));
            example.and(criteria2);
        }
        example.setOrderByClause("id desc");
        List<WechatMenuInfo> wechatMenuInfos = wechatMenuMapper.selectByExample(example);
        zdhPermissionService.dynamicAuth(ctx, wechatMenuInfos);

        return wechatMenuInfos;
    }

    @Override
    public PageResult<List<WechatMenuInfo>> listByPage(UserContext ctx, String context, String product_code,
                                                       int limit, int offset) throws Exception {
        Example example=new Example(WechatMenuInfo.class);
        Example.Criteria criteria=example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);

        dynamicPermissionByProduct(ctx, criteria);

        if(!StringUtils.isEmpty(product_code)){
            criteria.andEqualTo("product_code", product_code);
        }

        Example.Criteria criteria2=example.createCriteria();
        if(!StringUtils.isEmpty(context)){
            criteria2.orLike("name", getLikeCondition(context));
            criteria2.orLike("config", getLikeCondition(context));
            example.and(criteria2);
        }
        example.setOrderByClause("id desc");
        RowBounds rowBounds=new RowBounds(offset,limit);
        int total = wechatMenuMapper.selectCountByExample(example);

        List<WechatMenuInfo> wechatMenuInfos = wechatMenuMapper.selectByExampleAndRowBounds(example, rowBounds);
        zdhPermissionService.dynamicAuth(ctx, wechatMenuInfos);

        PageResult<List<WechatMenuInfo>> pageResult=new PageResult<>();
        pageResult.setTotal(total);
        pageResult.setRows(wechatMenuInfos);

        return pageResult;
    }

    @Override
    public WechatMenuInfo detail(UserContext ctx, String id) throws Exception {
        WechatMenuInfo wechatMenuInfo = wechatMenuMapper.selectByPrimaryKey(id);
        checkAttrPermissionByProduct(ctx, wechatMenuInfo.getProduct_code(), Const.ATTR_ACTIONS_SELECT);
        return wechatMenuInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public WechatMenuInfo update(UserContext ctx, WechatMenuInfo wechatMenuInfo) throws Exception {
        String id = wechatMenuInfo.getId();

        WechatMenuInfo oldWechatMenuInfo = wechatMenuMapper.selectByPrimaryKey(id);

        checkAttrPermissionByProduct(ctx, oldWechatMenuInfo.getProduct_code(), Const.ATTR_ACTIONS_EDIT);

        oldWechatMenuInfo.setMenu_name(wechatMenuInfo.getMenu_name());
        //oldWechatMenuInfo.setMenu_type(wechatMenuInfo.getMenu_type());
        oldWechatMenuInfo.setTag_id(wechatMenuInfo.getTag_id());
        oldWechatMenuInfo.setClient_platform_type(wechatMenuInfo.getClient_platform_type());

        oldWechatMenuInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        oldWechatMenuInfo.setStatus(Const.WECHAT_MENU_STAUTS_INIT);
        wechatMenuMapper.updateByPrimaryKeySelective(oldWechatMenuInfo);

        return oldWechatMenuInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public ReturnInfo<WechatMenuInfo> add(UserContext ctx, WechatMenuInfo wechatMenuInfo) throws Exception {
        checkAttrPermissionByProduct(ctx, wechatMenuInfo.getProduct_code(), Const.ATTR_ACTIONS_ADD);

        WechatMenuInfo wechatMenuInfo1 = new WechatMenuInfo();
        wechatMenuInfo1.setProduct_code(wechatMenuInfo.getProduct_code());
        wechatMenuInfo1.setIs_delete(Const.NOT_DELETE);
        wechatMenuInfo1.setWechat_app(wechatMenuInfo.getWechat_app());
        wechatMenuInfo1.setMenu_name(wechatMenuInfo.getMenu_name());
        wechatMenuInfo1.setMenu_type(wechatMenuInfo.getMenu_type());

        int i = wechatMenuMapper.selectCount(wechatMenuInfo1);

        if(i>0){
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "新增失败，产品和公众号已存在菜单", null);
        }

        wechatMenuInfo.setId(SnowflakeIdWorker.getInstance().nextId()+"");
        wechatMenuInfo.setOwner(ctx.getOwner());
        wechatMenuInfo.setIs_delete(Const.NOT_DELETE);
        wechatMenuInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
        wechatMenuInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));

        WechatMenuInfo.ButtionTree buttonTree = new WechatMenuInfo.ButtionTree();

        buttonTree.setId(SnowflakeIdWorker.getInstance().nextId()+"");
        buttonTree.setText(wechatMenuInfo.getWechat_app());
        buttonTree.setLevel("1");

        String config = JsonUtil.formatJsonString(Lists.newArrayList(buttonTree));
        wechatMenuInfo.setConfig(config);

        wechatMenuMapper.insertSelective(wechatMenuInfo);
        return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "新增成功", wechatMenuInfo);
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public ReturnInfo delete(UserContext ctx, String[] ids) throws Exception {
        if(ids.length > 1){
            throw new Exception("一次只能删除一个菜单");
        }
        zdhPermissionService.checkAttrPermissionByIds(ctx, wechatMenuMapper, wechatMenuMapper.getTable(), ids, Const.ATTR_ACTIONS_DEL);
        WechatMenuInfo wechatMenuInfo = wechatMenuMapper.selectByPrimaryKey(ids[0]);
        WechatMenuResponse wechatMenuResponse = pushxWechatMenuService.deleteMenu(wechatMenuInfo);
        if(wechatMenuResponse !=null && wechatMenuResponse.isSuccess()){
            wechatMenuMapper.deleteLogicByIds(wechatMenuMapper.getTable(),ids, new Timestamp(System.currentTimeMillis()));
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
        }
        return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", null);
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public WechatMenuInfo addNode(UserContext ctx, WechatMenuInfo.ButtionTree buttionTree) throws Exception {
        String id = buttionTree.getId();

        WechatMenuInfo oldWechatMenuInfo = wechatMenuMapper.selectByPrimaryKey(id);

        checkAttrPermissionByProduct(ctx, oldWechatMenuInfo.getProduct_code(), Const.ATTR_ACTIONS_EDIT);

        buttionTree.setId(SnowflakeIdWorker.getInstance().nextId()+"");
        List<WechatMenuInfo.ButtionTree> menuList = oldWechatMenuInfo.getMenu_list();
        menuList.add(buttionTree);

        oldWechatMenuInfo.setConfig(JsonUtil.formatJsonString(menuList));
        oldWechatMenuInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        oldWechatMenuInfo.setStatus(Const.WECHAT_MENU_STAUTS_INIT);
        wechatMenuMapper.updateByPrimaryKeySelective(oldWechatMenuInfo);

        return oldWechatMenuInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public WechatMenuInfo updateNode(UserContext ctx, WechatMenuInfo.ButtionTree buttionTree, String node_id) throws Exception {
        String id = buttionTree.getId();

        WechatMenuInfo oldWechatMenuInfo = wechatMenuMapper.selectByPrimaryKey(id);

        checkAttrPermissionByProduct(ctx, oldWechatMenuInfo.getProduct_code(), Const.ATTR_ACTIONS_EDIT);

        List<WechatMenuInfo.ButtionTree> menuList = oldWechatMenuInfo.getMenu_list();

        for (WechatMenuInfo.ButtionTree menu : menuList) {
            if(menu.getId().equals(node_id)){
                menu.setText(buttionTree.getName());
                menu.setLevel(buttionTree.getLevel());
                menu.setParent(buttionTree.getParent());
                menu.setIcon(buttionTree.getIcon());
                menu.setOrder(buttionTree.getOrder());

                menu.setName(buttionTree.getName());
                menu.setType(buttionTree.getType());
                menu.setKey(buttionTree.getKey());
                menu.setUrl(buttionTree.getUrl());
                menu.setMedia_id(buttionTree.getMedia_id());
                menu.setAppid(buttionTree.getAppid());
                menu.setArticle_id(buttionTree.getArticle_id());
                menu.setPagepath(buttionTree.getPagepath());

                menu.setName(buttionTree.getName());
            }
        }

        oldWechatMenuInfo.setConfig(JsonUtil.formatJsonString(menuList));
        oldWechatMenuInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        oldWechatMenuInfo.setStatus(Const.WECHAT_MENU_STAUTS_INIT);
        wechatMenuMapper.updateByPrimaryKeySelective(oldWechatMenuInfo);

        return oldWechatMenuInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public WechatMenuInfo delNode(UserContext ctx, String id, String node_id) throws Exception {

        WechatMenuInfo oldWechatMenuInfo = wechatMenuMapper.selectByPrimaryKey(id);

        checkAttrPermissionByProduct(ctx, oldWechatMenuInfo.getProduct_code(), Const.ATTR_ACTIONS_EDIT);

        List<WechatMenuInfo.ButtionTree> menuList = oldWechatMenuInfo.getMenu_list();

        List<WechatMenuInfo.ButtionTree> newMenuList = new ArrayList<>();

        for (WechatMenuInfo.ButtionTree menu : menuList) {
            if(menu.getId().equals(node_id) || menu.getParent().equals(node_id)){
                continue;
            }
            newMenuList.add(menu);
        }

        oldWechatMenuInfo.setConfig(JsonUtil.formatJsonString(newMenuList));
        oldWechatMenuInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        oldWechatMenuInfo.setStatus(Const.WECHAT_MENU_STAUTS_INIT);
        wechatMenuMapper.updateByPrimaryKeySelective(oldWechatMenuInfo);

        return oldWechatMenuInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public ReturnInfo upload(UserContext ctx, String id) throws Exception {
        WechatMenuInfo wechatMenuInfo = wechatMenuMapper.selectByPrimaryKey(id);
        checkAttrPermissionByProduct(ctx, wechatMenuInfo.getProduct_code(), Const.ATTR_ACTIONS_EDIT);

        //调用pushx生成菜单
        WechatMenuResponse response = pushxWechatMenuService.createMenu(wechatMenuInfo);
        wechatMenuInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        if(response == null){
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "调用pushx异常", null);
        }

        if(response != null && response.isSuccess()){
            wechatMenuInfo.setStatus(Const.WECHAT_MENU_STAUTS_ENABLE);
        }else{
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "同步失败", response.getMsg());
        }
        //成功更新状态
        wechatMenuMapper.updateByPrimaryKeySelective(wechatMenuInfo);

        return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "", null);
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
}
