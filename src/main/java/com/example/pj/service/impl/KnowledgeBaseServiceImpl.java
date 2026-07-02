package com.example.pj.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.pj.entity.KnowledgeBase;
import com.example.pj.mapper.KnowledgeBaseMapper;
import com.example.pj.service.KnowledgeBaseService;
import com.example.pj.service.OllamaEmbeddingService;
import org.apache.tika.Tika;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class KnowledgeBaseServiceImpl extends ServiceImpl<KnowledgeBaseMapper, KnowledgeBase> implements KnowledgeBaseService {

    @Value("${app.upload-dir:./uploaded-files}")
    private String uploadDir;

    @Autowired
    private OllamaEmbeddingService embeddingService;

    private final Tika tika = new Tika();

    @Override
    public KnowledgeBase uploadAndParse(MultipartFile file) throws Exception {
        String originalFileName = StringUtils.cleanPath(file.getOriginalFilename());
        String fileType = getFileExtension(originalFileName).toLowerCase();

        if (!List.of("txt", "md", "pdf", "docx").contains(fileType)) {
            throw new IllegalArgumentException("不支持的文件类型: " + fileType + "，仅支持 txt/md/pdf/docx");
        }

        // 保存文件到本地硬盘
        String storedFileName = UUID.randomUUID() + "_" + originalFileName;
        Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(uploadPath);
        Path targetPath = uploadPath.resolve(storedFileName);
        Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);

        // 用 Tika 提取文本内容
        String content;
        try (InputStream is = file.getInputStream()) {
            content = tika.parseToString(is);
        }

        // 标题取自文件名
        String title = originalFileName.contains(".")
                ? originalFileName.substring(0, originalFileName.lastIndexOf('.'))
                : originalFileName;

        // 入库
        KnowledgeBase kb = new KnowledgeBase();
        kb.setTitle(title);
        kb.setContent(content);
        kb.setFileName(storedFileName);
        kb.setFileType(fileType);

        // ====== 新增：生成向量嵌入并保存 ======
        float[] vectors = embeddingService.embed(title + " " + content);
        if (vectors.length > 0) {
            kb.setEmbedding(OllamaEmbeddingService.floatsToBytes(vectors));
        }

        save(kb);

        return kb;
    }

    @Override
    public KnowledgeBase addDocument(String title, String content) {
        KnowledgeBase kb = new KnowledgeBase();
        kb.setTitle(title);
        kb.setContent(content);
        kb.setFileName(title);
        kb.setFileType("txt");

        // 生成向量嵌入
        float[] vectors = embeddingService.embed(title + " " + content);
        if (vectors.length > 0) {
            kb.setEmbedding(OllamaEmbeddingService.floatsToBytes(vectors));
        }

        save(kb);
        return kb;
    }

    @Override
    public boolean deleteByTitlePrefix(String titlePrefix) {
        if (titlePrefix == null || titlePrefix.isBlank()) return false;
        LambdaQueryWrapper<KnowledgeBase> wrapper = new LambdaQueryWrapper<>();
        wrapper.likeRight(KnowledgeBase::getTitle, titlePrefix);
        return remove(wrapper);
    }

    @Override
    public List<Map<String, Object>> search(String keyword) {
        // 1. 生成关键词向量
        float[] keywordVec = embeddingService.embed(keyword);
        if (keywordVec.length == 0) {
            // Ollama 不可用时回退到 LIKE，并标记降级
            return fallbackSearch(keyword).stream()
                    .map(kb -> toMap(kb, null, "like_fallback"))
                    .collect(Collectors.toList());
        }

        // 2. 取出全部文档，逐个算余弦相似度
        List<KnowledgeBase> allDocs = list();
        List<Map<String, Object>> vectorResults = new ArrayList<>();

        for (KnowledgeBase kb : allDocs) {
            byte[] embeddingBytes = kb.getEmbedding();
            if (embeddingBytes == null || embeddingBytes.length == 0) {
                continue; // 没向量的跳过（历史旧数据）
            }
            float[] docVec = OllamaEmbeddingService.bytesToFloats(embeddingBytes);
            double similarity = OllamaEmbeddingService.cosineSimilarity(keywordVec, docVec);

            Map<String, Object> item = toMap(kb, similarity, "vector");
            vectorResults.add(item);
        }

        // 3. 按相似度降序
        vectorResults.sort((a, b) -> Double.compare(
                (Double) b.get("similarity"), (Double) a.get("similarity")));

        // 4. 只返回相似度 > 0 的结果
        List<Map<String, Object>> results = vectorResults.stream()
                .filter(m -> (Double) m.get("similarity") > 0)
                .collect(Collectors.toList());

        // 5. 如果向量搜索一个都没匹配到，自动降级为 LIKE 模糊搜索兜底
        if (results.isEmpty()) {
            return fallbackSearch(keyword).stream()
                    .map(kb -> toMap(kb, null, "like_fallback"))
                    .collect(Collectors.toList());
        }

        return results;
    }

    @Override
    public long countDocs() {
        return count();
    }

    @Override
    public int repairEmbeddings() {
        // 查出所有 embedding 为空的记录
        List<KnowledgeBase> emptyDocs = lambdaQuery()
                .isNull(KnowledgeBase::getEmbedding)
                .list();

        if (emptyDocs.isEmpty()) {
            return 0;
        }

        int count = 0;
        for (KnowledgeBase kb : emptyDocs) {
            String text = kb.getTitle() + " " + kb.getContent();
            float[] vectors = embeddingService.embed(text);
            if (vectors.length > 0) {
                kb.setEmbedding(OllamaEmbeddingService.floatsToBytes(vectors));
                updateById(kb);
                count++;
            }
        }
        return count;
    }

    private Map<String, Object> toMap(KnowledgeBase kb, Double similarity, String mode) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", kb.getId());
        m.put("title", kb.getTitle());
        m.put("content", kb.getContent());
        m.put("fileName", kb.getFileName());
        m.put("fileType", kb.getFileType());
        m.put("createdAt", kb.getCreatedAt());
        m.put("updatedAt", kb.getUpdatedAt());
        if (similarity != null) {
            m.put("similarity", Math.round(similarity * 10000) / 100.0);
        } else {
            m.put("similarity", null);
        }
        m.put("searchMode", mode);
        return m;
    }

    @Override
    public List<KnowledgeBase> fallbackSearch(String keyword) {
        LambdaQueryWrapper<KnowledgeBase> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(KnowledgeBase::getTitle, keyword)
               .or()
               .like(KnowledgeBase::getContent, keyword);
        return list(wrapper);
    }

    private String getFileExtension(String fileName) {
        if (fileName == null || !fileName.contains(".")) return "";
        return fileName.substring(fileName.lastIndexOf(".") + 1);
    }
}
