package com.zyc.zdh.service.impl;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.WechatQrcodeMapper;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.RETURN_CODE;
import com.zyc.zdh.entity.ReturnInfo;
import com.zyc.zdh.entity.UserAndGroupPermissionDimensionValueInfo;
import com.zyc.zdh.entity.WechatQrcodeInfo;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.pushx.PushxWechatQrcodeService;
import com.zyc.zdh.pushx.entity.WechatQrcodeResponse;
import com.zyc.zdh.service.WechatQrcodeService;
import com.zyc.zdh.service.ZdhPermissionService;
import com.zyc.zdh.util.Const;
import com.zyc.zdh.util.ImageUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.session.RowBounds;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import tk.mybatis.mapper.entity.Example;

import java.net.URLEncoder;
import java.sql.Timestamp;
import java.util.List;
import java.util.Map;

/**
 * 微信二维码信息表业务服务实现
 */
@Service
public class WechatQrcodeServiceImpl implements WechatQrcodeService {

    /** 数据权限过滤:无权限时用于占位过滤的值(不存在的维度值,保证查询结果为空) */
    private static final String PERM_FILTER_NONE = "-1";

    @Autowired
    private WechatQrcodeMapper wechatQrcodeMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;
    @Autowired
    private PushxWechatQrcodeService pushxWechatQrcodeService;

    @Override
    public List<WechatQrcodeInfo> list(UserContext ctx, String context, String product_code) throws Exception {
        Example example=new Example(WechatQrcodeInfo.class);
        Example.Criteria criteria=example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        dynamicPermissionByProduct(ctx, criteria);

        if(!StringUtils.isEmpty(product_code)){
            criteria.andEqualTo("product_code", product_code);
        }

        Example.Criteria criteria2=example.createCriteria();
        if(!StringUtils.isEmpty(context)){
            criteria2.orLike("qrcode", getLikeCondition(context));
            criteria2.orLike("qrcode_name", getLikeCondition(context));
            example.and(criteria2);
        }
        example.setOrderByClause("id desc");
        List<WechatQrcodeInfo> wechatQrcodeInfos = wechatQrcodeMapper.selectByExample(example);
        zdhPermissionService.dynamicAuth(ctx, wechatQrcodeInfos);

        return wechatQrcodeInfos;
    }

    @Override
    public PageResult<List<WechatQrcodeInfo>> listByPage(UserContext ctx, String context, String product_code,
                                                         int limit, int offset) throws Exception {
        Example example=new Example(WechatQrcodeInfo.class);
        Example.Criteria criteria=example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);

        dynamicPermissionByProduct(ctx, criteria);

        if(!StringUtils.isEmpty(product_code)){
            criteria.andEqualTo("product_code", product_code);
        }

        Example.Criteria criteria2=example.createCriteria();
        if(!StringUtils.isEmpty(context)){
            criteria2.orLike("qrcode", getLikeCondition(context));
            criteria2.orLike("qrcode_name", getLikeCondition(context));
            example.and(criteria2);
        }
        example.setOrderByClause("id desc");
        RowBounds rowBounds=new RowBounds(offset,limit);
        int total = wechatQrcodeMapper.selectCountByExample(example);

        List<WechatQrcodeInfo> wechatQrcodeInfos = wechatQrcodeMapper.selectByExampleAndRowBounds(example, rowBounds);
        zdhPermissionService.dynamicAuth(ctx, wechatQrcodeInfos);

        PageResult<List<WechatQrcodeInfo>> pageResult=new PageResult<>();
        pageResult.setTotal(total);
        pageResult.setRows(wechatQrcodeInfos);

        return pageResult;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public ReturnInfo<WechatQrcodeInfo> customAdd(UserContext ctx, String id, MultipartFile jar_files) throws Exception {
        WechatQrcodeInfo wechatQrcodeInfo = wechatQrcodeMapper.selectByPrimaryKey(id);

        checkAttrPermissionByProduct(ctx, wechatQrcodeInfo.getProduct_code(), Const.ATTR_ACTIONS_EDIT);

        String imageBase64 = ImageUtils.fileToBase64(jar_files);
        if(StringUtils.isEmpty(imageBase64)){
            return ReturnInfo.build(RETURN_CODE.FAIL.getCode(), "图片转换失败", null);
        }
        wechatQrcodeInfo.setQrcode_custom_image(imageBase64);
        wechatQrcodeInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        wechatQrcodeMapper.updateByPrimaryKeySelective(wechatQrcodeInfo);

        return ReturnInfo.build(RETURN_CODE.SUCCESS.getCode(), "更新成功", wechatQrcodeInfo);
    }

    @Override
    public WechatQrcodeInfo detail(UserContext ctx, String id) throws Exception {
        WechatQrcodeInfo wechatQrcodeInfo = wechatQrcodeMapper.selectByPrimaryKey(id);
        checkAttrPermissionByProduct(ctx, wechatQrcodeInfo.getProduct_code(), Const.ATTR_ACTIONS_SELECT);
        return wechatQrcodeInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public WechatQrcodeInfo update(UserContext ctx, WechatQrcodeInfo wechatQrcodeInfo) throws Exception {

        WechatQrcodeInfo oldWechatQrcodeInfo = wechatQrcodeMapper.selectByPrimaryKey(wechatQrcodeInfo.getId());

        checkAttrPermissionByProduct(ctx, wechatQrcodeInfo.getProduct_code(), Const.ATTR_ACTIONS_EDIT);
        checkAttrPermissionByProduct(ctx, oldWechatQrcodeInfo.getProduct_code(), Const.ATTR_ACTIONS_EDIT);


        wechatQrcodeInfo.setCreate_time(oldWechatQrcodeInfo.getCreate_time());
        wechatQrcodeInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        wechatQrcodeInfo.setIs_delete(Const.NOT_DELETE);
        wechatQrcodeMapper.updateByPrimaryKeySelective(wechatQrcodeInfo);

        return wechatQrcodeInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public WechatQrcodeInfo add(UserContext ctx, WechatQrcodeInfo wechatQrcodeInfo) throws Exception {
        wechatQrcodeInfo.setId(SnowflakeIdWorker.getInstance().nextId()+"");
        wechatQrcodeInfo.setOwner(ctx.getOwner());
        wechatQrcodeInfo.setIs_delete(Const.NOT_DELETE);
        wechatQrcodeInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
        wechatQrcodeInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));

        checkAttrPermissionByProduct(ctx, wechatQrcodeInfo.getProduct_code(), Const.ATTR_ACTIONS_ADD);
        wechatQrcodeMapper.insertSelective(wechatQrcodeInfo);
        return wechatQrcodeInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void delete(UserContext ctx, String[] ids) throws Exception {
        zdhPermissionService.checkAttrPermissionByIds(ctx, wechatQrcodeMapper, wechatQrcodeMapper.getTable(), ids, Const.ATTR_ACTIONS_DEL);
        wechatQrcodeMapper.deleteLogicByIds(wechatQrcodeMapper.getTable(),ids, new Timestamp(System.currentTimeMillis()));
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void cloudEdit(UserContext ctx, String id) throws Exception {
        WechatQrcodeInfo wechatQrcodeInfo = wechatQrcodeMapper.selectByPrimaryKey(id);
        checkAttrPermissionByProduct(ctx, wechatQrcodeInfo.getProduct_code(), Const.ATTR_ACTIONS_SELECT);

        WechatQrcodeResponse qrcodeResponse = pushxWechatQrcodeService.createQrcode(wechatQrcodeInfo);

        if(qrcodeResponse.isSuccess()){
            if(qrcodeResponse.getData().getExpire_seconds() != null){
                wechatQrcodeInfo.setExpire_seconds(String.valueOf(qrcodeResponse.getData().getExpire_seconds()));
                wechatQrcodeInfo.setExpire_time(new Timestamp(System.currentTimeMillis() + qrcodeResponse.getData().getExpire_seconds() * 1000));
            }
            wechatQrcodeInfo.setTicket(qrcodeResponse.getData().getTicket());
            wechatQrcodeInfo.setUrl(qrcodeResponse.getData().getUrl());
            String encodedTicket = URLEncoder.encode(qrcodeResponse.getData().getTicket(), Const.UTF_8).replaceAll("\\+", "%20");
            String imageUrl = "https://mp.weixin.qq.com/cgi-bin/showqrcode?ticket=" + encodedTicket;
            String image = ImageUtils.urlToBase64(imageUrl);
            wechatQrcodeInfo.setQrcode_image(image);
            wechatQrcodeInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
            wechatQrcodeMapper.updateByPrimaryKeySelective(wechatQrcodeInfo);
        }
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void cloudAppEdit(UserContext ctx, String id) throws Exception {
        WechatQrcodeInfo wechatQrcodeInfo = wechatQrcodeMapper.selectByPrimaryKey(id);
        checkAttrPermissionByProduct(ctx, wechatQrcodeInfo.getProduct_code(), Const.ATTR_ACTIONS_SELECT);

        //判断状态是否可以修改规则1:生成二维码,2:规则创建,3:规则发布
        if(wechatQrcodeInfo.getStatus().equals("3")){
            throw new Exception("二维码规则已发布，无法修改");
        }

        WechatQrcodeResponse qrcodeResponse = pushxWechatQrcodeService.qrcodeJumpAdd(wechatQrcodeInfo);

        if(qrcodeResponse.isSuccess()){
            wechatQrcodeInfo.setStatus("2");
            wechatQrcodeInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
            wechatQrcodeMapper.updateByPrimaryKeySelective(wechatQrcodeInfo);
            return;
        }
        throw new Exception("新建失败: "+qrcodeResponse.getMsg());
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void cloudAppPublish(UserContext ctx, String id) throws Exception {
        WechatQrcodeInfo wechatQrcodeInfo = wechatQrcodeMapper.selectByPrimaryKey(id);
        checkAttrPermissionByProduct(ctx, wechatQrcodeInfo.getProduct_code(), Const.ATTR_ACTIONS_SELECT);

        WechatQrcodeResponse qrcodeResponse = pushxWechatQrcodeService.qrcodeJumpPublish(wechatQrcodeInfo);

        if(qrcodeResponse.isSuccess()){
            wechatQrcodeInfo.setStatus("3");
            wechatQrcodeInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
            wechatQrcodeMapper.updateByPrimaryKeySelective(wechatQrcodeInfo);
            return;
        }
        throw new Exception("发布失败: "+qrcodeResponse.getMsg());
    }

    /**
     * 通过归属产品控制数据权限
     * @param ctx 用户上下文
     * @param criteria
     * @throws Exception
     */
    private void dynamicPermissionByProduct(UserContext ctx, Example.Criteria criteria) throws Exception {

        //根据账号,查询归属产品
        UserAndGroupPermissionDimensionValueInfo dim_permission = zdhPermissionService.get_dim_permission(ctx.getProductCode(), ctx.getOwner(), ctx.getUserGroup());

        List<String> dim_products = dim_permission.getDim_products();
        if(dim_products != null && dim_products.size() == 0){
            dim_products.add(PERM_FILTER_NONE);
        }
        criteria.andIn("product_code", dim_products);
    }

    /**
     * 通过指定产品校验是否有对应(增,删,改,查)权限
     * @param ctx 用户上下文
     * @param product_code
     * @param actions
     * @throws Exception
     */
    private void checkAttrPermissionByProduct(UserContext ctx, String product_code, String[] actions) throws Exception {
        if(StringUtils.isEmpty(product_code)){
            throw new Exception("产品code为空");
        }
        Map<String, List<String>> dims = zdhPermissionService.dynamicPermissionByProductAndGroup(ctx);
        if(!dims.get("product_codes").contains(product_code)){
            throw new Exception("无产品权限,产品code: "+product_code);
        }


        //检查是否有维度对应自定义权限(增,删,改,审批等)
        Map<String, Map<String, String>> dim_product_attrs = zdhPermissionService.get_dim_value_attr_by_user_account(ctx.getProductCode(),ctx.getOwner(),ctx.getUserGroup(), "dim_product");
        for (String action: actions){
            if(action.equalsIgnoreCase("select")){
                continue;
            }
            if(!dim_product_attrs.containsKey(product_code)){
                throw new Exception("无归属产品权限,归属产品code: "+product_code);
            }
            if(!dim_product_attrs.get(product_code).containsKey(action) || !dim_product_attrs.get(product_code).get(action).equalsIgnoreCase("true")){
                throw new Exception("归属产品code: "+product_code+", 无"+action+"权限");
            }
        }

    }

    /**
     * 返回 %conditon% 格式
     * @param condition
     * @return
     */
    private String getLikeCondition(String condition){
        return "%"+condition+"%";
    }
}
