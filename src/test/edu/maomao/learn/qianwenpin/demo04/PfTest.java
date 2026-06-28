package edu.maomao.learn.qianwenpin.demo04;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import redis.clients.jedis.Jedis;

/**
 * @description:
 * @auther: 雪域青竹
 * @version: 1.0
 * @create 2026/6/28 1:19
 */
@SpringBootTest
public class PfTest {

    @Test
    public void test() {
        Jedis jedis=new Jedis("127.0.0.1",6379);
        for (int i = 0; i < 100000; i++) {
            jedis.pfadd("code","user"+i);
        }
        long total=jedis.pfcount("code");
        System.out.println(total);
        jedis.close();
    }
}
