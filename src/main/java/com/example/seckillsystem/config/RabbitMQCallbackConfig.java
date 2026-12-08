package com.example.seckillsystem.config;

import jakarta.annotation.PostConstruct;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class RabbitMQCallbackConfig {

    private final RabbitTemplate rabbitTemplate;

    public RabbitMQCallbackConfig(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @PostConstruct
    public void init() {

        // 注册生产者确认回调
        rabbitTemplate.setConfirmCallback(
                (correlationData, ack, cause) -> {

                    if (ack) {
                        System.out.println("RabbitMQ 消息发送确认成功！");
                        if (correlationData != null) {
                            System.out.println("消息ID：" + correlationData.getId());
                        }
                    } else {
                        System.out.println("RabbitMQ 消息发送确认失败！");
                        System.out.println("消息ID：" +
                                (correlationData == null ? null : correlationData.getId()));
                        System.out.println("失败原因：" + cause);
                    }

                }
        );

        // 注册消息退回回调
        rabbitTemplate.setReturnsCallback(returned -> {

            System.out.println("消息无法路由到队列！");
            System.out.println("退回消息：" + returned.getMessage());
            System.out.println("交换机：" + returned.getExchange());
            System.out.println("路由键：" + returned.getRoutingKey());
            System.out.println("退回原因：" + returned.getReplyText());

        });
    }
}
