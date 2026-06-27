package edu.maomao.learn.qianwenpin.demo1;

import com.alibaba.fastjson.JSON;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;

/**
 * @description:
 * @auther: 雪域青竹
 * @version: 1.0
 * @create 2026/6/27 20:25
 */
@SpringBootTest
public class RedisTest {

    @Autowired
    private RedisTemplate<String,User> redisTemplate;

    @Test
    public void testSet() {
        User user=new User("user-1","yangjunst",36,32000.0);
        String jsonString = JSON.toJSONString(user);
        redisTemplate.opsForValue().set(user.getId(), user);

    }


    @Test
    public void testGet() {
        User o = redisTemplate.opsForValue().get("user-1");
        System.out.printf(o.toString());

    }
}
