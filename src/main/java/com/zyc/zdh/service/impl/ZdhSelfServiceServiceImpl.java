package com.zyc.zdh.service.impl;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.DataSourcesMapper;
import com.zyc.zdh.dao.primary.SelfHistoryMapper;
import com.zyc.zdh.entity.DataSourcesInfo;
import com.zyc.zdh.entity.SelfHistory;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.service.ZdhSelfServiceService;
import com.zyc.zdh.util.Const;
import com.zyc.zdh.util.DBUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;

import java.sql.Timestamp;
import java.util.List;
import java.util.Map;

/**
 * 自助服务业务服务实现
 */
@Service
public class ZdhSelfServiceServiceImpl implements ZdhSelfServiceService {

    @Autowired
    private SelfHistoryMapper selfHistoryMapper;
    @Autowired
    private DataSourcesMapper dataSourcesMapper;

    @Override
    public List<SelfHistory> listHistory(UserContext ctx, String history_context) throws Exception {
        Example example = new Example(SelfHistory.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        criteria.andEqualTo("owner", ctx.getOwner());
        Example.Criteria criteria2 = example.createCriteria();
        if (!StringUtils.isEmpty(history_context)) {
            criteria2.orLike("history_context", getLikeCondition(history_context));
            example.and(criteria2);
        }
        example.setOrderByClause("id desc");
        List<SelfHistory> selfHistories = selfHistoryMapper.selectByExample(example);
        return selfHistories;
    }

    @Override
    public SelfHistory detail(String id) throws Exception {
        return selfHistoryMapper.selectByPrimaryKey(id);
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public String updateHistory(SelfHistory selfHistory) throws Exception {
        SelfHistory oldSelfHistory = selfHistoryMapper.selectByPrimaryKey(selfHistory.getId());

        if (StringUtils.isEmpty(selfHistory.getData_sources_choose_input())) {
            return "数据源不可为空";
        }
        selfHistory.setOwner(oldSelfHistory.getOwner());
        selfHistory.setCreate_time(oldSelfHistory.getCreate_time());
        selfHistory.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        selfHistory.setIs_delete(Const.NOT_DELETE);
        selfHistoryMapper.updateByPrimaryKeySelective(selfHistory);

        return null;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public String addHistory(UserContext ctx, SelfHistory selfHistory) throws Exception {
        if (StringUtils.isEmpty(selfHistory.getData_sources_choose_input())) {
            return "数据源不可为空";
        }
        selfHistory.setId(SnowflakeIdWorker.getInstance().nextId() + "");
        selfHistory.setOwner(ctx.getOwner());
        selfHistory.setIs_delete(Const.NOT_DELETE);
        selfHistory.setCreate_time(new Timestamp(System.currentTimeMillis()));
        selfHistory.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        selfHistoryMapper.insertSelective(selfHistory);

        return null;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public int deleteHistory(String[] ids) throws Exception {
        return selfHistoryMapper.deleteBatchById(ids, new Timestamp(System.currentTimeMillis()));
    }

    @Override
    public List<Map<String, Object>> executeQuery(String etl_sql, String data_sources_choose_input) throws Exception {
        DataSourcesInfo dataSourcesInfo = dataSourcesMapper.selectByPrimaryKey(data_sources_choose_input);
        List<Map<String, Object>> result = new DBUtil().R5(dataSourcesInfo.getDriver(), dataSourcesInfo.getUrl(), dataSourcesInfo.getUsername(), dataSourcesInfo.getPassword(),
                etl_sql);
        return result;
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
