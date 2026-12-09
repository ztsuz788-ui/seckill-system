package com.example.seckillsystem.producer;

import com.example.seckillsystem.config.RabbitMQConfig;
import com.example.seckillsystem.exception.MessageSendUncertainException;
import com.example.seckillsystem.message.SeckillMessage;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.ReturnedMessage;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Component
public class SeckillMessageProducer {

    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;

    public SeckillMessageProducer(
            RabbitTemplate rabbitTemplate,
            ObjectMapper objectMapper) {
        this.rabbitTemplate = rabbitTemplate;
        this.objectMapper = objectMapper;
    }

    public void sendSeckillMessage(SeckillMessage message) {

        // 1. 消息发送前序列化
        final String json;

        try {
            json = objectMapper.writeValueAsString(message);
        } catch (JsonProcessingException e) {
            // 此时尚未调用 RabbitMQ，可以确定消息没有发送
            throw new RuntimeException("秒杀消息序列化失败", e);
        }

        // 2. 创建关联数据
        CorrelationData correlationData =
                new CorrelationData(message.getMessageId());

        // 3. 发送消息
        try {
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.SECKILL_EXCHANGE,
                    RabbitMQConfig.SECKILL_ROUTING_KEY,
                    json,
                    correlationData
            );
        } catch (Exception e) {
            // 调用发送方法后出现异常，不能简单断定消息未投递
            throw new MessageSendUncertainException(
                    "RabbitMQ 发送过程异常，消息状态未知", e);
        }

        // 4. 等待 Publisher Confirm
        final CorrelationData.Confirm confirm;

        try {
            confirm = correlationData.getFuture()
                    .get(5, TimeUnit.SECONDS);

        } catch (TimeoutException e) {

            throw new MessageSendUncertainException(
                    "RabbitMQ Confirm 超时，消息状态未知", e);

        } catch (InterruptedException e) {

            // 保留线程中断标记
            Thread.currentThread().interrupt();

            throw new MessageSendUncertainException(
                    "等待 RabbitMQ Confirm 时线程被中断，消息状态未知", e);

        } catch (Exception e) {

            throw new MessageSendUncertainException(
                    "获取 RabbitMQ Confirm 结果失败，消息状态未知", e);
        }

        // 5. 检查 Broker 是否 ACK
        if (!confirm.isAck()) {
            throw new RuntimeException(
                    "RabbitMQ 明确拒绝消息：" + confirm.getReason());
        }

        // 6. 检查消息是否被退回
        ReturnedMessage returned = correlationData.getReturned();

        if (returned != null) {
            throw new RuntimeException(
                    "RabbitMQ 消息无法路由到队列：" +
                            returned.getReplyText());
        }

        System.out.println(
                "RabbitMQ 消息确认成功：" + message.getMessageId());
    }
}