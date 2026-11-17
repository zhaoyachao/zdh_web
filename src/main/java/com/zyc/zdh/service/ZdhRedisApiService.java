package com.zyc.zdh.service;

import java.util.Set;

/**
 * redis参数服务
 * 负责redis参数的查询/新增/删除, redis访问逻辑下沉至service层
 */
public interface ZdhRedisApiService {

    /**
     * 检查key是否存在
     * @param key 参数key
     * @return
     */
    boolean exists(String key);

    /**
     * 获取参数值
     * @param key 参数key
     * @return
     */
    String getValue(String key);

    /**
     * 通过BoundValueOps获取参数值
     * @param key 参数key
     * @return
     */
    String getBoundValue(String key);

    /**
     * 删除参数(key不存在时不做处理)
     * @param key 参数key
     */
    void delKey(String key);

    /**
     * 获取所有参数名
     * @return
     */
    Set<String> keys();

    /**
     * 新增/覆盖参数
     * @param key 参数key
     * @param value 参数值
     */
    void addKey(String key, String value);
}
