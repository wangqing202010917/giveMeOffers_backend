USE interview_questions;

-- Safe additive migration. It only adds missing columns and fills defaults.
-- Existing data is not deleted.

DELIMITER $$

DROP PROCEDURE IF EXISTS add_column_if_missing $$
CREATE PROCEDURE add_column_if_missing(
    IN p_table_name VARCHAR(64),
    IN p_column_name VARCHAR(64),
    IN p_column_definition TEXT
)
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = p_table_name
          AND COLUMN_NAME = p_column_name
    ) THEN
        SET @ddl = CONCAT('ALTER TABLE `', p_table_name, '` ADD COLUMN ', p_column_definition);
        PREPARE stmt FROM @ddl;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
    END IF;
END $$

DROP PROCEDURE IF EXISTS add_index_if_missing $$
CREATE PROCEDURE add_index_if_missing(
    IN p_table_name VARCHAR(64),
    IN p_index_name VARCHAR(64),
    IN p_columns TEXT
)
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM information_schema.STATISTICS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = p_table_name
          AND INDEX_NAME = p_index_name
    ) THEN
        SET @ddl = CONCAT('ALTER TABLE `', p_table_name, '` ADD INDEX `', p_index_name, '` (', p_columns, ')');
        PREPARE stmt FROM @ddl;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
    END IF;
END $$

DROP PROCEDURE IF EXISTS drop_index_if_exists $$
CREATE PROCEDURE drop_index_if_exists(
    IN p_table_name VARCHAR(64),
    IN p_index_name VARCHAR(64)
)
BEGIN
    IF EXISTS (
        SELECT 1
        FROM information_schema.STATISTICS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = p_table_name
          AND INDEX_NAME = p_index_name
    ) THEN
        SET @ddl = CONCAT('ALTER TABLE `', p_table_name, '` DROP INDEX `', p_index_name, '`');
        PREPARE stmt FROM @ddl;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
    END IF;
END $$

DELIMITER ;

CALL add_column_if_missing('user', 'username', '`username` VARCHAR(50) NULL COMMENT ''username''');
CALL add_column_if_missing('user', 'password', '`password` VARCHAR(100) NULL COMMENT ''password hash''');
CALL add_column_if_missing('user', 'phone', '`phone` VARCHAR(30) NULL COMMENT ''phone''');
CALL add_column_if_missing('user', 'email', '`email` VARCHAR(120) NULL COMMENT ''email''');
CALL add_column_if_missing('user', 'status', '`status` VARCHAR(20) NOT NULL DEFAULT ''ENABLED'' COMMENT ''ENABLED/DISABLED''');
CALL add_column_if_missing('user', 'openid', '`openid` VARCHAR(100) NULL COMMENT ''wechat openid''');
CALL add_column_if_missing('user', 'alipay_openid', '`alipay_openid` VARCHAR(100) NULL COMMENT ''alipay openid''');
CALL add_column_if_missing('user', 'nick_name', '`nick_name` VARCHAR(50) NULL COMMENT ''nickname''');
CALL add_column_if_missing('user', 'avatar_url', '`avatar_url` VARCHAR(500) NULL COMMENT ''avatar url''');
CALL add_column_if_missing('user', 'gender', '`gender` TINYINT NULL COMMENT ''gender''');
CALL add_column_if_missing('user', 'role', '`role` VARCHAR(20) NOT NULL DEFAULT ''USER'' COMMENT ''USER/ADMIN''');
CALL add_column_if_missing('user', 'create_time', '`create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT ''create time''');
CALL add_column_if_missing('user', 'update_time', '`update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT ''update time''');
CALL add_column_if_missing('question', 'question_type', '`question_type` VARCHAR(20) NOT NULL DEFAULT ''essay'' COMMENT ''choice/essay''');

UPDATE `user` SET `status` = 'ENABLED' WHERE `status` IS NULL OR `status` = '';
UPDATE `user` SET `role` = 'USER' WHERE `role` IS NULL OR `role` = '';
UPDATE `question` SET `question_type` = 'essay' WHERE `question_type` IS NULL OR `question_type` = '';
UPDATE `question`
SET `question_type` = 'choice'
WHERE `question_type` = 'essay'
  AND (
    `content` REGEXP '(^|[[:space:]])[A-D][\\.、\\)][[:space:]]*[^[:space:]]'
    OR `title` LIKE '%选择%'
    OR `content` LIKE '%选项%'
  );

CALL drop_index_if_exists('user', 'role');
CALL add_index_if_missing('user', 'idx_user_openid', '`openid`');
CALL add_index_if_missing('user', 'idx_user_username', '`username`');
CALL add_index_if_missing('question', 'idx_question_type', '`question_type`');

DROP PROCEDURE IF EXISTS add_column_if_missing;
DROP PROCEDURE IF EXISTS add_index_if_missing;
DROP PROCEDURE IF EXISTS drop_index_if_exists;
