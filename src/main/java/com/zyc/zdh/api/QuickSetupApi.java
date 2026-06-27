package com.zyc.zdh.api;

import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.service.QuickSetupService;
import com.zyc.zdh.util.LogUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.HashMap;
import java.util.Map;
@Controller("quickSetupApi")
@RequestMapping("api")
public class QuickSetupApi {
    @Autowired
    private QuickSetupService quickSetupService;

    /**
     * 一站式生成账号信息
     * 一次调用完成：创建产品 → 复制默认产品的资源/角色/维度 → 创建用户组 → 创建账号并绑定角色
     *
     * 请求体示例：
     *
     * @return 创建结果
     */
    @RequestMapping(value = "/create_account", method = RequestMethod.POST, produces = "application/json;charset=UTF-8")
    @ResponseBody
    @Transactional(propagation = Propagation.NESTED)
    public ReturnInfo<Object> createAccount(String email) {
        Map<String, Object> result = new HashMap<>();
        try {
            if(StringUtils.isEmpty(email)){
                throw new Exception("邮箱为空");
            }

            quickSetupService.quickCreateAccount(email);

            return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "一站式创建成功", result);
        } catch (Exception e) {
            LogUtil.error(this.getClass(), e);
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "创建失败: " + e.getMessage(), e);
        }
    }
}
