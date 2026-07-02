package com.example.pj.controller;

import com.example.pj.common.Result;
import com.example.pj.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 首页仪表盘统计数据接口
 */
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired
    private BookCategoryService bookCategoryService;

    @Autowired
    private BookService bookService;

    @Autowired
    private LibraryUserService libraryUserService;

    @Autowired
    private BorrowRecordService borrowRecordService;

    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("tableCount", 5);                    // book_category, book, library_user, borrow_record, knowledge_base
        data.put("apiCount", 21);                     // 5 modules × 4 CRUD + 1 RAG chat
        data.put("categoryCount", bookCategoryService.count());
        data.put("bookCount", bookService.count());
        data.put("userCount", libraryUserService.count());
        data.put("borrowCount", borrowRecordService.count());
        return Result.success(data);
    }
}
