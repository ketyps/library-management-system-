-- 为 sys_user 表添加 email 和 phone 字段
-- 已有字段时会报错，但 continue-on-error=true 会忽略
ALTER TABLE sys_user ADD COLUMN email VARCHAR(100) DEFAULT NULL COMMENT '邮箱' AFTER permissions;
ALTER TABLE sys_user ADD COLUMN phone VARCHAR(20) DEFAULT NULL COMMENT '手机号' AFTER email;
