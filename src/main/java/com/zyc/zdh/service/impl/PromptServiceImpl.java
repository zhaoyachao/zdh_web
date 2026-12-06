package com.zyc.zdh.service.impl;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.PromptTemplateMapper;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.PromptTemplateInfo;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.service.BaseService;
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
import java.util.List;

/**
 * Prompt提示词管理业务服务实现
 */
@Service
public class PromptServiceImpl extends BaseService implements PromptService {

    /**
     * 提示词状态:1启用,0停用
     */
    private static final String STATUS_ENABLE = "1";

    @Autowired
    private PromptTemplateMapper promptTemplateMapper;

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

        zdhPermissionService.dynamicPermissionByProduct(ctx, criteria);

        if (!StringUtils.isEmpty(prompt_name)) {
            criteria.andLike("prompt_name", getLikeCondition(prompt_name));
        }
        if (!StringUtils.isEmpty(scene)) {
            criteria.andEqualTo("scene", scene);
        }
        if (!StringUtils.isEmpty(status)) {
            criteria.andEqualTo("status", status);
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
}
