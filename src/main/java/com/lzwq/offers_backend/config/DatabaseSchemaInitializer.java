package com.lzwq.offers_backend.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DatabaseSchemaInitializer implements ApplicationRunner {
    private final JdbcTemplate jdbcTemplate;

    public DatabaseSchemaInitializer(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(ApplicationArguments args) {
        try {
            ensureUserColumns();
            ensureQuestionColumns();
        } catch (DataAccessException e) {
            System.err.println("Skip database schema initialization: " + e.getMessage());
        }
    }

    private void ensureUserColumns() {
        addColumnIfMissing("user", "username", "ALTER TABLE `user` ADD COLUMN `username` VARCHAR(50) NULL COMMENT 'username' AFTER `id`");
        addColumnIfMissing("user", "password", "ALTER TABLE `user` ADD COLUMN `password` VARCHAR(100) NULL COMMENT 'password' AFTER `username`");
        addColumnIfMissing("user", "phone", "ALTER TABLE `user` ADD COLUMN `phone` VARCHAR(30) NULL COMMENT 'phone' AFTER `password`");
        addColumnIfMissing("user", "email", "ALTER TABLE `user` ADD COLUMN `email` VARCHAR(120) NULL COMMENT 'email' AFTER `phone`");
        addColumnIfMissing("user", "status", "ALTER TABLE `user` ADD COLUMN `status` VARCHAR(20) NOT NULL DEFAULT 'ENABLED' COMMENT 'status' AFTER `email`");
        addColumnIfMissing("user", "openid", "ALTER TABLE `user` ADD COLUMN `openid` VARCHAR(100) NULL COMMENT 'wechat openid' AFTER `status`");
        addColumnIfMissing("user", "alipay_openid", "ALTER TABLE `user` ADD COLUMN `alipay_openid` VARCHAR(100) NULL COMMENT 'alipay openid' AFTER `openid`");
        addColumnIfMissing("user", "nick_name", "ALTER TABLE `user` ADD COLUMN `nick_name` VARCHAR(50) NULL COMMENT 'nickname' AFTER `alipay_openid`");
        addColumnIfMissing("user", "avatar_url", "ALTER TABLE `user` ADD COLUMN `avatar_url` VARCHAR(500) NULL COMMENT 'avatar url' AFTER `nick_name`");
        addColumnIfMissing("user", "gender", "ALTER TABLE `user` ADD COLUMN `gender` TINYINT NULL COMMENT 'gender' AFTER `avatar_url`");
        addColumnIfMissing("user", "create_time", "ALTER TABLE `user` ADD COLUMN `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT 'create time' AFTER `gender`");
        addColumnIfMissing("user", "update_time", "ALTER TABLE `user` ADD COLUMN `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'update time' AFTER `create_time`");
        addColumnIfMissing("user", "role", "ALTER TABLE `user` ADD COLUMN `role` VARCHAR(20) NOT NULL DEFAULT 'USER' COMMENT 'role' AFTER `update_time`");

        dropUniqueIndexesOnColumn("user", "role");
        jdbcTemplate.update("UPDATE `user` SET `status` = 'ENABLED' WHERE `status` IS NULL OR `status` = ''");
        jdbcTemplate.update("UPDATE `user` SET `role` = 'USER' WHERE `role` IS NULL OR `role` = ''");
        makeColumnNullable("user", "openid", "VARCHAR(100)");
    }

    private void ensureQuestionColumns() {
        addColumnIfMissing("question", "category_id", "ALTER TABLE `question` ADD COLUMN `category_id` BIGINT NULL COMMENT 'category id' AFTER `id`");
        addColumnIfMissing("question", "view_count", "ALTER TABLE `question` ADD COLUMN `view_count` INT NOT NULL DEFAULT 0 COMMENT 'view count' AFTER `difficulty`");
        addColumnIfMissing("question", "favorite_count", "ALTER TABLE `question` ADD COLUMN `favorite_count` INT NOT NULL DEFAULT 0 COMMENT 'favorite count' AFTER `view_count`");
        addColumnIfMissing("question", "question_type", "ALTER TABLE `question` ADD COLUMN `question_type` VARCHAR(20) NOT NULL DEFAULT 'essay' COMMENT 'question type' AFTER `difficulty`");
        addColumnIfMissing("question", "create_time", "ALTER TABLE `question` ADD COLUMN `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT 'create time' AFTER `favorite_count`");
        addColumnIfMissing("question", "update_time", "ALTER TABLE `question` ADD COLUMN `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'update time' AFTER `create_time`");
        makeColumnNullable("question", "category_id", "BIGINT");
        jdbcTemplate.update("UPDATE `question` SET `question_type` = 'essay' WHERE `question_type` IS NULL OR `question_type` = ''");
        jdbcTemplate.update("UPDATE `question` SET `question_type` = 'choice' WHERE `question_type` = 'essay' AND (`content` REGEXP '(^|[[:space:]])[A-D][\\\\.、\\\\)][[:space:]]*[^[:space:]]' OR `title` LIKE '%选择%' OR `content` LIKE '%选项%')");
        addIndexIfMissing("question", "idx_question_type", "`question_type`");
    }

    private void addColumnIfMissing(String tableName, String columnName, String alterSql) {
        if (!tableExists(tableName) || columnExists(tableName, columnName)) {
            return;
        }
        jdbcTemplate.execute(alterSql);
    }

    private boolean tableExists(String tableName) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = DATABASE() AND table_name = ?",
                Integer.class,
                tableName
        );
        return count != null && count > 0;
    }

    private boolean columnExists(String tableName, String columnName) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = ? AND column_name = ?",
                Integer.class,
                tableName,
                columnName
        );
        return count != null && count > 0;
    }

    private void makeColumnNullable(String tableName, String columnName, String columnType) {
        if (!tableExists(tableName) || !columnExists(tableName, columnName)) {
            return;
        }
        List<String> nullableValues = jdbcTemplate.queryForList(
                "SELECT is_nullable FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = ? AND column_name = ?",
                String.class,
                tableName,
                columnName
        );
        if (!nullableValues.isEmpty() && "NO".equalsIgnoreCase(nullableValues.get(0))) {
            jdbcTemplate.execute("ALTER TABLE `" + tableName + "` MODIFY COLUMN `" + columnName + "` " + columnType + " NULL");
        }
    }

    private void dropUniqueIndexesOnColumn(String tableName, String columnName) {
        if (!tableExists(tableName) || !columnExists(tableName, columnName)) {
            return;
        }
        List<String> indexNames = jdbcTemplate.queryForList(
                "SELECT index_name FROM information_schema.statistics WHERE table_schema = DATABASE() AND table_name = ? AND column_name = ? AND non_unique = 0 AND index_name <> 'PRIMARY'",
                String.class,
                tableName,
                columnName
        );
        for (String indexName : indexNames) {
            jdbcTemplate.execute("ALTER TABLE `" + tableName + "` DROP INDEX `" + indexName + "`");
        }
    }

    private void addIndexIfMissing(String tableName, String indexName, String columnSql) {
        if (!tableExists(tableName)) {
            return;
        }
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.statistics WHERE table_schema = DATABASE() AND table_name = ? AND index_name = ?",
                Integer.class,
                tableName,
                indexName
        );
        if (count == null || count == 0) {
            jdbcTemplate.execute("ALTER TABLE `" + tableName + "` ADD INDEX `" + indexName + "` (" + columnSql + ")");
        }
    }
}
