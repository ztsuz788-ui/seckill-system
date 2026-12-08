package com.example.seckillsystem.producer;

import com.example.seckillsystem.config.RabbitMQConfig;
import com.example.seckillsystem.exception.MessageSendUncertainException;
import com.example.seckillsystem.message.SeckillMessage;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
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

        try {
            // 1. 将消息对象转换成 JSON
            String json = objectMapper.writeValueAsString(message);

            // 2. 创建消息关联数据
            CorrelationData correlationData =
                    new CorrelationData(message.getMessageId());

            // 3. 发送消息
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.SECKILL_EXCHANGE,
                    RabbitMQConfig.SECKILL_ROUTING_KEY,
                    json,
                    correlationData
            );

            // 4. 等待 RabbitMQ 的 Publisher Confirm
            CorrelationData.Confirm confirm =
                    correlationData.getFuture().get(5, TimeUnit.SECONDS);

            // 5. 检查 RabbitMQ 是否确认接收
            if (!confirm.isAck()) {
                throw new RuntimeException(
                        "RabbitMQ 消息发送失败：" + confirm.getReason());
            }

            // 6. 检查消息是否被退回
            if (correlationData.getReturned() != null) {
                throw new RuntimeException(
                        "RabbitMQ 消息无法路由到队列");
            }

            System.out.println(
                    "RabbitMQ 消息确认成功：" + message.getMessageId());

        } catch (JsonProcessingException e) {

            throw new RuntimeException("秒杀消息序列化失败", e);

        } catch (TimeoutException e) {

            throw new MessageSendUncertainException(
                    "RabbitMQ 确认超时，消息状态未知", e);

        } catch (Exception e) {

            throw new RuntimeException("秒杀消息发送异常", e);
        }
    }
}