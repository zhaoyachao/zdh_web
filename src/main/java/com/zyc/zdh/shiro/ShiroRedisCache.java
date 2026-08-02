package com.zyc.zdh.shiro;

import org.apache.shiro.cache.Cache;
import org.apache.shiro.cache.CacheException;
import org.springframework.data.redis.core.Cursor;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ScanOptions;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * ClassName: ShiroRedisCache
 *
 * @author zyc-admin
 * @date 2018年3月1日
 * @Description: Shiro Redis缓存实现，使用SCAN替代KEYS避免阻塞Redis
 */
@SuppressWarnings("unchecked")
public class ShiroRedisCache<K, V> implements Cache<K, V> {

	private String cacheKey;

	private RedisTemplate redisTemplate;

	// SCAN每次迭代返回的元素数量，平衡网络请求次数与单次负载
	private static final int SCAN_COUNT = 10000;

	public ShiroRedisCache(String name, RedisTemplate redisTemplate) {
		this.cacheKey = "shiro:cache:" + name + ":";
		this.redisTemplate = redisTemplate;
	}


	@Override
	public void clear() throws CacheException {
		Set<K> allKeys = scanKeys();
		if (!allKeys.isEmpty()) {
			// 分批删除，每批最多100个key，避免一次性删除大量key阻塞Redis
			List<K> batch = new ArrayList<>(100);
			for (K key : allKeys) {
				batch.add(key);
				if (batch.size() >= 100) {
					redisTemplate.delete(batch);
					batch.clear();
				}
			}
			if (!batch.isEmpty()) {
				redisTemplate.delete(batch);
			}
		}
	}

	@Override
	public V get(K arg0) throws CacheException {
		return (V) redisTemplate.opsForValue().get(getCacheKey(arg0));
	}

	/**
	 * 使用SCAN游标迭代替代KEYS命令，避免阻塞Redis
	 */
	@Override
	public Set<K> keys() {
		return scanKeys();
	}

	@Override
	public V put(K arg0, V arg1) throws CacheException {
		V old = get(arg0);
		redisTemplate.boundValueOps(getCacheKey(arg0)).set(arg1);
		//session失效时间为1小时
		redisTemplate.expire(getCacheKey(arg0), 12, TimeUnit.HOURS);
		return old;
	}

	@Override
	public V remove(K arg0) throws CacheException {
		V old = get(arg0);
		redisTemplate.delete(getCacheKey(arg0));
		return old;
	}

	/**
	 * 使用SCAN游标迭代计数，避免将所有key加载到内存
	 */
	@Override
	public int size() {
		String pattern = getCacheKey("*").toString();
		Long count = (Long)redisTemplate.execute((RedisCallback<Long>) connection -> {
			ScanOptions options = ScanOptions.scanOptions()
					.match(pattern)
					.count(SCAN_COUNT)
					.build();
			long c = 0;
			try (Cursor<byte[]> cursor = connection.scan(options)) {
				while (cursor.hasNext()) {
					cursor.next();
					c++;
				}
			} catch (IOException e) {
				throw new CacheException("SCAN游标关闭失败", e);
			}
			return c;
		});
		return count != null ? count.intValue() : 0;
	}

	/**
	 * 使用SCAN + MGET替代KEYS + 逐个GET，将N+1次网络请求降为2次（SCAN迭代 + 1次MGET）
	 */
	@Override
	public Collection<V> values() {
		Set<K> allKeys = scanKeys();
		if (allKeys.isEmpty()) {
			return new ArrayList<>();
		}
		List<Object> keyList = new ArrayList<>(allKeys);
		List<V> values = redisTemplate.opsForValue().multiGet(keyList);
		if (values != null) {
			values.removeIf(Objects::isNull);
			return values;
		}
		return new ArrayList<>();
	}

	/**
	 * 使用SCAN游标迭代获取所有key，避免KEYS命令阻塞Redis。
	 * SCAN是非阻塞的，每次只返回少量key和游标位置，不影响Redis处理其他请求。
	 *
	 * @return 匹配缓存前缀的所有key集合
	 */
	private Set<K> scanKeys() {
		Set<K> keys = new HashSet<>();
		String pattern = getCacheKey("*").toString();
		redisTemplate.execute((RedisCallback<Void>) connection -> {
			ScanOptions options = ScanOptions.scanOptions()
					.match(pattern)
					.count(SCAN_COUNT)
					.build();
			try (Cursor<byte[]> cursor = connection.scan(options)) {
				while (cursor.hasNext()) {
					Object key = redisTemplate.getKeySerializer().deserialize(cursor.next());
					keys.add((K) key);
				}
			} catch (IOException e) {
				throw new CacheException("SCAN游标关闭失败", e);
			}
			return null;
		});
		return keys;
	}

	public String getCacheKey() {
		return cacheKey;
	}

	public K getCacheKey(Object arg0) {
		return (K) (cacheKey + arg0);
	}

	public void setCacheKey(String cacheKey) {
		this.cacheKey = cacheKey;
	}

	public RedisTemplate getRedisTemplate() {
		return redisTemplate;
	}

	public void setRedisTemplate(RedisTemplate redisTemplate) {
		this.redisTemplate = redisTemplate;
	}

}
