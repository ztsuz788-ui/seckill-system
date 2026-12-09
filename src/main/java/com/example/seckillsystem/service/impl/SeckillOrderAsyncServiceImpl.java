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
import java.util.Objects;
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


    /**
     * 消费 RabbitMQ 秒杀消息
     *
     * MySQL 库存扣减、订单创建、消息处理成功标记
     * 必须在同一个事务中完成。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void processSeckillMessage(SeckillMessage message) {

        // 1. 检查消息参数
        if (message == null
                || message.getMessageId() == null
                || message.getMessageId().isBlank()
                || message.getUserId() == null
                || message.getActivityProductId() == null) {

            throw new BusinessException("秒杀消息参数不完整");
        }

        // 2. 查询生产端提前创建的消息日志
        // 注意：这里不再 INSERT，避免 message_id 唯一索引冲突
        MqMessageLog messageLog =
                mqMessageLogMapper.findByMessageId(message.getMessageId());

        if (messageLog == null) {
            throw new BusinessException("秒杀消息记录不存在");
        }

        // 3. 检查消息是否属于当前用户
        if (!Objects.equals(
                messageLog.getUserId(),
                message.getUserId())) {

            throw new BusinessException("秒杀消息用户信息不匹配");
        }

        // 4. 只允许处理 PENDING 状态的消息
        if (messageLog.getStatus() == null
                || messageLog.getStatus() != 0) {

            // SUCCESS 和 FAILED 消息都不能再次创建订单
            throw new BusinessException("消息已处理或当前状态不允许处理");
        }

        // 5. 查询活动商品
        SeckillActivityProduct activityProduct =
                activityProductMapper.findById(
                        message.getActivityProductId()
                );

        if (activityProduct == null) {
            throw new BusinessException("活动商品不存在");
        }

        // 6. 查询秒杀活动
        SeckillActivity activity =
                activityService.findById(
                        activityProduct.getActivityId()
                );

        if (activity == null) {
            throw new BusinessException("秒杀活动不存在");
        }

        // 7. 检查活动状态和时间
        LocalDateTime now = LocalDateTime.now();

        if (activity.getStatus() == null
                || activity.getStatus() != 1) {

            throw new BusinessException("秒杀活动已停用");
        }

        if (now.isBefore(activity.getStartTime())) {
            throw new BusinessException("秒杀活动尚未开始");
        }

        // 活动结束边界：now >= endTime
        if (!now.isBefore(activity.getEndTime())) {
            throw new BusinessException("秒杀活动已结束");
        }

        // 8. MySQL 条件扣减库存
        int rows = activityProductMapper.deductStock(
                message.getActivityProductId()
        );

        if (rows == 0) {
            throw new BusinessException("MySQL 库存不足");
        }

        // 9. 创建秒杀订单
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

            // 唯一索引拦截重复下单
            throw new BusinessException(
                    "你已经参加过该商品的秒杀，不能重复下单"
            );
        }

        // 10. 标记消息处理成功
        // 与订单创建、MySQL 库存扣减处于同一个事务
        int updateRows = mqMessageLogMapper.markAsProcessed(
                message.getMessageId()
        );

        if (updateRows == 0) {
            throw new RuntimeException("消息处理记录更新失败");
        }

        // 方法正常结束后，Spring 提交事务：
        // MySQL 库存扣减成功
        // 订单创建成功
        // 消息状态更新为 SUCCESS
    }
}