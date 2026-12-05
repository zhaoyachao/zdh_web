package com.zyc.zdh.service.impl;

import com.zyc.zdh.service.BaseService;
import com.zyc.zdh.service.ZdhRedisApiService;
import com.zyc.zdh.shiro.RedisUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Set;

/**
 * redis参数服务实现
 */
@Service
public class ZdhRedisApiServiceImpl extends BaseService implements ZdhRedisApiService {

    @Autowired
    private RedisUtil redisUtil;

    @Override
    public boolean exists(String key) {
        return redisUtil.exists(key);
    }

    @Override
    public String getValue(String key) {
        return redisUtil.get(key).toString();
    }

    @Override
    public String getBoundValue(String key) {
        return redisUtil.getBoundValueOps(key).toString();
    }

    @Override
    public void delKey(String key) {
        if (redisUtil.exists(key)) {
            redisUtil.remove(key);
        }
    }

    @Override
    public Set<String> keys() {
        return redisUtil.scan("*");
    }

    @Override
    public void addKey(String key, String value) {
        redisUtil.set(key, value);
    }
}
