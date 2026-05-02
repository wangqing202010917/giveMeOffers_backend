package com.lzwq.offers_backend.common;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
public class RedisUtils {
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    // 浏览计数的Redis键前缀
    public static final String VIEW_COUNT_PREFIX = "question:view:count:";
    
    /**
     * 自增操作
     * @param key 键
     * @return 自增后的值
     */
    public Long increment(String key) {
        return redisTemplate.opsForValue().increment(key);
    }
    
    /**
     * 自增操作，设置过期时间
     * @param key 键
     * @param expireTime 过期时间
     * @param timeUnit 时间单位
     * @return 自增后的值
     */
    public Long increment(String key, long expireTime, TimeUnit timeUnit) {
        Long value = redisTemplate.opsForValue().increment(key);
        if (value != null && value == 1) {
            // 如果是第一次设置，添加过期时间
            redisTemplate.expire(key, expireTime, timeUnit);
        }
        return value;
    }
    
    /**
     * 获取值
     * @param key 键
     * @return 值
     */
    public Object get(String key) {
        return redisTemplate.opsForValue().get(key);
    }
    
    /**
     * 设置值
     * @param key 键
     * @param value 值
     */
    public void set(String key, Object value) {
        redisTemplate.opsForValue().set(key, value);
    }
    
    /**
     * 设置值并设置过期时间
     * @param key 键
     * @param value 值
     * @param expireTime 过期时间
     * @param timeUnit 时间单位
     */
    public void set(String key, Object value, long expireTime, TimeUnit timeUnit) {
        redisTemplate.opsForValue().set(key, value, expireTime, timeUnit);
    }
    
    /**
     * 删除键
     * @param key 键
     * @return 是否删除成功
     */
    public Boolean delete(String key) {
        return redisTemplate.delete(key);
    }
    
    /**
     * 模糊查询键
     * @param pattern 模式
     * @return 键的集合
     */
    public java.util.Set<String> keys(String pattern) {
        return redisTemplate.keys(pattern);
    }
}
