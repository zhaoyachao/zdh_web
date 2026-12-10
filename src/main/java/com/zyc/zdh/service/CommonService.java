package com.zyc.zdh.service;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.entity.CrowdFileInfo;
import com.zyc.zdh.entity.CrowdRuleInfo;
import com.zyc.zdh.entity.PermissionDimensionValueInfo;

import java.util.List;

/**
 * 智能营销-配置策略公共业务服务
 * 负责人群规则明细查询、当前用户人群文件列表查询、归属组与归属产品维度查询
 * 用户账号及相关信息通过UserContext传入
 */
public interface CommonService {

    /**
     * 根据id查询人群规则明细
     * @param id 主键ID
     * @return
     */
    CrowdRuleInfo selectCrowdRuleById(String id) throws Exception;

    /**
     * 查询当前用户未删除的人群文件列表
     * @param ctx 用户上下文
     * @param product_code 产品code
     * @return
     */
    List<CrowdFileInfo> listCrowdFilesByOwner(UserContext ctx, String product_code) throws Exception;

    /**
     * 获取用户绑定的归属组维度信息
     * @param ctx 用户上下文
     * @param product_code 产品code(为空时取用户当前产品code)
     * @return
     */
    List<PermissionDimensionValueInfo> getDimGroup(UserContext ctx, String product_code) throws Exception;

    /**
     * 获取用户绑定的归属产品维度信息
     * @param ctx 用户上下文
     * @return
     */
    List<PermissionDimensionValueInfo> getDimProduct(UserContext ctx) throws Exception;
}
