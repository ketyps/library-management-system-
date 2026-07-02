package com.example.pj.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.pj.common.Result;
import com.example.pj.entity.BorrowRecord;
import com.example.pj.service.BorrowRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/borrow-records")
public class BorrowRecordController {

    @Autowired
    private BorrowRecordService borrowRecordService;

    /** 查询全部 */
    @GetMapping
    public Result<List<BorrowRecord>> list() {
        return Result.success(borrowRecordService.list());
    }

    /** 分页查询 */
    @GetMapping("/page")
    public Result<Page<BorrowRecord>> page(@RequestParam(defaultValue = "1") int page,
                                           @RequestParam(defaultValue = "10") int size) {
        Page<BorrowRecord> result = borrowRecordService.page(new Page<>(page, size));
        return Result.success(result);
    }

    /** 根据ID查询 */
    @GetMapping("/{id}")
    public Result<BorrowRecord> getById(@PathVariable Long id) {
        BorrowRecord record = borrowRecordService.getById(id);
        return record != null ? Result.success(record) : Result.error("记录不存在");
    }

    /** 新增 */
    @PostMapping
    public Result<Void> add(@RequestBody BorrowRecord record) {
        borrowRecordService.save(record);
        return Result.success("新增成功", null);
    }

    /** 修改 */
    @PutMapping
    public Result<Void> update(@RequestBody BorrowRecord record) {
        borrowRecordService.updateById(record);
        return Result.success("修改成功", null);
    }

    /** 删除 */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        borrowRecordService.removeById(id);
        return Result.success("删除成功", null);
    }
}
