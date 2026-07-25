package com.example.pj.controller;

import com.example.pj.common.AuthContext;
import com.example.pj.common.Result;
import com.example.pj.service.DeepSeekService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 运行时动态配置接口
 */
@RestController
@RequestMapping("/api/config")
public class ConfigController {

    @Autowired
    private DeepSeekService deepSeekService;

    /**
     * 动态更新 DeepSeek API Key（立即生效，无需重启）
     * <p>
     * 请求体：{ "apiKey": "sk-xxxx" }
     */
    @PostMapping("/deepseek-key")
    public Result<String> updateDeepSeekKey(@RequestBody Map<String, String> request) {
        if (!AuthContext.isAdmin()) {
            return Result.error(403, "仅管理员可执行此操作");
        }
        String apiKey = request.get("apiKey");
        if (apiKey == null || apiKey.isBlank()) {
            return Result.error("API Key 不能为空");
        }
        if (!apiKey.startsWith("sk-")) {
            return Result.error("API Key 格式不正确，应以 sk- 开头");
        }

        deepSeekService.updateApiKey(apiKey);
        return Result.success("API Key 更新成功！新密钥已生效。");
    }
}
