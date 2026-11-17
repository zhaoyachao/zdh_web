package com.zyc.zdh.service.impl;

import com.zyc.zdh.dao.primary.UserOperateLogMapper;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.UserOperateLogInfo;
import com.zyc.zdh.service.ZdhOperateLogService;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.session.RowBounds;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tk.mybatis.mapper.entity.Example;

import java.util.List;

/**
 * 操作日志业务服务实现
 */
@Service
public class ZdhOperateLogServiceImpl implements ZdhOperateLogService {

    @Autowired
    private UserOperateLogMapper userOperateLogMapper;

    @Override
    public PageResult<List<UserOperateLogInfo>> listByParams(String log_context, String owner, String operate_url,
                                                             String start_time, String end_time, int limit, int offset) throws Exception {
        Example example = new Example(UserOperateLogInfo.class);
        Example.Criteria cri = example.createCriteria();
        cri.andBetween("create_time", start_time, end_time);

        if (!StringUtils.isEmpty(owner)) {
            cri.andLike("user_name", getLikeCondition(owner));
        }
        if (!StringUtils.isEmpty(operate_url)) {
            cri.andLike("operate_url", getLikeCondition(operate_url));
        }

        if (!StringUtils.isEmpty(log_context)) {
            Example.Criteria cri2 = example.and();
            cri2.andLike("user_name", getLikeCondition(log_context));
            cri2.orLike("operate_input", getLikeCondition(log_context));
            cri2.orLike("operate_output", getLikeCondition(log_context));
            cri2.orLike("operate_context", getLikeCondition(log_context));
            cri2.orLike("operate_url", getLikeCondition(log_context));
        }

        example.setOrderByClause("update_time desc");
        RowBounds rowBounds = new RowBounds(offset, limit);
        int total = userOperateLogMapper.selectCountByExample(example);

        List<UserOperateLogInfo> userOperateLogInfos = userOperateLogMapper.selectByExampleAndRowBounds(example, rowBounds);

        PageResult<List<UserOperateLogInfo>> pageResult = new PageResult<>();
        pageResult.setTotal(total);
        pageResult.setRows(userOperateLogInfos);
        return pageResult;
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
