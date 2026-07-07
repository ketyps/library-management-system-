package com.example.pj.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.pj.common.AuthContext;
import com.example.pj.common.Result;
import com.example.pj.entity.SysUser;
import com.example.pj.service.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 系统用户管理（仅 ADMIN 可用）
 */
@RestController
@RequestMapping("/api/sys-users")
public class SysUserController {

    @Autowired
    private SysUserService sysUserService;

    /** 查询全部 */
    @GetMapping
    public Result<List<SysUser>> list() {
        checkAdmin();
        List<SysUser> list = sysUserService.list();
        // 隐藏密码
        list.forEach(u -> u.setPassword(null));
        return Result.success(list);
    }

    /** 分页查询 */
    @GetMapping("/page")
    public Result<Page<SysUser>> page(@RequestParam(defaultValue = "1") int page,
                                      @RequestParam(defaultValue = "10") int size) {
        checkAdmin();
        Page<SysUser> result = sysUserService.page(new Page<>(page, size));
        result.getRecords().forEach(u -> u.setPassword(null));
        return Result.success(result);
    }

    /** 根据ID查询 */
    @GetMapping("/{id}")
    public Result<SysUser> getById(@PathVariable Long id) {
        checkAdmin();
        SysUser user = sysUserService.getById(id);
        if (user != null) user.setPassword(null);
        return user != null ? Result.success(user) : Result.error("记录不存在");
    }

    /** 新增用户（普通账户默认权限: book,borrow,ai） */
    @PostMapping
    public Result<Void> add(@RequestBody SysUser user) {
        checkAdmin();
        if (user.getUsername() == null || user.getUsername().trim().isEmpty()) {
            return Result.error(400, "用户名不能为空");
        }
        if (user.getPassword() == null || user.getPassword().isEmpty()) {
            return Result.error(400, "密码不能为空");
        }

        // 检查用户名是否已存在
        SysUser exist = sysUserService.findByUsername(user.getUsername().trim());
        if (exist != null) {
            return Result.error(400, "用户名已存在");
        }

        user.setUsername(user.getUsername().trim());
        user.setPassword(sysUserService.encodePassword(user.getPassword()));
        if (user.getRole() == null || user.getRole().isEmpty()) {
            user.setRole("USER");
        }
        if (user.getPermissions() == null) {
            user.setPermissions("book,borrow,ai");
        }
        if (user.getEnabled() == null) {
            user.setEnabled(1);
        }

        sysUserService.save(user);
        return Result.success("新增成功", null);
    }

    /** 修改用户（不含密码——需要单独修改密码） */
    @PutMapping
    public Result<Void> update(@RequestBody SysUser user) {
        checkAdmin();
        SysUser existing = sysUserService.getById(user.getId());
        if (existing == null) {
            return Result.error("记录不存在");
        }

        // 只更新允许的字段
        if (user.getDisplayName() != null) existing.setDisplayName(user.getDisplayName());
        if (user.getRole() != null) existing.setRole(user.getRole());
        if (user.getPermissions() != null) existing.setPermissions(user.getPermissions());
        if (user.getEnabled() != null) existing.setEnabled(user.getEnabled());

        sysUserService.updateById(existing);
        return Result.success("修改成功", null);
    }

    /** 修改密码 */
    @PutMapping("/password")
    public Result<Void> updatePassword(@RequestBody Map<String, Object> body) {
        checkAdmin();
        Long id = Long.valueOf(body.get("id").toString());
        String newPassword = (String) body.get("password");

        if (newPassword == null || newPassword.isEmpty()) {
            return Result.error(400, "密码不能为空");
        }

        SysUser user = sysUserService.getById(id);
        if (user == null) {
            return Result.error("记录不存在");
        }

        user.setPassword(sysUserService.encodePassword(newPassword));
        sysUserService.updateById(user);
        return Result.success("密码修改成功", null);
    }

    /** 删除用户 */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        checkAdmin();
        if (id.equals(AuthContext.getUserId())) {
            return Result.error(400, "不能删除自己");
        }
        sysUserService.removeById(id);
        return Result.success("删除成功", null);
    }

    /** 切换权限（快捷开关） */
    @PutMapping("/permissions")
    public Result<Void> togglePermission(@RequestBody Map<String, Object> body) {
        checkAdmin();
        Long id = Long.valueOf(body.get("id").toString());
        String permission = (String) body.get("permission");
        Boolean grant = (Boolean) body.get("grant");

        SysUser user = sysUserService.getById(id);
        if (user == null) {
            return Result.error("记录不存在");
        }
        if (user.isAdmin()) {
            return Result.error(400, "管理员账户权限不可修改");
        }

        String perms = user.getPermissions() != null ? user.getPermissions() : "";
        String[] parts = perms.split(",");
        java.util.Set<String> set = new java.util.LinkedHashSet<>();
        for (String p : parts) {
            if (!p.trim().isEmpty()) set.add(p.trim());
        }

        if (grant) {
            set.add(permission);
        } else {
            set.remove(permission);
        }

        user.setPermissions(String.join(",", set));
        sysUserService.updateById(user);
        return Result.success(grant ? "权限已开启" : "权限已关闭", null);
    }

    private void checkAdmin() {
        if (!AuthContext.isAdmin()) {
            throw new SecurityException("仅管理员可执行此操作");
        }
    }
}
