package com.example.seckillsystem.service;

import com.example.seckillsystem.entity.SeckillOrder;

public interface SeckillOrderService {

    // 用户发起秒杀，创建订单
    SeckillOrder createOrder(Long userId, Long activityProductId);

    // 原有查询方法
    SeckillOrder findById(Long id);

    SeckillOrder findByOrderNo(String orderNo);

    // 根据订单 ID 和用户 ID 查询
    SeckillOrder findByIdAndUserId(Long id, Long userId);

    // 根据订单编号和用户 ID 查询
    SeckillOrder findByOrderNoAndUserId(String orderNo, Long userId);

    // 提交异步秒杀请求
    String submitSeckillOrder(Long userId, Long activityProductId);
}
