package com.example.demo.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("`order`")
public class Order extends BaseEntity{
    @TableField("order_no")
    private String orderNo;      // 订单编号（唯一）
    @TableField("user_id")
    private Long userId;         // 用户ID
    @TableField("goods_id")
    private Long goodsId;        // 商品ID
    private Integer quantity;    // 购买数量
    @TableField("total_price")
    private BigDecimal totalPrice; // 订单总价（单价×数量）
    @TableField("pay_status")
    private Integer payStatus;   // 支付状态（0-未支付，1-已支付）
    @TableField("pay_time")
    private LocalDateTime payTime; // 支付时间
    @TableField(exist = false)
    private Goods goods;         // 关联商品对象
}
