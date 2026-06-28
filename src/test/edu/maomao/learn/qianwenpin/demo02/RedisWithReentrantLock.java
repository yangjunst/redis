package edu.maomao.learn.qianwenpin.demo02;

import org.springframework.boot.test.context.SpringBootTest;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.params.SetParams;

import java.util.HashMap;
import java.util.Map;

/**
 * @description:
 * @auther: 雪域青竹
 * @version: 1.0
 * @create 2026/6/27 21:37
 */
@SpringBootTest
public class RedisWithReentrantLock {

    private ThreadLocal<Map<String, Integer>> lockers = new ThreadLocal<>();

    private Jedis jedis;


    public RedisWithReentrantLock(Jedis jedis) {
        this.jedis = jedis;
    }

    private boolean _lock() {


        // 设置键值对，如果键不存在，则设置它，并设置过期时间
        String key = "myKey";
        String value = "myValue";

        // 使用 SET 命令的 NX 和 EX 选项
        return jedis.set(key, value, SetParams.setParams().nx().ex(20)) != null;
    }

    private void _unlock(String key) {
        jedis.del(key);
    }

    private Map<String, Integer> currentLockers() {
        Map<String, Integer> refs = lockers.get();
        if (refs != null) {
            return refs;
        }
        lockers.set(new HashMap<>());
        return lockers.get();
    }

    public boolean lock(String key) {
        Map<String, Integer> refs = currentLockers();
        Integer refCnt = refs.get(key);
        if(refCnt != null) {
            refs.put(key, refCnt+1);
            return true;
        }
        boolean ok = this._lock();
        if(!ok){
            return false;
        }
        refs.put(key,1);
        return true;
    }

    public boolean unlock(String key) {
        Map<String, Integer> refs = currentLockers();
        Integer refCnt = refs.get(key);
        if(refCnt == null) {
            return false;
        }
        refCnt = refCnt - 1;
        if(refCnt > 0) {
            refs.put(key,refCnt);
        }else {
            refs.remove(key);
            this._unlock(key);
        }
        return true;
    }


    public static void main(String[] args) {
        Jedis jedis = new Jedis("localhost", 6379);
        RedisWithReentrantLock redis = new RedisWithReentrantLock(jedis);


        System.out.println(redis.lock("myKey"));
        System.out.println(redis.lock("myKey"));
//        System.out.println(redis.unlock("myKey"));
//        System.out.println(redis.unlock("myKey"));

    }
}
