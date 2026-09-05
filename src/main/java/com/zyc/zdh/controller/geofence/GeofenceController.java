package com.zyc.zdh.controller.geofence;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.controller.BaseController;
import com.zyc.zdh.dao.primary.GeofenceTaskMapper;
import com.zyc.zdh.dao.primary.WechatMapper;
import com.zyc.zdh.entity.GeofenceTask;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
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
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 地图围栏任务管理
 */
@Controller
public class GeofenceController extends BaseController {

    @Autowired
    private WechatMapper wechatMapper;
    @Autowired
    private GeofenceTaskMapper geofenceTaskMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;

    /**
     * 围栏任务列表首页
     */
    @RequestMapping(value = "/geofence_index", method = RequestMethod.GET)
    public String geofence_index() {
        return "geofence/geofence_index";
    }

    /**
     * 围栏任务分页列表
     */
    @SentinelResource(value = "geofence_list_by_page", blockHandler = "handleReturn")
    @RequestMapping(value = "/geofence_list_by_page", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PageResult<List<GeofenceTask>>> geofence_list_by_page(String context, String product_code, String fence_type, String status, int limit, int offset) {
        try {
            Example example = new Example(GeofenceTask.class);
            Example.Criteria criteria = example.createCriteria();
            criteria.andEqualTo("is_delete", Const.NOT_DELETE);
            criteria.andIn("product_code", getPermissionByProduct(zdhPermissionService));

            if (!StringUtils.isEmpty(product_code)) {
                criteria.andEqualTo("product_code", product_code);
            }
            if (!StringUtils.isEmpty(fence_type)) {
                criteria.andEqualTo("fence_type", fence_type);
            }
            if (!StringUtils.isEmpty(status)) {
                criteria.andEqualTo("status", status);
            }

            if (!StringUtils.isEmpty(context)) {
                Example.Criteria criteria2 = example.createCriteria();
                criteria2.orLike("task_name", getLikeCondition(context));
                example.and(criteria2);
            }
            example.setOrderByClause("id desc");
            RowBounds rowBounds = new RowBounds(offset, limit);
            int total = geofenceTaskMapper.selectCountByExample(example);
            List<GeofenceTask> list = geofenceTaskMapper.selectByExampleAndRowBounds(example, rowBounds);
            dynamicAuth(zdhPermissionService, list);

            PageResult<List<GeofenceTask>> pageResult = new PageResult<>();
            pageResult.setTotal(total);
            pageResult.setRows(list);

            return ReturnInfo.buildSuccess(pageResult);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("围栏任务列表查询失败", e);
        }
    }

    /**
     * 围栏任务新增/编辑首页
     */
    @RequestMapping(value = "/geofence_add_index", method = RequestMethod.GET)
    public String geofence_add_index() {
        return "geofence/geofence_add_index";
    }

    /**
     * 围栏任务明细
     */
    @SentinelResource(value = "geofence_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/geofence_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<GeofenceTask> geofence_detail(String id) {
        try {
            GeofenceTask task = geofenceTaskMapper.selectByPrimaryKey(id);
            checkAttrPermissionByProduct(zdhPermissionService, task.getProduct_code(), getAttrSelect());
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", task);
        } catch (Exception e) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 围栏任务新增
     */
    @SentinelResource(value = "geofence_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/geofence_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    @Transactional(propagation = Propagation.NESTED)
    public ReturnInfo<GeofenceTask> geofence_add(GeofenceTask task) {
        try {
            task.setStatus("0"); // 默认启用
            task.setIs_delete(Const.NOT_DELETE);
            task.setOwner(getOwner());
            task.setCreate_time(new Timestamp(System.currentTimeMillis()));
            task.setUpdate_time(new Timestamp(System.currentTimeMillis()));

            checkAttrPermissionByProduct(zdhPermissionService, task.getProduct_code(), getAttrAdd());

            geofenceTaskMapper.insertSelective(task);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "新增成功", task);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "新增失败", e);
        }
    }

    /**
     * 围栏任务更新
     */
    @SentinelResource(value = "geofence_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/geofence_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    @Transactional(propagation = Propagation.NESTED)
    public ReturnInfo<GeofenceTask> geofence_update(GeofenceTask task) {
        try {
            GeofenceTask old = geofenceTaskMapper.selectByPrimaryKey(task.getId());

            checkAttrPermissionByProduct(zdhPermissionService, old.getProduct_code(), getAttrEdit());
            checkAttrPermissionByProduct(zdhPermissionService, task.getProduct_code(), getAttrEdit());

            task.setCreate_time(old.getCreate_time());
            task.setOwner(old.getOwner());
            task.setUpdate_time(new Timestamp(System.currentTimeMillis()));
            task.setIs_delete(Const.NOT_DELETE);
            geofenceTaskMapper.updateByPrimaryKeySelective(task);

            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", task);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }

    /**
     * 围栏任务删除
     */
    @SentinelResource(value = "geofence_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/geofence_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    @Transactional(propagation = Propagation.NESTED)
    public ReturnInfo geofence_delete(String[] ids) {
        try {
            List<GeofenceTask> list = geofenceTaskMapper.selectObjectByIds(geofenceTaskMapper.getTable(), ids);
            Set<String> collect = list.stream().map(item -> item.getProduct_code()).collect(Collectors.toSet());
            for (String pc : collect) {
                checkAttrPermissionByProduct(zdhPermissionService, pc, getAttrDel());
            }
            geofenceTaskMapper.deleteLogicByIds(geofenceTaskMapper.getTable(), ids, new Timestamp(System.currentTimeMillis()));
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e.getMessage());
        }
    }
}
