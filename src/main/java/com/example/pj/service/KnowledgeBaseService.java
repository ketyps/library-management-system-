package com.example.pj.service;

import com.example.pj.entity.KnowledgeBase;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

public interface KnowledgeBaseService {

    /** 上传并解析文档，存入知识库（含向量嵌入） */
    KnowledgeBase uploadAndParse(MultipartFile file) throws Exception;

    /**
     * 直接添加文本文档到知识库（无需上传文件），自动生成向量嵌入
     * @param title  文档标题（用于搜索和索引）
     * @param content 文档正文
     * @return 保存后的知识库实体
     */
    KnowledgeBase addDocument(String title, String content);

    /**
     * 根据标题前缀删除知识库记录（用于删除图书对应的记录等）
     * @param titlePrefix 标题前缀，匹配 LIKE 'prefix%'
     * @return true 如果有记录被删除
     */
    boolean deleteByTitlePrefix(String titlePrefix);

    /**
     * 语义搜索：将关键词通过 Ollama 嵌入，余弦相似度排序
     * @param keyword 搜索关键词
     * @return 带相似度的结果列表，按相似度降序
     */
    List<Map<String, Object>> search(String keyword);

    /** 回退到传统 LIKE 模糊搜索 */
    List<KnowledgeBase> fallbackSearch(String keyword);

    /**
     * 统计知识库文档总数
     */
    long countDocs();

    /**
     * 修复历史数据：为 embedding 为空的记录生成向量
     * @return 修复的记录数
     */
    int repairEmbeddings();
}
