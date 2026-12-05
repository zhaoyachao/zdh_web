package com.zyc.zdh.shiro;

import com.zyc.zdh.util.JsonUtil;
import com.zyc.zdh.util.LogUtil;
import org.springframework.data.redis.connection.DataType;
import org.springframework.data.redis.core.*;

import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * Redis 工具类, 底层使用 RedisTemplate<String, String>(全 String 序列化器)。
 * <p>
 * 存储约定:
 * - String 值原样存储(与历史行为一致);
 * - 非 String 对象(List/Set/Map/POJO)统一转 JSON 字符串存储;
 * - get() 返回原始字符串/字符串集合, 调用方按写入时的约定自行反序列化(如 JsonUtil.toJavaMap)。
 */
public class RedisUtil {

	public RedisTemplate<String, String> getRedisTemplate() {
		return redisTemplate;
	}

	private RedisTemplate<String, String> redisTemplate;

	// ==================== key / type 操作 ====================

	/**
	 * 根据key获取数据类型(string/list/set/hash/zset/none)
	 */
	public String type(String key) {
		DataType type = redisTemplate.type(key);
		return type.code();
	}

	/**
	 * 判断缓存中是否存在对应的key
	 */
	public boolean exists(final String key) {
		return redisTemplate.hasKey(key);
	}

	/**
	 * scan 实现, 避免大库上 keys 阻塞
	 *
	 * @param pattern 表达式，如：abc*，找出所有以abc开始的键
	 */
	public Set<String> scan(String pattern) {
		return redisTemplate.execute((RedisCallback<Set<String>>) connection -> {
			Set<String> keysTmp = new HashSet<>();
			try (Cursor<byte[]> cursor = connection.scan(new ScanOptions.ScanOptionsBuilder()
					.match(pattern)
					.count(10000).build())) {
				while (cursor.hasNext()) {
					keysTmp.add(new String(cursor.next(), StandardCharsets.UTF_8));
				}
			} catch (Exception e) {
				LogUtil.error(this.getClass(), e.getMessage(), e);
				throw new RuntimeException(e);
			}
			return keysTmp;
		});
	}

	/**
	 * 批量删除对应的value
	 */
	public void remove(final String... keys) {
		for (String key : keys) {
			remove(key);
		}
	}

	/**
	 * 删除对应的value
	 */
	public void remove(final String key) {
		LogUtil.debug(this.getClass(), "redis remove key: {}", key);
		if (exists(key)) {
			redisTemplate.delete(key);
		}
	}

	/**
	 * 删除指定索引数据库中的指定键对应的value
	 */
	public void remove(final String key, final int dbIndex) {
		redisTemplate.execute((RedisCallback<Boolean>) connection -> {
			connection.select(dbIndex);
			byte[] keyBytes = redisTemplate.getStringSerializer().serialize(key);
			if (connection.exists(keyBytes)) {
				connection.del(keyBytes);
			}
			return true;
		});
	}

	// ==================== get 操作 ====================

	/**
	 * 读取缓存, 根据key的实际数据结构自动选择读取方式。
	 * 返回值均为字符串或字符串集合, 复杂对象读取后由调用方反序列化。
	 */
	public Object get(final String key) {
		Object result = null;
		String type = type(key);
		switch (type) {
		case "string":
			result = redisTemplate.opsForValue().get(key);
			break;
		case "list":
			result = redisTemplate.opsForList().range(key, 0, -1);
			break;
		case "set":
			result = redisTemplate.opsForSet().members(key);
			break;
		case "hash":
			result = redisTemplate.opsForHash().entries(key);
			break;
		default:
			result = redisTemplate.opsForValue().get(key);
			break;
		}
		LogUtil.debug(this.getClass(), "redis get key: {}, value: {}", key, result);
		return result;
	}

	/**
	 * 根据key 获取缓存,增加默认值实现
	 */
	public Object get(final String key, final String default_value) {
		Object value = get(key);
		if (value == null) {
			return default_value;
		}
		return value;
	}

	/**
	 * 指定数据库读取缓存
	 */
	public Object get(final String key, final int dbIndex) {
		return redisTemplate.execute((RedisCallback<String>) connection -> {
			connection.select(dbIndex);
			byte[] value = connection.get(redisTemplate
					.getStringSerializer().serialize(key));
			return redisTemplate.getStringSerializer().deserialize(value);
		});
	}

	/**
	 * 根据key获取zset集合 因myRedis~keys
	 * 的集合是redis自己插入的没有使用序列化，所以不能直接使用redisTemplate.opsForZSet()
	 */
	public Set<String> getZset(final String key) {
		Set<byte[]> setb = redisTemplate
				.execute((RedisCallback<Set<byte[]>>) connection ->
						connection.zRange(getKeySerializable(key), 0, -1));
		Set<String> sets = new HashSet<>();
		for (byte[] b : setb) {
			sets.add(new String(b, StandardCharsets.UTF_8));
		}
		return sets;
	}

	public Object getBoundValueOps(final String key) {
		return redisTemplate.boundValueOps(key).get(0, -1);
	}

	// ==================== set 操作 ====================

	/**
	 * 写入缓存。
	 * String 原样存储; List/Set 逐元素写入; Map 逐项写入hash; 其他对象转JSON。
	 */
	public boolean set(final String key, Object value) {
		LogUtil.debug(this.getClass(), "redis set key: {}, value: {}", key, value);
		return doSet(key, value, null, null);
	}

	/**
	 * 写入缓存, 以天为单位设置过期时间
	 */
	public boolean set(final String key, Object value, Long expireTime) {
		LogUtil.debug(this.getClass(), "redis set key: {}, value: {}, expire: {}", key, value, expireTime);
		return doSet(key, value, expireTime, TimeUnit.SECONDS);
	}

	/**
	 * 写入缓存
	 *
	 * @param time 过期时间单位, null 时按秒处理
	 */
	public boolean set(final String key, Object value, Long expireTime,
			TimeUnit time) {
		LogUtil.debug(this.getClass(), "redis set key: {}, value: {}, expire: {}, unit: {}", key, value, expireTime, time);
		if (time == null) {
			return set(key, value, expireTime);
		}
		return doSet(key, value, expireTime, time);
	}

	/**
	 * 写入缓存的统一实现: 先按数据结构写入值, 再统一设置过期时间
	 */
	private boolean doSet(final String key, Object value, Long expireTime, TimeUnit time) {
		boolean result = false;
		try {
			if (value instanceof List) {
				ListOperations<String, String> opsForList = redisTemplate.opsForList();
				for (Object o : (List<?>) value) {
					opsForList.leftPush(key, toJsonString(o));
				}
			} else if (value instanceof Set) {
				SetOperations<String, String> opsForSet = redisTemplate.opsForSet();
				for (Object o : (Set<?>) value) {
					opsForSet.add(key, toJsonString(o));
				}
			} else if (value instanceof Map) {
				HashOperations<String, String, String> opsForHash = redisTemplate.opsForHash();
				Map<String, String> map = new HashMap<>();
				for (Map.Entry<?, ?> entry : ((Map<?, ?>) value).entrySet()) {
					map.put(String.valueOf(entry.getKey()), toJsonString(entry.getValue()));
				}
				opsForHash.putAll(key, map);
			} else {
				redisTemplate.opsForValue().set(key, toJsonString(value));
			}
			if (expireTime != null) {
				redisTemplate.expire(key, expireTime, time == null ? TimeUnit.SECONDS : time);
			}
			result = true;
		} catch (Exception e) {
			LogUtil.error(this.getClass(), e);
		}
		return result;
	}

	/**
	 * 写入指定数据库
	 */
	public boolean set(final String key, final Object value, final int dbIndex) {
		return set(key, value, dbIndex, null, null);
	}

	/**
	 * 写入指定数据库, 以秒为单位设置过期时间
	 */
	public boolean set(final String key, final Object value, final int dbIndex,
			final Long expireTime) {
		return set(key, value, dbIndex, expireTime, TimeUnit.SECONDS);
	}

	/**
	 * 写入指定数据库
	 *
	 * @param time 过期时间单位, null 时按天处理
	 */
	public boolean set(final String key, final Object value, final int dbIndex,
			final Long expireTime, final TimeUnit time) {
		return redisTemplate.execute((RedisCallback<Boolean>) connection -> {
			TimeUnit unit = time == null ? TimeUnit.SECONDS : time;
			connection.select(dbIndex);
			connection.set(getKeySerializable(key),
					getValueSerializable(value));
			if (expireTime != null) {
				connection.expire(redisTemplate.getStringSerializer()
								.serialize(key),
						TimeoutUtils.toSeconds(expireTime, unit));
			}
			return true;
		});
	}

	// ==================== 其他操作 ====================

	/**
	 * 自增并设置60秒过期(保持历史行为)
	 */
	public Long increment(String key, Long value) {
		Long result = redisTemplate.opsForValue().increment(key, value);
		redisTemplate.expire(key, 60, TimeUnit.SECONDS);
		return result;
	}

	public void setRedisTemplate(RedisTemplate<String, String> redisTemplate) {
		this.redisTemplate = redisTemplate;
	}

	// ==================== 内部工具 ====================

	private byte[] getKeySerializable(String key) {
		return redisTemplate.getStringSerializer().serialize(key);
	}

	private byte[] getValueSerializable(Object value) {
		return redisTemplate.getStringSerializer().serialize(toJsonString(value));
	}

	/**
	 * String 原样返回(保持与纯字符串存储行为一致), 其他类型转 JSON 字符串
	 */
	private String toJsonString(Object o) {
		return (o instanceof String) ? (String) o : JsonUtil.formatJsonString(o);
	}
}
