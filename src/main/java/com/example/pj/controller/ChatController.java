package com.example.pj.controller;

import com.example.pj.common.Result;
import com.example.pj.service.DeepSeekService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * DeepSeek 聊天接口（直接对话）
 */
@RestController
@RequestMapping("/api/chat")
public class ChatController {

    @Autowired
    private DeepSeekService deepSeekService;

    @PostMapping
    public Result<String> chat(@RequestBody Map<String, String> request) {
        String userMessage = request.get("message");
        if (userMessage == null || userMessage.isBlank()) {
            return Result.error("消息不能为空");
        }

        try {
            String answer = deepSeekService.callChat(null, userMessage, 0.7, 2048);
            return Result.success(answer);
        } catch (Exception e) {
            return Result.error("调用 AI 服务失败: " + e.getMessage());
        }
    }
}
