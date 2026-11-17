package com.zyc.zdh.service.impl;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.DataSourcesMapper;
import com.zyc.zdh.entity.DataSourcesInfo;
import com.zyc.zdh.service.ZdhDataSourcesService;
import com.zyc.zdh.service.ZdhPermissionService;
import com.zyc.zdh.util.Const;
import com.zyc.zdh.util.DBUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.util.List;
import java.util.Map;

/**
 * 数据源业务服务实现
 */
@Service
public class ZdhDataSourcesServiceImpl implements ZdhDataSourcesService {

    @Autowired
    private DataSourcesMapper dataSourcesMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;

    @Override
    public List<DataSourcesInfo> list(UserContext ctx, String product_code, String dim_group) throws Exception {
        String[] tag_group_code = "".split(",");
        Map<String,List<String>> dimMap = zdhPermissionService.dynamicPermissionByProductAndGroup(ctx);
        DataSourcesInfo dataSourcesInfo = new DataSourcesInfo();
        dataSourcesInfo.setOwner(ctx.getOwner());
        dataSourcesInfo.setIs_delete(Const.NOT_DELETE);
        List<DataSourcesInfo> list = dataSourcesMapper.selectByParams(ctx.getOwner(), tag_group_code, product_code, dim_group, dimMap.get("product_codes"), dimMap.get("dim_groups"));
        if(list != null && list.size()>0){
            for (DataSourcesInfo dsi: list){
                dsi.setPassword("");
            }
        }
        return list;
    }

    @Override
    public List<DataSourcesInfo> list2(UserContext ctx, String data_source_context, String data_source_type,
                                       String url, String product_code, String dim_group) throws Exception {
        if(!StringUtils.isEmpty(data_source_context)){
            data_source_context = getLikeCondition(data_source_context);
        }
        if(!StringUtils.isEmpty(url)){
            url = getLikeCondition(url);
        }
        Map<String,List<String>> dimMap = zdhPermissionService.dynamicPermissionByProductAndGroup(ctx);
        List<DataSourcesInfo> list = dataSourcesMapper.selectByParams2(ctx.getOwner(), null, url, data_source_context, data_source_type, product_code, dim_group, dimMap.get("product_codes"), dimMap.get("dim_groups"));
        if(list != null && list.size()>0){
            for (DataSourcesInfo dsi: list){
                dsi.setPassword("");
            }
        }
        zdhPermissionService.dynamicAuth(ctx, list);

        return list;
    }

    @Override
    public DataSourcesInfo info(UserContext ctx, String id) throws Exception {
        DataSourcesInfo dataSourcesInfo = dataSourcesMapper.selectByPrimaryKey(id);
        if(dataSourcesInfo != null){
            dataSourcesInfo.setPassword("");
        }
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, dataSourcesInfo.getProduct_code(), dataSourcesInfo.getDim_group(), Const.ATTR_ACTIONS_SELECT);
        return dataSourcesInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public int deleteIds(UserContext ctx, String[] ids) throws Exception {
        zdhPermissionService.checkAttrPermissionByIds(ctx, dataSourcesMapper, dataSourcesMapper.getTable(), ids, Const.ATTR_ACTIONS_DEL);
        return dataSourcesMapper.deleteLogicByIds(dataSourcesMapper.getTable(), ids, new Timestamp(System.currentTimeMillis()));
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void add(UserContext ctx, DataSourcesInfo dataSourcesInfo, String check_password) throws Exception {
        dataSourcesInfo.setOwner(ctx.getOwner());
        dataSourcesInfo.setIs_delete(Const.NOT_DELETE);
        dataSourcesInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        if(StringUtils.isEmpty(check_password) || check_password.equalsIgnoreCase(Const.SWITCH_OFF)){
            dataSourcesInfo.setPassword(null);
        }

        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, dataSourcesInfo.getProduct_code(), dataSourcesInfo.getDim_group(), Const.ATTR_ACTIONS_ADD);
        dataSourcesMapper.insertSelective(dataSourcesInfo);
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void update(UserContext ctx, DataSourcesInfo dataSourcesInfo, String check_password) throws Exception {
        DataSourcesInfo oldDataSourcesInfo = dataSourcesMapper.selectByPrimaryKey(dataSourcesInfo.getId());

        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, dataSourcesInfo.getProduct_code(), dataSourcesInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, oldDataSourcesInfo.getProduct_code(), oldDataSourcesInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);

        if(StringUtils.isEmpty(check_password) || check_password.equalsIgnoreCase(Const.SWITCH_OFF)){
            dataSourcesInfo.setPassword(null);
        }
        dataSourcesInfo.setOwner(oldDataSourcesInfo.getOwner());
        dataSourcesInfo.setIs_delete(Const.NOT_DELETE);
        dataSourcesInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        dataSourcesMapper.updateByPrimaryKeySelective(dataSourcesInfo);
    }

    @Override
    public List<String> selectTypes() throws Exception {
        return dataSourcesMapper.selectDataSourcesType();
    }

    @Override
    public String testConnect(UserContext ctx, DataSourcesInfo dataSourcesInfo) throws Exception {
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, dataSourcesInfo.getProduct_code(), dataSourcesInfo.getDim_group(), Const.ATTR_ACTIONS_SELECT);
        if(!dataSourcesInfo.getData_source_type().equalsIgnoreCase("jdbc")){
            return "只支持JDBC类型连接测试";
        }
        if(StringUtils.isEmpty(dataSourcesInfo.getPassword())){
            DataSourcesInfo oldDataSourceInfo = dataSourcesMapper.selectByPrimaryKey(dataSourcesInfo.getId());
            if(!StringUtils.isEmpty(oldDataSourceInfo.getPassword())){
                dataSourcesInfo.setPassword(oldDataSourceInfo.getPassword());
            }
        }

        new DBUtil().R3(dataSourcesInfo.getDriver(), dataSourcesInfo.getUrl(), dataSourcesInfo.getUsername(), dataSourcesInfo.getPassword(),
                "");
        return null;
    }

    /**
     * 模糊查询条件, 返回 %condition% 格式
     */
    private String getLikeCondition(String condition) {
        if (StringUtils.isEmpty(condition)) {
            return condition;
        }
        return "%" + condition + "%";
    }
}
