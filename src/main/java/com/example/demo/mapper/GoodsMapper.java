package com.example.demo.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo.entity.Goods;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
public interface GoodsMapper extends BaseMapper<Goods> {
    //关联查询
    List<Goods> selectGoodsByCategory(@Param("categoryId") Long categoryId);

    // 关联查询：商品+分类信息
    @Select("SELECT g.*, c.category_name, c.description " +
            "FROM goods g LEFT JOIN category c ON g.category_id = c.id " +
            "WHERE g.id = #{id}")
    Goods selectGoodsWithCategoryById(@Param("id") Long id);

    // 分页查询商品（带分类）
    IPage<Goods> selectGoodsPageWithCategory(Page<Goods> page, @Param(Constants.WRAPPER) Wrapper<Goods> wrapper);

    // 扣减库存（订单支付后执行）
    @Update("UPDATE goods SET stock = stock - #{quantity}, update_time = NOW() WHERE id = #{goodsId} AND stock >= #{quantity}")
    int deductStock(@Param("goodsId") Long goodsId, @Param("quantity") Integer quantity);

    // 增加库存（订单取消后执行）
    @Update("UPDATE goods SET stock = stock + #{quantity}, update_time = NOW() WHERE id = #{goodsId}")
    int addStock(@Param("goodsId") Long goodsId, @Param("quantity") Integer quantity);
}
