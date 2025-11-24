package com.example.demo.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.demo.entity.Cart;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;

public interface CartService extends IService<Cart> {
    // 添加购物车（清除用户购物车缓存）
    @CacheEvict(value = "userCart", key = "#userId")
    boolean addCart(Long userId, Long goodsId, Integer quantity); // 添加商品到购物车
    // 分页查询用户购物车（缓存名称：userCart，key：用户ID）
    @Cacheable(value = "userCart", key = "#userId")
    Page<Cart> pageUserCart(Long userId, Integer pageNum, Integer pageSize); // 分页查询用户购物车
    // 修改购物车数量（清除用户购物车缓存）
    @CacheEvict(value = "userCart", key = "#userId")
    boolean updateCartQuantity(Long userId, Long goodsId, Integer quantity); // 修改购物车商品数量
    // 删除购物车商品（清除用户购物车缓存）
    @CacheEvict(value = "userCart", key = "#userId")
    boolean removeCart(Long userId, Long goodsId); // 删除购物车商品
}
