package com.zyc.zdh.redis;

import com.zyc.zdh.ProfilesResolver;
import com.zyc.zdh.ZdhApplication;
import com.zyc.zdh.shiro.RedisUtil;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.*;


@RunWith(SpringRunner.class)
@SpringBootTest(classes = { ZdhApplication.class })
@ActiveProfiles(resolver=ProfilesResolver.class)
public class RedisTest {

	@Autowired
	private RedisUtil redisUtil;


	// @TestA
	public void redisSet() {
		Set<String> set = new HashSet<String>();
		for (int i = 0; i < 100; i++) {
			set.add(i + "");
		}
		redisUtil.set("set1", set);
		List<String> list = new ArrayList<String>();
		for (int i = 0; i < 100; i++) {
			list.add(i + "");
		}
		redisUtil.set("list1", list);

		Map<String, String> map = new HashMap<>();
		for (int i = 0; i < 100; i++) {
			map.put(i + "", "result" + i);
		}
		redisUtil.set("map1", map);
		Set<String> s = (Set<String>) redisUtil.get("set1");
		System.out.println(s.size());
		System.out.println(((List<String>) redisUtil.get("list1")).size());
		System.out.println(((Map) redisUtil.get("map1")).size());
	}

	@Test
	public void redisTest() {
		redisUtil.set("abc", "zyc");
		redisUtil.set("abc1", 123);
		redisUtil.set("twodb", "twodb", 1);
		System.out.println(redisUtil.get("abc"));
		System.out.println(redisUtil.get("www.boco.com", 1));
		System.out.println(redisUtil.get("abc"));
		System.out.println(Arrays.toString(redisUtil.scan("*").toArray()));
		System.out.println(redisUtil.type("myRedis~keys"));
		for (String s : redisUtil.getZset("myRedis~keys")) {
			System.out.println(s);
		}
	}

}
