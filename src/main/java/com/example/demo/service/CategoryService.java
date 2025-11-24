package com.example.demo.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.demo.dto.CategoryDTO;
import com.example.demo.entity.Category;
import org.springframework.cache.annotation.Cacheable;

public interface CategoryService extends IService<Category> {
    void addCategory(Category category);
    void updateCategory(CategoryDTO dto);
    @Cacheable(value = "userCategory", key = "#id")
    Category getCategoryById(Long id);
}
