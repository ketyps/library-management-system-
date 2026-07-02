package com.example.pj.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.pj.common.Result;
import com.example.pj.entity.LibraryUser;
import com.example.pj.service.LibraryUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class LibraryUserController {

    @Autowired
    private LibraryUserService libraryUserService;

    /** 查询全部 */
    @GetMapping
    public Result<List<LibraryUser>> list() {
        return Result.success(libraryUserService.list());
    }

    /** 分页查询 */
    @GetMapping("/page")
    public Result<Page<LibraryUser>> page(@RequestParam(defaultValue = "1") int page,
                                          @RequestParam(defaultValue = "10") int size) {
        Page<LibraryUser> result = libraryUserService.page(new Page<>(page, size));
        return Result.success(result);
    }

    /** 根据ID查询 */
    @GetMapping("/{id}")
    public Result<LibraryUser> getById(@PathVariable Long id) {
        LibraryUser user = libraryUserService.getById(id);
        return user != null ? Result.success(user) : Result.error("记录不存在");
    }

    /** 新增 */
    @PostMapping
    public Result<Void> add(@RequestBody LibraryUser user) {
        libraryUserService.save(user);
        return Result.success("新增成功", null);
    }

    /** 修改 */
    @PutMapping
    public Result<Void> update(@RequestBody LibraryUser user) {
        libraryUserService.updateById(user);
        return Result.success("修改成功", null);
    }

    /** 删除 */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        libraryUserService.removeById(id);
        return Result.success("删除成功", null);
    }
}
