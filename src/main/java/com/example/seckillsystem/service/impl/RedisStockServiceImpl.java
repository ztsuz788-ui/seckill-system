package com.example.seckillsystem.service.impl;

import com.example.seckillsystem.entity.SeckillActivityProduct;
import com.example.seckillsystem.mapper.SeckillActivityProductMapper;
import com.example.seckillsystem.service.RedisService;
import com.example.seckillsystem.service.RedisStockService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class RedisStockServiceImpl implements RedisStockService {

    @Autowired
    private SeckillActivityProductMapper activityProductMapper;

    @Autowired
    private RedisService redisService;

    @Override
    public void initStock(Long activityProductId) {

        // 1. 根据活动商品 ID 查询 MySQL
        SeckillActivityProduct activityProduct =
                activityProductMapper.findById(activityProductId);

        // 2. 判断活动商品是否存在
        if (activityProduct == null) {
            throw new RuntimeException("活动商品不存在");
        }

        // 3. 获取 MySQL 中的剩余库存
        Integer stock = activityProduct.getAvailableStock();

        // 4. 将库存写入 Redis
        redisService.setSeckillStock(activityProductId, stock);
    }
}
