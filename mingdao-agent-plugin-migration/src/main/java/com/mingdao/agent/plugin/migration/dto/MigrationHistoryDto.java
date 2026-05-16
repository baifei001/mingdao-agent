package com.mingdao.agent.plugin.migration.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 迁移历史 DTO
 */
@Data
public class MigrationHistoryDto {
    private Long taskId;
    private String sourceAppName;
    private String targetAppName;
    private String mode;
    private String status;
    private int totalTables;
    private int completedTables;
    private String errorMessage;
    private LocalDateTime createdAt;
    private List<Map<String, Object>> logs;
}
