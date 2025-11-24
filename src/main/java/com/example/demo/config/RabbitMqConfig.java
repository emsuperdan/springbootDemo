package com.example.demo.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RabbitMQ 队列配置（声明队列，用于消息发送/消费）
 */
@Configuration
public class RabbitMqConfig {

    // 1. 用户注册欢迎消息队列
    public static final String USER_REGISTER_QUEUE = "user.register.queue";

    // 2. 订单创建通知队列（扩展场景）
    public static final String ORDER_CREATE_QUEUE = "order.create.queue";

    // 声明用户注册队列（持久化队列，避免服务重启消息丢失）
    @Bean
    public Queue userRegisterQueue() {
        return new Queue(USER_REGISTER_QUEUE, true); // true：持久化
    }

    // 声明订单创建队列（持久化）
    @Bean
    public Queue orderCreateQueue() {
        return new Queue(ORDER_CREATE_QUEUE, true);
    }

    /**
     * 使用 Jackson 将消息转换为 JSON，方便跨语言 & 避免 JDK 序列化限制
     */
    @Bean
    public MessageConverter messageConverter(ObjectMapper objectMapper) {
        return new Jackson2JsonMessageConverter(objectMapper);
    }

    /**
     * 配置 RabbitTemplate，统一设置消息转换器
     */
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory, MessageConverter messageConverter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter);
        return template;
    }
}