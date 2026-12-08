package com.example.seckillsystem.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    // 正常队列
    public static final String TEST_QUEUE = "seckill.test.queue";

    // 正常交换机
    public static final String TEST_EXCHANGE = "seckill.test.exchange";

    // 正常路由键
    public static final String TEST_ROUTING_KEY = "seckill.test";

    // 死信交换机
    public static final String DLX_EXCHANGE = "seckill.dlx.exchange";

    // 死信队列
    public static final String DLQ_QUEUE = "seckill.dlq.queue";

    // 死信路由键
    public static final String DLQ_ROUTING_KEY = "seckill.dlq";

    // 秒杀业务交换机
    public static final String SECKILL_EXCHANGE =
            "seckill.order.exchange";

    // 秒杀业务队列
    public static final String SECKILL_QUEUE =
            "seckill.order.queue";

    // 秒杀业务路由键
    public static final String SECKILL_ROUTING_KEY =
            "seckill.order";

    // 创建正常队列，并绑定死信交换机
    @Bean
    public Queue testQueue() {
        return QueueBuilder.durable(TEST_QUEUE)
                .deadLetterExchange(DLX_EXCHANGE)
                .deadLetterRoutingKey(DLQ_ROUTING_KEY)
                .build();
    }

    // 创建正常交换机
    @Bean
    public DirectExchange testExchange() {
        return new DirectExchange(TEST_EXCHANGE);
    }

    // 正常队列绑定正常交换机
    @Bean
    public Binding testBinding() {
        return BindingBuilder
                .bind(testQueue())
                .to(testExchange())
                .with(TEST_ROUTING_KEY);
    }

    // 创建死信交换机
    @Bean
    public DirectExchange deadLetterExchange() {
        return new DirectExchange(DLX_EXCHANGE);
    }

    // 创建死信队列
    @Bean
    public Queue deadLetterQueue() {
        return QueueBuilder.durable(DLQ_QUEUE).build();
    }

    // 死信队列绑定死信交换机
    @Bean
    public Binding deadLetterBinding() {
        return BindingBuilder
                .bind(deadLetterQueue())
                .to(deadLetterExchange())
                .with(DLQ_ROUTING_KEY);
    }

    // 创建秒杀业务队列
    @Bean
    public Queue seckillQueue() {
        return QueueBuilder.durable(SECKILL_QUEUE)
                .deadLetterExchange(DLX_EXCHANGE)
                .deadLetterRoutingKey(DLQ_ROUTING_KEY)
                .build();
    }

    // 创建秒杀业务交换机
    @Bean
    public DirectExchange seckillExchange() {
        return new DirectExchange(SECKILL_EXCHANGE);
    }

    // 绑定秒杀业务队列和交换机
    @Bean
    public Binding seckillBinding() {
        return BindingBuilder
                .bind(seckillQueue())
                .to(seckillExchange())
                .with(SECKILL_ROUTING_KEY);
    }
}
