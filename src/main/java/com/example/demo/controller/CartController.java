package com.example.demo.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo.common.PageResult;
import com.example.demo.common.Result;
import com.example.demo.common.ResultCode;
import com.example.demo.entity.Cart;
import com.example.demo.entity.Goods;
import com.example.demo.entity.User;
import com.example.demo.service.CartService;
import com.example.demo.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/cart")
public class CartController{
    @Autowired
    private CartService cartService;

    @Autowired
    private UserService userService; // 注入 UserService，用于通过用户名查用户ID

    // 添加商品到购物车
    @PostMapping("/add")
    public Result<Void> addCart(@RequestBody Map<String, Object> params) {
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
            boolean success = cartService.addCart(userId, goodsId, quantity);
            return success ? Result.success() : Result.error(ResultCode.BUSINESS_ERROR,"添加购物车失败");
        } catch (RuntimeException e) {
            return Result.error(ResultCode.BUSINESS_ERROR, e.getMessage());
        }
    }

    // 分页查询用户购物车
    @GetMapping("/page")
    public Result<PageResult<Cart>> pageCart(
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
        Page<Cart> page = cartService.pageUserCart(userId, pageNum, pageSize);
        PageResult<Cart> result = new PageResult<>(page.getTotal(), (int) page.getPages(), page.getRecords());
        return Result.success(result);
    }


    // 修改购物车商品数量
    @PutMapping("/update/quantity")
    public Result<Void> updateCartQuantity(@RequestBody Map<String, Object> params) {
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
            boolean success = cartService.updateCartQuantity(userId, goodsId, quantity);
            return success ? Result.success() : Result.error(ResultCode.BUSINESS_ERROR,"修改数量失败");
        } catch (RuntimeException e) {
            return Result.error(ResultCode.BUSINESS_ERROR,e.getMessage());
        }
    }

    // 删除购物车商品
    @DeleteMapping("/delete/{goodsId}")
    public Result<Void> deleteCart(@PathVariable Long goodsId) {
        // 核心修改：从 Spring Security 上下文获取当前登录用户信息
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName(); // 获取登录用户名（JWT Token 中存储的用户名）

        // 通过用户名查询用户ID（从数据库查询，确保准确）
        User currentUser = userService.getByUsername(username);
        if (currentUser == null) {
            return Result.error(ResultCode.BUSINESS_ERROR, "当前登录用户不存在");
        }
        Long userId = currentUser.getId();
        try {
            boolean success = cartService.removeCart(userId, goodsId);
            return success ? Result.success() : Result.error(ResultCode.BUSINESS_ERROR,"删除购物车商品失败");
        } catch (RuntimeException e) {
            return Result.error(ResultCode.BUSINESS_ERROR,e.getMessage());
        }
    }
}
