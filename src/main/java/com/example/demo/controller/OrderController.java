package com.example.demo.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo.common.PageResult;
import com.example.demo.common.Result;
import com.example.demo.common.ResultCode;
import com.example.demo.entity.Order;
import com.example.demo.entity.User;
import com.example.demo.service.OrderService;
import com.example.demo.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private UserService userService; // 注入 UserService，用于通过用户名查用户ID

    // 创建订单（从购物车选择商品下单，或直接下单）
    @PostMapping("/create")
    public Result<String> createOrder(@RequestBody Map<String, Object> params) {
        // 核心修改：从 Spring Security 上下文获取当前登录用户信息
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName(); // 获取登录用户名（JWT Token 中存储的用户名）

        // 通过用户名查询用户ID（从数据库查询，确保准确）
        User currentUser = userService.getByUsername(username);
        if (currentUser == null) {
            return Result.error(ResultCode.BUSINESS_ERROR, "当前登录用户不存在");
        }
        Long userId = currentUser.getId();
        Long goodsId = Long.valueOf(params.get("goodsId").toString());
        Integer quantity = Integer.valueOf(params.get("quantity").toString());

        try {
            String orderNo = orderService.createOrder(userId, goodsId, quantity);
            return Result.success(orderNo);
        } catch (RuntimeException e) {
            return Result.error(ResultCode.BUSINESS_ERROR, e.getMessage());
        }
    }

    // 模拟支付订单
    @PostMapping("/pay/{orderNo}")
    public Result<Void> payOrder(@PathVariable String orderNo) {
        try {
            boolean success = orderService.payOrder(orderNo);
            return success? Result.success(): Result.error(ResultCode.BUSINESS_ERROR,"支付订单失败");
        } catch (RuntimeException e) {
            return Result.error(ResultCode.BUSINESS_ERROR, e.getMessage());
        }
    }

    // 分页查询用户订单
    @GetMapping("/page")
    public Result<PageResult<Order>> pageOrders(
            @RequestParam(required = false) Integer pageNum,
            @RequestParam(required = false) Integer pageSize) {
        // 核心修改：从 Spring Security 上下文获取当前登录用户信息
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName(); // 获取登录用户名（JWT Token 中存储的用户名）

        // 通过用户名查询用户ID（从数据库查询，确保准确）
        User currentUser = userService.getByUsername(username);
        if (currentUser == null) {
            return Result.error(ResultCode.BUSINESS_ERROR, "当前登录用户不存在");
        }
        Long userId = currentUser.getId();

        Page<Order> page = orderService.pageUserOrders(userId, pageNum, pageSize);
        PageResult<Order> result = new PageResult<>(page.getTotal(), (int) page.getPages(), page.getRecords());
        return Result.success(result);

    }

    // 按订单编号查询订单详情
    @GetMapping("/get/{orderNo}")
    public Result<Order> getOrder(@PathVariable String orderNo) {
        Order order = orderService.getOrderByNo(orderNo);
        if (order == null) {
            return Result.error(ResultCode.BUSINESS_ERROR, "订单不存在");
        }

        // 核心修改：从 Spring Security 上下文获取当前登录用户信息
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName(); // 获取登录用户名（JWT Token 中存储的用户名）

        // 通过用户名查询用户ID（从数据库查询，确保准确）
        User currentUser = userService.getByUsername(username);
        if (currentUser == null) {
            return Result.error(ResultCode.BUSINESS_ERROR, "当前登录用户不存在");
        }

        // 校验订单归属（只能查询自己的订单）
        if (order.getUserId() != null && !order.getUserId().equals(currentUser.getId())) {
            return Result.error(ResultCode.BUSINESS_ERROR, "无权查询该订单");
        }
        return Result.success(order);
    }
}
