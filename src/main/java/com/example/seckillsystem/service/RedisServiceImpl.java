package com.example.seckillsystem.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class RedisServiceImpl implements RedisService {

    @Autowired
    private StringRedisTemplate redisTemplate;

    // 将秒杀库存写入 Redis
    @Override
    public void setSeckillStock(Long activityProductId, Integer stock) {
        String key = "seckill:stock:" + activityProductId;

        redisTemplate.opsForValue().set(key, String.valueOf(stock));
    }

    // 获取 Redis 中的秒杀库存
    @Override
    public Integer getSeckillStock(Long activityProductId) {
        String key = "seckill:stock:" + activityProductId;

        String stock = redisTemplate.opsForValue().get(key);

        if (stock == null) {
            return null;
        }

        return Integer.valueOf(stock);
    }

    // 删除 Redis 中的秒杀库存
    @Override
    public void deleteSeckillStock(Long activityProductId) {
        String key = "seckill:stock:" + activityProductId;

        redisTemplate.delete(key);
    }
}
