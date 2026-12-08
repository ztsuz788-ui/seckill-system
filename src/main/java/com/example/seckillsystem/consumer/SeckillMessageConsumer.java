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

        // 1. 先解析消息，获取消息ID
        SeckillMessage message;

        try {
            message = objectMapper.readValue(json, SeckillMessage.class);
        } catch (Exception e) {
            System.out.println("秒杀消息解析失败：" + e.getMessage());

            // 无法解析消息，也就无法确定应该补偿哪件商品
            // 先拒绝消息，将其送入死信队列
            channel.basicNack(deliveryTag, false, false);
            return;
        }

        // 检查消息关键字段
        if (message.getMessageId() == null
                || message.getMessageId().isBlank()
                || message.getUserId() == null
                || message.getActivityProductId() == null) {

            System.out.println("秒杀消息参数不完整，进入死信队列");

            channel.basicNack(deliveryTag, false, false);
            return;
        }
        try {
            // 先检查消息是否已经成功处理
            if (messageLogService.isProcessed(message.getMessageId())) {
                System.out.println("检测到已处理的重复消息，直接确认："
                        + message.getMessageId());

                channel.basicAck(deliveryTag, false);
                return;
            }
            // 2. 执行异步订单业务
            asyncService.processSeckillMessage(message);

            // 3. 业务成功，确认消息
            channel.basicAck(deliveryTag, false);

            System.out.println(
                    "秒杀订单处理成功：" + message.getMessageId());

        } catch (BusinessException e) {
            // 业务拒绝：恢复 Redis 库存，然后确认消息
            System.out.println("秒杀业务拒绝：" + e.getMessage());

            Long compensateResult = redisService.compensateSeckillStock(
                    message.getMessageId(),
                    message.getActivityProductId()
            );

            System.out.println("Redis 库存补偿结果：" + compensateResult);

            // 业务拒绝已经处理，不需要进入死信队列
            channel.basicAck(deliveryTag, false);

        } catch (Exception e) {
            // 系统异常：暂时不补偿，避免误恢复库存
            System.out.println("秒杀系统异常：" + e.getMessage());

            // 交由 RabbitMQ 的死信机制处理
            channel.basicNack(deliveryTag, false, false);
        }
    }
}