package com.zyc.zdh.controller.zdhpush;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.controller.BaseController;
import com.zyc.zdh.dao.primary.PushSceneMapper;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.PushSceneInfo;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.service.ZdhPermissionService;
import com.zyc.zdh.util.Const;
import com.zyc.zdh.util.LogUtil;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.session.RowBounds;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import tk.mybatis.mapper.entity.Example;

import java.sql.Timestamp;
import java.util.List;

/**
 * 场景推送管理服务
 */
@Controller
public class PushSceneController extends BaseController {

    @Autowired
    private PushSceneMapper pushSceneMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;

    /**
     * 场景推送列表首页
     */
    @RequestMapping(value = "/push_scene_index", method = RequestMethod.GET)
    public String push_scene_index() {
        return "push/push_scene_index";
    }

    /**
     * 场景推送新增/编辑首页(新标签页打开)
     */
    @RequestMapping(value = "/push_scene_add_index", method = RequestMethod.GET)
    public String push_scene_add_index() {
        return "push/push_scene_add_index";
    }

    /**
     * 场景推送列表
     */
    @SentinelResource(value = "push_scene_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_scene_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<PushSceneInfo>> push_scene_list(String context, String product_code, String scene_type) {
        try {
            Example example = new Example(PushSceneInfo.class);
            Example.Criteria criteria = example.createCriteria();
            criteria.andEqualTo("is_delete", Const.NOT_DELETE);
            dynamicPermissionByProduct(zdhPermissionService, criteria);

            if (!StringUtils.isEmpty(product_code)) {
                criteria.andEqualTo("product_code", product_code);
            }
            if (!StringUtils.isEmpty(scene_type)) {
                criteria.andEqualTo("scene_type", scene_type);
            }

            Example.Criteria criteria2 = example.createCriteria();
            if (!StringUtils.isEmpty(context)) {
                criteria2.orLike("scene_code", getLikeCondition(context));
                criteria2.orLike("scene_name", getLikeCondition(context));
                criteria2.orLike("description", getLikeCondition(context));
                example.and(criteria2);
            }
            example.setOrderByClause("id desc");
            List<PushSceneInfo> pushSceneInfos = pushSceneMapper.selectByExample(example);
            dynamicAuth(zdhPermissionService, pushSceneInfos);

            return ReturnInfo.buildSuccess(pushSceneInfos);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("场景推送列表查询失败", e);
        }
    }

    /**
     * 场景推送分页列表
     */
    @SentinelResource(value = "push_scene_list_by_page", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_scene_list_by_page", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PageResult<List<PushSceneInfo>>> push_scene_list_by_page(String context, String product_code, String scene_type, int limit, int offset) {
        try {
            Example example = new Example(PushSceneInfo.class);
            Example.Criteria criteria = example.createCriteria();
            criteria.andEqualTo("is_delete", Const.NOT_DELETE);
            dynamicPermissionByProduct(zdhPermissionService, criteria);

            if (!StringUtils.isEmpty(product_code)) {
                criteria.andEqualTo("product_code", product_code);
            }
            if (!StringUtils.isEmpty(scene_type)) {
                criteria.andEqualTo("scene_type", scene_type);
            }

            Example.Criteria criteria2 = example.createCriteria();
            if (!StringUtils.isEmpty(context)) {
                criteria2.orLike("scene_code", getLikeCondition(context));
                criteria2.orLike("scene_name", getLikeCondition(context));
                criteria2.orLike("description", getLikeCondition(context));
                example.and(criteria2);
            }
            example.setOrderByClause("id desc");
            RowBounds rowBounds = new RowBounds(offset, limit);
            int total = pushSceneMapper.selectCountByExample(example);

            List<PushSceneInfo> pushSceneInfos = pushSceneMapper.selectByExampleAndRowBounds(example, rowBounds);
            dynamicAuth(zdhPermissionService, pushSceneInfos);

            PageResult<List<PushSceneInfo>> pageResult = new PageResult<>();
            pageResult.setTotal(total);
            pageResult.setRows(pushSceneInfos);

            return ReturnInfo.buildSuccess(pageResult);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("场景推送列表分页查询失败", e);
        }
    }

    /**
     * 场景推送明细
     */
    @SentinelResource(value = "push_scene_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_scene_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PushSceneInfo> push_scene_detail(String id) {
        try {
            PushSceneInfo pushSceneInfo = pushSceneMapper.selectByPrimaryKey(id);
            checkAttrPermissionByProduct(zdhPermissionService, pushSceneInfo.getProduct_code(), getAttrSelect());
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", pushSceneInfo);
        } catch (Exception e) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 场景推送新增
     */
    @SentinelResource(value = "push_scene_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_scene_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    @Transactional(propagation = Propagation.NESTED)
    public ReturnInfo<PushSceneInfo> push_scene_add(PushSceneInfo pushSceneInfo) {
        try {
            pushSceneInfo.setId(SnowflakeIdWorker.getInstance().nextId() + "");
            pushSceneInfo.setOwner(getOwner());
            pushSceneInfo.setIs_delete(Const.NOT_DELETE);
            pushSceneInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
            pushSceneInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));

            if (StringUtils.isEmpty(pushSceneInfo.getStatus())) {
                pushSceneInfo.setStatus("0");
            }

            checkAttrPermissionByProduct(zdhPermissionService, pushSceneInfo.getProduct_code(), getAttrAdd());

            if (checkSceneCode(pushSceneInfo.getScene_code())) {
                return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "场景编码[" + pushSceneInfo.getScene_code() + "]已存在", null);
            }

            pushSceneMapper.insertSelective(pushSceneInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "新增成功", pushSceneInfo);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "新增失败", e);
        }
    }

    /**
     * 场景推送更新
     */
    @SentinelResource(value = "push_scene_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_scene_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    @Transactional(propagation = Propagation.NESTED)
    public ReturnInfo<PushSceneInfo> push_scene_update(PushSceneInfo pushSceneInfo) {
        try {
            PushSceneInfo oldPushSceneInfo = pushSceneMapper.selectByPrimaryKey(pushSceneInfo.getId());

            checkAttrPermissionByProduct(zdhPermissionService, pushSceneInfo.getProduct_code(), getAttrEdit());
            checkAttrPermissionByProduct(zdhPermissionService, oldPushSceneInfo.getProduct_code(), getAttrEdit());

            if (checkSceneCodeExcludeId(pushSceneInfo.getScene_code(), pushSceneInfo.getId())) {
                return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "场景编码[" + pushSceneInfo.getScene_code() + "]已存在", null);
            }

            pushSceneInfo.setCreate_time(oldPushSceneInfo.getCreate_time());
            pushSceneInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
            pushSceneInfo.setNext_execute_time(Timestamp.valueOf("1970-01-01 00:00:00"));
            pushSceneInfo.setIs_delete(Const.NOT_DELETE);
            pushSceneMapper.updateByPrimaryKeySelective(pushSceneInfo);

            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", pushSceneInfo);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }

    /**
     * 场景推送删除
     */
    @SentinelResource(value = "push_scene_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_scene_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    @Transactional(propagation = Propagation.NESTED)
    public ReturnInfo push_scene_delete(String[] ids) {
        try {
            checkAttrPermissionByProductAndDimGroup(zdhPermissionService, pushSceneMapper, pushSceneMapper.getTable(), ids, getAttrDel());
            pushSceneMapper.deleteLogicByIds(pushSceneMapper.getTable(), ids, new Timestamp(System.currentTimeMillis()));
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e.getMessage());
        }
    }

    /**
     * 检查场景编码是否已存在
     */
    private boolean checkSceneCode(String sceneCode) {
        Example example = new Example(PushSceneInfo.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("scene_code", sceneCode);
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        int count = pushSceneMapper.selectCountByExample(example);
        return count > 0;
    }

    /**
     * 检查场景编码是否已存在(排除指定ID)
     */
    private boolean checkSceneCodeExcludeId(String sceneCode, String excludeId) {
        Example example = new Example(PushSceneInfo.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("scene_code", sceneCode);
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        criteria.andNotEqualTo("id", excludeId);
        int count = pushSceneMapper.selectCountByExample(example);
        return count > 0;
    }
}
