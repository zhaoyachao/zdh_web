package com.zyc.zdh.service;

import org.apache.commons.lang3.StringUtils;

public abstract class BaseService {
    /**
     * 返回 %conditon% 格式(按BaseController.getLikeCondition原语义复刻)
     * @param condition
     * @return
     */
    protected String getLikeCondition(String condition) {
        if(StringUtils.isEmpty(condition)){
            return null;
        }
        return "%" + condition + "%";
    }
}
