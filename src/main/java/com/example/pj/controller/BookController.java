package com.example.pj.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.pj.common.Result;
import com.example.pj.entity.Book;
import com.example.pj.service.BookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/books")
public class BookController {

    @Autowired
    private BookService bookService;

    /** 查询全部 */
    @GetMapping
    public Result<List<Book>> list() {
        return Result.success(bookService.list());
    }

    /** 分页查询 */
    @GetMapping("/page")
    public Result<Page<Book>> page(@RequestParam(defaultValue = "1") int page,
                                   @RequestParam(defaultValue = "10") int size) {
        Page<Book> result = bookService.page(new Page<>(page, size));
        return Result.success(result);
    }

    /** 根据ID查询 */
    @GetMapping("/{id}")
    public Result<Book> getById(@PathVariable Long id) {
        Book book = bookService.getById(id);
        return book != null ? Result.success(book) : Result.error("记录不存在");
    }

    /** 新增 */
    @PostMapping
    public Result<Void> add(@RequestBody Book book) {
        bookService.save(book);
        return Result.success("新增成功", null);
    }

    /** 修改 */
    @PutMapping
    public Result<Void> update(@RequestBody Book book) {
        bookService.updateById(book);
        return Result.success("修改成功", null);
    }

    /** 删除 */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        bookService.removeById(id);
        return Result.success("删除成功", null);
    }
}
