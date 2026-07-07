package com.example.pj.config;

import com.example.pj.entity.SysUser;
import com.example.pj.service.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * 应用启动时自动初始化管理员账户
 * 如果 admin 用户不存在则创建（密码: 123456）
 */
@Component
public class AdminInitializer implements CommandLineRunner {

    @Autowired
    private SysUserService sysUserService;

    @Override
    public void run(String... args) {
        try {
            SysUser admin = sysUserService.findByUsername("admin");
            if (admin == null) {
                SysUser user = new SysUser();
                user.setUsername("admin");
                user.setPassword(sysUserService.encodePassword("123456"));
                user.setDisplayName("系统管理员");
                user.setRole("ADMIN");
                user.setPermissions("*");
                user.setEnabled(1);
                sysUserService.save(user);
                System.out.println("✅ 管理员账户已自动创建: admin / 123456");
            } else {
                System.out.println("✅ 管理员账户已存在，跳过初始化");
            }
        } catch (Exception e) {
            System.err.println("⚠️ 初始化管理员失败（sys_user 表可能不存在），请先执行 schema.sql 建表");
            System.err.println("   错误: " + e.getMessage());
        }
    }
}
