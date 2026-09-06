package com.zyc.zdh.controller.zdhpush;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.controller.BaseController;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.PushSceneExecLog;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.util.Const;
import com.zyc.zdh.service.ZdhPermissionService;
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
import com.zyc.zdh.dao.primary.PushSceneExecLogMapper;


import java.sql.Timestamp;
import java.util.Date;
import java.util.List;

/**
 * 场景推送配置表服务
 *
 * 使用权限控制需要PushSceneExecLog 继承BaseProductAuthInfo 或者 BaseProductAndDimGroupAuthInfo
 */
@Controller
public class PushSceneExecLogController extends BaseController {

    @Autowired
    private PushSceneExecLogMapper pushSceneExecLogMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;

    /**
     * 场景推送配置表列表首页
     * @return
     */
    @RequestMapping(value = "/push_scene_exec_log_index", method = RequestMethod.GET)
    public String push_scene_exec_log_index() {

        return "push/push_scene_exec_log_index";
    }

    /**
     * 场景推送配置表列表
     * @param context 关键字
     * @param product_code 产品
     * @return
     */
    @SentinelResource(value = "push_scene_exec_log_list", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_scene_exec_log_list", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<List<PushSceneExecLog>> push_scene_exec_log_list(String context, String product_code) {
        try{
            Example example=new Example(PushSceneExecLog.class);
            Example.Criteria criteria=example.createCriteria();
            criteria.andEqualTo("is_delete", Const.NOT_DELETE);
            //dynamicPermissionByProductAndGroup(zdhPermissionService, criteria);
            dynamicPermissionByProduct(zdhPermissionService, criteria);

            if(!StringUtils.isEmpty(product_code)){
                criteria.andEqualTo("product_code", product_code);
            }

            Example.Criteria criteria2=example.createCriteria();
            if(!StringUtils.isEmpty(context)){
                criteria2.orLike("context", getLikeCondition(context));
                example.and(criteria2);
            }
            example.setOrderByClause("id desc");
            List<PushSceneExecLog> pushSceneExecLogs = pushSceneExecLogMapper.selectByExample(example);
            dynamicAuth(zdhPermissionService, pushSceneExecLogs);

            return ReturnInfo.buildSuccess(pushSceneExecLogs);
        }catch(Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("场景推送配置表列表查询失败", e);
        }

    }


    /**
    * 场景推送配置表分页列表
    * @param context 关键字
    * @param product_code 产品code
    * @param limit 分页大小
    * @param offset 分页下标
    * @return
    */
    @SentinelResource(value = "push_scene_exec_log_list_by_page", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_scene_exec_log_list_by_page", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PageResult<List<PushSceneExecLog>>> push_scene_exec_log_list_by_page(String context,String product_code, int limit, int offset) {
        try{
            Example example=new Example(PushSceneExecLog.class);
            Example.Criteria criteria=example.createCriteria();
            criteria.andEqualTo("is_delete", Const.NOT_DELETE);

            //dynamicPermissionByProductAndGroup(zdhPermissionService, criteria);
            dynamicPermissionByProduct(zdhPermissionService, criteria);

            if(!StringUtils.isEmpty(product_code)){
                criteria.andEqualTo("product_code", product_code);
            }

            Example.Criteria criteria2=example.createCriteria();
            if(!StringUtils.isEmpty(context)){
                criteria2.orLike("context", getLikeCondition(context));
                example.and(criteria2);
            }
            example.setOrderByClause("id desc");
            RowBounds rowBounds=new RowBounds(offset,limit);
            int total = pushSceneExecLogMapper.selectCountByExample(example);

            List<PushSceneExecLog> pushSceneExecLogs = pushSceneExecLogMapper.selectByExampleAndRowBounds(example, rowBounds);
            dynamicAuth(zdhPermissionService, pushSceneExecLogs);

            PageResult<List<PushSceneExecLog>> pageResult=new PageResult<>();
            pageResult.setTotal(total);
            pageResult.setRows(pushSceneExecLogs);

            return ReturnInfo.buildSuccess(pageResult);
        }catch(Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("场景推送配置表列表分页查询失败", e);
        }

    }

    /**
     * 场景推送配置表新增首页
     * @return
     */
    @RequestMapping(value = "/push_scene_exec_log_add_index", method = RequestMethod.GET)
    public String push_scene_exec_log_add_index() {

        return "push/push_scene_exec_log_add_index";
    }

    /**
     * 场景推送配置表明细
     * @param id 主键ID
     * @return
     */
    @SentinelResource(value = "push_scene_exec_log_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_scene_exec_log_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PushSceneExecLog> push_scene_exec_log_detail(String id) {
        try {
            PushSceneExecLog pushSceneExecLog = pushSceneExecLogMapper.selectByPrimaryKey(id);
            //checkAttrPermissionByProductAndDimGroup(zdhPermissionService,  pushSceneExecLog.getProduct_code(), pushSceneExecLog.getDim_group(), getAttrSelect());
            checkAttrPermissionByProduct(zdhPermissionService,  pushSceneExecLog.getProduct_code(), getAttrSelect());
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", pushSceneExecLog);
        } catch (Exception e) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 场景推送配置表更新
     * @param pushSceneExecLog
     * @return
     */
    @SentinelResource(value = "push_scene_exec_log_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_scene_exec_log_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    @Transactional(propagation= Propagation.NESTED)
    public ReturnInfo<PushSceneExecLog> push_scene_exec_log_update(PushSceneExecLog pushSceneExecLog) {
        try {

            PushSceneExecLog oldPushSceneExecLog = pushSceneExecLogMapper.selectByPrimaryKey(pushSceneExecLog.getId());

            //checkAttrPermissionByProductAndDimGroup(zdhPermissionService, pushSceneExecLog.getProduct_code(), pushSceneExecLog.getDim_group(), getAttrEdit());
            //checkAttrPermissionByProductAndDimGroup(zdhPermissionService, oldPushSceneExecLog.getProduct_code(), oldPushSceneExecLog.getDim_group(), getAttrEdit());
            checkAttrPermissionByProduct(zdhPermissionService, pushSceneExecLog.getProduct_code(), getAttrEdit());
            checkAttrPermissionByProduct(zdhPermissionService, oldPushSceneExecLog.getProduct_code(), getAttrEdit());


            pushSceneExecLog.setCreate_time(oldPushSceneExecLog.getCreate_time());
            pushSceneExecLog.setUpdate_time(new Timestamp(System.currentTimeMillis()));
            pushSceneExecLog.setIs_delete(Const.NOT_DELETE);
            pushSceneExecLogMapper.updateByPrimaryKeySelective(pushSceneExecLog);

            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", pushSceneExecLog);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }


    /**
     * 场景推送配置表新增
     * @param pushSceneExecLog
     * @return
     */
    @SentinelResource(value = "push_scene_exec_log_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_scene_exec_log_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    @Transactional(propagation= Propagation.NESTED)
    public ReturnInfo<PushSceneExecLog> push_scene_exec_log_add(PushSceneExecLog pushSceneExecLog) {
        try {
            pushSceneExecLog.setId(SnowflakeIdWorker.getInstance().nextId()+"");
            pushSceneExecLog.setOwner(getOwner());
            pushSceneExecLog.setIs_delete(Const.NOT_DELETE);
            pushSceneExecLog.setCreate_time(new Timestamp(System.currentTimeMillis()));
            pushSceneExecLog.setUpdate_time(new Timestamp(System.currentTimeMillis()));

            //checkAttrPermissionByProductAndDimGroup(zdhPermissionService, pushSceneExecLog.getProduct_code(), pushSceneExecLog.getDim_group(), getAttrAdd());
            checkAttrPermissionByProduct(zdhPermissionService, pushSceneExecLog.getProduct_code(), getAttrAdd());
            pushSceneExecLogMapper.insertSelective(pushSceneExecLog);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "新增成功", pushSceneExecLog);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "新增失败", e);
        }
    }

    /**
     * 场景推送配置表删除
     * @param ids
     * @return
     */
    @SentinelResource(value = "push_scene_exec_log_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/push_scene_exec_log_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    @Transactional(propagation= Propagation.NESTED)
    public ReturnInfo push_scene_exec_log_delete(String[] ids) {
        try {
            checkAttrPermissionByProductAndDimGroup(zdhPermissionService, pushSceneExecLogMapper, pushSceneExecLogMapper.getTable(), ids, getAttrDel());
            pushSceneExecLogMapper.deleteLogicByIds(pushSceneExecLogMapper.getTable(),ids, new Timestamp(System.currentTimeMillis()));
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e.getMessage());
        }
    }
}
