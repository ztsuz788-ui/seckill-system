package com.example.seckillsystem.service.impl;

import com.example.seckillsystem.entity.MqMessageLog;
import com.example.seckillsystem.entity.SeckillActivity;
import com.example.seckillsystem.entity.SeckillActivityProduct;
import com.example.seckillsystem.entity.SeckillOrder;
import com.example.seckillsystem.exception.BusinessException;
import com.example.seckillsystem.mapper.MqMessageLogMapper;
import com.example.seckillsystem.mapper.SeckillActivityProductMapper;
import com.example.seckillsystem.mapper.SeckillOrderMapper;
import com.example.seckillsystem.message.SeckillMessage;
import com.example.seckillsystem.service.SeckillActivityService;
import com.example.seckillsystem.service.SeckillOrderAsyncService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class SeckillOrderAsyncServiceImpl
        implements SeckillOrderAsyncService {

    @Autowired
    private MqMessageLogMapper mqMessageLogMapper;

    @Autowired
    private SeckillActivityProductMapper activityProductMapper;

    @Autowired
    private SeckillOrderMapper orderMapper;

    @Autowired
    private SeckillActivityService activityService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void processSeckillMessage(SeckillMessage message) {

        // 1. 检查消息参数
        if (message == null
                || message.getMessageId() == null
                || message.getUserId() == null
                || message.getActivityProductId() == null) {
            throw new BusinessException("秒杀消息参数不完整");
        }

        // 2. 创建消息处理记录
        // message_id 有唯一索引，重复消息无法重复插入
        MqMessageLog messageLog = new MqMessageLog();

        messageLog.setMessageId(message.getMessageId());
        messageLog.setMessageType("SECKILL_ORDER");
        messageLog.setUserId(message.getUserId());
        messageLog.setStatus(0);

        mqMessageLogMapper.insert(messageLog);

        // 3. 查询活动商品
        SeckillActivityProduct activityProduct =
                activityProductMapper.findById(
                        message.getActivityProductId());

        if (activityProduct == null) {
            throw new BusinessException("活动商品不存在");
        }

        // 4. 检查秒杀活动是否有效
        SeckillActivity activity =
                activityService.findById(activityProduct.getActivityId());

        if (activity == null) {
            throw new BusinessException("秒杀活动不存在");
        }

        LocalDateTime now = LocalDateTime.now();

        if (activity.getStatus() != 1
                || now.isBefore(activity.getStartTime())
                || now.isAfter(activity.getEndTime())) {
            throw new BusinessException("秒杀活动未开始或已结束");
        }

        // 5. MySQL 条件扣减库存
        int rows = activityProductMapper.deductStock(
                message.getActivityProductId());

        if (rows == 0) {
            throw new BusinessException("MySQL 库存不足");
        }

        // 6. 创建订单
        SeckillOrder order = new SeckillOrder();

        String orderNo = "SK"
                + UUID.randomUUID().toString().replace("-", "");

        order.setOrderNo(orderNo);
        order.setUserId(message.getUserId());
        order.setActivityProductId(message.getActivityProductId());
        order.setSeckillPrice(activityProduct.getSeckillPrice());
        order.setQuantity(1);
        order.setStatus(0);

        try {
            orderMapper.insert(order);
        } catch (DuplicateKeyException e) {
            throw new BusinessException("你已经参加过该商品的秒杀，不能重复下单");
        }

        // 7. 标记消息处理成功
        int updateRows = mqMessageLogMapper.markAsProcessed(
                message.getMessageId());

        if (updateRows == 0) {
            throw new RuntimeException("消息处理记录更新失败");
        }
    }
}