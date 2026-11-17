package com.zyc.zdh.context;

/**
 * 用户上下文
 * 封装当前操作用户的账号及相关信息, 用于service层数据权限校验, 解除对Web会话的依赖
 */
public class UserContext {

    /**
     * 用户账号
     */
    private final String owner;

    /**
     * 用户当前产品code
     */
    private final String productCode;

    /**
     * 用户所在组
     */
    private final String userGroup;

    /**
     * 是否超级管理员(角色code=super_admin)
     */
    private final boolean admin;

    public UserContext(String owner, String productCode, String userGroup, boolean admin) {
        this.owner = owner;
        this.productCode = productCode;
        this.userGroup = userGroup;
        this.admin = admin;
    }

    public String getOwner() {
        return owner;
    }

    public String getProductCode() {
        return productCode;
    }

    public String getUserGroup() {
        return userGroup;
    }

    public boolean isAdmin() {
        return admin;
    }
}
