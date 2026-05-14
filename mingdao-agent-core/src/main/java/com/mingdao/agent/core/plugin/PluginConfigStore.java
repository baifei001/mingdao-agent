package com.mingdao.agent.core.plugin;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * 插件配置存储 — 使用 H2 持久化插件配置和启用状态
 */
@Slf4j
@Component
public class PluginConfigStore {

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public PluginConfigStore(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public boolean isEnabled(String pluginId) {
        Optional<Boolean> result = jdbcTemplate.queryForList(
                "SELECT enabled FROM plugin_config WHERE plugin_id = ?",
                Boolean.class, pluginId
        ).stream().findFirst();
        return result.orElse(true); // 默认启用
    }

    public void setEnabled(String pluginId, boolean enabled) {
        int updated = jdbcTemplate.update(
                "UPDATE plugin_config SET enabled = ?, updated_at = CURRENT_TIMESTAMP WHERE plugin_id = ?",
                enabled, pluginId
        );
        if (updated == 0) {
            jdbcTemplate.update(
                    "INSERT INTO plugin_config (plugin_id, config_data, enabled) VALUES (?, '{}', ?)",
                    pluginId, enabled
            );
        }
    }

    public Optional<String> getConfigData(String pluginId) {
        return jdbcTemplate.queryForList(
                "SELECT config_data FROM plugin_config WHERE plugin_id = ?",
                String.class, pluginId
        ).stream().findFirst();
    }

    public void saveConfigData(String pluginId, String configData) {
        int updated = jdbcTemplate.update(
                "UPDATE plugin_config SET config_data = ?, updated_at = CURRENT_TIMESTAMP WHERE plugin_id = ?",
                configData, pluginId
        );
        if (updated == 0) {
            jdbcTemplate.update(
                    "INSERT INTO plugin_config (plugin_id, config_data, enabled) VALUES (?, ?, true)",
                    pluginId, configData
            );
        }
    }
}
