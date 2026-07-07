-- 安全迁移脚本：添加系统用户表（幂等执行）
-- 可直接在 MySQL 中执行，或由 Spring Boot auto-init 运行

CREATE TABLE IF NOT EXISTS sys_user (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID',
    username     VARCHAR(50)    NOT NULL COMMENT '登录用户名',
    password     VARCHAR(255)   NOT NULL COMMENT '密码（BCrypt 加密）',
    display_name VARCHAR(100)   DEFAULT NULL COMMENT '显示名称',
    role         VARCHAR(20)    NOT NULL DEFAULT 'USER' COMMENT '角色: ADMIN / USER',
    permissions  VARCHAR(500)   DEFAULT '' COMMENT '权限列表（逗号分隔: book,category,user,borrow,ai）',
    enabled      TINYINT        NOT NULL DEFAULT 1 COMMENT '是否启用 1-启用 0-禁用',
    created_at   DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at   DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE INDEX idx_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统用户表';
