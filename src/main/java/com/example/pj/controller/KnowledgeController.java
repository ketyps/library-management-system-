package com.example.pj.controller;

import com.example.pj.common.Result;
import com.example.pj.entity.KnowledgeBase;
import com.example.pj.service.KnowledgeBaseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.sql.DataSource;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.sql.Connection;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/knowledge")
public class KnowledgeController {

    @Autowired
    private KnowledgeBaseService knowledgeBaseService;

    @Autowired(required = false)
    private DataSource dataSource;

    /** 上传并解析文档（含向量嵌入） */
    @PostMapping("/upload")
    public Result<KnowledgeBase> upload(@RequestParam("file") MultipartFile file) {
        try {
            KnowledgeBase kb = knowledgeBaseService.uploadAndParse(file);
            return Result.success("上传解析成功", kb);
        } catch (IllegalArgumentException e) {
            return Result.error(400, e.getMessage());
        } catch (Exception e) {
            StringWriter sw = new StringWriter();
            PrintWriter pw = new PrintWriter(sw);
            e.printStackTrace(pw);
            return Result.error("文件解析失败: " + sw.toString().substring(0, Math.min(2000, sw.toString().length())));
        }
    }

    /** 语义搜索（向量相似度排序，Ollama 不可用时回退 LIKE） */
    @GetMapping("/search")
    public Result<List<Map<String, Object>>> search(@RequestParam("keyword") String keyword) {
        List<Map<String, Object>> list = knowledgeBaseService.search(keyword);
        return Result.success(list);
    }

    /** 数据库连接诊断 */
    @GetMapping("/dbcheck")
    public Result<String> dbCheck() {
        try {
            if (dataSource == null) {
                return Result.error("DataSource Bean 不存在");
            }
            try (Connection conn = dataSource.getConnection()) {
                return Result.success("数据库连接成功: " + conn.getMetaData().getURL());
            }
        } catch (Exception e) {
            StringWriter sw = new StringWriter();
            PrintWriter pw = new PrintWriter(sw);
            e.printStackTrace(pw);
            return Result.error("数据库连接失败: " + sw.toString().substring(0, Math.min(2000, sw.toString().length())));
        }
    }
}
