package com.zyc.zdh.service.impl;

import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.WechatMediaMapper;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.entity.UserAndGroupPermissionDimensionValueInfo;
import com.zyc.zdh.entity.WechatMediaInfo;
import com.zyc.zdh.job.SnowflakeIdWorker;
import com.zyc.zdh.pushx.PushxQyWechatMediaService;
import com.zyc.zdh.pushx.PushxWechatMediaService;
import com.zyc.zdh.pushx.entity.WechatMediaResponse;
import com.zyc.zdh.service.WechatMediaService;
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

import java.sql.Timestamp;
import java.util.List;
import java.util.Map;

/**
 * 微信素材表业务服务实现
 */
@Service
public class WechatMediaServiceImpl implements WechatMediaService {

    /** 数据权限过滤:无权限时用于占位过滤的值(不存在的维度值,保证查询结果为空) */
    private static final String PERM_FILTER_NONE = "-1";

    @Autowired
    private WechatMediaMapper wechatMediaMapper;
    @Autowired
    private ZdhPermissionService zdhPermissionService;
    @Autowired
    private PushxWechatMediaService pushxWechatMediaService;
    @Autowired
    private PushxQyWechatMediaService pushxQyWechatMediaService;

    @Override
    public List<WechatMediaInfo> selectByParams(UserContext ctx, String context, String product_code, String dim_group) throws Exception {
        Example example=new Example(WechatMediaInfo.class);
        Example.Criteria criteria=example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);
        dynamicPermissionByProduct(ctx, criteria);

        if(!StringUtils.isEmpty(product_code)){
            criteria.andEqualTo("product_code", product_code);
        }
        if(!StringUtils.isEmpty(dim_group)){
            criteria.andEqualTo("dim_group", dim_group);
        }
        Example.Criteria criteria2=example.createCriteria();
        if(!StringUtils.isEmpty(context)){
            criteria2.orLike("media_name", getLikeCondition(context));
            criteria.orLike("media_desc", getLikeCondition(context));
            criteria.orLike("media_category", getLikeCondition(context));
            criteria.orLike("media_type", getLikeCondition(context));
            criteria.orLike("media_id", getLikeCondition(context));
            criteria.orLike("title", getLikeCondition(context));

            example.and(criteria2);
        }
        example.setOrderByClause("id desc");
        List<WechatMediaInfo> wechatMediaInfos = wechatMediaMapper.selectByExample(example);
        zdhPermissionService.dynamicAuth(ctx, wechatMediaInfos);

        return wechatMediaInfos;
    }

    @Override
    public PageResult<List<WechatMediaInfo>> selectByParamsByPage(UserContext ctx, String context, String product_code, String dim_group, int limit, int offset) throws Exception {
        Example example=new Example(WechatMediaInfo.class);
        Example.Criteria criteria=example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);

        dynamicPermissionByProduct(ctx, criteria);

        if(!StringUtils.isEmpty(product_code)){
            criteria.andEqualTo("product_code", product_code);
        }
        if(!StringUtils.isEmpty(dim_group)){
            criteria.andEqualTo("dim_group", dim_group);
        }

        Example.Criteria criteria2=example.createCriteria();
        if(!StringUtils.isEmpty(context)){
            criteria2.orLike("media_name", getLikeCondition(context));
            criteria.orLike("media_desc", getLikeCondition(context));
            criteria.orLike("media_category", getLikeCondition(context));
            criteria.orLike("media_type", getLikeCondition(context));
            criteria.orLike("media_id", getLikeCondition(context));
            criteria.orLike("title", getLikeCondition(context));
            example.and(criteria2);
        }
        example.setOrderByClause("id desc");
        RowBounds rowBounds=new RowBounds(offset,limit);
        int total = wechatMediaMapper.selectCountByExample(example);

        List<WechatMediaInfo> wechatMediaInfos = wechatMediaMapper.selectByExampleAndRowBounds(example, rowBounds);
        zdhPermissionService.dynamicAuth(ctx, wechatMediaInfos);

        PageResult<List<WechatMediaInfo>> pageResult=new PageResult<>();
        pageResult.setTotal(total);
        pageResult.setRows(wechatMediaInfos);

        return pageResult;
    }

    @Override
    public WechatMediaInfo selectById(UserContext ctx, String id) throws Exception {
        WechatMediaInfo wechatMediaInfo = wechatMediaMapper.selectByPrimaryKey(id);
        checkAttrPermissionByProduct(ctx, wechatMediaInfo.getProduct_code(), Const.ATTR_ACTIONS_SELECT);
        return wechatMediaInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public WechatMediaInfo update(UserContext ctx, WechatMediaInfo wechatMediaInfo) throws Exception {

        WechatMediaInfo oldWechatMediaInfo = wechatMediaMapper.selectByPrimaryKey(wechatMediaInfo.getId());

        checkAttrPermissionByProduct(ctx, wechatMediaInfo.getProduct_code(), Const.ATTR_ACTIONS_EDIT);
        checkAttrPermissionByProduct(ctx, oldWechatMediaInfo.getProduct_code(), Const.ATTR_ACTIONS_EDIT);

        oldWechatMediaInfo.setMedia_name(wechatMediaInfo.getMedia_name());
        oldWechatMediaInfo.setMedia_desc(wechatMediaInfo.getMedia_desc());

        oldWechatMediaInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        wechatMediaInfo.setIs_delete(Const.NOT_DELETE);
        wechatMediaMapper.updateByPrimaryKeySelective(wechatMediaInfo);

        return wechatMediaInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public WechatMediaInfo add(UserContext ctx, WechatMediaInfo wechatMediaInfo, MultipartFile jar_files) throws Exception {
        wechatMediaInfo.setId(SnowflakeIdWorker.getInstance().nextId()+"");
        wechatMediaInfo.setOwner(ctx.getOwner());
        wechatMediaInfo.setIs_delete(Const.NOT_DELETE);
        wechatMediaInfo.setCreate_time(new Timestamp(System.currentTimeMillis()));
        wechatMediaInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));

        String base64Str = ImageUtils.fileToBase64(jar_files, true);
        wechatMediaInfo.setMedia_str(base64Str);

        checkAttrPermissionByProduct(ctx, wechatMediaInfo.getProduct_code(), Const.ATTR_ACTIONS_ADD);

        //调用微信/企业微信素材上传接口,按素材分类分流
        WechatMediaResponse mediaResponse;
        if (Const.MEDIA_SOURCE_TYPE_QYWECHAT.equals(wechatMediaInfo.getMedia_source_type())) {
            mediaResponse = pushxQyWechatMediaService.addQyWechatMedia(wechatMediaInfo);
        } else {
            mediaResponse = pushxWechatMediaService.addWechatMedia(wechatMediaInfo);
        }
        if(mediaResponse.isSuccess()){
            if(!StringUtils.isEmpty(mediaResponse.getData().getUrl())){
                wechatMediaInfo.setUrl(mediaResponse.getData().getUrl());
            }
            if(!StringUtils.isEmpty(mediaResponse.getData().getMedia_id())){
                wechatMediaInfo.setMedia_id(mediaResponse.getData().getMedia_id());
            }
            if(!StringUtils.isEmpty(mediaResponse.getData().getThumb_media_id())){
                wechatMediaInfo.setMedia_id(mediaResponse.getData().getThumb_media_id());
            }
            if(!StringUtils.isEmpty(mediaResponse.getData().getCreated_at())){
                wechatMediaInfo.setValid_start_time(mediaResponse.getData().getCreated_at());
                wechatMediaInfo.setValid_end_time(Long.valueOf(mediaResponse.getData().getCreated_at()) +3*24*60*60 + "");
            }
            wechatMediaMapper.insertSelective(wechatMediaInfo);
            return wechatMediaInfo;
        }
        throw new Exception("微信素材上传失败, 微信失败码: "+mediaResponse.getCode()+", 微信失败信息: "+mediaResponse.getMsg());
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void delete(UserContext ctx, String[] ids) throws Exception {
        zdhPermissionService.checkAttrPermissionByIds(ctx, wechatMediaMapper, wechatMediaMapper.getTable(), ids, Const.ATTR_ACTIONS_DEL);

        List<WechatMediaInfo> wechatMediaInfos = wechatMediaMapper.selectObjectByIds(wechatMediaMapper.getTable(), ids);
        for (WechatMediaInfo wechatMediaInfo : wechatMediaInfos) {
            if(wechatMediaInfo.getMedia_category().equals("1")){
                //永久素材删除,按素材分类分流微信/企业微信
                WechatMediaResponse mediaResponse;
                if (Const.MEDIA_SOURCE_TYPE_QYWECHAT.equals(wechatMediaInfo.getMedia_source_type())) {
                    mediaResponse = pushxQyWechatMediaService.deleteQyWechatMedia(wechatMediaInfo);
                } else {
                    mediaResponse = pushxWechatMediaService.deleteWechatMedia(wechatMediaInfo);
                }
                if(!mediaResponse.isSuccess()) {
                    throw new Exception("微信素材删除失败, 微信失败码: " + mediaResponse.getCode() + ", 微信失败信息: " + mediaResponse.getMsg());
                }
            }
            wechatMediaMapper.deleteLogicByIds(wechatMediaMapper.getTable(),new String[]{wechatMediaInfo.getId()}, new Timestamp(System.currentTimeMillis()));
        }
    }

    /**
     * 通过归属产品控制数据权限
     * @param ctx 用户上下文
     * @param criteria 查询条件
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
     * @param product_code 产品code
     * @param actions 权限动作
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
        Map<String, Map<String, String>> dim_product_attrs = zdhPermissionService.get_dim_value_attr_by_user_account(ctx.getProductCode(),ctx.getOwner(),ctx.getUserGroup(), Const.PERMISSION_DIM_PRODUCT_CODE);
        for (String action: actions){
            if(action.equalsIgnoreCase(Const.ATTR_ACTION_SELECT)){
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
