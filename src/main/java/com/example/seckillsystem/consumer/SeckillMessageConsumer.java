package com.example.seckillsystem.consumer;

import com.example.seckillsystem.config.RabbitMQConfig;
import com.example.seckillsystem.exception.BusinessException;
import com.example.seckillsystem.message.SeckillMessage;
import com.example.seckillsystem.service.MqMessageLogService;
import com.example.seckillsystem.service.RedisService;
import com.example.seckillsystem.service.SeckillOrderAsyncService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rabbitmq.client.Channel;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

@Component
public class SeckillMessageConsumer {

    private final ObjectMapper objectMapper;
    private final SeckillOrderAsyncService asyncService;
    private final MqMessageLogService messageLogService;
    private final RedisService redisService;

    public SeckillMessageConsumer(
            ObjectMapper objectMapper,
            SeckillOrderAsyncService asyncService,
            MqMessageLogService messageLogService,
            RedisService redisService) {

        this.objectMapper = objectMapper;
        this.asyncService = asyncService;
        this.messageLogService = messageLogService;
        this.redisService = redisService;
    }

    @RabbitListener(queues = RabbitMQConfig.SECKILL_QUEUE)
    public void receiveMessage(
            String json,
            Channel channel,
            @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag
    ) throws Exception {

        // 1. 解析 RabbitMQ 消息
        SeckillMessage message;

        try {
            message = objectMapper.readValue(
                    json,
                    SeckillMessage.class
            );

        } catch (Exception e) {

            System.err.println("秒杀消息解析失败：" + e.getMessage());

            // 无法解析消息，无法确定库存补偿对象
            // 送入死信队列
            channel.basicNack(deliveryTag, false, false);
            return;
        }

        // 2. 检查消息关键字段
        if (message == null
                || message.getMessageId() == null
                || message.getMessageId().isBlank()
                || message.getUserId() == null
                || message.getActivityProductId() == null) {

            System.err.println("秒杀消息参数不完整，进入死信队列");

            channel.basicNack(deliveryTag, false, false);
            return;
        }

        String messageId = message.getMessageId();
        Long activityProductId = message.getActivityProductId();

        try {

            // 3. 查询完整消息日志状态
            var messageLog = messageLogService.findByMessageId(messageId);

            if (messageLog == null) {
                System.err.println("找不到消息日志，进入死信队列：" + messageId);
                channel.basicNack(deliveryTag, false, false);
                return;
            }

// 4. 检查消息所属用户
            if (!java.util.Objects.equals(
                    messageLog.getUserId(),
                    message.getUserId())) {

                System.err.println("消息用户不匹配：" + messageId);
                channel.basicNack(deliveryTag, false, false);
                return;
            }

            Integer status = messageLog.getStatus();

// SUCCESS、FAILED、MANUAL_REVIEW 均不再重复处理
            if (status != null &&
                    (status == 1 || status == 2 || status == 3)) {

                System.out.println("消息已经处理，直接 ACK：" + messageId);
                channel.basicAck(deliveryTag, false);
                return;
            }

// 只允许 PENDING 消息继续处理
            if (status == null || status != 0) {
                channel.basicNack(deliveryTag, false, false);
                return;
            }

            // 4. 执行异步订单业务
            // 内部包含 MySQL 库存扣减、订单创建、消息成功标记
            asyncService.processSeckillMessage(message);

            // 5. 业务事务成功提交后，确认 RabbitMQ 消息
            channel.basicAck(deliveryTag, false);

            System.out.println(
                    "秒杀订单处理成功：" + messageId
            );

        } catch (BusinessException e) {

            // 6. 明确的业务失败
            System.err.println(
                    "秒杀业务拒绝：" + e.getMessage()
            );

            try {

                // 先恢复 Redis 库存
                Long compensateResult =
                        redisService.compensateSeckillStock(
                                messageId,
                                activityProductId
                        );

                // null 或 -1 表示补偿没有成功
                if (compensateResult == null
                        || compensateResult == -1L) {

                    throw new RuntimeException(
                            "Redis 库存补偿失败，结果：" + compensateResult
                    );
                }

                // 7. 库存补偿成功后，更新消息状态为 FAILED
                messageLogService.markAsFailed(
                        messageId,
                        e.getMessage()
                );

                System.out.println(
                        "秒杀业务失败，库存已补偿，消息已标记 FAILED：" + messageId
                );

                // 8. 业务失败已被可靠记录，确认消息
                channel.basicAck(deliveryTag, false);

            } catch (Exception compensationException) {

                // 补偿或失败状态记录异常
                // 不 ACK，交由死信机制处理
                System.err.println(
                        "秒杀失败处理异常：" + compensationException.getMessage()
                );

                channel.basicNack(deliveryTag, false, false);
            }

        } catch (Exception e) {

            // 9. 系统异常
            // 例如数据库连接异常、程序异常等
            System.err.println(
                    "秒杀系统异常：" + e.getMessage()
            );

            // 暂不恢复 Redis 库存，也不擅自标记 FAILED
            // 交由 RabbitMQ 死信机制处理
            channel.basicNack(deliveryTag, false, false);
        }
    }
}