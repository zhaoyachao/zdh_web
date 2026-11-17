package com.zyc.zdh.service.impl;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.HelpDocumentMapper;
import com.zyc.zdh.entity.HelpDocumentInfo;
import com.zyc.zdh.service.HelpDocumentService;
import com.zyc.zdh.util.Const;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;

import java.sql.Timestamp;
import java.util.List;

/**
 * 帮助文档业务服务实现
 */
@Service
public class HelpDocumentServiceImpl implements HelpDocumentService {

    @Autowired
    private HelpDocumentMapper helpDocumentMapper;

    @Override
    public List<HelpDocumentInfo> selectByParams(String context) throws Exception {
        Example example = new Example(HelpDocumentInfo.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        Example.Criteria criteria2 = example.createCriteria();
        if (!StringUtils.isEmpty(context)) {
            criteria2.orLike("context", getLikeCondition(context));
            example.and(criteria2);
        }

        return helpDocumentMapper.selectByExample(example);
    }

    @Override
    public HelpDocumentInfo selectById(String id) throws Exception {
        return helpDocumentMapper.selectByPrimaryKey(id);
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public HelpDocumentInfo update(HelpDocumentInfo helpDocumentInfo) throws Exception {
        HelpDocumentInfo oldHelpDocumentInfo = helpDocumentMapper.selectByPrimaryKey(helpDocumentInfo.getId());

        helpDocumentInfo.setCreate_time(oldHelpDocumentInfo.getCreate_time());
        helpDocumentInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        helpDocumentInfo.setIs_delete(Const.NOT_DELETE);
        helpDocumentInfo.setOwner(oldHelpDocumentInfo.getOwner());
        helpDocumentMapper.updateByPrimaryKeySelective(helpDocumentInfo);

        return helpDocumentInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public int add(UserContext ctx, HelpDocumentInfo helpDocumentInfo) throws Exception {
        helpDocumentInfo.setOwner(ctx.getOwner());
        helpDocumentInfo.setIs_delete(Const.NOT_DELETE);
        helpDocumentInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
        helpDocumentInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        return helpDocumentMapper.insertSelective(helpDocumentInfo);
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public int delete(String[] ids) throws Exception {
        return helpDocumentMapper.deleteLogicByIds("help_document_info", ids, new Timestamp(System.currentTimeMillis()));
    }

    /**
     * 模糊查询条件, 返回 %condition% 格式
     */
    private String getLikeCondition(String condition) {
        return "%" + condition + "%";
    }
}
