package com.example.demo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("goods")
public class Goods extends BaseEntity{
    private String title;
    @TableField("sub_title")  // 关联分类ID
    private String subTitle;
    @TableField("category_id")  // 关联分类ID
    private Long categoryId;
    @TableField(exist = false)  // 非数据库字段，用于关联查询
    private Category category;  // 关联的分类对象
    private BigDecimal price;
    private Integer stock;       // 商品库存（电商核心字段）
}
