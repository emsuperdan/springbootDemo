package com.example.demo.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.demo.exception.BusinessException;
import com.example.demo.dto.CategoryDTO;
import com.example.demo.entity.Category;
import com.example.demo.mapper.CategoryMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

@Service
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category> implements CategoryService {
    @Override
    public void addCategory(Category category) {
        // 检查分类名称是否重复
        boolean exists = baseMapper.exists(
                new LambdaQueryWrapper<Category>().eq(Category::getName, category.getName())
        );
        if (exists) {
            throw new BusinessException("分类名称已存在");
        }
        baseMapper.insert(category);
    }

    @Override
    public void updateCategory(CategoryDTO dto) {
        // 检查分类是否存在
        Category old = baseMapper.selectById(dto.getId());
        if (old == null) {
            throw new BusinessException("分类不存在");
        }
        // 检查名称是否重复（排除自身）
        boolean exists = baseMapper.exists(
                new LambdaQueryWrapper<Category>()
                        .eq(Category::getName, dto.getName())
                        .ne(Category::getId, dto.getId())
        );
        if (exists) {
            throw new BusinessException("分类名称已存在");
        }
        Category category = new Category();
        BeanUtils.copyProperties(dto, category);
        baseMapper.updateById(category);
    }

    @Override
    public Category getCategoryById(Long id) {
        return baseMapper.selectById(id);
    }
}
