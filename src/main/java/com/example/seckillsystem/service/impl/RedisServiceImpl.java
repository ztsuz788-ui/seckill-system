package com.example.seckillsystem.service.impl;

import com.example.seckillsystem.service.RedisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Collections;

@Service
public class RedisServiceImpl implements RedisService {

    @Autowired
    private StringRedisTemplate redisTemplate;

    // Lua 原子扣减库存脚本
    private static final String DEDUCT_STOCK_SCRIPT =
            "local stock = tonumber(redis.call('GET', KEYS[1])) " +
                    "if stock == nil or stock <= 0 then " +
                    "    return 0 " +
                    "end " +
                    "redis.call('DECR', KEYS[1]) " +
                    "return 1";

    private static final String COMPENSATE_STOCK_SCRIPT =
            "if redis.call('EXISTS', KEYS[2]) == 1 then " +
                    "    return 0 " +
                    "end " +
                    "redis.call('INCR', KEYS[1]) " +
                    "redis.call('SET', KEYS[2], '1', 'EX', 604800) " +
                    "return 1";

    // 订单取消库存补偿脚本
    private static final String COMPENSATE_ORDER_STOCK_SCRIPT =
            "if redis.call('EXISTS', KEYS[2]) == 1 then " +
                    "    return 0 " +
                    "end " +
                    "if redis.call('EXISTS', KEYS[1]) == 0 then " +
                    "    return -1 " +
                    "end " +
                    "redis.call('INCR', KEYS[1]) " +
                    "redis.call('SET', KEYS[2], '1', 'EX', 604800) " +
                    "return 1";

    @Override
    public void setSeckillStock(Long activityProductId, Integer stock) {
        String key = "seckill:stock:" + activityProductId;
        redisTemplate.opsForValue().set(key, String.valueOf(stock));
    }

    @Override
    public Long compensateOrderStock(
            Long orderId,
            Long activityProductId) {

        String stockKey = "seckill:stock:" + activityProductId;

        String compensateKey =
                "seckill:order:compensated:" + orderId;

        DefaultRedisScript<Long> redisScript =
                new DefaultRedisScript<>();

        redisScript.setScriptText(COMPENSATE_ORDER_STOCK_SCRIPT);
        redisScript.setResultType(Long.class);

        return redisTemplate.execute(
                redisScript,
                Arrays.asList(stockKey, compensateKey)
        );
    }

    @Override
    public Boolean initializeSeckillStock(Long activityProductId, Integer stock) {

        String key = "seckill:stock:" + activityProductId;

        return redisTemplate.opsForValue().setIfAbsent(
                key,
                String.valueOf(stock)
        );
    }

    @Override
    public Integer getSeckillStock(Long activityProductId) {
        String key = "seckill:stock:" + activityProductId;
        String stock = redisTemplate.opsForValue().get(key);

        if (stock == null) {
            return null;
        }

        return Integer.valueOf(stock);
    }

    @Override
    public void deleteSeckillStock(Long activityProductId) {
        String key = "seckill:stock:" + activityProductId;
        redisTemplate.delete(key);
    }

    // Lua 原子扣减正式库存
    @Override
    public Long deductSeckillStock(Long activityProductId) {

        String key = "seckill:stock:" + activityProductId;

        DefaultRedisScript<Long> redisScript = new DefaultRedisScript<>();
        redisScript.setScriptText(DEDUCT_STOCK_SCRIPT);
        redisScript.setResultType(Long.class);

        return redisTemplate.execute(
                redisScript,
                Collections.singletonList(key)
        );
    }

    @Override
    public Long compensateSeckillStock(
            String messageId,
            Long activityProductId) {

        String stockKey = "seckill:stock:" + activityProductId;

        String compensateKey =
                "seckill:compensated:" + messageId;

        DefaultRedisScript<Long> redisScript =
                new DefaultRedisScript<>();

        redisScript.setScriptText(COMPENSATE_STOCK_SCRIPT);
        redisScript.setResultType(Long.class);

        return redisTemplate.execute(
                redisScript,
                Arrays.asList(stockKey, compensateKey)
        );
    }

    // Redis 库存补偿
    @Override
    public void increaseSeckillStock(Long activityProductId) {
        String key = "seckill:stock:" + activityProductId;
        redisTemplate.opsForValue().increment(key);
    }
}