package com.example.pj.service;

import com.example.pj.config.DeepSeekConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

/**
 * DeepSeek API 调用服务
 * <p>
 * 支持动态切换 API Key（volatile + 回退到配置文件），无需重启后端。
 */
@Service
public class DeepSeekService {

    private static final Logger log = LoggerFactory.getLogger(DeepSeekService.class);

    @Autowired
    private DeepSeekConfig deepSeekConfig;

    /** 动态设置的 API Key，优先级高于配置文件 */
    private volatile String currentApiKey;

    private final RestTemplate restTemplate = new RestTemplate();

    // =========================================================
    //  Key 管理
    // =========================================================

    /**
     * 获取当前生效的 API Key：
     * 优先返回通过 {@link #updateApiKey(String)} 动态设置的 Key，
     * 若未设置则回退到 application.yml 中的 {@code deepseek.api-key}。
     */
    public String getEffectiveApiKey() {
        if (currentApiKey != null && !currentApiKey.isBlank()) {
            return currentApiKey;
        }
        return deepSeekConfig.getApiKey();
    }

    /**
     * 动态更新 API Key，立即生效，无需重启
     */
    public void updateApiKey(String apiKey) {
        this.currentApiKey = apiKey;
        log.info("DeepSeek API Key 已动态更新");
    }

    // =========================================================
    //  核心调用
    // =========================================================

    /**
     * 调用 DeepSeek Chat API
     *
     * @param systemPrompt 系统提示词（可传 null 或空字符串）
     * @param userMessage  用户消息
     * @param temperature  温度参数
     * @param maxTokens    最大 Token 数
     * @return AI 返回的文本内容
     */
    public String callChat(String systemPrompt, String userMessage, Double temperature, Integer maxTokens) {
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", "deepseek-chat");

        List<Map<String, String>> messages = new ArrayList<>();

        if (systemPrompt != null && !systemPrompt.isBlank()) {
            Map<String, String> sysMsg = new HashMap<>();
            sysMsg.put("role", "system");
            sysMsg.put("content", systemPrompt);
            messages.add(sysMsg);
        }

        Map<String, String> userMsg = new HashMap<>();
        userMsg.put("role", "user");
        userMsg.put("content", userMessage);
        messages.add(userMsg);

        requestBody.put("messages", messages);
        requestBody.put("stream", false);

        if (temperature != null) {
            requestBody.put("temperature", temperature);
        }
        if (maxTokens != null) {
            requestBody.put("max_tokens", maxTokens);
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(getEffectiveApiKey());

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

        ResponseEntity<Map> response = restTemplate.exchange(
                deepSeekConfig.getApiUrl(),
                HttpMethod.POST,
                entity,
                Map.class
        );

        Map<String, Object> responseBody = response.getBody();
        if (responseBody != null && responseBody.containsKey("choices")) {
            List<Map<String, Object>> choices = (List<Map<String, Object>>) responseBody.get("choices");
            if (!choices.isEmpty()) {
                Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");
                return (String) message.get("content");
            }
        }

        return "AI 服务返回异常，请稍后重试。";
    }

    /** 简化调用：仅用户消息，使用默认参数 */
    public String callChat(String userMessage) {
        return callChat(null, userMessage, null, null);
    }

    /** 简化调用：system + user，使用默认参数 */
    public String callChat(String systemPrompt, String userMessage) {
        return callChat(systemPrompt, userMessage, null, null);
    }

    // =========================================================
    //  健康检测（轻量调用，max_tokens=1）
    // =========================================================

    /**
     * 检测 DeepSeek API Key 是否有效
     */
    public boolean checkHealth() {
        try {
            Map<String, Object> body = new HashMap<>();
            body.put("model", "deepseek-chat");

            List<Map<String, String>> msgs = new ArrayList<>();
            Map<String, String> msg = new HashMap<>();
            msg.put("role", "user");
            msg.put("content", "ping");
            msgs.add(msg);
            body.put("messages", msgs);
            body.put("stream", false);
            body.put("max_tokens", 1);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(getEffectiveApiKey());

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
            ResponseEntity<Map> resp = restTemplate.exchange(
                    deepSeekConfig.getApiUrl(), HttpMethod.POST, entity, Map.class);
            return resp.getStatusCode().is2xxSuccessful();
        } catch (Exception e) {
            return false;
        }
    }
}
