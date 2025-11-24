package com.example.demo.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("cart")
public class Cart extends BaseEntity{
    @TableField("user_id")
    private Long userId;     // 用户ID（关联登录用户）
    @TableField("goods_id")
    private Long goodsId;    // 商品ID
    private Integer quantity;// 购买数量
    @TableField(exist = false)
    private Goods goods;     // 关联商品对象（查询购物车时带出商品信息）
}
