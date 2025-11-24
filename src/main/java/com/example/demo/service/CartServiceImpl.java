package com.example.demo.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.demo.entity.Cart;
import com.example.demo.entity.Goods;
import com.example.demo.mapper.CartMapper;
import com.example.demo.mapper.GoodsMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CartServiceImpl extends ServiceImpl<CartMapper, Cart> implements CartService {

    @Autowired
    GoodsMapper goodsMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean addCart(Long userId, Long goodsId, Integer quantity) {
        // 校验商品是否存在且未删除
        Goods goods = goodsMapper.selectById(goodsId);
        if (goods == null){
            throw new RuntimeException("商品不存在");
        }
        // 校验数量是否合法
        if (quantity <= 0 || quantity > goods.getStock()) {
            throw new RuntimeException("购买数量不合法（库存不足或数量小于1）");
        }
        // 查询用户购物车中是否已有该商品
        LambdaQueryWrapper<Cart> wrapper = new LambdaQueryWrapper<Cart>()
                .eq(Cart::getUserId, userId)
                .eq(Cart::getGoodsId, goodsId);
        Cart cart = getOne(wrapper);
        if (cart != null) {
            // 已存在，更新数量
            cart.setQuantity(cart.getQuantity() + quantity);
            return updateById(cart);
        } else {
            // 不存在，新增购物车记录
            Cart newCart = new Cart();
            newCart.setUserId(userId);
            newCart.setGoodsId(goodsId);
            newCart.setQuantity(quantity);
            return save(newCart);
        }
    }

    @Override
    public Page<Cart> pageUserCart(Long userId, Integer pageNum, Integer pageSize) {
        pageNum = pageNum == null ? 1 : pageNum;
        pageSize = pageSize == null ? 10 : pageSize;
        Page<Cart> page = new Page<>(pageNum, pageSize);
        return baseMapper.selectUserCartPageWithGoods(page, userId, null);//todo td? IPage
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateCartQuantity(Long userId, Long goodsId, Integer quantity) {
        if (quantity <= 0) {
            throw new RuntimeException("数量不能小于1");
        }
        // 校验库存
        Goods goods = goodsMapper.selectById(goodsId);
        if (goods == null){
            throw new RuntimeException("商品不存在");
        }
        if (quantity > goods.getStock()) {
            throw new RuntimeException("库存不足");
        }
        // 更新数量
        LambdaQueryWrapper<Cart> wrapper = new LambdaQueryWrapper<Cart>()
                .eq(Cart::getUserId, userId)
                .eq(Cart::getGoodsId, goodsId);
        Cart cart = getOne(wrapper);
        if (cart == null) {
            throw new RuntimeException("购物车商品不存在");
        }
        cart.setQuantity(quantity);
        return updateById(cart);
    }

    @Override
    public boolean removeCart(Long userId, Long goodsId) {
        LambdaQueryWrapper<Cart> wrapper = new LambdaQueryWrapper<Cart>()
                .eq(Cart::getUserId, userId)
                .eq(Cart::getGoodsId, goodsId);
        Cart cart = getOne(wrapper);
        if (cart == null) {
            throw new RuntimeException("购物车商品不存在");
        }
        return removeById(cart.getId());
    }
}
