package com.example.seckillsystem.service;

public interface RedisService {

    // 将秒杀库存写入 Redis
    void setSeckillStock(Long activityProductId, Integer stock);

    // 获取 Redis 中的秒杀库存
    Integer getSeckillStock(Long activityProductId);

    // 删除 Redis 中的秒杀库存
    void deleteSeckillStock(Long activityProductId);
}