package com.zyc.zdh.service.impl;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.ProjectMapper;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.ProjectInfo;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.service.ProjectService;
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
import java.util.List;
import java.util.Map;

/**
 * 项目信息业务服务实现
 */
@Service
public class ProjectServiceImpl implements ProjectService {

    @Autowired
    private ProjectMapper projectMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;

    @Override
    public List<ProjectInfo> selectByParams(UserContext ctx, String context, String product_code, String dim_group) throws Exception {
        Example example = new Example(ProjectInfo.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        dynamicPermissionByProductAndGroup(ctx, criteria);

        if(!StringUtils.isEmpty(product_code)){
            criteria.andEqualTo("product_code", product_code);
        }
        if(!StringUtils.isEmpty(dim_group)){
            criteria.andEqualTo("dim_group", dim_group);
        }
        Example.Criteria criteria2 = example.createCriteria();
        if(!StringUtils.isEmpty(context)){
            criteria2.orLike("context", getLikeCondition(context));
            example.and(criteria2);
        }
        example.setOrderByClause("id desc");
        List<ProjectInfo> projectInfos = projectMapper.selectByExample(example);
        zdhPermissionService.dynamicAuth(ctx, projectInfos);

        return projectInfos;
    }

    @Override
    public PageResult<List<ProjectInfo>> selectByParamsByPage(UserContext ctx, String context, String product_code,
                                                              String dim_group, int limit, int offset) throws Exception {
        Example example = new Example(ProjectInfo.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);

        dynamicPermissionByProductAndGroup(ctx, criteria);

        if(!StringUtils.isEmpty(product_code)){
            criteria.andEqualTo("product_code", product_code);
        }
        if(!StringUtils.isEmpty(dim_group)){
            criteria.andEqualTo("dim_group", dim_group);
        }

        Example.Criteria criteria2 = example.createCriteria();
        if(!StringUtils.isEmpty(context)){
            criteria2.orLike("context", getLikeCondition(context));
            example.and(criteria2);
        }
        example.setOrderByClause("id desc");
        RowBounds rowBounds = new RowBounds(offset, limit);
        int total = projectMapper.selectCountByExample(example);

        List<ProjectInfo> projectInfos = projectMapper.selectByExampleAndRowBounds(example, rowBounds);
        zdhPermissionService.dynamicAuth(ctx, projectInfos);

        PageResult<List<ProjectInfo>> pageResult = new PageResult<>();
        pageResult.setTotal(total);
        pageResult.setRows(projectInfos);

        return pageResult;
    }

    @Override
    public ProjectInfo selectById(UserContext ctx, String id) throws Exception {
        ProjectInfo projectInfo = projectMapper.selectByPrimaryKey(id);
        checkPermissionByProductAndDimGroup(ctx, projectInfo.getProduct_code(), projectInfo.getDim_group());
        return projectInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public ProjectInfo updateProject(UserContext ctx, ProjectInfo projectInfo, String[] enum_value, String[] enum_value_context) throws Exception {
        ProjectInfo oldProjectInfo = projectMapper.selectByPrimaryKey(projectInfo.getId());

        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, projectInfo.getProduct_code(), projectInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, oldProjectInfo.getProduct_code(), oldProjectInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);

        List<Map<String, Object>> jsonArray = JsonUtil.createEmptyListMap();

        for(int i = 0; i < enum_value.length; i++){
            Map<String, Object> jsonObject = JsonUtil.createEmptyMap();
            jsonObject.put("enum_value", enum_value[i]);
            jsonObject.put("enum_value_context", enum_value_context[i]);
            jsonArray.add(jsonObject);
        }

        projectInfo.setProject_json(JsonUtil.formatJsonString(jsonArray));

        projectInfo.setCreate_time(oldProjectInfo.getCreate_time());
        projectInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        projectInfo.setIs_delete(Const.NOT_DELETE);
        projectMapper.updateByPrimaryKeySelective(projectInfo);

        return projectInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public ProjectInfo addProject(UserContext ctx, ProjectInfo projectInfo, String[] enum_value, String[] enum_value_context) throws Exception {
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, projectInfo.getProduct_code(), projectInfo.getDim_group(), Const.ATTR_ACTIONS_ADD);

        List<Map<String, Object>> jsonArray = JsonUtil.createEmptyListMap();

        for(int i = 0; i < enum_value.length; i++){
            Map<String, Object> jsonObject = JsonUtil.createEmptyMap();
            jsonObject.put("enum_value", enum_value[i]);
            jsonObject.put("enum_value_context", enum_value_context[i]);
            jsonArray.add(jsonObject);
        }

        projectInfo.setProject_json(JsonUtil.formatJsonString(jsonArray));

        projectInfo.setId(SnowflakeIdWorker.getInstance().nextId() + "");
        projectInfo.setOwner(ctx.getOwner());
        projectInfo.setIs_delete(Const.NOT_DELETE);
        projectInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
        projectInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        projectMapper.insertSelective(projectInfo);
        return projectInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public int deleteProjects(UserContext ctx, String[] ids) throws Exception {
        zdhPermissionService.checkAttrPermissionByIds(ctx, projectMapper, projectMapper.getTable(), ids, Const.ATTR_ACTIONS_DEL);
        projectMapper.deleteLogicByIds("project_info", ids, new Timestamp(System.currentTimeMillis()));
        return 1;
    }

    /**
     * 通过归属产品+归属组双重控制数据权限(查询条件过滤)
     * @param ctx 用户上下文
     * @param criteria 查询条件
     */
    private void dynamicPermissionByProductAndGroup(UserContext ctx, Example.Criteria criteria) throws Exception {
        Map<String, List<String>> dimMap = zdhPermissionService.dynamicPermissionByProductAndGroup(ctx);
        criteria.andIn("dim_group", dimMap.get("dim_groups"));
        criteria.andIn("product_code", dimMap.get("product_codes"));
    }

    /**
     * 通过指定产品和用户组校验是否有对应权限
     * @param ctx 用户上下文
     * @param product_code 产品code
     * @param dim_group 归属组code
     */
    private void checkPermissionByProductAndDimGroup(UserContext ctx, String product_code, String dim_group) throws Exception {
        if(StringUtils.isEmpty(product_code)){
            throw new Exception("产品code为空");
        }
        if(StringUtils.isEmpty(dim_group)){
            throw new Exception("维度-归属组为空");
        }
        Map<String, List<String>> dims = zdhPermissionService.dynamicPermissionByProductAndGroup(ctx);
        if(!dims.get("product_codes").contains(product_code)){
            throw new Exception("无产品权限,产品code: " + product_code);
        }
        if(!dims.get("dim_groups").contains(dim_group)){
            throw new Exception("无归属组权限,归属组code: " + dim_group);
        }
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
