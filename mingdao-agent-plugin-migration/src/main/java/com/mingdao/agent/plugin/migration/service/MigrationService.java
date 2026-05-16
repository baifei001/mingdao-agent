package com.mingdao.agent.plugin.migration.service;

import com.mingdao.agent.core.credential.CredentialManager;
import com.mingdao.agent.plugin.migration.dto.*;
import com.mingdao.agent.plugin.migration.model.MigrationTask;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 迁移历史服务
 */
@Slf4j
@Service
public class MigrationService {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private CredentialManager credentialManager;

    private static final RowMapper<MigrationHistoryDto> HISTORY_ROW_MAPPER = (rs, rowNum) -> {
        MigrationHistoryDto dto = new MigrationHistoryDto();
        dto.setTaskId(rs.getLong("id"));
        dto.setSourceAppName(rs.getString("source_app_name"));
        dto.setTargetAppName(rs.getString("target_app_name"));
        dto.setMode(rs.getString("mode"));
        dto.setStatus(rs.getString("status"));
        dto.setTotalTables(rs.getInt("total_tables"));
        dto.setCompletedTables(rs.getInt("completed_tables"));
        dto.setErrorMessage(rs.getString("error_message"));
        dto.setCreatedAt(rs.getTimestamp("created_at") != null
                ? rs.getTimestamp("created_at").toLocalDateTime() : null);
        return dto;
    };

    public List<MigrationHistoryDto> getHistory() {
        return jdbcTemplate.query(
                "SELECT * FROM migration_task ORDER BY created_at DESC",
                HISTORY_ROW_MAPPER
        );
    }

    public MigrationHistoryDto getHistoryDetail(Long taskId) {
        MigrationHistoryDto dto = jdbcTemplate.queryForObject(
                "SELECT * FROM migration_task WHERE id = ?",
                HISTORY_ROW_MAPPER, taskId
        );
        if (dto != null) {
            dto.setLogs(getMigrationLogs(taskId));
        }
        return dto;
    }

    public List<Map<String, Object>> getMigrationLogs(Long taskId) {
        return jdbcTemplate.queryForList(
                "SELECT * FROM migration_log WHERE task_id = ? ORDER BY created_at ASC",
                taskId
        );
    }
}
