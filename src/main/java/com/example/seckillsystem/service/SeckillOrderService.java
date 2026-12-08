package com.example.seckillsystem.service;

import com.example.seckillsystem.entity.SeckillOrder;

public interface SeckillOrderService {

    // 用户发起秒杀，创建订单
    SeckillOrder createOrder(Long userId, Long activityProductId);

    SeckillOrder findById(Long id);

    SeckillOrder findByOrderNo(String orderNo);

    // 提交异步秒杀请求
    String submitSeckillOrder(Long userId, Long activityProductId);
}
