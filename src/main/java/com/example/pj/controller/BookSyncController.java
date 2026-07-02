package com.example.pj.controller;

import com.example.pj.common.Result;
import com.example.pj.entity.Book;
import com.example.pj.service.BookCategoryService;
import com.example.pj.service.BookService;
import com.example.pj.service.KnowledgeBaseService;
import com.example.pj.service.impl.BookServiceImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 图书 → 知识库批量同步接口
 * <p>
 * 用于将历史图书数据一次性同步到 RAG 知识库
 */
@RestController
@RequestMapping("/api/book")
public class BookSyncController {

    private static final Logger log = LoggerFactory.getLogger(BookSyncController.class);

    @Autowired
    private BookService bookService;

    @Autowired
    private KnowledgeBaseService knowledgeBaseService;

    @Autowired
    private BookCategoryService bookCategoryService;

    /**
     * 将全部图书批量同步到知识库
     * <p>
     * 调用后遍历 book 表所有记录，按「书名/作者/分类/状态」格式生成文本，
     * 逐条写入 knowledge_base 表并生成向量嵌入。
     *
     * @return { syncedCount, message }
     */
    @PostMapping("/sync-to-knowledge")
    public Result<Map<String, Object>> syncToKnowledge() {
        List<Book> allBooks = bookService.list();
        if (allBooks.isEmpty()) {
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("syncedCount", 0);
            result.put("message", "没有图书需要同步");
            return Result.success(result);
        }

        int success = 0;
        int fail = 0;

        for (Book book : allBooks) {
            try {
                // 先清理旧记录（防止重复执行时出现重复文档）
                knowledgeBaseService.deleteByTitlePrefix(
                        BookServiceImpl.KB_TITLE_PREFIX + book.getId() + "】");

                // 构建内容并写入（内部复用 BookServiceImpl 但直接构造避免耦合）
                String categoryName = "";
                if (book.getCategoryId() != null && book.getCategoryId() > 0) {
                    var cat = bookCategoryService.getById(book.getCategoryId());
                    if (cat != null) categoryName = cat.getName();
                }

                StringBuilder content = new StringBuilder();
                content.append("书名：").append(book.getTitle() != null ? book.getTitle() : "").append("\n");
                content.append("作者：").append(book.getAuthor() != null ? book.getAuthor() : "").append("\n");
                content.append("分类：").append(categoryName).append("\n");
                content.append("状态：").append(book.getStatus() != null && book.getStatus() == 1 ? "已借出" : "在馆").append("\n");
                content.append("ISBN：").append(book.getIsbn() != null ? book.getIsbn() : "").append("\n");
                content.append("出版社：").append(book.getPublisher() != null ? book.getPublisher() : "").append("\n");

                String title = BookServiceImpl.KB_TITLE_PREFIX + book.getId() + "】"
                        + (book.getTitle() != null ? book.getTitle() : "未知书名");

                knowledgeBaseService.addDocument(title, content.toString());
                success++;
            } catch (Exception e) {
                log.error("同步图书[{}]失败: {}", book.getId(), e.getMessage());
                fail++;
            }
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("syncedCount", success);
        result.put("failedCount", fail);
        result.put("totalCount", allBooks.size());
        result.put("message", "同步完成，成功 " + success + " 条，失败 " + fail + " 条");
        return Result.success(result);
    }
}
