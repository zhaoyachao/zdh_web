package com.zyc.zdh.controller.zdhpush;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.controller.BaseController;
import com.zyc.zdh.dao.primary.PushParamMapper;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.PushParamInfo;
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
 * 模版参数配置服务
 */
@Controller
public class PushParamController extends BaseController {

    @Autowired
    private PushParamMapper pushParamMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;

    /**
     * 模版参数配置列表首页
     */
    @RequestMapping(value = "/push_param_index", method = RequestMethod.GET)
    public String push_param_index() {
        return "push/push_param_index";
    }

    /**
     * 模版参数配置列表
     */
    @SentinelResource(value = "push_param_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_param_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<PushParamInfo>> push_param_list(String context, String product_code) {
        try {
            Example example = new Example(PushParamInfo.class);
            Example.Criteria criteria = example.createCriteria();
            criteria.andEqualTo("is_delete", Const.NOT_DELETE);
            dynamicPermissionByProduct(zdhPermissionService, criteria);

            if (!StringUtils.isEmpty(product_code)) {
                criteria.andEqualTo("product_code", product_code);
            }

            Example.Criteria criteria2 = example.createCriteria();
            if (!StringUtils.isEmpty(context)) {
                criteria2.orLike("param_code", getLikeCondition(context));
                criteria2.orLike("param_name", getLikeCondition(context));
                criteria2.orLike("param_value", getLikeCondition(context));
                example.and(criteria2);
            }
            example.setOrderByClause("id desc");
            List<PushParamInfo> pushParamInfos = pushParamMapper.selectByExample(example);
            dynamicAuth(zdhPermissionService, pushParamInfos);

            return ReturnInfo.buildSuccess(pushParamInfos);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("模版参数配置列表查询失败", e);
        }
    }

    /**
     * 模版参数配置分页列表
     */
    @SentinelResource(value = "push_param_list_by_page", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_param_list_by_page", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PageResult<List<PushParamInfo>>> push_param_list_by_page(String context, String product_code, int limit, int offset) {
        try {
            Example example = new Example(PushParamInfo.class);
            Example.Criteria criteria = example.createCriteria();
            criteria.andEqualTo("is_delete", Const.NOT_DELETE);
            dynamicPermissionByProduct(zdhPermissionService, criteria);

            if (!StringUtils.isEmpty(product_code)) {
                criteria.andEqualTo("product_code", product_code);
            }

            Example.Criteria criteria2 = example.createCriteria();
            if (!StringUtils.isEmpty(context)) {
                criteria2.orLike("param_code", getLikeCondition(context));
                criteria2.orLike("param_name", getLikeCondition(context));
                criteria2.orLike("param_value", getLikeCondition(context));
                example.and(criteria2);
            }
            example.setOrderByClause("id desc");
            RowBounds rowBounds = new RowBounds(offset, limit);
            int total = pushParamMapper.selectCountByExample(example);

            List<PushParamInfo> pushParamInfos = pushParamMapper.selectByExampleAndRowBounds(example, rowBounds);
            dynamicAuth(zdhPermissionService, pushParamInfos);

            PageResult<List<PushParamInfo>> pageResult = new PageResult<>();
            pageResult.setTotal(total);
            pageResult.setRows(pushParamInfos);

            return ReturnInfo.buildSuccess(pageResult);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("模版参数配置列表分页查询失败", e);
        }
    }

    /**
     * 模版参数配置新增/编辑首页
     */
    @RequestMapping(value = "/push_param_add_index", method = RequestMethod.GET)
    public String push_param_add_index() {
        return "push/push_param_add_index";
    }

    /**
     * 模版参数配置明细
     */
    @SentinelResource(value = "push_param_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_param_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PushParamInfo> push_param_detail(String id) {
        try {
            PushParamInfo pushParamInfo = pushParamMapper.selectByPrimaryKey(id);
            checkAttrPermissionByProduct(zdhPermissionService, pushParamInfo.getProduct_code(), getAttrSelect());
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", pushParamInfo);
        } catch (Exception e) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 模版参数配置新增
     */
    @SentinelResource(value = "push_param_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_param_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    @Transactional(propagation = Propagation.NESTED)
    public ReturnInfo<PushParamInfo> push_param_add(PushParamInfo pushParamInfo) {
        try {
            pushParamInfo.setId(SnowflakeIdWorker.getInstance().nextId() + "");
            pushParamInfo.setOwner(getOwner());
            pushParamInfo.setIs_delete(Const.NOT_DELETE);
            pushParamInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
            pushParamInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));

            checkAttrPermissionByProduct(zdhPermissionService, pushParamInfo.getProduct_code(), getAttrAdd());

            // 检查param_code是否重复
            if (checkParamCode(pushParamInfo.getParam_code())) {
                return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "参数编码[" + pushParamInfo.getParam_code() + "]已存在", null);
            }

            pushParamMapper.insertSelective(pushParamInfo);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "新增成功", pushParamInfo);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "新增失败", e);
        }
    }

    /**
     * 模版参数配置更新
     */
    @SentinelResource(value = "push_param_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_param_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    @Transactional(propagation = Propagation.NESTED)
    public ReturnInfo<PushParamInfo> push_param_update(PushParamInfo pushParamInfo) {
        try {
            PushParamInfo oldPushParamInfo = pushParamMapper.selectByPrimaryKey(pushParamInfo.getId());

            checkAttrPermissionByProduct(zdhPermissionService, pushParamInfo.getProduct_code(), getAttrEdit());
            checkAttrPermissionByProduct(zdhPermissionService, oldPushParamInfo.getProduct_code(), getAttrEdit());

            // 检查param_code是否重复(排除自身)
            if (checkParamCodeExcludeId(pushParamInfo.getParam_code(), pushParamInfo.getId())) {
                return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "参数编码[" + pushParamInfo.getParam_code() + "]已存在", null);
            }

            pushParamInfo.setCreate_time(oldPushParamInfo.getCreate_time());
            pushParamInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
            pushParamInfo.setIs_delete(Const.NOT_DELETE);
            pushParamMapper.updateByPrimaryKeySelective(pushParamInfo);

            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", pushParamInfo);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }

    /**
     * 模版参数配置删除
     */
    @SentinelResource(value = "push_param_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_param_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    @Transactional(propagation = Propagation.NESTED)
    public ReturnInfo push_param_delete(String[] ids) {
        try {
            checkAttrPermissionByProductAndDimGroup(zdhPermissionService, pushParamMapper, pushParamMapper.getTable(), ids, getAttrDel());
            pushParamMapper.deleteLogicByIds(pushParamMapper.getTable(), ids, new Timestamp(System.currentTimeMillis()));
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e.getMessage());
        }
    }

    /**
     * 检查参数编码是否已存在
     */
    private boolean checkParamCode(String paramCode) {
        Example example = new Example(PushParamInfo.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("param_code", paramCode);
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        int count = pushParamMapper.selectCountByExample(example);
        return count > 0;
    }

    /**
     * 检查参数编码是否已存在(排除指定ID)
     */
    private boolean checkParamCodeExcludeId(String paramCode, String excludeId) {
        Example example = new Example(PushParamInfo.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("param_code", paramCode);
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        criteria.andNotEqualTo("id", excludeId);
        int count = pushParamMapper.selectCountByExample(example);
        return count > 0;
    }
}
