package com.example.demo.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.demo.dto.GoodsDTO;
import com.example.demo.entity.Goods;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;

public interface GoodsService extends IService<Goods> {
    void addGoods(GoodsDTO dto);
    void updateGoods(GoodsDTO dto);
    // 分页查询商品（带分类，缓存名称：hotGoods）
    @Cacheable(value = "hotGoods", key = "'page_' + #pageNum + '_' + #pageSize")
    Page<Goods> getGoodsPage(int pageNum, int pageSize, Long categoryId);
    // 缓存热门商品（key：商品ID，缓存名称：hotGoods）
    @Cacheable(value = "hotGoods", key = "#id")
    Goods getGoodsWithCategory(Long id);
    // 扣减库存（清除对应商品缓存）
    @CacheEvict(value = "hotGoods", key = "#goodsId")
    boolean deductStock(Long goodsId, Integer quantity); // 扣减库存
    // 增加库存（清除对应商品缓存）
    @CacheEvict(value = "hotGoods", key = "#goodsId")
    boolean addStock(Long goodsId, Integer quantity); // 增加库存
}
