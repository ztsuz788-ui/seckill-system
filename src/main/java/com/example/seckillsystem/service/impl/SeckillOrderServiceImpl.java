package com.example.seckillsystem.service.impl;

import com.example.seckillsystem.dto.SeckillOrderDTO;
import com.example.seckillsystem.entity.Product;
import com.example.seckillsystem.entity.SeckillActivity;
import com.example.seckillsystem.entity.SeckillActivityProduct;
import com.example.seckillsystem.entity.SeckillOrder;
import com.example.seckillsystem.exception.MessageSendUncertainException;
import com.example.seckillsystem.mapper.ProductMapper;
import com.example.seckillsystem.mapper.SeckillActivityProductMapper;
import com.example.seckillsystem.mapper.SeckillOrderMapper;
import com.example.seckillsystem.message.SeckillMessage;
import com.example.seckillsystem.producer.SeckillMessageProducer;
import com.example.seckillsystem.service.MqMessageLogService;
import com.example.seckillsystem.service.RedisService;
import com.example.seckillsystem.service.SeckillActivityService;
import com.example.seckillsystem.service.SeckillOrderDbService;
import com.example.seckillsystem.service.SeckillOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class SeckillOrderServiceImpl implements SeckillOrderService {

    @Autowired
    private SeckillActivityProductMapper seckillActivityProductMapper;

    @Autowired
    private SeckillOrderMapper seckillOrderMapper;

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private SeckillActivityService seckillActivityService;

    @Autowired
    private RedisService redisService;

    @Autowired
    private SeckillOrderDbService seckillOrderDbService;

    @Autowired
    private SeckillMessageProducer seckillMessageProducer;

    @Autowired
    private MqMessageLogService mqMessageLogService;


    // ==================== 订单查询 ====================

    @Override
    public SeckillOrder findById(Long id) {
        return seckillOrderMapper.findById(id);
    }

    @Override
    public SeckillOrder findByOrderNo(String orderNo) {
        return seckillOrderMapper.findByOrderNo(orderNo);
    }

    @Override
    public List<SeckillOrder> findByUserId(Long userId) {
        return seckillOrderMapper.findByUserId(userId);
    }

    @Override
    public SeckillOrder findByIdAndUserId(Long id, Long userId) {
        return seckillOrderMapper.findByIdAndUserId(id, userId);
    }

    @Override
    public SeckillOrder findByOrderNoAndUserId(String orderNo, Long userId) {
        return seckillOrderMapper.findByOrderNoAndUserId(orderNo, userId);
    }

    @Override
    public List<SeckillOrderDTO> findOrderDTOListByUserId(Long userId) {
        return seckillOrderMapper.findOrderDTOListByUserId(userId);
    }

    @Override
    public SeckillOrderDTO findOrderDTOByIdAndUserId(Long id, Long userId) {
        return seckillOrderMapper.findOrderDTOByIdAndUserId(id, userId);
    }


    // ==================== 商品状态校验 ====================

    /**
     * 校验活动商品关联的普通商品是否存在且上架
     */
    private void checkProductAvailable(SeckillActivityProduct activityProduct) {

        Product product = productMapper.findById(
                activityProduct.getProductId()
        );

        if (product == null) {
            throw new RuntimeException("关联商品不存在");
        }

        if (product.getStatus() == null || product.getStatus() != 1) {
            throw new RuntimeException("商品已下架，无法参与秒杀");
        }
    }


    // ==================== 活动状态校验 ====================

    /**
     * 校验秒杀活动是否正在进行
     */
    private void checkActivityAvailable(SeckillActivity activity) {

        if (activity == null) {
            throw new RuntimeException("秒杀活动不存在");
        }

        LocalDateTime now = LocalDateTime.now();

        if (activity.getStatus() == null
                || activity.getStatus() != 1) {
            throw new RuntimeException("秒杀活动已停用");
        }

        if (now.isBefore(activity.getStartTime())) {
            throw new RuntimeException("秒杀活动尚未开始");
        }

        // 活动结束边界：now >= endTime
        if (!now.isBefore(activity.getEndTime())) {
            throw new RuntimeException("秒杀活动已结束");
        }
    }


    // ==================== 同步秒杀 ====================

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

        // 3. 校验普通商品是否上架
        checkProductAvailable(activityProduct);

        // 4. 查询秒杀活动
        SeckillActivity activity =
                seckillActivityService.findById(activityProduct.getActivityId());

        // 5. 校验活动状态和时间
        checkActivityAvailable(activity);

        // 6. Redis + Lua 原子扣减库存
        Long result = redisService.deductSeckillStock(activityProductId);

        if (result == null || result != 1L) {
            throw new RuntimeException("Redis 库存不足");
        }

        // 7. 调用独立的 MySQL 事务服务
        try {

            return seckillOrderDbService.createOrderInDb(
                    userId,
                    activityProductId
            );

        } catch (RuntimeException e) {

            // 8. MySQL 事务失败，恢复 Redis 库存
            try {
                redisService.increaseSeckillStock(activityProductId);

            } catch (RuntimeException compensationException) {
                e.addSuppressed(compensationException);
            }

            throw e;
        }
    }


    // ==================== 异步秒杀 ====================

    /**
     * 提交异步秒杀请求
     */
    @Override
    public String submitSeckillOrder(Long userId, Long activityProductId) {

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

        // 3. 校验普通商品是否上架
        checkProductAvailable(activityProduct);

        // 4. 查询秒杀活动
        SeckillActivity activity =
                seckillActivityService.findById(activityProduct.getActivityId());

        // 5. 校验活动状态和时间
        checkActivityAvailable(activity);

        // 6. Redis Lua 原子扣减库存
        Long result = redisService.deductSeckillStock(activityProductId);

        if (result == null || result != 1L) {
            throw new RuntimeException("Redis 库存不足");
        }

        // 7. 创建秒杀消息
        String messageId = UUID.randomUUID().toString();

        SeckillMessage message = new SeckillMessage();
        message.setMessageId(messageId);
        message.setUserId(userId);
        message.setActivityProductId(activityProductId);

        // 8. 先创建消息日志，再发送 RabbitMQ
        // 保证消费者处理消息之前，前端就能查询到 PENDING 状态
        try {

            mqMessageLogService.createMessageLog(
                    messageId,
                    "SECKILL_ORDER",
                    userId
            );

        } catch (RuntimeException e) {

            // 消息日志创建失败，消息尚未发送
            // 尝试恢复 Redis 库存
            try {

                redisService.increaseSeckillStock(activityProductId);

            } catch (RuntimeException compensationException) {

                e.addSuppressed(compensationException);

                System.err.println(
                        "消息日志创建失败，同时 Redis 库存补偿失败，活动商品ID：" +
                                activityProductId
                );
            }

            throw new RuntimeException("创建秒杀消息记录失败", e);
        }

        // 9. 发送 RabbitMQ 消息
        try {

            seckillMessageProducer.sendSeckillMessage(message);

            // Confirm 成功不代表订单已经创建成功
            // 最终结果由消费者处理后更新消息日志
            return messageId;

        } catch (MessageSendUncertainException e) {

            // RabbitMQ Confirm 超时或发送状态未知
            // 不恢复 Redis 库存
            // 不标记消息 FAILED
            // 保留 PENDING 状态，等待消息处理或后续核查

            System.err.println(
                    "RabbitMQ 消息发送状态未知：" + messageId
            );

            // 返回 messageId，让前端继续查询消息处理状态
            return messageId;

        } catch (RuntimeException e) {

            // 10. RabbitMQ 明确发送失败
            // 尝试恢复 Redis 库存

            boolean compensationSucceeded = false;

            try {

                redisService.increaseSeckillStock(activityProductId);

                compensationSucceeded = true;

                System.out.println(
                        "Redis 库存补偿成功，messageId：" + messageId
                );

            } catch (RuntimeException compensationException) {

                e.addSuppressed(compensationException);

                System.err.println(
                        "Redis 库存补偿失败，需要人工核查，messageId：" +
                                messageId
                );
            }

            // 11. Redis 补偿失败
            // 不能直接标记 FAILED，改为 MANUAL_REVIEW
            if (!compensationSucceeded) {

                try {

                    mqMessageLogService.markAsManualReview(
                            messageId,
                            "RabbitMQ 消息发送失败，同时 Redis 库存补偿失败，需要人工核查。原因：" +
                                    e.getMessage()
                    );

                } catch (RuntimeException logException) {

                    e.addSuppressed(logException);

                    System.err.println(
                            "消息转人工核查状态失败，messageId：" + messageId
                    );
                }

                throw new RuntimeException(
                        "秒杀消息发送失败，Redis 库存补偿也失败，已进入人工核查流程",
                        e
                );
            }

            // 12. Redis 补偿成功
            // 将消息日志标记为 FAILED
            try {

                mqMessageLogService.markAsFailed(
                        messageId,
                        "秒杀消息发送失败，Redis 库存已恢复。原因：" +
                                e.getMessage()
                );

            } catch (RuntimeException logException) {

                // 日志更新失败，尝试转为 MANUAL_REVIEW
                e.addSuppressed(logException);

                try {

                    mqMessageLogService.markAsManualReview(
                            messageId,
                            "Redis 库存已恢复，但消息日志状态更新失败，需要人工核查。原因：" +
                                    logException.getMessage()
                    );

                } catch (RuntimeException reviewException) {

                    e.addSuppressed(reviewException);

                    System.err.println(
                            "消息日志更新和人工核查状态更新均失败，messageId：" +
                                    messageId
                    );
                }

                throw new RuntimeException(
                        "Redis 库存已恢复，但消息日志状态更新失败，需要核查",
                        e
                );
            }

            // 13. 库存恢复成功，日志也成功标记为 FAILED
            throw new RuntimeException(
                    "秒杀消息发送失败，Redis 库存已恢复",
                    e
            );
        }
    }


    // ==================== 取消订单 ====================

    /**
     * 取消待支付订单
     */
    @Override
    public SeckillOrder cancelOrder(Long orderId, Long userId) {

        // 1. 参数校验
        if (orderId == null || userId == null) {
            throw new RuntimeException("订单ID和用户ID不能为空");
        }

        // 2. MySQL 事务中完成：
        // 查询订单、订单状态更新、活动商品库存恢复
        SeckillOrder order =
                seckillOrderDbService.cancelOrderInDb(orderId, userId);

        // 3. Redis 幂等库存补偿
        Long result;

        try {

            result = redisService.compensateOrderStock(
                    order.getId(),
                    order.getActivityProductId()
            );

        } catch (RuntimeException e) {

            throw new RuntimeException(
                    "订单已取消，但 Redis 库存恢复失败，需要后续补偿",
                    e
            );
        }

        // 4. 检查 Redis 补偿结果
        if (result == null || result == -1L) {

            throw new RuntimeException(
                    "订单已取消，但 Redis 库存不存在或恢复失败，需要后续补偿"
            );
        }

        // result == 1：本次成功恢复库存
        // result == 0：此前已经补偿过，不重复恢复

        return order;
    }
}