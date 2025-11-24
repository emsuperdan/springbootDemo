package com.example.demo.service.rabbitmq;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * RabbitMQ 消息生产者（发送消息到队列）
 */
@Slf4j
@Service
public class RabbitMqProducer {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    /**
     * 发送消息到指定队列
     * @param queueName 队列名
     * @param message 消息内容（可传对象、字符串等）
     */
    public void sendMessage(String queueName, Object message) {
        try {
            rabbitTemplate.convertAndSend(queueName, message);
            log.info("消息发送成功：队列={}, 内容={}", queueName, message);
        } catch (Exception e) {
            log.error("消息发送失败：队列={}, 异常={}", queueName, e.getMessage(), e);
            throw e;
        }
    }
}