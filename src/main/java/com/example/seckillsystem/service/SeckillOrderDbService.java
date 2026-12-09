package com.example.seckillsystem.service;

import com.example.seckillsystem.entity.SeckillOrder;

public interface SeckillOrderDbService {

    // 在 MySQL 事务中完成库存扣减和订单创建
    SeckillOrder createOrderInDb(Long userId, Long activityProductId);

    SeckillOrder cancelOrderInDb(Long orderId, Long userId);
}