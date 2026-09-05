package com.zyc.zdh.api;

import com.zyc.zdh.dao.primary.ProductTagMapper;
import com.zyc.zdh.entity.ProductTagInfo;
import com.zyc.zdh.util.Const;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.DigestUtils;

public class ApiAuth {

    @Autowired
    private ProductTagMapper productTagMapper;

    /**
     * 验证ak,sk
     * @param auth
     * @throws Exception
     */
    public void check_aksk(BaseApiAuthInfo auth) throws Exception {
        if(StringUtils.isEmpty(auth.getProduct_code())){
            throw new Exception("产品为空");
        }
        if(StringUtils.isEmpty(auth.getAk())){
            throw new Exception("AK为空");
        }
        if(StringUtils.isEmpty(auth.getSign())){
            throw new Exception("签名为空");
        }

        //验证ak,sk
        ProductTagInfo productTagInfo=new ProductTagInfo();
        productTagInfo.setProduct_code(auth.getProduct_code());
        productTagInfo.setAk(auth.getAk());
        productTagInfo.setStatus(Const.PRODUCT_ENABLE);
        ProductTagInfo pti = productTagMapper.selectOne(productTagInfo);
        //sign = md5(product_code+ak+sk+request_time)
        if(pti == null){
            throw new Exception("无效的ak/sk,请确认产品与ak/sk是否匹配");
        }
        if(!auth.getSign().equals(DigestUtils.md5DigestAsHex((auth.getProduct_code()+auth.getAk()+pti.getSk()+auth.getRequest_time()).getBytes()))){
            throw new Exception("无效的ak/sk,请确认产品与ak/sk是否匹配");
        }
    }
}
