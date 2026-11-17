package com.zyc.zdh.service.impl;

import cn.hutool.core.io.FileUtil;
import com.google.common.collect.Lists;
import com.zyc.zdh.context.UserContext;
import com.zyc.zdh.dao.primary.CrowdFileMapper;
import com.zyc.zdh.entity.CrowdFileInfo;
import com.zyc.zdh.entity.FileStorageInfo;
import com.zyc.zdh.entity.PageResult;
import com.zyc.zdh.service.CrowdFileService;
import com.zyc.zdh.service.FileStorageFactory;
import com.zyc.zdh.service.ZdhPermissionService;
import com.zyc.zdh.shiro.RedisUtil;
import com.zyc.zdh.util.ConfigUtil;
import com.zyc.zdh.util.Const;
import com.zyc.zdh.util.ResoveExcel;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.session.RowBounds;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;

import java.io.FileInputStream;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 智能营销-人群文件业务服务实现
 */
@Service
public class CrowdFileServiceImpl implements CrowdFileService {

    @Autowired
    private CrowdFileMapper crowdFileMapper;

    @Autowired
    private ZdhPermissionService zdhPermissionService;

    @Autowired
    private RedisUtil redisUtil;

    @Autowired
    private FileStorageFactory fileStorageFactory;

    @Override
    public PageResult<List<CrowdFileInfo>> selectByParams(UserContext ctx, String file_name, String product_code,
                                                          String dim_group, int limit, int offset) throws Exception {
        Example example=new Example(CrowdFileInfo.class);
        Example.Criteria criteria=example.createCriteria();
        criteria.andEqualTo("is_delete", Const.NOT_DELETE);

        //动态增加数据权限控制
        dynamicPermissionByProductAndGroup(ctx, criteria);

        if(!StringUtils.isEmpty(product_code)){
            criteria.andEqualTo("product_code", product_code);
        }
        if(!StringUtils.isEmpty(dim_group)){
            criteria.andEqualTo("dim_group", dim_group);
        }

        Example.Criteria criteria2=example.createCriteria();
        if(!StringUtils.isEmpty(file_name)){
            criteria2.orLike("file_name", getLikeCondition(file_name));
            criteria2.orLike("file_url", getLikeCondition(file_name));
            example.and(criteria2);
        }

        example.setOrderByClause("id desc");

        RowBounds rowBounds=new RowBounds(offset,limit);
        int total = crowdFileMapper.selectCountByExample(example);

        List<CrowdFileInfo> crowdFileInfos = crowdFileMapper.selectByExampleAndRowBounds(example, rowBounds);
        zdhPermissionService.dynamicAuth(ctx, crowdFileInfos);

        PageResult<List<CrowdFileInfo>> pageResult=new PageResult<>();
        pageResult.setTotal(total);
        pageResult.setRows(crowdFileInfos);

        return pageResult;
    }

    @Override
    public CrowdFileInfo selectById(UserContext ctx, String id) throws Exception {
        CrowdFileInfo crowdFileInfo = crowdFileMapper.selectByPrimaryKey(id);
        checkPermissionByProductAndDimGroup(ctx, crowdFileInfo.getProduct_code(), crowdFileInfo.getDim_group());
        return crowdFileInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public CrowdFileInfo update(UserContext ctx, CrowdFileInfo crowdFileInfo) throws Exception {

        CrowdFileInfo oldCrowdFileInfo = crowdFileMapper.selectByPrimaryKey(crowdFileInfo.getId());

        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, crowdFileInfo.getProduct_code(), crowdFileInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, oldCrowdFileInfo.getProduct_code(), oldCrowdFileInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);

        //strategyGroupInfo.setRule_json(jsonArray.toJSONString());
        crowdFileInfo.setOwner(oldCrowdFileInfo.getOwner());
        crowdFileInfo.setCreate_time(oldCrowdFileInfo.getCreate_time());
        crowdFileInfo.setUpdate_time(new Timestamp(System.currentTimeMillis()));
        crowdFileInfo.setIs_delete(Const.NOT_DELETE);
        crowdFileMapper.updateByPrimaryKeySelective(crowdFileInfo);

        return crowdFileInfo;
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void add(UserContext ctx, CrowdFileInfo crowdFile, String jar_file_token) throws Exception {

        crowdFile.setOwner(ctx.getOwner());
        crowdFile.setIs_delete(Const.NOT_DELETE);
        crowdFile.setCreate_time(new Timestamp(System.currentTimeMillis()));
        crowdFile.setUpdate_time(new Timestamp(System.currentTimeMillis()));

        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, crowdFile.getProduct_code(), crowdFile.getDim_group(), Const.ATTR_ACTIONS_ADD);

        if (StringUtils.isNotEmpty(jar_file_token)) {
            //通过token获取文件信息及内容
            FileStorageInfo storageInfo = fileStorageFactory.getByType(ConfigUtil.getValue(ConfigUtil.FILE_STORAGE_TYPE)).getByToken(jar_file_token);
            if (storageInfo == null) {
                throw new Exception("文件不存在,请重新上传");
            }

            crowdFile.setFile_url(jar_file_token);
            crowdFileMapper.insertSelective(crowdFile);
        }else{
            throw new Exception("文件token不可为空");
        }
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void delete(UserContext ctx, String[] ids) throws Exception {
        zdhPermissionService.checkAttrPermissionByIds(ctx, crowdFileMapper, crowdFileMapper.getTable(), ids, Const.ATTR_ACTIONS_DEL);
        crowdFileMapper.deleteLogicByIds(crowdFileMapper.getTable(),ids, new Timestamp(System.currentTimeMillis()));
    }

    @Override
    @Transactional(propagation = Propagation.NESTED, rollbackFor = Exception.class)
    public void refash2redis(UserContext ctx, String id) throws Exception {
        CrowdFileInfo oldCrowdFileInfo = crowdFileMapper.selectByPrimaryKey(id);
        zdhPermissionService.checkAttrPermissionByProductAndDimGroup(ctx, oldCrowdFileInfo.getProduct_code(), oldCrowdFileInfo.getDim_group(), Const.ATTR_ACTIONS_EDIT);

        String tmpDir = System.getProperty("java.io.tmpdir");
        String tmpFilePath = tmpDir + "/crowd_file/" +oldCrowdFileInfo.getFile_name();
        fileStorageFactory.getByType(ConfigUtil.getValue(ConfigUtil.FILE_STORAGE_TYPE)).downloadToLocal(oldCrowdFileInfo.getFile_url(), tmpFilePath);
        List<List<String>> lines = new ArrayList<>();

        if(oldCrowdFileInfo.getFile_name().endsWith("xlsx")){
            //excel 文件
            lines = ResoveExcel.readExcel2List(new FileInputStream(tmpFilePath), 1);
        }else if(oldCrowdFileInfo.getFile_name().endsWith("xls")){
            lines = ResoveExcel.readExcel2List(new FileInputStream(tmpFilePath), 1);
        }else{
            List<String> tmp = FileUtil.readLines(tmpFilePath, "utf-8");
            lines = tmp.parallelStream().map(s -> Lists.newArrayList(s.split("\t"))).collect(Collectors.toList());
        }

        //遍历lines 写入redis
        if(lines.size() > 100000){
            throw new Exception("人群文件量级超过100000,禁止同步redis");
        }

        for (List<String> row: lines){
            redisUtil.set(oldCrowdFileInfo.getProduct_code()+"_crowd_file_"+oldCrowdFileInfo.getId()+"_"+row.get(0), row.get(0));
        }
    }

    /**
     * 模糊查询条件, 返回 %condition% 格式
     * @param condition
     * @return
     */
    private String getLikeCondition(String condition){
        return "%"+condition+"%";
    }

    /**
     * 通过归属产品+归属组双重控制数据权限(dim_group in 可见归属组, product_code in 可见产品集合)
     * @param ctx 用户上下文
     * @param criteria
     * @throws Exception
     */
    private void dynamicPermissionByProductAndGroup(UserContext ctx, Example.Criteria criteria) throws Exception {
        Map<String, List<String>> dimMap = zdhPermissionService.dynamicPermissionByProductAndGroup(ctx);
        criteria.andIn("dim_group", dimMap.get("dim_groups"));
        criteria.andIn("product_code", dimMap.get("product_codes"));
    }

    /**
     * 通过指定产品和用户组校验是否有对应权限(不含动作校验)
     * @param ctx 用户上下文
     * @param product_code
     * @param dim_group
     * @throws Exception
     */
    private void checkPermissionByProductAndDimGroup(UserContext ctx, String product_code, String dim_group) throws Exception {
        if(StringUtils.isEmpty(product_code)){
            throw new Exception("产品code为空");
        }
        if(StringUtils.isEmpty(dim_group)){
            throw new Exception("维度-归属组为空");
        }
        Map<String, List<String>> dims = zdhPermissionService.dynamicPermissionByProductAndGroup(ctx);
        if(!dims.get("product_codes").contains(product_code)){
            throw new Exception("无产品权限,产品code: "+product_code);
        }
        if(!dims.get("dim_groups").contains(dim_group)){
            throw new Exception("无归属组权限,归属组code: "+dim_group);
        }
    }
}
