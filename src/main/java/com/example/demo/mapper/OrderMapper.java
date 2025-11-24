package com.example.demo.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo.entity.Order;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

public interface OrderMapper extends BaseMapper<Order> {
    // 按订单编号查询订单
    @Select("SELECT o.*, g.title, g.sub_title, g.price " +
            "FROM `order` o LEFT JOIN goods g ON o.goods_id = g.id " +
            "WHERE o.order_no = #{orderNo}")
    Order selectOrderByNoWithGoods(@Param("orderNo") String orderNo);

    // 分页查询用户订单
    Page<Order> selectUserOrderPageWithGoods(Page<Order> page, @Param("userId") Long userId, @Param(Constants.WRAPPER) Wrapper<Order> wrapper);

    // 更新订单支付状态
    @Update("UPDATE `order` SET pay_status = #{payStatus}, pay_time = #{payTime}, update_time = NOW() WHERE order_no = #{orderNo}")
    int updateOrderPayStatus(@Param("orderNo") String orderNo, @Param("payStatus") Integer payStatus, @Param("payTime") String payTime);
}
