package com.example.demo.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo.entity.Cart;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface CartMapper extends BaseMapper<Cart> {
    // 查询用户购物车列表（带商品信息）
    @Select("SELECT c.*, g.title, g.sub_title, g.price, g.stock " +
            "FROM cart c LEFT JOIN goods g ON c.goods_id = g.id " +
            "WHERE c.user_id = #{userId}")
    List<Cart> selectUserCartWithGoods(@Param("userId") Long userId);

    // 分页查询用户购物车
    Page<Cart> selectUserCartPageWithGoods(Page<Cart> page, @Param("userId") Long userId, @Param(Constants.WRAPPER) Wrapper<Cart> wrapper);
}
