package com.example.demo.service.rabbitmq;

import com.example.demo.config.RabbitMqConfig;
import com.example.demo.entity.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

/**
 * RabbitMQ 消息消费者（监听队列，处理消息）
 */
@Slf4j
@Service
public class RabbitMqConsumer {

    /**
     * 监听用户注册队列，处理欢迎消息（如发送短信、邮件等）
     * @param user 接收的消息内容（与生产者发送的类型一致）
     */
    @RabbitListener(queues = RabbitMqConfig.USER_REGISTER_QUEUE) // 绑定队列
    public void handleUserRegisterMessage(User user) {
        try {
            // 模拟业务处理：发送欢迎短信/邮件（实际项目替换为真实调用）
            log.info("===== 处理用户注册消息 =====");
            log.info("用户ID：{}", user.getId());
            log.info("用户名：{}", user.getUsername());
            log.info("发送欢迎消息：欢迎 {} 注册成功！", user.getNickname());
            // 真实场景：调用短信服务 API 或邮件服务 API
        } catch (Exception e) {
            log.error("处理用户注册消息失败", e);
            // 可选：消息重试、死信队列处理等
        }
    }

    /**
     * 监听订单创建队列（扩展场景，可按需实现）
     * @param orderNo 订单编号（示例，实际可传 Order 对象）
     */
    @RabbitListener(queues = RabbitMqConfig.ORDER_CREATE_QUEUE)
    public void handleOrderCreateMessage(String orderNo) {
        log.info("===== 处理订单创建消息 =====");
        log.info("订单编号：{}", orderNo);
        log.info("发送订单通知：您的订单 {} 已创建成功！", orderNo);
    }
}