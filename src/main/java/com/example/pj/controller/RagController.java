package com.example.pj.controller;

import com.example.pj.common.Result;
import com.example.pj.service.DeepSeekService;
import com.example.pj.service.KnowledgeBaseService;
import com.example.pj.service.OllamaEmbeddingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 * RAG 对话接口：知识库检索 + DeepSeek 生成回答
 */
@RestController
@RequestMapping("/api/rag")
public class RagController {

    @Autowired
    private DeepSeekService deepSeekService;

    @Autowired
    private KnowledgeBaseService knowledgeBaseService;

    @Autowired
    private OllamaEmbeddingService ollamaEmbeddingService;

    /** 健康检查：检测 DeepSeek API 与 Ollama 连通性 */
    @GetMapping("/health")
    public Result<Map<String, Object>> health() {
        Map<String, Object> status = new LinkedHashMap<>();

        // 检查 DeepSeek
        boolean dsOk = deepSeekService.checkHealth();
        status.put("deepseek", dsOk ? "ok" : "fail");

        // 检查 Ollama
        boolean ollamaOk = ollamaEmbeddingService.ping();
        status.put("ollama", ollamaOk ? "ok" : "fail");

        // 检查知识库记录数
        try {
            long count = knowledgeBaseService.countDocs();
            status.put("knowledgeCount", count);
        } catch (Exception e) {
            status.put("knowledgeCount", -1);
        }

        boolean allOk = dsOk && ollamaOk;
        status.put("message", allOk ? "RAG 服务状态正常" : "部分服务不可用，将自动降级为 LIKE 模糊搜索");

        return allOk ? Result.success(status) : Result.success("服务异常但接口可用", status);
    }

    /** 修复历史数据：为 embedding 为空的记录生成向量 */
    @PostMapping("/repair-embeddings")
    public Result<Map<String, Object>> repairEmbeddings() {
        int count = knowledgeBaseService.repairEmbeddings();
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("repairedCount", count);
        result.put("message", count > 0 ? "已修复 " + count + " 条记录的向量" : "没有需要修复的记录");
        return Result.success(result);
    }

    @PostMapping("/chat")
    public Result<String> chat(@RequestBody Map<String, String> request) {
        String question = request.get("question");
        if (question == null || question.isBlank()) {
            return Result.error("问题不能为空");
        }

        try {
            // 1. 语义搜索知识库，取 Top 3
            List<Map<String, Object>> searchResults = knowledgeBaseService.search(question);
            List<Map<String, Object>> top3 = searchResults.stream()
                    .limit(3)
                    .collect(Collectors.toList());

            // 2. 组装 RAG Prompt
            String prompt = buildRagPrompt(question, top3);

            // 3. 调用 DeepSeek
            String answer = deepSeekService.callChat(
                    "你是一个基于知识库回答问题的助手。回答要简洁准确，引用知识库内容时加以说明。",
                    prompt,
                    0.3,
                    2048
            );

            return Result.success(answer);

        } catch (Exception e) {
            return Result.error("RAG 对话失败: " + e.getMessage());
        }
    }

    private String buildRagPrompt(String question, List<Map<String, Object>> contexts) {
        StringBuilder sb = new StringBuilder();

        if (contexts.isEmpty()) {
            // 知识库中没有找到相关内容，直接让 DeepSeek 回答
            sb.append("你是图书借阅管理系统的 AI 助手。请回答用户的问题。\n\n");
            sb.append("用户问题：").append(question);
        } else {
            sb.append("你是图书借阅管理系统的 AI 助手。请基于以下知识库内容回答用户的问题。\n");
            sb.append("如果知识库内容不足以回答，请如实说不知道，不要编造。\n\n");
            sb.append("--- 知识库相关片段 ---\n\n");
            for (int i = 0; i < contexts.size(); i++) {
                Map<String, Object> doc = contexts.get(i);
                String title = (String) doc.get("title");
                String content = (String) doc.get("content");
                Double similarity = (Double) doc.get("similarity");

                sb.append("【片段 ").append(i + 1).append("】");
                if (similarity != null) {
                    sb.append("（相似度 ").append(similarity).append("%）");
                }
                sb.append("\n标题：").append(title).append("\n");
                sb.append("内容：").append(content).append("\n\n");
            }
            sb.append("--- 片段结束 ---\n\n");
            sb.append("请根据以上知识库片段回答用户的问题。\n");
            sb.append("用户问题：").append(question);
        }

        return sb.toString();
    }
}
