package com.example.seckillsystem.controller;

import com.example.seckillsystem.config.RabbitMQConfig;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
public class RabbitMQTestController {

    private final RabbitTemplate rabbitTemplate;

    public RabbitMQTestController(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @PostMapping("/api/rabbitmq/send")
    public String sendMessage(@RequestParam String message) {

        // 为当前消息生成唯一 ID
        String messageId = UUID.randomUUID().toString();

        // 创建消息关联对象
        CorrelationData correlationData =
                new CorrelationData(messageId);

        // 发送消息，并携带关联对象
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.TEST_EXCHANGE,
                RabbitMQConfig.TEST_ROUTING_KEY,
                message,
                correlationData
        );

        return "RabbitMQ 消息发送成功，消息ID：" + messageId;
    }
}