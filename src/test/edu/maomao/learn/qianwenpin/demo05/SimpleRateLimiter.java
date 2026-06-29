package edu.maomao.learn.qianwenpin.demo05;

import redis.clients.jedis.Jedis;
import redis.clients.jedis.Pipeline;
import redis.clients.jedis.Response;


/**
 * @description:
 * @auther: 雪域青竹
 * @version: 1.0
 * @create 2026/6/28 8:32
 */
public class SimpleRateLimiter {
    private Jedis jedis;

    public SimpleRateLimiter(Jedis jedis) {
        this.jedis = jedis;
    }


    public boolean isActionAllowed(String userId,String actionKey,int period,int maxCount){
        String key=String.format("hits:%s:%s",userId,actionKey);
        long nowTs = System.currentTimeMillis();
        System.out.println(nowTs);

        // TODO Pipeline实际功能与效果
        Pipeline pipe = jedis.pipelined();
        pipe.multi();
        pipe.zadd(key,nowTs,""+nowTs);
        pipe.zremrangeByScore(key,0,nowTs-period*1000);
        Response<Long> count = pipe.zcard(key);
        pipe.expire(key,period+1);
        pipe.exec();
        pipe.close();
        System.out.println(count.get());
        return count.get()<=maxCount;
    }
    public static void main(String[] args) throws Exception{

        Jedis jedis = new Jedis();
        SimpleRateLimiter limiter = new SimpleRateLimiter(jedis);
        for (int i = 0; i < 20; i++) {
            System.out.println(limiter.isActionAllowed("laoqian", "replay", 60, 5));
        }
    }
}
