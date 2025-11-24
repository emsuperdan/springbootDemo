package com.example.demo.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.demo.exception.BusinessException;
import com.example.demo.dto.GoodsDTO;
import com.example.demo.entity.Category;
import com.example.demo.entity.Goods;
import com.example.demo.mapper.CategoryMapper;
import com.example.demo.mapper.GoodsMapper;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

@Service
public class GoodsServiceImpl extends ServiceImpl<GoodsMapper, Goods> implements GoodsService{

    @Resource
    private CategoryMapper categoryMapper;

    @Override
    public void addGoods(GoodsDTO dto) {
        // 检查分类是否存在
        Category category = categoryMapper.selectById(dto.getCategoryId());
        if (category == null) {
            throw new BusinessException("分类不存在");
        }
        Goods book = new Goods();
        BeanUtils.copyProperties(dto, book);
        baseMapper.insert(book);
    }

    @Override
    public void updateGoods(GoodsDTO dto) {
        // 检查商品是否存在
        Goods old = baseMapper.selectById(dto.getId());
        if (old == null) {
            throw new BusinessException("商品不存在");
        }
        // 检查分类是否存在
        if (dto.getCategoryId() != null) {
            Category category = categoryMapper.selectById(dto.getCategoryId());
            if (category == null) {
                throw new BusinessException("分类不存在");
            }
        }
        Goods goods = new Goods();
        BeanUtils.copyProperties(dto, goods);
        baseMapper.updateById(goods);
    }

    @Override
    public Page<Goods> getGoodsPage(int pageNum, int pageSize, Long categoryId) {
        // 分页查询，支持按分类筛选
        Page<Goods> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Goods> queryWrapper = new LambdaQueryWrapper<>();
        if (categoryId != null) {
            queryWrapper.eq(Goods::getCategoryId, categoryId);
        }
        // 按标题升序排列
        queryWrapper.orderByAsc(Goods::getTitle);
        return baseMapper.selectPage(page, queryWrapper);
    }

    @Override
    public Goods getGoodsWithCategory(Long id) {
        Goods goods = baseMapper.selectById(id);
        if (goods == null) {
            throw new BusinessException("商品不存在");
        }
        // 查询关联的分类
        Category category = categoryMapper.selectById(goods.getCategoryId());
        goods.setCategory(category);
        return goods;
    }

    @Override
    public boolean deductStock(Long goodsId, Integer quantity) {
        Goods goods = getById(goodsId);
        if (goods.getStock() < quantity) {
            throw new RuntimeException("商品库存不足");
        }
        int rows = baseMapper.deductStock(goodsId, quantity);
        return rows > 0;
    }

    @Override
    public boolean addStock(Long goodsId, Integer quantity) {
        int rows = baseMapper.addStock(goodsId, quantity);
        return rows > 0;
    }
}
