package com.example.seckillsystem.service.impl;

import com.example.seckillsystem.entity.SeckillActivity;
import com.example.seckillsystem.entity.SeckillActivityProduct;
import com.example.seckillsystem.entity.SeckillOrder;
import com.example.seckillsystem.exception.MessageSendUncertainException;
import com.example.seckillsystem.mapper.SeckillActivityProductMapper;
import com.example.seckillsystem.mapper.SeckillOrderMapper;
import com.example.seckillsystem.message.SeckillMessage;
import com.example.seckillsystem.producer.SeckillMessageProducer;
import java.util.UUID;

import com.example.seckillsystem.service.RedisService;
import com.example.seckillsystem.service.SeckillActivityService;
import com.example.seckillsystem.service.SeckillOrderDbService;
import com.example.seckillsystem.service.SeckillOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class SeckillOrderServiceImpl implements SeckillOrderService {

    @Autowired
    private SeckillActivityProductMapper seckillActivityProductMapper;

    @Autowired
    private SeckillOrderMapper seckillOrderMapper;

    @Autowired
    private SeckillActivityService seckillActivityService;

    @Autowired
    private RedisService redisService;

    @Autowired
    private SeckillOrderDbService seckillOrderDbService;

    @Autowired
    private SeckillMessageProducer seckillMessageProducer;

    @Override
    public SeckillOrder findById(Long id) {
        return seckillOrderMapper.findById(id);
    }

    @Override
    public SeckillOrder findByOrderNo(String orderNo) {
        return seckillOrderMapper.findByOrderNo(orderNo);
    }


    // 根据订单 ID 和用户 ID 查询
    @Override
    public SeckillOrder findByIdAndUserId(Long id, Long userId) {
        return seckillOrderMapper.findByIdAndUserId(id, userId);
    }

    // 根据订单编号和用户 ID 查询
    @Override
    public SeckillOrder findByOrderNoAndUserId(String orderNo, Long userId) {
        return seckillOrderMapper.findByOrderNoAndUserId(orderNo, userId);
    }

    /**
     * 创建秒杀订单
     */
    @Override
    public SeckillOrder createOrder(Long userId, Long activityProductId) {

        // 1. 参数校验
        if (userId == null || activityProductId == null) {
            throw new RuntimeException("用户ID和活动商品ID不能为空");
        }

        // 2. 查询活动商品
        SeckillActivityProduct activityProduct =
                seckillActivityProductMapper.findById(activityProductId);

        if (activityProduct == null) {
            throw new RuntimeException("活动商品不存在");
        }

        // 3. 查询秒杀活动
        SeckillActivity activity =
                seckillActivityService.findById(activityProduct.getActivityId());

        if (activity == null) {
            throw new RuntimeException("秒杀活动不存在");
        }

        // 4. 校验活动状态和时间
        LocalDateTime now = LocalDateTime.now();

        if (activity.getStatus() != 1
                || now.isBefore(activity.getStartTime())
                || now.isAfter(activity.getEndTime())) {
            throw new RuntimeException("秒杀活动未开始或已结束");
        }

        // 5. Redis + Lua 原子扣减库存
        Long result = redisService.deductSeckillStock(activityProductId);

        if (result == null || result != 1L) {
            throw new RuntimeException("Redis 库存不足");
        }

        // 6. 调用独立的 MySQL 事务服务
        try {
            return seckillOrderDbService.createOrderInDb(
                    userId, activityProductId
            );
        } catch (RuntimeException e) {

            // 7. MySQL 事务失败，恢复 Redis 库存
            redisService.increaseSeckillStock(activityProductId);

            throw e;
        }
    }

    @Override
    public String submitSeckillOrder(Long userId, Long activityProductId) {

        // 1. 检查请求参数
        if (userId == null || activityProductId == null) {
            throw new RuntimeException("用户ID和活动商品ID不能为空");
        }

        // 2. 查询活动商品
        SeckillActivityProduct activityProduct =
                seckillActivityProductMapper.findById(activityProductId);

        if (activityProduct == null) {
            throw new RuntimeException("活动商品不存在");
        }

        // 3. 查询秒杀活动
        SeckillActivity activity =
                seckillActivityService.findById(activityProduct.getActivityId());

        if (activity == null) {
            throw new RuntimeException("秒杀活动不存在");
        }

        // 4. 检查活动状态和时间
        LocalDateTime now = LocalDateTime.now();

        if (activity.getStatus() != 1
                || now.isBefore(activity.getStartTime())
                || now.isAfter(activity.getEndTime())) {
            throw new RuntimeException("秒杀活动未开始或已结束");
        }

        // 5. 使用 Redis Lua 原子扣减库存
        Long result = redisService.deductSeckillStock(activityProductId);

        if (result == null || result != 1L) {
            throw new RuntimeException("Redis 库存不足");
        }

        try {
            // 6. 创建秒杀消息
            SeckillMessage message = new SeckillMessage();

            String messageId = UUID.randomUUID().toString();

            message.setMessageId(messageId);
            message.setUserId(userId);
            message.setActivityProductId(activityProductId);

            // 7. 发送消息到 RabbitMQ
            seckillMessageProducer.sendSeckillMessage(message);

            // 8. 返回消息ID
            return messageId;

        } catch (MessageSendUncertainException e) {

            // 消息状态未知，暂时不能恢复 Redis 库存
            throw e;

        } catch (RuntimeException e) {

            // 确定的同步发送异常，恢复 Redis 库存
            redisService.increaseSeckillStock(activityProductId);

            throw new RuntimeException("秒杀消息发送失败", e);
        }
    }
}