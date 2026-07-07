-- ========================================
-- 图书借阅管理系统 - 建表脚本
-- 数据库: library_db
-- 字符集: utf8mb4
-- ========================================

CREATE DATABASE IF NOT EXISTS library_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE library_db;

-- ----------------------------
-- 1. 图书分类表
-- ----------------------------
DROP TABLE IF EXISTS borrow_record;
DROP TABLE IF EXISTS book;
DROP TABLE IF EXISTS library_user;
DROP TABLE IF EXISTS book_category;

CREATE TABLE book_category (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '分类ID',
    name        VARCHAR(100)   NOT NULL COMMENT '分类名称',
    description VARCHAR(500)   DEFAULT NULL COMMENT '分类描述',
    created_at  DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at  DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='图书分类表';

-- ----------------------------
-- 2. 读者用户表
-- ----------------------------
CREATE TABLE library_user (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID',
    name        VARCHAR(100)   NOT NULL COMMENT '姓名',
    phone       VARCHAR(20)    DEFAULT NULL COMMENT '手机号',
    email       VARCHAR(100)   DEFAULT NULL COMMENT '邮箱',
    created_at  DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at  DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_name (name),
    INDEX idx_phone (phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='读者用户表';

-- ----------------------------
-- 3. 图书表
-- ----------------------------
CREATE TABLE book (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '图书ID',
    category_id BIGINT         NOT NULL COMMENT '分类ID',
    title       VARCHAR(200)   NOT NULL COMMENT '书名',
    author      VARCHAR(100)   DEFAULT NULL COMMENT '作者',
    isbn        VARCHAR(20)    DEFAULT NULL COMMENT 'ISBN号',
    publisher   VARCHAR(200)   DEFAULT NULL COMMENT '出版社',
    status      TINYINT        NOT NULL DEFAULT 0 COMMENT '状态: 0-可借 1-已借出',
    created_at  DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at  DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_title (title),
    INDEX idx_isbn (isbn),
    CONSTRAINT fk_book_category FOREIGN KEY (category_id) REFERENCES book_category(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='图书表';

-- ----------------------------
-- 4. 借阅记录表
-- ----------------------------
CREATE TABLE borrow_record (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '记录ID',
    book_id     BIGINT         NOT NULL COMMENT '图书ID',
    user_id     BIGINT         NOT NULL COMMENT '用户ID',
    borrow_date DATE           NOT NULL COMMENT '借阅日期',
    return_date DATE           DEFAULT NULL COMMENT '归还日期',
    status      TINYINT        NOT NULL DEFAULT 0 COMMENT '状态: 0-借阅中 1-已归还',
    created_at  DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at  DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_book_id (book_id),
    INDEX idx_user_id (user_id),
    INDEX idx_status (status),
    CONSTRAINT fk_borrow_book FOREIGN KEY (book_id) REFERENCES book(id) ON DELETE CASCADE,
    CONSTRAINT fk_borrow_user FOREIGN KEY (user_id) REFERENCES library_user(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='借阅记录表';

-- ----------------------------
-- 初始数据
-- ----------------------------
INSERT INTO book_category (name, description) VALUES
('文学', '小说、散文、诗歌等文学作品'),
('科技', '计算机、科学、技术类书籍'),
('历史', '历史研究、人物传记'),
('教育', '教材、教辅、学习方法');

INSERT INTO library_user (name, phone, email) VALUES
('张三', '13800138001', 'zhangsan@example.com'),
('李四', '13800138002', 'lisi@example.com');

-- ----------------------------
-- 5. 知识库表
-- ----------------------------
CREATE TABLE knowledge_base (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '知识ID',
    title       VARCHAR(255)   NOT NULL COMMENT '文档标题',
    content     LONGTEXT       COMMENT '文本内容',
    file_name   VARCHAR(255)   NOT NULL COMMENT '源文件名',
    file_type   VARCHAR(50)    NOT NULL COMMENT '文件类型（txt/md/pdf/docx）',
    created_at  DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at  DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_title (title),
    INDEX idx_file_type (file_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='知识库表';

-- ----------------------------
-- 6. 系统用户表（登录账户）
-- ----------------------------
CREATE TABLE sys_user (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID',
    username     VARCHAR(50)    NOT NULL COMMENT '登录用户名',
    password     VARCHAR(255)   NOT NULL COMMENT '密码（SHA-256 Base64）',
    display_name VARCHAR(100)   DEFAULT NULL COMMENT '显示名称',
    role         VARCHAR(20)    NOT NULL DEFAULT 'USER' COMMENT '角色: ADMIN / USER',
    permissions  VARCHAR(500)   DEFAULT '' COMMENT '权限列表（逗号分隔: book,category,user,borrow,ai）',
    enabled      TINYINT        NOT NULL DEFAULT 1 COMMENT '是否启用 1-启用 0-禁用',
    created_at   DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at   DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE INDEX idx_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统用户表';

-- 初始管理员账户（密码: 123456 SHA-256 Base64）
-- 注意：应用启动时也会自动初始化，这段 SQL 可作为参考
-- INSERT INTO sys_user (username, password, display_name, role, permissions, enabled)
-- VALUES ('admin', 'jZae727K08xKcU5G3MA5vUoF6R1rO0PqFq0Ob4Y9KVo=', '系统管理员', 'ADMIN', '*', 1);
