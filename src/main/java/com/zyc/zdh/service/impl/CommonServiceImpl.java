package com.zyc.zdh.service.impl;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.CrowdFileMapper;
import com.zyc.zdh.dao.primary.CrowdRuleMapper;
import com.zyc.zdh.entity.CrowdFileInfo;
import com.zyc.zdh.entity.CrowdRuleInfo;
import com.zyc.zdh.entity.PermissionDimensionValueInfo;
import com.zyc.zdh.service.BaseService;
import com.zyc.zdh.service.CommonService;
import com.zyc.zdh.service.ZdhPermissionService;
import com.zyc.zdh.util.Const;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tk.mybatis.mapper.entity.Example;

import java.util.List;

/**
 * 智能营销-配置策略公共业务服务实现
 */
@Service
public class CommonServiceImpl extends BaseService implements CommonService {

    @Autowired
    private CrowdRuleMapper crowdRuleMapper;
    @Autowired
    private CrowdFileMapper crowdFileMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;

    @Override
    public CrowdRuleInfo selectCrowdRuleById(String id) throws Exception {
        CrowdRuleInfo crowdRuleInfo = crowdRuleMapper.selectByPrimaryKey(id);
        return crowdRuleInfo;
    }

    @Override
    public List<CrowdFileInfo> listCrowdFilesByOwner(UserContext ctx, String product_code) throws Exception {
        Example example=new Example(CrowdFileInfo.class);
        Example.Criteria criteria=example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        criteria.andEqualTo("owner", ctx.getOwner());
        if(!StringUtils.isEmpty(product_code)){
            criteria.andEqualTo("product_code", product_code);
        }

        List<CrowdFileInfo> crowdFileInfos = crowdFileMapper.selectByExample(example);

        return crowdFileInfos;
    }

    @Override
    public List<PermissionDimensionValueInfo> getDimGroup(UserContext ctx, String product_code) throws Exception {
        String owner = ctx.getOwner();
        String pCode = StringUtils.isNotEmpty(product_code) ? product_code : ctx.getProductCode();
        List<PermissionDimensionValueInfo> result = zdhPermissionService.get_dim_group(pCode, ctx.getOwner(), ctx.getUserGroup());

        return result;
    }

    @Override
    public List<PermissionDimensionValueInfo> getDimProduct(UserContext ctx) throws Exception {
        String owner = ctx.getOwner();
        List<PermissionDimensionValueInfo> result = zdhPermissionService.get_dim_product(ctx.getProductCode(), ctx.getOwner(), ctx.getUserGroup());

        return result;
    }
}
