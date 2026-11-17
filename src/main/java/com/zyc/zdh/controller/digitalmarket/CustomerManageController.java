package com.zyc.zdh.controller.digitalmarket;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.zyc.zdh.controller.BaseController;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.service.CustomerManageService;
import com.zyc.zdh.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.Collection;

/**
 * 智能营销-客户管理
 * 负责会话信息构建与请求转发, 数据权限校验与业务逻辑下沉至CustomerManageService
 */
@Controller
public class CustomerManageController extends BaseController {

    @Autowired
    private CustomerManageService customerManageService;

    /**
     * 客户画像首页
     * @return
     */
    @RequestMapping(value = "/customer_portrait_index", method = RequestMethod.GET)
    public String label_index() {

        return "digitalmarket/customer_portrait_index";
    }

    /**
     * 客户画像明细
     * @param product_code 产品
     * @param uid 用户id
     * @return
     */
    @SentinelResource(value = "customer_portrait_detail", blockHandler = "handleReturn")
    @RequestMapping(value = "/customer_portrait_detail", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ReturnInfo<Collection<Object>> variable_detail(String product_code, String uid) {
        try{
            Collection<Object> result = customerManageService.selectVariableDetail(userContext(), product_code, uid);
            return ReturnInfo.buildSuccess(result);
        }catch (Exception e){
            LogUtil.error(this.getClass(), e);
            return ReturnInfo.buildError("变量查询失败", e);
        }
    }

}
