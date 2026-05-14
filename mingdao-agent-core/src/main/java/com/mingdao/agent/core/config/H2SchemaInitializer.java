package com.mingdao.agent.core.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;

/**
 * H2 数据库初始化 — 创建凭证、插件配置等表结构
 */
@Slf4j
@Component
public class H2SchemaInitializer {

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public H2SchemaInitializer(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @PostConstruct
    public void initSchema() {
        log.info("初始化 H2 数据库表结构...");

        jdbcTemplate.execute("""
            CREATE TABLE IF NOT EXISTS credential (
                id VARCHAR(36) PRIMARY KEY,
                name VARCHAR(128) NOT NULL,
                type VARCHAR(32) NOT NULL,
                properties TEXT NOT NULL,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            )
        """);

        jdbcTemplate.execute("""
            CREATE TABLE IF NOT EXISTS plugin_config (
                plugin_id VARCHAR(64) PRIMARY KEY,
                config_data TEXT NOT NULL,
                enabled BOOLEAN DEFAULT TRUE,
                updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            )
        """);

        jdbcTemplate.execute("""
            CREATE TABLE IF NOT EXISTS migration_task (
                id BIGINT AUTO_INCREMENT PRIMARY KEY,
                source_app_id VARCHAR(64) NOT NULL,
                source_app_name VARCHAR(128),
                target_app_id VARCHAR(64),
                target_app_name VARCHAR(128),
                mode VARCHAR(16) NOT NULL,
                status VARCHAR(16) NOT NULL,
                progress INT DEFAULT 0,
                total_tables INT DEFAULT 0,
                completed_tables INT DEFAULT 0,
                error_message TEXT,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            )
        """);

        jdbcTemplate.execute("""
            CREATE TABLE IF NOT EXISTS migration_log (
                id BIGINT AUTO_INCREMENT PRIMARY KEY,
                task_id BIGINT NOT NULL,
                table_name VARCHAR(128),
                level VARCHAR(8) NOT NULL,
                message TEXT NOT NULL,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (task_id) REFERENCES migration_task(id)
            )
        """);

        log.info("H2 数据库表结构初始化完成");
    }
}
