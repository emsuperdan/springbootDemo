package com.example.demo.controller;

import com.example.demo.common.Result;
import com.example.demo.dto.CategoryDTO;
import com.example.demo.entity.Category;
import com.example.demo.service.CategoryService;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/category")
public class CategoryController {

    @Resource
    private CategoryService categoryService;

    // 新增分类
    @PostMapping
    public Result<Void> add(@Valid @RequestBody Category category) {
        categoryService.addCategory(category);
        return Result.success(null);
    }

    // 更新分类
    @PutMapping
    public Result<Void> update(@Valid @RequestBody CategoryDTO dto) {
        categoryService.updateCategory(dto);
        return Result.success(null);
    }

    // 删除分类
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        categoryService.removeById(id);
        return Result.success(null);
    }

    // 查询单个分类
    @GetMapping("/{id}")
    public Result<Category> getById(@PathVariable Long id) {
        Category category = categoryService.getById(id);
        return Result.success(category);
    }

    // 查询所有分类
    @GetMapping
    public Result<List<Category>> getAll() {
        List<Category> list = categoryService.list();
        return Result.success(list);
    }
}
