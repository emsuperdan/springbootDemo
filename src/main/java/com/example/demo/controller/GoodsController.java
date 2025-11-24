package com.example.demo.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo.common.PageResult;
import com.example.demo.common.Result;
import com.example.demo.common.ResultCode;
import com.example.demo.dto.GoodsDTO;
import com.example.demo.entity.Category;
import com.example.demo.entity.Goods;
import com.example.demo.service.CategoryService;
import com.example.demo.service.GoodsService;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/goods")
public class GoodsController {

    @Autowired
    private GoodsService goodsService;

    @Autowired
    private CategoryService categoryService;

    // 新增商品
    @PostMapping
    public Result<Void> add(@Valid @RequestBody GoodsDTO dto) {
        goodsService.addGoods(dto);
        return Result.success(null);
    }

    // 更新商品
    @PutMapping
    public Result<Void> update(@Valid @RequestBody GoodsDTO dto) {
        goodsService.updateGoods(dto);
        return Result.success(null);
    }

    // 删除商品
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        goodsService.removeById(id);
        return Result.success(null);
    }

    // 查询商品（带分类信息）
    @GetMapping("/{id}")
    public Result<Goods> getWithCategory(@PathVariable Long id) {
        Goods goods = goodsService.getGoodsWithCategory(id);
        return Result.success(goods);
    }

    @GetMapping
    public Result<Goods> getById(@RequestParam Long id) {
        Goods goods = goodsService.getGoodsWithCategory(id);
        return Result.success(goods);
    }

    // 分页查询商品（支持按分类筛选）
    @GetMapping("/page")
    public Result<PageResult<Goods>> getPage(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            Long categoryId
    ) {
        Page<Goods> page = goodsService.getGoodsPage(pageNum, pageSize, categoryId);
        PageResult<Goods> result = new PageResult<>(page.getTotal(), (int) page.getPages(), page.getRecords());
        return Result.success(result);
    }
}
