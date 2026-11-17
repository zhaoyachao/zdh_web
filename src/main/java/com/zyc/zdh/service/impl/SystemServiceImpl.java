package com.zyc.zdh.service.impl;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.EveryDayNoticeMapper;
import com.zyc.zdh.dao.primary.NoticeMapper;
import com.zyc.zdh.dao.primary.ProductTagMapper;
import com.zyc.zdh.dao.primary.ZdhNginxMapper;
import com.zyc.zdh.entity.EveryDayNotice;
import com.zyc.zdh.entity.NoticeInfo;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.ProductTagInfo;
import com.zyc.zdh.entity.ZdhNginx;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.service.SystemService;
import com.zyc.zdh.util.Const;
import com.zyc.zdh.util.LogUtil;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.session.RowBounds;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 系统业务服务实现(通知/文件服务器/每日登录通知部分)
 */
@Service
public class SystemServiceImpl implements SystemService {

    @Autowired
    private ZdhNginxMapper zdhNginxMapper;
    @Autowired
    private EveryDayNoticeMapper everyDayNoticeMapper;
    @Autowired
    private NoticeMapper noticeMapper;
    @Autowired
    private ProductTagMapper productTagMapper;

    @Override
    public ZdhNginx getFileManager(UserContext ctx) throws Exception {
        return zdhNginxMapper.selectByOwner(ctx.getOwner());
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void updateFileManager(UserContext ctx, ZdhNginx zdhNginx) throws Exception {
        ZdhNginx zdhNginx1 = zdhNginxMapper.selectByOwner(ctx.getOwner());
        zdhNginx.setOwner(ctx.getOwner());
        if (zdhNginx.getPort().equals("")) {
            zdhNginx.setPort("22");
        }
        if (zdhNginx1 != null) {
            zdhNginx.setId(zdhNginx1.getId());
            zdhNginxMapper.updateByPrimaryKeySelective(zdhNginx);
        } else {
            zdhNginxMapper.insertSelective(zdhNginx);
        }
    }

    @Override
    public Map<String, Object> listNotice(UserContext ctx) throws Exception {
        List<NoticeInfo> noticeInfos = new ArrayList<>();

        NoticeInfo ni = new NoticeInfo();
        ni.setIs_see("false");
        ni.setOwner(ctx.getOwner());
        noticeInfos = noticeMapper.select(ni);

        Map map = new HashMap<String, Object>();
        map.put("total_num", noticeInfos.size());
        if (noticeInfos.size() >= 10) {
            map.put("notices", noticeInfos.subList(0, 10));
        } else {
            map.put("notices", noticeInfos);
        }

        return map;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public NoticeInfo noticeMessage(String id) throws Exception {
        NoticeInfo ni = new NoticeInfo();
        ni.setId(id);
        ni = noticeMapper.selectOne(ni);
        if (ni != null && ni.getIs_see().equalsIgnoreCase("false")) {
            ni.setIs_see("true");
            ni.setUpdate_time(new Timestamp(System.currentTimeMillis()));
            noticeMapper.updateByPrimaryKeySelective(ni);
        }
        return ni;
    }

    @Override
    public PageResult<List<NoticeInfo>> selectNoticeByPage(UserContext ctx, String message, int limit, int offset) throws Exception {
        NoticeInfo ni = new NoticeInfo();
        Example example = new Example(NoticeInfo.class);
        List<NoticeInfo> noticeInfos = new ArrayList<>();
        Example.Criteria cri = example.createCriteria();
        //cri.andBetween("create_time", start_time, end_time);
        if (!StringUtils.isEmpty(message)) {
            cri.andLike("msg_type", getLikeCondition(message));
            cri.orLike("msg_title", getLikeCondition(message));
            cri.orLike("msg", getLikeCondition(message));
        }

        if (!ctx.isAdmin()) {
            //超级管理员有所有权限
            Example.Criteria criteria2 = example.createCriteria();
            criteria2.andEqualTo("owner", ctx.getOwner());
            example.and(criteria2);
        }

        example.setOrderByClause("update_time desc");
        RowBounds rowBounds = new RowBounds(offset, limit);
        int total = noticeMapper.selectCountByExample(example);

        noticeInfos = noticeMapper.selectByExampleAndRowBounds(example, rowBounds);

        PageResult<List<NoticeInfo>> pageResult = new PageResult<>();
        pageResult.setTotal(total);
        pageResult.setRows(noticeInfos);

        return pageResult;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void deleteNotices(String[] ids) throws Exception {
        for (String id : ids) {
            noticeMapper.deleteByPrimaryKey(id);
        }
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void updateNoticeSee(String[] ids) throws Exception {
        noticeMapper.updateIsSeeByIds(ids, "true");
    }

    @Override
    public EveryDayNotice getEveryDayNotice(UserContext ctx, String product_code) throws Exception {
        if (StringUtils.isEmpty(product_code)) {
            product_code = ctx.getProductCode();
        }

        EveryDayNotice everyDayNotice = new EveryDayNotice();
        everyDayNotice.setIs_delete(Const.NOT_DELETE);
        everyDayNotice.setProduct_code(product_code);
        List<EveryDayNotice> list = everyDayNoticeMapper.select(everyDayNotice);
        if (list != null && list.size() > 0) {
            return list.get(0);
        }
        return null;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void updateEveryDayNotice(UserContext ctx, String product_code, String msg, String show_type) throws Exception {
        checkPermissionByOwner(ctx, product_code);
        EveryDayNotice everyDayNotice = new EveryDayNotice();
        everyDayNotice.setIs_delete(Const.DELETE);
        Example example = new Example(everyDayNotice.getClass());
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        criteria.andEqualTo("product_code", product_code);
        everyDayNoticeMapper.updateByExampleSelective(everyDayNotice, example);
        everyDayNotice.setMsg(msg);
        everyDayNotice.setIs_delete(Const.NOT_DELETE);
        everyDayNotice.setId(SnowflakeIdWorker.getInstance().nextId() + "");
        everyDayNotice.setShow_type(show_type);
        everyDayNotice.setProduct_code(product_code);
        everyDayNoticeMapper.insertSelective(everyDayNotice);
    }

    /**
     * 当前登录用户操作产品权限(仅产品管理员)
     * @param ctx 用户上下文
     * @param product_code 产品code
     */
    private void checkPermissionByOwner(UserContext ctx, String product_code) throws Exception {
        boolean isPermission = checkPermission(ctx, product_code);
        if (!isPermission) {
            throw new Exception("产品code: " + product_code + " ,无权限");
        }
    }

    /**
     * 用户操作产品权限(仅产品管理员)
     * @param ctx 用户上下文
     * @param product_code 产品code
     * @return
     */
    private boolean checkPermission(UserContext ctx, String product_code) {
        try {
            if (StringUtils.isEmpty(product_code) || StringUtils.isEmpty(ctx.getOwner())) {
                throw new Exception("产品code或者用户账号为空");
            }

            Example example = new Example(ProductTagInfo.class);
            Example.Criteria criteria = example.createCriteria();
            criteria.andEqualTo("is_delete", Const.NOT_DELETE);
            criteria.andCondition("find_in_set('" + ctx.getOwner() + "', product_admin)");
            criteria.andEqualTo("product_code", product_code);
            int count = productTagMapper.selectCountByExample(example);

            if (count != 1) {
                return false;
            }
            return true;
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
        }

        return false;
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
