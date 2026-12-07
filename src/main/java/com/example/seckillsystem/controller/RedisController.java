package com.example.seckillsystem.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/api/redis")
public class RedisController {

    @Autowired
    private StringRedisTemplate redisTemplate;

    // 写入 Redis
    @PostMapping("/set")
    public String set(@RequestParam String key,
                      @RequestParam String value) {

        redisTemplate.opsForValue().set(key, value);
        return "Redis 写入成功";
    }

    // 读取 Redis
    @GetMapping("/get")
    public String get(@RequestParam String key) {

        String value = redisTemplate.opsForValue().get(key);

        if (value == null) {
            return "数据不存在";
        }

        return value;
    }

    // 删除 Redis
    @DeleteMapping("/delete")
    public String delete(@RequestParam String key) {

        Boolean result = redisTemplate.delete(key);

        return Boolean.TRUE.equals(result)
                ? "Redis 删除成功"
                : "数据不存在";
    }
}
