package com.zyc.zdh.service;

public abstract class BaseService {
    /**
     * 返回 %conditon% 格式(按BaseController.getLikeCondition原语义复刻)
     * @param condition
     * @return
     */
    protected String getLikeCondition(String condition) {
        return "%" + condition + "%";
    }
}
