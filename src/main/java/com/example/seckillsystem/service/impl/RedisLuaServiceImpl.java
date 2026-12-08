package com.example.seckillsystem.service.impl;

import com.example.seckillsystem.service.RedisLuaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
public class RedisLuaServiceImpl implements RedisLuaService {

    @Autowired
    private StringRedisTemplate redisTemplate;

    // 测试库存 Key
    private static final String TEST_STOCK_KEY = "seckill:test:stock";

    // 业务成功次数 Key
    private static final String SUCCESS_COUNT_KEY = "seckill:test:success";

    // 业务失败次数 Key
    private static final String FAIL_COUNT_KEY = "seckill:test:fail";

    // 初始化测试库存
    @Override
    public void initTestStock(Integer stock) {
        redisTemplate.opsForValue().set(
                TEST_STOCK_KEY,
                String.valueOf(stock)
        );

        // 每次初始化库存时，重置统计数据
        redisTemplate.opsForValue().set(SUCCESS_COUNT_KEY, "0");
        redisTemplate.opsForValue().set(FAIL_COUNT_KEY, "0");
    }

    // 使用 Lua 脚本原子扣减库存
    @Override
    public Long deductStock() {

        String luaScript =
                "local stock = tonumber(redis.call('GET', KEYS[1])) " +
                        "if stock == nil or stock <= 0 then " +
                        "    return 0 " +
                        "end " +
                        "redis.call('DECR', KEYS[1]) " +
                        "return 1";

        DefaultRedisScript<Long> redisScript = new DefaultRedisScript<>();

        redisScript.setScriptText(luaScript);
        redisScript.setResultType(Long.class);

        Long result = redisTemplate.execute(
                redisScript,
                Collections.singletonList(TEST_STOCK_KEY)
        );

        // 根据 Lua 返回值统计业务结果
        if (result != null && result == 1) {
            redisTemplate.opsForValue().increment(SUCCESS_COUNT_KEY);
        } else {
            redisTemplate.opsForValue().increment(FAIL_COUNT_KEY);
        }

        return result;
    }

    // 获取业务成功次数
    @Override
    public Long getSuccessCount() {
        String count = redisTemplate.opsForValue().get(SUCCESS_COUNT_KEY);

        return count == null ? 0L : Long.valueOf(count);
    }

    // 获取业务失败次数
    @Override
    public Long getFailCount() {
        String count = redisTemplate.opsForValue().get(FAIL_COUNT_KEY);

        return count == null ? 0L : Long.valueOf(count);
    }
}