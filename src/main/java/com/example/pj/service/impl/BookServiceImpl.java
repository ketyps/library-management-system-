package com.example.pj.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.pj.entity.Book;
import com.example.pj.entity.BookCategory;
import com.example.pj.entity.KnowledgeBase;
import com.example.pj.mapper.BookMapper;
import com.example.pj.service.BookCategoryService;
import com.example.pj.service.BookService;
import com.example.pj.service.KnowledgeBaseService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.io.Serializable;

/**
 * 图书服务 — 自动将图书信息同步到 RAG 知识库
 */
@Service
public class BookServiceImpl extends ServiceImpl<BookMapper, Book> implements BookService {

    private static final Logger log = LoggerFactory.getLogger(BookServiceImpl.class);

    @Autowired
    private KnowledgeBaseService knowledgeBaseService;

    @Autowired
    private BookCategoryService bookCategoryService;

    /** 知识库标题前缀，用于标记此书对应的文档 */
    public static final String KB_TITLE_PREFIX = "【图书-";

    // =========================================================
    // 新增：自动写入知识库
    // =========================================================
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean save(Book book) {
        boolean result = super.save(book);
        if (result) {
            try {
                syncBookToKnowledgeBase(book);
            } catch (Exception e) {
                log.error("同步图书到知识库失败 (save), bookId={}: {}", book.getId(), e.getMessage());
            }
        }
        return result;
    }

    // =========================================================
    // 修改：先删除旧知识库记录，再写入新的
    // =========================================================
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateById(Book book) {
        // 先查出原始数据（如果需要老的 categoryId 来映射分类名，但这里不重要，我们直接用新的）
        boolean result = super.updateById(book);
        if (result) {
            try {
                // 先删除该书的旧知识库记录
                knowledgeBaseService.deleteByTitlePrefix(KB_TITLE_PREFIX + book.getId() + "】");
                // 再写入新的
                syncBookToKnowledgeBase(book);
            } catch (Exception e) {
                log.error("同步图书到知识库失败 (update), bookId={}: {}", book.getId(), e.getMessage());
            }
        }
        return result;
    }

    // =========================================================
    // 删除：清理知识库对应记录
    // =========================================================
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean removeById(Serializable id) {
        // 先查出来，删除后还能拿到标题等信息
        Book book = super.getById(id);
        boolean result = super.removeById(id);
        if (result && book != null) {
            try {
                boolean deleted = knowledgeBaseService.deleteByTitlePrefix(KB_TITLE_PREFIX + book.getId() + "】");
                if (deleted) {
                    log.info("已清理图书[{}]的知识库记录", book.getId());
                }
            } catch (Exception e) {
                log.error("删除知识库记录失败, bookId={}: {}", book.getId(), e.getMessage());
            }
        }
        return result;
    }

    // =========================================================
    // 内部：构建图书描述文本并写入知识库
    // =========================================================
    private void syncBookToKnowledgeBase(Book book) {
        // 获取分类名称
        String categoryName = "";
        if (book.getCategoryId() != null && book.getCategoryId() > 0) {
            BookCategory cat = bookCategoryService.getById(book.getCategoryId());
            if (cat != null) {
                categoryName = cat.getName();
            }
        }

        // 构建 AI 友好的纯文本描述
        StringBuilder content = new StringBuilder();
        content.append("书名：").append(book.getTitle() != null ? book.getTitle() : "").append("\n");
        content.append("作者：").append(book.getAuthor() != null ? book.getAuthor() : "").append("\n");
        content.append("分类：").append(categoryName).append("\n");
        content.append("状态：").append(book.getStatus() != null && book.getStatus() == 1 ? "已借出" : "在馆").append("\n");
        content.append("ISBN：").append(book.getIsbn() != null ? book.getIsbn() : "").append("\n");
        content.append("出版社：").append(book.getPublisher() != null ? book.getPublisher() : "").append("\n");

        String title = KB_TITLE_PREFIX + book.getId() + "】" + (book.getTitle() != null ? book.getTitle() : "未知书名");

        KnowledgeBase kb = knowledgeBaseService.addDocument(title, content.toString());
        log.info("图书[{}]已同步至知识库, kbId={}", book.getId(), kb.getId());
    }
}
