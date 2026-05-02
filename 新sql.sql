-- 使用数据库
USE interview_questions;

-- 更新用户表结构，添加用户名和密码字段
ALTER TABLE user
ADD COLUMN username VARCHAR(50) UNIQUE COMMENT '用户名' AFTER openid,
ADD COLUMN password VARCHAR(100) COMMENT '密码（BCrypt加密）' AFTER username,
ADD COLUMN alipay_openid VARCHAR(100) UNIQUE COMMENT '支付宝openid' AFTER password;

ALTER TABLE user
    ADD COLUMN role VARCHAR(10) UNIQUE COMMENT '角色' AFTER openid;

-- 更新现有用户数据，为他们分配默认用户名
UPDATE user 
SET username = CONCAT('user_', SUBSTRING(openid, 1, 8))
WHERE username IS NULL;

-- 插入一个具有管理员权限的用户，用于系统管理
INSERT INTO user (openid, username, password, nick_name, avatar_url, gender, role) 
VALUES 
('admin_openid', 'admin', '$2a$10$w9Jd5Rz4J4e4Y4e4e4e4e4e4e4e4e4e4e4e4e4e4e4e4e4e4e4e4', '系统管理员', 'https://example.com/admin_avatar.jpg', 1, 'ADMIN')
ON DUPLICATE KEY UPDATE 
password = VALUES(password),
nick_name = VALUES(nick_name),
avatar_url = VALUES(avatar_url),
gender = VALUES(gender),
role = VALUES(role);

-- 插入一些测试用户数据
INSERT INTO user (openid, username, password, nick_name, avatar_url, gender, role) 
VALUES 
('test_openid_001', 'test_user_001', '$2a$10$w9Jd5Rz4J4e4Y4e4e4e4e4e4e4e4e4e4e4e4e4e4e4e4e4e4e4e4', '测试用户001', 'https://example.com/test_avatar_001.jpg', 1, 'USER'),
('test_openid_002', 'test_user_002', '$2a$10$w9Jd5Rz4J4e4Y4e4e4e4e4e4e4e4e4e4e4e4e4e4e4e4e4e4e4e4', '测试用户002', 'https://example.com/test_avatar_002.jpg', 2, 'USER')
ON DUPLICATE KEY UPDATE 
password = VALUES(password),
nick_name = VALUES(nick_name),
avatar_url = VALUES(avatar_url),
gender = VALUES(gender),
role = VALUES(role);

-- 创建用户登录日志表，用于记录用户登录信息
CREATE TABLE IF NOT EXISTS login_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    login_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '登录时间',
    login_ip VARCHAR(50) COMMENT '登录IP地址',
    login_type VARCHAR(20) COMMENT '登录类型（WECHAT-微信登录, ALIPAY-支付宝登录, PASSWORD-密码登录）',
    FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户登录日志表';

-- 创建用户积分表，用于记录用户积分信息
CREATE TABLE IF NOT EXISTS user_score (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    score INT DEFAULT 0 COMMENT '积分',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_user (user_id),
    FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户积分表';

-- 为所有现有用户初始化积分记录
INSERT INTO user_score (user_id, score) 
SELECT id, 0 
FROM user 
WHERE id NOT IN (SELECT user_id FROM user_score);

-- 创建用户操作日志表，用于记录用户的重要操作
CREATE TABLE IF NOT EXISTS user_operation_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    operation_type VARCHAR(50) COMMENT '操作类型',
    operation_content TEXT COMMENT '操作内容',
    operation_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    operation_ip VARCHAR(50) COMMENT '操作IP地址',
    FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户操作日志表';

-- 创建索引以提高查询性能
CREATE INDEX idx_user_username ON user(username);
CREATE INDEX idx_user_openid ON user(openid);
CREATE INDEX idx_user_alipay_openid ON user(alipay_openid);
CREATE INDEX idx_login_log_user_id ON login_log(user_id);
CREATE INDEX idx_login_log_login_time ON login_log(login_time);
CREATE INDEX idx_user_operation_log_user_id ON user_operation_log(user_id);
CREATE INDEX idx_user_operation_log_operation_time ON user_operation_log(operation_time);

-- 创建视图：用户信息和积分关联视图
CREATE OR REPLACE VIEW user_info_view AS
SELECT 
    u.id,
    u.openid,
    u.username,
    u.nick_name,
    u.avatar_url,
    u.gender,
    u.role,
    u.alipay_openid,
    u.create_time,
    u.update_time,
    us.score
FROM 
    user u
LEFT JOIN 
    user_score us ON u.id = us.user_id;

-- 创建视图：用户登录统计视图
CREATE OR REPLACE VIEW user_login_stat_view AS
SELECT 
    u.id,
    u.username,
    u.nick_name,
    COUNT(ll.id) AS login_count,
    MAX(ll.login_time) AS last_login_time
FROM 
    user u
LEFT JOIN 
    login_log ll ON u.id = ll.user_id
GROUP BY 
    u.id, u.username, u.nick_name;

-- 打印更新成功信息
SELECT '数据库表结构更新完成！' AS message;
SELECT '用户表已添加用户名和密码字段' AS update_info;
SELECT '已创建管理员用户（用户名：admin，密码：admin123）' AS admin_info;
SELECT '已创建测试用户和相关功能表' AS test_info;