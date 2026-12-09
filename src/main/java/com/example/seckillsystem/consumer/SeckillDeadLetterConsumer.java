package com.example.seckillsystem.consumer;

import com.example.seckillsystem.entity.MqMessageLog;
import com.example.seckillsystem.service.MqMessageLogService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rabbitmq.client.Channel;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

@Component
public class SeckillDeadLetterConsumer {

    private final ObjectMapper objectMapper;
    private final MqMessageLogService messageLogService;

    public SeckillDeadLetterConsumer(
            ObjectMapper objectMapper,
            MqMessageLogService messageLogService) {
        this.objectMapper = objectMapper;
        this.messageLogService = messageLogService;
    }

    @RabbitListener(queues = "seckill.dlq.queue")
    public void receiveDeadLetter(
            Message message,
            Channel channel,
            @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag
    ) throws Exception {

        String messageId;

        // 1. 解析原始消息
        try {
            String json = new String(
                    message.getBody(),
                    StandardCharsets.UTF_8
            );

            JsonNode jsonNode = objectMapper.readTree(json);

            JsonNode messageIdNode = jsonNode.get("messageId");

            if (messageIdNode == null
                    || messageIdNode.isNull()
                    || messageIdNode.asText().isBlank()) {

                System.err.println("死信消息缺少 messageId，丢弃该异常消息");
                channel.basicAck(deliveryTag, false);
                return;
            }

            messageId = messageIdNode.asText();

        } catch (Exception e) {

            // 无法解析的消息属于异常格式消息
            // 不进行无限重试
            System.err.println("死信消息解析失败：" + e.getMessage());

            channel.basicAck(deliveryTag, false);
            return;
        }

        try {

            // 2. 查询原始消息日志
            MqMessageLog messageLog =
                    messageLogService.findByMessageId(messageId);

            if (messageLog == null) {

                System.err.println(
                        "找不到对应的消息日志：" + messageId
                );

                channel.basicAck(deliveryTag, false);
                return;
            }

            Integer status = messageLog.getStatus();

            // 3. 只有 PENDING 才转为人工核查
            if (status != null && status == 0) {

                messageLogService.markAsManualReview(
                        messageId,
                        "秒杀消息进入死信队列，系统异常，等待人工核查"
                );

                System.out.println(
                        "消息已转为 MANUAL_REVIEW：" + messageId
                );

            } else {

                System.out.println(
                        "消息已经处于终态，不覆盖原状态：" +
                                messageId + "，当前状态：" + status
                );
            }

            // 4. 数据库状态处理成功，确认死信
            channel.basicAck(deliveryTag, false);

        } catch (Exception e) {

            System.err.println(
                    "死信处理失败，消息重新入队：" + e.getMessage()
            );

            // 数据库等基础设施异常时保留消息
            channel.basicNack(deliveryTag, false, true);
        }
    }
}