package com.example.seckillsystem.service;

import com.example.seckillsystem.dto.SeckillOrderDTO;
import com.example.seckillsystem.entity.SeckillOrder;

import java.util.List;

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

    // 查询当前用户的全部订单
    List<SeckillOrder> findByUserId(Long userId);

    // 提交异步秒杀请求
    String submitSeckillOrder(Long userId, Long activityProductId);

    // 取消待支付订单
    SeckillOrder cancelOrder(Long orderId, Long userId);

    // 查询当前用户的订单列表（包含商品名称）
    List<SeckillOrderDTO> findOrderDTOListByUserId(Long userId);

    // 根据订单ID和用户ID查询订单详情（包含商品名称）
    SeckillOrderDTO findOrderDTOByIdAndUserId(Long id, Long userId);
}