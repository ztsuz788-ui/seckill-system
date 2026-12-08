package com.example.seckillsystem.consumer;

import com.example.seckillsystem.config.RabbitMQConfig;
import com.rabbitmq.client.Channel;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class RabbitMQConsumer {

    // 最大重试次数
    private static final int MAX_RETRY_COUNT = 3;

    private final RabbitTemplate rabbitTemplate;

    public RabbitMQConsumer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @RabbitListener(queues = RabbitMQConfig.TEST_QUEUE)
    public void receiveMessage(
            String message,
            Message amqpMessage,
            Channel channel,
            @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag
    ) throws Exception {

        try {
            System.out.println("开始处理消息：" + message);

            // 模拟业务处理失败
            if ("nack_test".equals(message)) {
                throw new RuntimeException("模拟业务处理失败");
            }

            System.out.println("消息处理成功：" + message);

            // 处理成功，确认消息
            channel.basicAck(deliveryTag, false);

        } catch (Exception e) {

            System.out.println("消息处理失败：" + e.getMessage());

            // 获取当前重试次数
            Map<String, Object> headers =
                    amqpMessage.getMessageProperties().getHeaders();

            Object retryValue = headers.get("retryCount");

            int retryCount = retryValue == null
                    ? 0
                    : ((Number) retryValue).intValue();

            if (retryCount < MAX_RETRY_COUNT) {

                // 重试次数加一
                int nextRetryCount = retryCount + 1;

                // 创建新的消息头
                Map<String, Object> newHeaders = new HashMap<>(headers);
                newHeaders.put("retryCount", nextRetryCount);

                // 创建新的消息属性
                MessageProperties properties = new MessageProperties();
                properties.setContentType(
                        amqpMessage.getMessageProperties().getContentType());
                properties.setHeaders(newHeaders);

                // 创建新消息
                Message newMessage = new Message(
                        amqpMessage.getBody(),
                        properties
                );

                // 重新发送消息
                rabbitTemplate.send(
                        RabbitMQConfig.TEST_EXCHANGE,
                        RabbitMQConfig.TEST_ROUTING_KEY,
                        newMessage
                );

                System.out.println(
                        "消息重新发送，当前重试次数：" + nextRetryCount);

                // 确认原消息
                channel.basicAck(deliveryTag, false);

            } else {

                System.out.println("达到最大重试次数，停止重试");

                // 拒绝消息，不重新入队
                channel.basicNack(deliveryTag, false, false);
            }
        }
    }
}
