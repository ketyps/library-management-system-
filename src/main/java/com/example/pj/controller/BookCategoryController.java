package com.example.pj.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.pj.common.Result;
import com.example.pj.entity.BookCategory;
import com.example.pj.service.BookCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class BookCategoryController {

    @Autowired
    private BookCategoryService bookCategoryService;

    /** 查询全部 */
    @GetMapping
    public Result<List<BookCategory>> list() {
        return Result.success(bookCategoryService.list());
    }

    /** 分页查询 */
    @GetMapping("/page")
    public Result<Page<BookCategory>> page(@RequestParam(defaultValue = "1") int page,
                                           @RequestParam(defaultValue = "10") int size) {
        Page<BookCategory> result = bookCategoryService.page(new Page<>(page, size));
        return Result.success(result);
    }

    /** 根据ID查询 */
    @GetMapping("/{id}")
    public Result<BookCategory> getById(@PathVariable Long id) {
        BookCategory category = bookCategoryService.getById(id);
        return category != null ? Result.success(category) : Result.error("记录不存在");
    }

    /** 新增 */
    @PostMapping
    public Result<Void> add(@RequestBody BookCategory category) {
        bookCategoryService.save(category);
        return Result.success("新增成功", null);
    }

    /** 修改 */
    @PutMapping
    public Result<Void> update(@RequestBody BookCategory category) {
        bookCategoryService.updateById(category);
        return Result.success("修改成功", null);
    }

    /** 删除 */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        bookCategoryService.removeById(id);
        return Result.success("删除成功", null);
    }
}
