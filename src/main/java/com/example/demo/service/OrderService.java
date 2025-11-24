package com.example.demo.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.demo.entity.Order;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;

public interface OrderService extends IService<Order> {
    @Cacheable(value = "userOrder", key = "'userId_' + #goodsId + '_' + #quantity")
    String createOrder(Long userId, Long goodsId, Integer quantity); // 创建订单
    @CacheEvict(value = "userOrder", key = "#orderNo")
    boolean payOrder(String orderNo); // 模拟支付订单
    @Cacheable(value = "userOrder", key = "'userId_' + #pageNum + '_' + #pageSize")
    Page<Order> pageUserOrders(Long userId, Integer pageNum, Integer pageSize); // 分页查询用户订单
    @CacheEvict(value = "userOrder", key = "#orderNo")
    Order getOrderByNo(String orderNo); // 按订单编号查询订单
}