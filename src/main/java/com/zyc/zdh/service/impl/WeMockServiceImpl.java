package com.zyc.zdh.service.impl;

import com.zyc.notscan.BaseMapper;
import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.WeMockDataMapper;
import com.zyc.zdh.dao.primary.WeMockTreeMapper;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.entity.WeMockDataInfo;
import com.zyc.zdh.entity.WeMockTreeInfo;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.service.WeMockService;
import com.zyc.zdh.service.ZdhPermissionService;
import com.zyc.zdh.util.ConfigUtil;
import com.zyc.zdh.util.Const;
import com.zyc.zdh.util.HttpUtil;
import com.zyc.zdh.util.JsonUtil;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.session.RowBounds;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tk.mybatis.mapper.entity.Example;

import java.sql.Timestamp;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * mock数据业务服务实现
 */
@Service
public class WeMockServiceImpl implements WeMockService {

    @Autowired
    private WeMockTreeMapper weMockTreeMapper;

    @Autowired
    private WeMockDataMapper weMockDataMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;

    @Override
    public List<WeMockTreeInfo> selectTreeNodes(UserContext ctx, String product_code) throws Exception {
        if(StringUtils.isEmpty(product_code)){
            throw new Exception("参数产品代码必填");
        }
        checkPermissionByProduct(ctx, product_code);

        Example example=new Example(WeMockTreeInfo.class);

        Example.Criteria criteria=example.createCriteria();

        criteria.andEqualTo("product_code", product_code);
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);

        List<WeMockTreeInfo> weMockTreeInfos=weMockTreeMapper.selectByExample(example);
        weMockTreeInfos.sort(Comparator.comparing(WeMockTreeInfo::getOrderN));
        return weMockTreeInfos;
    }

    @Override
    public ReturnInfo<Object> addRootNode(UserContext ctx, WeMockTreeInfo wmti) throws Exception {
        //{ "id" : "ajson1", "parent" : "#", "text" : "Simple root node" },
        if (org.apache.commons.lang3.StringUtils.isEmpty(wmti.getProduct_code())) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "产品代码不可为空", null);
        }

        checkPermissionByProduct(ctx, wmti.getProduct_code());

        //校验是否当前产品下已经存在根
        WeMockTreeInfo resourceTreeInfo=new WeMockTreeInfo();
        resourceTreeInfo.setProduct_code(wmti.getProduct_code());
        resourceTreeInfo.setParent("#");
        resourceTreeInfo = weMockTreeMapper.selectOne(resourceTreeInfo);
        if(resourceTreeInfo != null){
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "当前产品下已存在根", null);
        }

        String id = SnowflakeIdWorker.getInstance().nextId() + "";
        wmti.setId(id);
        wmti.setCreate_time(new Timestamp(System.currentTimeMillis()));
        wmti.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        wmti.setIs_delete(Const.NOT_DELETE);
        wmti.setOwner(ctx.getOwner());
        wmti.setResource_desc("");
        if(StringUtils.isEmpty(wmti.getNotice_title())){
            wmti.setNotice_title("");
        }
        if(StringUtils.isEmpty(wmti.getEvent_code())){
            wmti.setEvent_code("");
        }
        if(StringUtils.isEmpty(wmti.getIcon())){
            wmti.setIcon("fa fa-folder");
        }

        weMockTreeMapper.insertSelective(wmti);
        return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), RETURN_CODE.SUCCESS.getDesc(), null);
    }

    @Override
    public WeMockTreeInfo selectNodeById(UserContext ctx, String id) throws Exception {
        //{ "id" : "ajson1", "parent" : "#", "text" : "Simple root node" },
        WeMockTreeInfo weMockTreeInfo=weMockTreeMapper.selectByPrimaryKey(id);
        checkPermissionByProduct(ctx, weMockTreeInfo.getProduct_code());

        return weMockTreeInfo;
    }

    @Override
    public ReturnInfo<WeMockTreeInfo> updateNode(UserContext ctx, WeMockTreeInfo wmti) throws Exception {
        //校验product_code
        if (org.apache.commons.lang3.StringUtils.isEmpty(wmti.getProduct_code())) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "产品代码不可为空", null);
        }
        if (org.apache.commons.lang3.StringUtils.isEmpty(wmti.getParent())) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "父节点不可为空", null);
        }
        if (org.apache.commons.lang3.StringUtils.isEmpty(wmti.getId())) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "主键不可为空", null);
        }

        checkPermissionByProduct(ctx, wmti.getProduct_code());

        wmti.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        wmti.setIs_delete(Const.NOT_DELETE);
        wmti.setOwner(ctx.getOwner());

        if(StringUtils.isEmpty(wmti.getNotice_title())){
            wmti.setNotice_title("");
        }
        if(StringUtils.isEmpty(wmti.getEvent_code())){
            wmti.setEvent_code("");
        }
        if(StringUtils.isEmpty(wmti.getIcon())){
            wmti.setIcon("fa fa-folder");
        }
        if(StringUtils.isEmpty(wmti.getUrl())){
            wmti.setUrl("");
        }
        weMockTreeMapper.updateByPrimaryKeySelective(wmti);
        return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", wmti);
    }

    @Override
    public ReturnInfo<WeMockTreeInfo> addNode(UserContext ctx, WeMockTreeInfo wmti) throws Exception {
        //校验product_code
        if (org.apache.commons.lang3.StringUtils.isEmpty(wmti.getProduct_code())) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "产品代码不可为空", null);
        }
        if (org.apache.commons.lang3.StringUtils.isEmpty(wmti.getParent())) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "父节点不可为空", null);
        }

        checkPermissionByProduct(ctx, wmti.getProduct_code());

        String id = SnowflakeIdWorker.getInstance().nextId() + "";
        wmti.setId(id);
        wmti.setCreate_time(new Timestamp(System.currentTimeMillis()));
        wmti.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        wmti.setIs_delete(Const.NOT_DELETE);
        wmti.setOwner(ctx.getOwner());

        if(StringUtils.isEmpty(wmti.getNotice_title())){
            wmti.setNotice_title("");
        }
        if(StringUtils.isEmpty(wmti.getEvent_code())){
            wmti.setEvent_code("");
        }
        if(StringUtils.isEmpty(wmti.getIcon())){
            wmti.setIcon("fa fa-folder");
        }
        if(StringUtils.isEmpty(wmti.getUrl())){
            wmti.setUrl("");
        }
        weMockTreeMapper.insertSelective(wmti);
        return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "新增成功", wmti);
    }

    @Override
    public void deleteNode(UserContext ctx, String id) throws Exception {
        //校验是否根节点
        WeMockTreeInfo wmti = weMockTreeMapper.selectByPrimaryKey(id);
        if(wmti.getLevel().equalsIgnoreCase("1")){
            throw new Exception("根节点不可删除");
        }
        checkPermissionByProduct(ctx, wmti.getProduct_code());
        weMockTreeMapper.deleteLogicByIds("we_mock_tree_info", new String[]{id}, new Timestamp(System.currentTimeMillis()));
    }

    @Override
    public void updateParent(UserContext ctx, String id, String parent_id, String level) throws Exception {
        WeMockTreeInfo wmti = weMockTreeMapper.selectByPrimaryKey(id);
        checkPermissionByProduct(ctx, wmti.getProduct_code());
        weMockTreeMapper.updateParentById(id, parent_id, level);
        //递归修改层级
        update_level(id, Integer.parseInt(level));
    }

    private void update_level(String id, int level){
        Example example=new Example(WeMockTreeInfo.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("parent", id);
        List<WeMockTreeInfo> resourceTreeInfos = weMockTreeMapper.selectByExample(example);
        if(resourceTreeInfos!=null && resourceTreeInfos.size()>0){
            for (WeMockTreeInfo rti:resourceTreeInfos){
                int next_level = level+1;
                weMockTreeMapper.updateParentById(rti.getId(), id, String.valueOf(next_level));
                update_level(rti.getId(), next_level);
            }
        }
    }

    @Override
    public PageResult<List<WeMockDataInfo>> selectDataByParams(UserContext ctx, String mock_tree_id, int limit, int offset, String wemock_context) throws Exception {
        if(StringUtils.isEmpty(mock_tree_id)){
            throw new Exception("主键必填");
        }

        Example example=new Example(WeMockDataInfo.class);

        Example.Criteria criteria=example.createCriteria();

        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        if(!StringUtils.isEmpty(wemock_context)){
            criteria.andLike("wemock_context", getLikeCondition(wemock_context));
        }

        //判断是否根节点
        WeMockTreeInfo weMockTreeInfo=weMockTreeMapper.selectByPrimaryKey(mock_tree_id);
        String product_code = weMockTreeInfo.getProduct_code();

        checkPermissionByProduct(ctx, product_code);

        //获取这个产品下所有的信息
        if(weMockTreeInfo.getLevel().equalsIgnoreCase("1")){
            criteria.andEqualTo("product_code", product_code);
        }else{
            criteria.andEqualTo("mock_tree_id", mock_tree_id);
        }

        RowBounds rowBounds=new RowBounds(offset,limit);
        int total = weMockDataMapper.selectCountByExample(example);

        List<WeMockDataInfo> weMockDataInfos=weMockDataMapper.selectByExampleAndRowBounds(example, rowBounds);
        zdhPermissionService.dynamicAuth(ctx, weMockDataInfos);

        PageResult<List<WeMockDataInfo>> pageResult=new PageResult<>();
        pageResult.setTotal(total);
        pageResult.setRows(weMockDataInfos);
        return pageResult;
    }

    @Override
    public WeMockDataInfo selectDataById(UserContext ctx, String id) throws Exception {
        if(StringUtils.isEmpty(id)){
            throw new Exception("主键必填");
        }
        WeMockDataInfo weMockDataInfo=weMockDataMapper.selectByPrimaryKey(id);
        checkPermissionByProduct(ctx, weMockDataInfo.getProduct_code());

        String http = ConfigUtil.getValue(ConfigUtil.ZDH_WEMOCK_SHORT_HOST, "http://127.0.0.1:9001");
        if(http.endsWith("/")){
            http = http.substring(0, http.length()-1);
        }
        weMockDataInfo.setHttp_url(http+weMockDataInfo.getUrl());
        return weMockDataInfo;
    }

    @Override
    public WeMockDataInfo addData(UserContext ctx, WeMockDataInfo weMockDataInfo) throws Exception {
        if(StringUtils.isEmpty(weMockDataInfo.getProduct_code())){
            throw new Exception("产品必填");
        }
        if(StringUtils.isEmpty(weMockDataInfo.getMock_tree_id())){
            throw new Exception("mock树节点必填");
        }
        checkPermissionByProduct(ctx, weMockDataInfo.getProduct_code());

        weMockDataInfo.setId(SnowflakeIdWorker.getInstance().nextId()+"");
        weMockDataInfo.setOwner(ctx.getOwner());
        weMockDataInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
        weMockDataInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        weMockDataInfo.setIs_delete(Const.NOT_DELETE);
        weMockDataMapper.insertSelective(weMockDataInfo);
        return weMockDataInfo;
    }

    @Override
    public WeMockDataInfo updateData(UserContext ctx, WeMockDataInfo weMockDataInfo) throws Exception {
        if(StringUtils.isEmpty(weMockDataInfo.getId())){
            throw new Exception("主键必填");
        }
        if(StringUtils.isEmpty(weMockDataInfo.getProduct_code())){
            throw new Exception("产品必填");
        }
        if(StringUtils.isEmpty(weMockDataInfo.getMock_tree_id())){
            throw new Exception("mock树节点必填");
        }
        checkPermissionByProduct(ctx, weMockDataInfo.getProduct_code());

        weMockDataInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        weMockDataInfo.setOwner(ctx.getOwner());
        weMockDataInfo.setIs_delete(Const.NOT_DELETE);

        weMockDataMapper.updateByPrimaryKeySelective(weMockDataInfo);
        return weMockDataInfo;
    }

    @Override
    public void deleteData(UserContext ctx, String[] ids) throws Exception {
        if(ids==null || ids.length==0){
            throw new Exception("请选择删除的数据");
        }
        checkPermissionByProductAndDimGroup(ctx, weMockDataMapper, weMockDataMapper.getTable(), ids);

        weMockDataMapper.deleteLogicByIds("we_mock_data_info", ids, new Timestamp(System.currentTimeMillis()));
    }

    @Override
    public Map<String, Object> shortUrlGenerator(String param, String content, String use_cache) throws Exception {
        Map<String, Object> map = JsonUtil.createEmptyMap();

        // 判断参数类型：如果param是URL链接，则使用url参数，否则使用content参数
        if (isValidUrl(param)) {
            map.put("url", param);
        } else {
            // 如果param不是URL，检查content参数
            if (StringUtils.isNotEmpty(content)) {
                map.put("content", content);
            } else {
                throw new Exception("请输入URL链接或文本内容");
            }
        }

        map.put("use_cache", use_cache);
        String host = ConfigUtil.getValue(ConfigUtil.ZDH_WEMOCK_SHORT_HOST, "http://127.0.0.1:9001");
        String path = ConfigUtil.getValue(ConfigUtil.ZDH_WEMOCK_SHORT_GENERATOR, "/api/short/generator");
        String ret = HttpUtil.builder().retryCount(0).postJSON(host+path, JsonUtil.formatJsonString(map));
        return JsonUtil.toJavaMap(ret);
    }

    /**
     * 验证字符串是否为有效的URL
     * @param url 待验证的字符串
     * @return 是否为有效的URL
     */
    private boolean isValidUrl(String url) {
        if (StringUtils.isEmpty(url)) {
            return false;
        }

        // 简单的URL验证逻辑
        String urlPattern = "^(https?|ftp)://[^\\s/$.?#].[^\\s]*$";
        return url.matches(urlPattern);
    }

    /**
     * 通过指定产品校验是否有对应权限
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
     * 通过主键查询信息,并验证是否有产品和用户组权限
     * 当前数据中不包含产品,用户组字段时,不校验权限
     * @param ctx 用户上下文
     * @param baseMapper
     * @param table
     * @param ids
     * @throws Exception
     */
    private void checkPermissionByProductAndDimGroup(UserContext ctx, BaseMapper baseMapper, String table, String[] ids) throws Exception {
        Map<String, List<String>> dims = zdhPermissionService.dynamicPermissionByProductAndGroup(ctx);
        List<Map<String,Object>> list = baseMapper.selectListMapByIds(table, ids);
        if(list == null || list.size() == 0){
            throw new Exception("权限验证,未找到相关数据信息");
        }
        for(Map<String, Object> objectMap : list){
            if(objectMap.containsKey("product_code")){
                String product_code = objectMap.getOrDefault("product_code", "").toString();
                if(!dims.get("product_codes").contains(product_code)){
                    throw new Exception("无产品权限,产品code: "+product_code);
                }
            }
            if(objectMap.containsKey("dim_group")){
                String dim_group = objectMap.getOrDefault("dim_group", "").toString();
                if(!dims.get("dim_groups").contains(dim_group)){
                    throw new Exception("无归属组权限,归属组code: "+dim_group);
                }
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
