package com.zyc.zdh.service.impl;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.ApplyMapper;
import com.zyc.zdh.dao.primary.DataSourcesMapper;
import com.zyc.zdh.dao.primary.EnumMapper;
import com.zyc.zdh.dao.primary.IssueDataMapper;
import com.zyc.zdh.dao.primary.PermissionDimensionValueMapper;
import com.zyc.zdh.dao.primary.PermissionMapper;
import com.zyc.zdh.entity.ApplyAlarmInfo;
import com.zyc.zdh.entity.ApplyInfo;
import com.zyc.zdh.entity.DataSourcesInfo;
import com.zyc.zdh.entity.EnumInfo;
import com.zyc.zdh.entity.IssueDataInfo;
import com.zyc.zdh.entity.PermissionDimensionValueInfo;
import com.zyc.zdh.entity.PermissionDimensionValueNodeInfo;
import com.zyc.zdh.entity.PermissionUserInfo;
import com.zyc.zdh.entity.column_data;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.job.EmailJob;
import com.zyc.zdh.service.ZdhDataWareService;
import com.zyc.zdh.service.ZdhPermissionService;
import com.zyc.zdh.util.Const;
import com.zyc.zdh.util.DBUtil;
import com.zyc.zdh.util.ExportUtil;
import com.zyc.zdh.util.JsonUtil;
import com.zyc.zdh.util.LogUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tk.mybatis.mapper.entity.Example;

import javax.servlet.http.HttpServletResponse;
import java.io.BufferedWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 新数据仓库业务服务实现
 */
@Service
public class ZdhDataWareServiceImpl implements ZdhDataWareService {

    @Autowired
    private IssueDataMapper issueDataMapper;
    @Autowired
    private EnumMapper enumMapper;
    @Autowired
    private DataSourcesMapper dataSourcesMapper;
    @Autowired
    private ApplyMapper applyMapper;
    @Autowired
    private PermissionMapper permissionMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;
    @Autowired
    private PermissionDimensionValueMapper permissionDimensionValueMapper;

    @Override
    public Map<String, Object> listDataWare(UserContext ctx, String product_code, String issue_context,
                                            String current_page, String label_params, Integer page_size) throws Exception {
        checkAttrPermissionByProduct(ctx, product_code, Const.ATTR_ACTIONS_SELECT);

        if(page_size==null || page_size==0){
            page_size = 10;
        }
        List<IssueDataInfo> list = new ArrayList<>();
        String[] labels = new String[]{};
        if(!StringUtils.isEmpty(label_params)){
            labels = label_params.split(",");
        }

        if(!StringUtils.isEmpty(issue_context)){
            issue_context = getLikeCondition(issue_context);
        }

        Map<String,List<String>> dimMap = zdhPermissionService.dynamicPermissionByProductAndGroup(ctx);

        list = issueDataMapper.selectByParams(issue_context, labels, product_code, dimMap.get("product_codes"));

        int end_index = Integer.parseInt(current_page)*page_size;
        if(list.size()< end_index){
            end_index = list.size();
        }

        int total_page = list.size()/page_size;
        if(list.size()%page_size != 0) {
            total_page=total_page+1;
        }

        Map<String, Object> jsonObject= JsonUtil.createEmptyMap();
        jsonObject.put("total_page",total_page);
        jsonObject.put("total_size", list.size());
        jsonObject.put("current_page", current_page);

        List<String> left_page = new ArrayList<>();
        List<String> right_page = new ArrayList<>();
        for(int i=Integer.parseInt(current_page)-3; i<Integer.parseInt(current_page);i++ ){
            if(i>=1){
                left_page.add(String.valueOf(i));
            }
        }
        //当前页后的2页展示
        for(int j=Integer.parseInt(current_page); j<Integer.parseInt(current_page)+3;j++ ){
            if(j<= total_page){
                right_page.add(String.valueOf(j));
            }
        }
        if(Integer.parseInt(current_page)+4<total_page){
            right_page.add("...");
            right_page.add(String.valueOf(total_page-1));
            right_page.add(String.valueOf(total_page));
        }else if(Integer.parseInt(current_page)+3==total_page){
            right_page.add(String.valueOf(total_page));
        }else if(Integer.parseInt(current_page)+3<total_page){
            right_page.add(String.valueOf(total_page-1));
            right_page.add(String.valueOf(total_page));
        }

        list =list.subList((Integer.parseInt(current_page)-1)*page_size, end_index);
        jsonObject.put("left_page", left_page);
        jsonObject.put("right_page", right_page);
        jsonObject.put("list", list);

        return jsonObject;
    }

    @Override
    public List<EnumInfo> listLabels() throws Exception {
        Example example=new Example(EnumInfo.class);
        Example.Criteria criteria = example.createCriteria();

        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        criteria.andLike("enum_type", "label_category");
        List<EnumInfo> enumInfos = enumMapper.selectByExample(example);

        return enumInfos;
    }

    @Override
    public ReturnInfo<Object> sample(UserContext ctx, String context, String id) throws Exception {
        IssueDataInfo idi = issueDataMapper.selectById(id);


        //验证权限,验证当前数据是否同一个组下的人申请
        String user_group = ctx.getUserGroup();

        String product_code = ctx.getProductCode();
        Example example=new Example(PermissionUserInfo.class);
        Example.Criteria criteria=example.createCriteria();
        criteria.andEqualTo("user_group", user_group);
        criteria.andEqualTo("product_code", product_code);
        List<PermissionUserInfo> permissionUserInfos=permissionMapper.selectByExample(example);
        List<String> owners = new ArrayList<>();
        for (PermissionUserInfo permissionUserInfo: permissionUserInfos){
            owners.add(permissionUserInfo.getUser_account());
        }

        Map<String,List<String>> dimMap = zdhPermissionService.dynamicPermissionByProductAndGroup(ctx);
        Example example2=new Example(ApplyInfo.class);
        Example.Criteria criteria2=example2.createCriteria();
        criteria2.andEqualTo("issue_id", idi.getId());
        criteria2.andEqualTo("status", Const.APPLY_STATUS_SUCCESS);
        criteria2.andEqualTo("product_code", product_code);
        criteria2.andIn("dim_group", dimMap.get("dim_groups"));
        int count = applyMapper.selectCountByExample(example2);
        if(count<=0 && !idi.getOwner().equalsIgnoreCase(ctx.getOwner())){
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(),"查询失败", "当前表无操作权限");
        }

        if(!idi.getData_source_type_input().equalsIgnoreCase("jdbc")){
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(),"查询失败", "只支持JDBC类型数据查询");
        }
        String sources_id = idi.getData_sources_choose_input();
        String table = idi.getData_sources_table_name_input();
        List<column_data> columns = idi.getColumn_data_list();
        DataSourcesInfo dataSourcesInfo = dataSourcesMapper.selectByPrimaryKey(sources_id);

        String sql = "select ";
        List<String> placeholds = new ArrayList<>();
        //生成预编译参数
        for(column_data column:columns){
            placeholds.add(column.getColumn_name());
        }

        if(!DBUtil.validTableName(table)){
            throw new Exception("表名不合法");
        }

        sql=sql+StringUtils.join(placeholds,",")+" from "+table+" limit 1000";
        try {
            List<Map<String,Object>> result = new DBUtil().R5(dataSourcesInfo.getDriver(), dataSourcesInfo.getUrl(), dataSourcesInfo.getUsername(), dataSourcesInfo.getPassword(),
                    sql);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(),"查询成功",result);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
        }

        return ReturnInfo.build(RETURN_CODE.FAIL.getCode(),"查询失败", null);
    }

    @Override
    public ReturnInfo<Object> export(UserContext ctx, String id, HttpServletResponse response) throws Exception {
        IssueDataInfo idi = issueDataMapper.selectById(id);
        //验证权限,验证当前数据是否同一个组下的人申请
        String user_group = ctx.getUserGroup();

        String product_code = ctx.getProductCode();
        Example example=new Example(PermissionUserInfo.class);
        Example.Criteria criteria=example.createCriteria();
        criteria.andEqualTo("user_group", user_group);
        criteria.andEqualTo("product_code", product_code);
        List<PermissionUserInfo> permissionUserInfos=permissionMapper.selectByExample(example);
        List<String> owners = new ArrayList<>();
        for (PermissionUserInfo permissionUserInfo: permissionUserInfos){
            owners.add(permissionUserInfo.getUser_account());
        }

        Map<String,List<String>> dimMap = zdhPermissionService.dynamicPermissionByProductAndGroup(ctx);

        Example example2=new Example(ApplyInfo.class);
        Example.Criteria criteria2=example2.createCriteria();
        criteria2.andEqualTo("issue_id", idi.getId());
        criteria2.andEqualTo("status", Const.APPLY_STATUS_SUCCESS);
        criteria2.andEqualTo("product_code", product_code);
        criteria2.andIn("dim_group", dimMap.get("dim_groups"));
        int count = applyMapper.selectCountByExample(example2);
        if(count<=0 && !idi.getOwner().equalsIgnoreCase(ctx.getOwner())){
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(),"导出失败", "当前表无操作权限");
        }

        if(!idi.getData_source_type_input().equalsIgnoreCase("jdbc")){
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(),"导出失败", "只支持JDBC类型数据查询");
        }
        String sources_id = idi.getData_sources_choose_input();
        String table = idi.getData_sources_table_name_input();
        List<column_data> columns = idi.getColumn_data_list();
        DataSourcesInfo dataSourcesInfo = dataSourcesMapper.selectByPrimaryKey(sources_id);

        String sql = "select ";
        List<String> placeholds = new ArrayList<>();
        for(column_data column:columns){
            placeholds.add(column.getColumn_name());
        }
        if(!DBUtil.validTableName(table)){
            throw new Exception("表名不合法");
        }
        sql=sql+StringUtils.join(placeholds,",")+" from "+table +" limit 1000000";
        BufferedWriter csvWtriter = null;
        try {
            List<Map<String,Object>> result = new DBUtil().R5(dataSourcesInfo.getDriver(), dataSourcesInfo.getUrl(), dataSourcesInfo.getUsername(), dataSourcesInfo.getPassword(),
                    sql);

            ExportUtil.responseSetProperties(idi.getIssue_context(),response);
            ExportUtil.doExport(result, StringUtils.join(placeholds,","), StringUtils.join(placeholds,","),response.getOutputStream());
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(),"查询失败", e);
        }
        return null;
    }

    @Override
    public List<ApplyAlarmInfo> apply(String issue_id) throws Exception {
        List<ApplyAlarmInfo> applyAlarmInfos = applyMapper.selectDimGroupByIssueId(issue_id);

        List<String> product_codes = applyAlarmInfos.stream().map(f -> f.getProduct_code()).collect(Collectors.toList());
        Example example=new Example(PermissionDimensionValueInfo.class);
        Example.Criteria criteria=example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        criteria.andIn("product_code", product_codes);
        criteria.andEqualTo("dim_code", "dim_group");

        Map<String, String> dimGroupMap = new HashMap<>();
        List<PermissionDimensionValueInfo> permissionDimensionValueInfos = permissionDimensionValueMapper.selectByExample(example);
        List<PermissionDimensionValueNodeInfo> permissionDimensionValueNodeInfos=new ArrayList<>();
        for (PermissionDimensionValueInfo permissionDimensionValueInfo: permissionDimensionValueInfos){
            permissionDimensionValueNodeInfos.add(PermissionDimensionValueNodeInfo.build(permissionDimensionValueInfo));
            dimGroupMap.put(permissionDimensionValueInfo.getProduct_code()+"_"+permissionDimensionValueInfo.getDim_value_code(), permissionDimensionValueInfo.getDim_value_name());
        }

        for(ApplyAlarmInfo applyAlarmInfo: applyAlarmInfos){
            String dim_group_value_name = dimGroupMap.getOrDefault(applyAlarmInfo.getProduct_code()+"_"+applyAlarmInfo.getDim_group(), applyAlarmInfo.getDim_group());
            applyAlarmInfo.setDim_group(dim_group_value_name);
        }

        return applyAlarmInfos;
    }

    @Override
    public List<ApplyAlarmInfo> noticeDownstreamEmail(String id, String subject, String context) throws Exception {
        List<ApplyAlarmInfo> applyAlarmInfos = applyMapper.selectByIssueId(id);

        //发送通知邮件

        List<String> to=new ArrayList<>();
        for (ApplyAlarmInfo aai:applyAlarmInfos){
            if(!StringUtils.isEmpty(aai.getEmail())){
                to.add(aai.getEmail());
            }
        }

        EmailJob.sendHtmlEmail(to.toArray(new String[]{}), subject, context);
        return applyAlarmInfos;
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

    /**
     * 通过指定产品校验是否有对应(增,删,改,查)权限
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
        Map<String, Map<String, String>> dim_product_attrs = zdhPermissionService.get_dim_value_attr_by_user_account(
                ctx.getProductCode(), ctx.getOwner(), ctx.getUserGroup(), Const.PERMISSION_DIM_PRODUCT_CODE);
        for (String action: actions){
            if(action.equalsIgnoreCase(Const.ATTR_ACTION_SELECT)){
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
