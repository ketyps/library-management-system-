package com.example.pj.service;

import com.example.pj.config.OllamaConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

/**
 * 调用 Ollama 本地 API 生成文本向量嵌入
 */
@Service
public class OllamaEmbeddingService {

    private static final Logger log = LoggerFactory.getLogger(OllamaEmbeddingService.class);

    @Autowired
    private OllamaConfig ollamaConfig;

    private final RestTemplate restTemplate = new RestTemplate();

    /**
     * 对文本生成向量嵌入
     * @param text 输入文本（自动截取前 3000 字符）
     * @return float[] 向量
     */
    public float[] embed(String text) {
        if (text == null || text.isBlank()) {
            return new float[0];
        }

        // Ollama 对长文本有限制，截取前 3000 字符
        String input = text.length() > 3000 ? text.substring(0, 3000) : text;

        try {
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", ollamaConfig.getEmbeddingModel());
            requestBody.put("input", input);

            String url = ollamaConfig.getBaseUrl() + "/api/embed";
            Map response = restTemplate.postForObject(url, requestBody, Map.class);

            if (response != null && response.containsKey("embeddings")) {
                List<List<Double>> embeddings = (List<List<Double>>) response.get("embeddings");
                if (embeddings != null && !embeddings.isEmpty()) {
                    List<Double> vector = embeddings.get(0);
                    float[] result = new float[vector.size()];
                    for (int i = 0; i < vector.size(); i++) {
                        result[i] = vector.get(i).floatValue();
                    }
                    log.info("Ollama 嵌入成功，维度: {}", result.length);
                    return result;
                }
            }
            log.warn("Ollama 返回的嵌入结果为空");
            return new float[0];
        } catch (Exception e) {
            log.error("Ollama 嵌入调用失败: {}", e.getMessage());
            return new float[0];
        }
    }

    /**
     * 计算两个向量的余弦相似度
     */
    public static double cosineSimilarity(float[] a, float[] b) {
        if (a == null || b == null || a.length == 0 || b.length == 0 || a.length != b.length) {
            return 0;
        }
        double dotProduct = 0.0;
        double normA = 0.0;
        double normB = 0.0;
        for (int i = 0; i < a.length; i++) {
            dotProduct += (double) a[i] * b[i];
            normA += (double) a[i] * a[i];
            normB += (double) b[i] * b[i];
        }
        double magnitude = Math.sqrt(normA) * Math.sqrt(normB);
        return magnitude == 0 ? 0 : dotProduct / magnitude;
    }

    /**
     * 检测 Ollama 服务是否连通
     * @return true 如果 Ollama 正常返回模型列表
     */
    public boolean ping() {
        try {
            String url = ollamaConfig.getBaseUrl() + "/api/tags";
            Map response = restTemplate.getForObject(url, Map.class);
            return response != null;
        } catch (Exception e) {
            log.warn("Ollama ping 失败: {}", e.getMessage());
            return false;
        }
    }

    // ---- 工具：float[] ↔ byte[] 互转（存储到 MySQL LONGBLOB） ----

    public static byte[] floatsToBytes(float[] floats) {
        if (floats == null) return null;
        java.nio.ByteBuffer bb = java.nio.ByteBuffer.allocate(floats.length * 4);
        bb.asFloatBuffer().put(floats);
        return bb.array();
    }

    public static float[] bytesToFloats(byte[] bytes) {
        if (bytes == null || bytes.length == 0) return new float[0];
        java.nio.ByteBuffer bb = java.nio.ByteBuffer.wrap(bytes);
        float[] result = new float[bytes.length / 4];
        bb.asFloatBuffer().get(result);
        return result;
    }
}
