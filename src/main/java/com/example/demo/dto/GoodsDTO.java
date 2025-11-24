package com.example.demo.dto;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@TableName("goods")
public class GoodsDTO {
    private Long id;

    @NotBlank(message = "商品标题不能为空")
    @Size(max = 100, message = "商品标题不能超过20个字符")
    private String title;

    @NotBlank(message = "商品副标题不能为空")
    @Size(max = 100, message = "商品副标题不能超过100个字符")
    private String subTitle;

    @NotNull(message = "分类ID不能为空")
    @TableField("category_id")  // 关联分类ID
    private Long categoryId;

    private LocalDate publishTime;

    @NotNull(message = "商品价格不能为空")
    @DecimalMin(value = "0.01", inclusive = false, message = "商品价格必须大于0")
    @Digits(integer = 8, fraction = 2, message = "商品价格整数部分最多8位，小数部分最多2位")
    private BigDecimal price;

    @NotNull(message = "库存不能为空")
    @Min(value = 0, message = "库存不能小于0")
    private Integer stock;
}
