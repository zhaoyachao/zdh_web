package com.zyc.zdh.controller.zdhpush;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.controller.BaseController;
import com.zyc.zdh.dao.primary.WechatMapper;
import com.zyc.zdh.dao.primary.WechatSignalEnumMapper;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.entity.WechatSignalEnum;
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
 * 信令枚举管理服务
 */
@Controller
public class WechatSignalEnumController extends BaseController {

    @Autowired
    private WechatMapper wechatMapper;
    @Autowired
    private WechatSignalEnumMapper wechatSignalEnumMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;

    /**
     * 信令枚举列表首页
     * @return
     */
    @RequestMapping(value = "/wechat_signal_enum_index", method = RequestMethod.GET)
    public String wechat_signal_enum_index() {
        return "push/wechat_signal_enum_index";
    }

    /**
     * 信令枚举分页列表
     * @param context 关键字
     * @param product_code 产品code
     * @param wechat_channel 服务号
     * @param limit 分页大小
     * @param offset 分页下标
     * @return
     */
    @SentinelResource(value = "wechat_signal_enum_list_by_page", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_signal_enum_list_by_page", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<PageResult<List<WechatSignalEnum>>> wechat_signal_enum_list_by_page(String context, String product_code, String wechat_channel, int limit, int offset) {
        try{
            Example example=new Example(WechatSignalEnum.class);
            Example.Criteria criteria=example.createCriteria();
            criteria.andEqualTo("is_delete", Const.NOT_DELETE);
            criteria.andIn("wechat_channel", getWechatChannelList(wechatMapper, zdhPermissionService));

            if(!StringUtils.isEmpty(product_code)){
                criteria.andEqualTo("product_code", product_code);
            }
            if(!StringUtils.isEmpty(wechat_channel)){
                criteria.andEqualTo("wechat_channel", wechat_channel);
            }

            Example.Criteria criteria2=example.createCriteria();
            if(!StringUtils.isEmpty(context)){
                criteria2.orLike("signal_code", getLikeCondition(context));
                criteria2.orLike("signal_name", getLikeCondition(context));
                example.and(criteria2);
            }
            example.setOrderByClause("id desc");
            RowBounds rowBounds=new RowBounds(offset,limit);
            int total = wechatSignalEnumMapper.selectCountByExample(example);

            List<WechatSignalEnum> list = wechatSignalEnumMapper.selectByExampleAndRowBounds(example, rowBounds);
            dynamicAuth(zdhPermissionService, list);

            PageResult<List<WechatSignalEnum>> pageResult=new PageResult<>();
            pageResult.setTotal(total);
            pageResult.setRows(list);

            return ReturnInfo.buildSuccess(pageResult);
        }catch(Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("信令枚举列表查询失败", e);
        }
    }

    /**
     * 信令枚举新增首页
     * @return
     */
    @RequestMapping(value = "/wechat_signal_enum_add_index", method = RequestMethod.GET)
    public String wechat_signal_enum_add_index() {
        return "push/wechat_signal_enum_add_index";
    }

    /**
     * 信令枚举明细
     * @param id 主键ID
     * @return
     */
    @SentinelResource(value = "wechat_signal_enum_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_signal_enum_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<WechatSignalEnum> wechat_signal_enum_detail(String id) {
        try {
            WechatSignalEnum wechatSignalEnum = wechatSignalEnumMapper.selectByPrimaryKey(id);
            checkAttrPermissionByProduct(zdhPermissionService, wechatSignalEnum.getProduct_code(), getAttrSelect());
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "查询成功", wechatSignalEnum);
        } catch (Exception e) {
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "查询失败", e);
        }
    }

    /**
     * 信令枚举新增
     * @param wechatSignalEnum
     * @return
     */
    @SentinelResource(value = "wechat_signal_enum_add", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_signal_enum_add", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    @Transactional(propagation= Propagation.NESTED)
    public ReturnInfo<WechatSignalEnum> wechat_signal_enum_add(WechatSignalEnum wechatSignalEnum) {
        try {
            wechatSignalEnum.setIs_delete(Const.NOT_DELETE);
            wechatSignalEnum.setOwner(getOwner());
            wechatSignalEnum.setCreate_time(new Timestamp(System.currentTimeMillis()));
            wechatSignalEnum.setUpdate_time(new Timestamp(System.currentTimeMillis()));

            checkAttrPermissionByProduct(zdhPermissionService, wechatSignalEnum.getProduct_code(), getAttrAdd());

            wechatSignalEnumMapper.insertSelective(wechatSignalEnum);
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "新增成功", wechatSignalEnum);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "新增失败", e);
        }
    }

    /**
     * 信令枚举更新
     * @param wechatSignalEnum
     * @return
     */
    @SentinelResource(value = "wechat_signal_enum_update", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_signal_enum_update", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    @Transactional(propagation= Propagation.NESTED)
    public ReturnInfo<WechatSignalEnum> wechat_signal_enum_update(WechatSignalEnum wechatSignalEnum) {
        try {
            WechatSignalEnum old = wechatSignalEnumMapper.selectByPrimaryKey(wechatSignalEnum.getId());

            checkAttrPermissionByProduct(zdhPermissionService, old.getProduct_code(), getAttrEdit());
            checkAttrPermissionByProduct(zdhPermissionService, wechatSignalEnum.getProduct_code(), getAttrEdit());

            wechatSignalEnum.setCreate_time(old.getCreate_time());
            wechatSignalEnum.setOwner(old.getOwner());
            wechatSignalEnum.setUpdate_time(new Timestamp(System.currentTimeMillis()));
            wechatSignalEnum.setIs_delete(Const.NOT_DELETE);
            wechatSignalEnumMapper.updateByPrimaryKeySelective(wechatSignalEnum);

            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", wechatSignalEnum);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "更新失败", e);
        }
    }

    /**
     * 信令枚举删除
     * @param ids
     * @return
     */
    @SentinelResource(value = "wechat_signal_enum_delete", blockHandler = "handleReturn")
    @RequestMapping(value = "/wechat_signal_enum_delete", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    @Transactional(propagation= Propagation.NESTED)
    public ReturnInfo wechat_signal_enum_delete(String[] ids) {
        try {
            List<WechatSignalEnum> list = wechatSignalEnumMapper.selectObjectByIds(wechatSignalEnumMapper.getTable(), ids);
            Set<String> collect = list.stream().map(item -> item.getProduct_code()).collect(Collectors.toSet());
            for (String pc : collect){
                checkAttrPermissionByProduct(zdhPermissionService, pc, getAttrDel());
            }
            wechatSignalEnumMapper.deleteLogicByIds(wechatSignalEnumMapper.getTable(), ids, new Timestamp(System.currentTimeMillis()));
            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "删除成功", null);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "删除失败", e.getMessage());
        }
    }
}
