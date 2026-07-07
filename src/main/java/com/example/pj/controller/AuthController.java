package com.example.pj.controller;

import com.example.pj.common.AuthContext;
import com.example.pj.common.Result;
import com.example.pj.common.SessionManager;
import com.example.pj.entity.SysUser;
import com.example.pj.service.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 认证控制器 — 登录 / 登出 / 当前用户信息
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private SysUserService sysUserService;

    /**
     * 登录
     */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String password = body.get("password");

        if (username == null || password == null || username.isEmpty() || password.isEmpty()) {
            return Result.error(400, "用户名和密码不能为空");
        }

        SysUser user = sysUserService.findByUsername(username);
        if (user == null) {
            return Result.error(401, "用户名或密码错误");
        }

        if (!sysUserService.checkPassword(password, user.getPassword())) {
            return Result.error(401, "用户名或密码错误");
        }

        if (!user.isActive()) {
            return Result.error(403, "账户已被禁用，请联系管理员");
        }

        String token = SessionManager.createSession(user);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("token", token);
        data.put("id", user.getId());
        data.put("username", user.getUsername());
        data.put("displayName", user.getDisplayName() != null ? user.getDisplayName() : user.getUsername());
        data.put("role", user.getRole());
        data.put("permissions", user.getPermissions());

        return Result.success("登录成功", data);
    }

    /**
     * 登出
     */
    @PostMapping("/logout")
    public Result<Void> logout(@RequestHeader("Authorization") String token) {
        SessionManager.removeSession(token);
        return Result.success("已退出登录", null);
    }

    /**
     * 获取当前登录用户信息
     */
    @GetMapping("/me")
    public Result<Map<String, Object>> me() {
        SysUser user = AuthContext.getUser();
        if (user == null) {
            return Result.error(401, "未登录");
        }

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", user.getId());
        data.put("username", user.getUsername());
        data.put("displayName", user.getDisplayName() != null ? user.getDisplayName() : user.getUsername());
        data.put("role", user.getRole());
        data.put("permissions", user.getPermissions());
        data.put("enabled", user.getEnabled());

        return Result.success(data);
    }

    /**
     * 注册新账户
     */
    @PostMapping("/register")
    public Result<Map<String, Object>> register(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String password = body.get("password");
        String email = body.get("email");
        String phone = body.get("phone");

        // ---------- 校验 ----------
        if (username == null || (username = username.trim()).isEmpty()) {
            return Result.error(400, "用户名不能为空");
        }
        if (username.length() < 2 || username.length() > 50) {
            return Result.error(400, "用户名长度应为 2~50 个字符");
        }
        if (password == null || password.isEmpty()) {
            return Result.error(400, "密码不能为空");
        }
        if (password.length() < 6) {
            return Result.error(400, "密码长度不能少于 6 位");
        }

        // ---------- 检查重名 ----------
        if (sysUserService.findByUsername(username) != null) {
            return Result.error(400, "用户名已被占用，请换一个");
        }

        // ---------- 创建用户 ----------
        SysUser user = new SysUser();
        user.setUsername(username);
        user.setPassword(sysUserService.encodePassword(password));
        user.setDisplayName(username);          // 默认显示名 = 用户名
        user.setRole("USER");
        user.setPermissions("book,borrow,ai");  // 默认权限
        user.setEnabled(1);
        if (email != null && !(email = email.trim()).isEmpty()) user.setEmail(email);
        if (phone != null && !(phone = phone.trim()).isEmpty()) user.setPhone(phone);

        sysUserService.save(user);

        // 注册成功后自动登录，返回 token
        String token = SessionManager.createSession(user);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("token", token);
        data.put("id", user.getId());
        data.put("username", user.getUsername());
        data.put("displayName", user.getDisplayName());
        data.put("role", user.getRole());
        data.put("permissions", user.getPermissions());

        return Result.success("注册成功", data);
    }
}
