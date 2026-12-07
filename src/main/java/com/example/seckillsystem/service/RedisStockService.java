package com.example.seckillsystem.service;

public interface RedisStockService {

    // 将 MySQL 中的活动商品库存预热到 Redis
    void initStock(Long activityProductId);

}
