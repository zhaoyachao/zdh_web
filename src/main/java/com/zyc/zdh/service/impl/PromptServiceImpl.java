package com.zyc.zdh.service.impl;

import com.google.common.collect.Lists;
import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.PromptTagMapper;
import com.zyc.zdh.dao.primary.PromptTemplateMapper;
import com.zyc.zdh.dao.primary.PromptTemplateTagRelMapper;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.PromptTagInfo;
import com.zyc.zdh.entity.PromptTemplateInfo;
import com.zyc.zdh.entity.PromptTemplateTagRel;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.service.PromptService;
import com.zyc.zdh.service.ZdhPermissionService;
import com.zyc.zdh.util.Const;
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
import java.util.List;
import java.util.Map;

/**
 * Prompt提示词管理业务服务实现
 */
@Service
public class PromptServiceImpl implements PromptService {

    /**
     * 数据权限过滤:无权限时用于占位过滤的值(不存在的维度值,保证查询结果为空)
     */
    private static final String PERM_FILTER_NONE = "-1";

    /**
     * 提示词状态:1启用,0停用
     */
    private static final String STATUS_ENABLE = "1";

    @Autowired
    private PromptTemplateMapper promptTemplateMapper;

    @Autowired
    private PromptTagMapper promptTagMapper;

    @Autowired
    private PromptTemplateTagRelMapper promptTemplateTagRelMapper;

    @Autowired
    private ZdhPermissionService zdhPermissionService;

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public PromptTemplateInfo addPrompt(UserContext ctx, PromptTemplateInfo promptTemplateInfo) throws Exception {
        if (StringUtils.isEmpty(promptTemplateInfo.getPrompt_code())) {
            throw new Exception("提示词编码不可为空");
        }
        //同owner下未删除的提示词编码唯一
        checkCodeUnique(ctx, promptTemplateInfo.getPrompt_code(), null);

        promptTemplateInfo.setOwner(ctx.getOwner());
        zdhPermissionService.checkAttrPermissionByProduct(ctx, promptTemplateInfo.getProduct_code(), Const.ATTR_ACTIONS_ADD);

        promptTemplateInfo.setId(SnowflakeIdWorker.getInstance().nextId() + "");
        promptTemplateInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
        promptTemplateInfo.setUpdate_time(promptTemplateInfo.getCreate_time());
        promptTemplateInfo.setIs_delete(Const.NOT_DELETE);
        if (promptTemplateInfo.getVersion() == null) {
            promptTemplateInfo.setVersion(1);
        }

        promptTemplateMapper.insertSelective(promptTemplateInfo);
        return promptTemplateInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public int updatePrompt(UserContext ctx, PromptTemplateInfo promptTemplateInfo) throws Exception {
        if (StringUtils.isEmpty(promptTemplateInfo.getPrompt_code())) {
            throw new Exception("提示词编码不可为空");
        }

        //获取旧数据用于判空与权限校验
        PromptTemplateInfo oldPromptTemplateInfo = promptTemplateMapper.selectByPrimaryKey(promptTemplateInfo.getId());
        if (oldPromptTemplateInfo == null) {
            throw new Exception("提示词不存在或已删除");
        }
        checkCodeUnique(ctx, promptTemplateInfo.getPrompt_code(), promptTemplateInfo.getId());

        promptTemplateInfo.setOwner(ctx.getOwner());
        zdhPermissionService.checkAttrPermissionByProduct(ctx, promptTemplateInfo.getProduct_code(), Const.ATTR_ACTIONS_EDIT);
        zdhPermissionService.checkAttrPermissionByProduct(ctx, oldPromptTemplateInfo.getProduct_code(), Const.ATTR_ACTIONS_EDIT);

        //版本号自动+1
        promptTemplateInfo.setVersion(oldPromptTemplateInfo.getVersion() == null ? 1 : oldPromptTemplateInfo.getVersion() + 1);
        promptTemplateInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        promptTemplateInfo.setIs_delete(Const.NOT_DELETE);

        return promptTemplateMapper.updateByPrimaryKeySelective(promptTemplateInfo);
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public int deletePrompts(UserContext ctx, String[] ids) throws Exception {
        Timestamp now = new Timestamp(System.currentTimeMillis());
        zdhPermissionService.checkAttrPermissionByIds(ctx, promptTemplateMapper, promptTemplateMapper.getTable(), ids, Const.ATTR_ACTIONS_DEL);

        //模板逻辑删除
        int rows = promptTemplateMapper.deleteLogicByIds(promptTemplateMapper.getTable(), ids, now);

        //同步逻辑删除绑定关系
        deleteRelsByTemplateIds(ids, now);
        return rows;
    }

    @Override
    public PromptTemplateInfo detailPrompt(UserContext ctx, String id) throws Exception {
        PromptTemplateInfo promptTemplateInfo = promptTemplateMapper.selectByPrimaryKey(id);
        zdhPermissionService.checkAttrPermissionByProduct(ctx, promptTemplateInfo.getProduct_code(), Const.ATTR_ACTIONS_SELECT);
        return promptTemplateInfo;
    }

    @Override
    public PageResult<List<PromptTemplateInfo>> listPromptByPage(UserContext ctx, String prompt_name, String scene,
                                                                 String status, String tag_id,
                                                                 Integer limit, Integer offset) throws Exception {
        Example example = new Example(PromptTemplateInfo.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        criteria.andEqualTo("owner", ctx.getOwner());

        dynamicPermissionByProductAndGroup(ctx, criteria);

        if (!StringUtils.isEmpty(prompt_name)) {
            criteria.andLike("prompt_name", getLikeCondition(prompt_name));
        }
        if (!StringUtils.isEmpty(scene)) {
            criteria.andEqualTo("scene", scene);
        }
        if (!StringUtils.isEmpty(status)) {
            criteria.andEqualTo("status", status);
        }

        //按标签过滤:先查绑定关系得到模板id集合
        if (!StringUtils.isEmpty(tag_id)) {
            List<String> templateIds = listTemplateIdsByTagId(tag_id);
            if (templateIds.isEmpty()) {
                PageResult<List<PromptTemplateInfo>> emptyResult = new PageResult<>();
                emptyResult.setTotal(0);
                emptyResult.setRows(new ArrayList<PromptTemplateInfo>());
                return emptyResult;
            }
            criteria.andIn("id", templateIds);
        }

        example.setOrderByClause("update_time desc");
        RowBounds rowBounds = new RowBounds(offset, limit);
        int total = promptTemplateMapper.selectCountByExample(example);

        List<PromptTemplateInfo> promptTemplateInfos = promptTemplateMapper.selectByExampleAndRowBounds(example, rowBounds);
        zdhPermissionService.dynamicAuth(ctx, promptTemplateInfos);

        PageResult<List<PromptTemplateInfo>> pageResult = new PageResult<>();
        pageResult.setTotal(total);
        pageResult.setRows(promptTemplateInfos);

        return pageResult;
    }

    @Override
    public PromptTemplateInfo selectByCode(UserContext ctx, String prompt_code) throws Exception {
        Example example = new Example(PromptTemplateInfo.class);
        example.createCriteria()
                .andEqualTo("is_delete", Const.NOT_DELETE)
                .andEqualTo("status", STATUS_ENABLE)
                .andEqualTo("prompt_code", prompt_code);
        List<PromptTemplateInfo> list = promptTemplateMapper.selectByExample(example);
        if (list == null || list.isEmpty()) {
            return null;
        }
        return list.get(0);
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public int addTag(UserContext ctx, PromptTagInfo promptTagInfo) throws Exception {
        if (StringUtils.isEmpty(promptTagInfo.getTag_name())) {
            throw new Exception("标签名称不可为空");
        }

        promptTagInfo.setId(SnowflakeIdWorker.getInstance().nextId() + "");
        promptTagInfo.setOwner(ctx.getOwner());
        promptTagInfo.setIs_delete(Const.NOT_DELETE);
        promptTagInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
        promptTagInfo.setUpdate_time(promptTagInfo.getCreate_time());

        return promptTagMapper.insertSelective(promptTagInfo);
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public int deleteTags(UserContext ctx, String[] ids) throws Exception {
        Timestamp now = new Timestamp(System.currentTimeMillis());

        //标签逻辑删除
        int rows = promptTagMapper.deleteLogicByIds(promptTagMapper.getTable(), ids, now);

        //同步逻辑删除绑定关系中引用
        Example relExample = new Example(PromptTemplateTagRel.class);
        relExample.createCriteria()
                .andEqualTo("is_delete", Const.NOT_DELETE)
                .andIn("tag_id", Arrays.asList(ids));
        List<PromptTemplateTagRel> rels = promptTemplateTagRelMapper.selectByExample(relExample);
        if (!rels.isEmpty()) {
            String[] relIds = new String[rels.size()];
            for (int i = 0; i < rels.size(); i++) {
                relIds[i] = rels.get(i).getId();
            }
            promptTemplateTagRelMapper.deleteLogicByIds(promptTemplateTagRelMapper.getTable(), relIds, now);
        }
        return rows;
    }

    @Override
    public List<PromptTagInfo> listTags(UserContext ctx, String tag_type, String tag_name) throws Exception {
        Example example = new Example(PromptTagInfo.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        criteria.andEqualTo("owner", ctx.getOwner());

        if (!StringUtils.isEmpty(tag_type)) {
            criteria.andEqualTo("tag_type", tag_type);
        }
        if (!StringUtils.isEmpty(tag_name)) {
            criteria.andLike("tag_name", getLikeCondition(tag_name));
        }

        example.setOrderByClause("update_time desc");
        return promptTagMapper.selectByExample(example);
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public int bindTags(UserContext ctx, String template_id, String[] tag_ids) throws Exception {
        //模板必须存在且当前用户可编辑
        PromptTemplateInfo oldPromptTemplateInfo = promptTemplateMapper.selectByPrimaryKey(template_id);
        if (oldPromptTemplateInfo == null) {
            throw new Exception("提示词不存在或已删除");
        }
        zdhPermissionService.checkAttrPermissionByProduct(ctx, oldPromptTemplateInfo.getProduct_code(), Const.ATTR_ACTIONS_EDIT);

        Timestamp now = new Timestamp(System.currentTimeMillis());

        //先逻辑删除该模板旧绑定关系
        Example relExample = new Example(PromptTemplateTagRel.class);
        relExample.createCriteria()
                .andEqualTo("is_delete", Const.NOT_DELETE)
                .andEqualTo("template_id", template_id);
        List<PromptTemplateTagRel> oldRels = promptTemplateTagRelMapper.selectByExample(relExample);
        if (!oldRels.isEmpty()) {
            String[] relIds = new String[oldRels.size()];
            for (int i = 0; i < oldRels.size(); i++) {
                relIds[i] = oldRels.get(i).getId();
            }
            promptTemplateTagRelMapper.deleteLogicByIds(promptTemplateTagRelMapper.getTable(), relIds, now);
        }

        //再插入新绑定关系
        if (tag_ids == null || tag_ids.length == 0) {
            return 0;
        }
        int rows = 0;
        for (String tag_id : tag_ids) {
            if (StringUtils.isEmpty(tag_id)) {
                continue;
            }
            PromptTemplateTagRel rel = new PromptTemplateTagRel();
            rel.setId(SnowflakeIdWorker.getInstance().nextId() + "");
            rel.setTemplate_id(template_id);
            rel.setTag_id(tag_id);
            rel.setOwner(ctx.getOwner());
            rel.setIs_delete(Const.NOT_DELETE);
            rel.setCreate_time(now);
            rel.setUpdate_time(now);
            rows += promptTemplateTagRelMapper.insertSelective(rel);
        }
        return rows;
    }

    @Override
    public List<PromptTagInfo> listTagsByTemplate(UserContext ctx, String template_id) throws Exception {
        //先查绑定关系,再查标签,两次查询拼装
        Example relExample = new Example(PromptTemplateTagRel.class);
        relExample.createCriteria()
                .andEqualTo("is_delete", Const.NOT_DELETE)
                .andEqualTo("template_id", template_id);
        List<PromptTemplateTagRel> rels = promptTemplateTagRelMapper.selectByExample(relExample);
        if (rels.isEmpty()) {
            return new ArrayList<PromptTagInfo>();
        }

        List<String> tagIds = new ArrayList<>();
        for (PromptTemplateTagRel rel : rels) {
            tagIds.add(rel.getTag_id());
        }

        Example tagExample = new Example(PromptTagInfo.class);
        tagExample.createCriteria()
                .andEqualTo("is_delete", Const.NOT_DELETE)
                .andIn("id", tagIds);
        return promptTagMapper.selectByExample(tagExample);
    }

    /**
     * 校验同owner下未删除的提示词编码唯一
     * @param ctx 用户上下文
     * @param prompt_code 提示词编码
     * @param exclude_id 更新时排除自身id, 新增传null
     * @throws Exception 编码重复时抛出
     */
    private void checkCodeUnique(UserContext ctx, String prompt_code, String exclude_id) throws Exception {
        Example example = new Example(PromptTemplateInfo.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        criteria.andEqualTo("owner", ctx.getOwner());
        criteria.andEqualTo("prompt_code", prompt_code);
        if (!StringUtils.isEmpty(exclude_id)) {
            criteria.andNotEqualTo("id", exclude_id);
        }
        int count = promptTemplateMapper.selectCountByExample(example);
        if (count > 0) {
            throw new Exception("提示词编码已存在");
        }
    }

    /**
     * 根据标签id查询未删除绑定关系对应的模板id集合
     * @param tag_id 标签id
     * @return
     */
    private List<String> listTemplateIdsByTagId(String tag_id) {
        Example relExample = new Example(PromptTemplateTagRel.class);
        relExample.createCriteria()
                .andEqualTo("is_delete", Const.NOT_DELETE)
                .andEqualTo("tag_id", tag_id);
        List<PromptTemplateTagRel> rels = promptTemplateTagRelMapper.selectByExample(relExample);

        List<String> templateIds = new ArrayList<>();
        for (PromptTemplateTagRel rel : rels) {
            templateIds.add(rel.getTemplate_id());
        }
        return templateIds;
    }

    /**
     * 根据模板id集合同步逻辑删除绑定关系
     * @param template_ids 模板id数组
     * @param now 更新时间
     */
    private void deleteRelsByTemplateIds(String[] template_ids, Timestamp now) {
        Example relExample = new Example(PromptTemplateTagRel.class);
        relExample.createCriteria()
                .andEqualTo("is_delete", Const.NOT_DELETE)
                .andIn("template_id", Arrays.asList(template_ids));
        List<PromptTemplateTagRel> rels = promptTemplateTagRelMapper.selectByExample(relExample);
        if (!rels.isEmpty()) {
            String[] relIds = new String[rels.size()];
            for (int i = 0; i < rels.size(); i++) {
                relIds[i] = rels.get(i).getId();
            }
            promptTemplateTagRelMapper.deleteLogicByIds(promptTemplateTagRelMapper.getTable(), relIds, now);
        }
    }

    /**
     * 动态增加数据权限控制(按BeaconFireAlarmGroupServiceImpl原语义复刻)
     * @param ctx 用户上下文
     * @param criteria 查询条件
     * @throws Exception
     */
    private void dynamicPermissionByProductAndGroup(UserContext ctx, Example.Criteria criteria) throws Exception {
        Map<String, List<String>> dimMap = zdhPermissionService.dynamicPermissionByProductAndGroup(ctx);
        criteria.andIn("dim_group", dimMap.getOrDefault("dim_groups", Lists.newArrayList(PERM_FILTER_NONE)));
        criteria.andIn("product_code", dimMap.getOrDefault("product_codes", Lists.newArrayList(PERM_FILTER_NONE)));
    }

    /**
     * 返回 %conditon% 格式(按BeaconFireAlarmGroupServiceImpl原语义复刻)
     * @param condition
     * @return
     */
    private String getLikeCondition(String condition) {
        return "%" + condition + "%";
    }
}
