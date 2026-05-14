package com.mingdao.agent.plugin.migration.dto;

import com.mingdao.agent.plugin.migration.model.MigrationTask;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 迁移状态 DTO
 */
@Data
public class MigrationStatusDto {
    private Long taskId;
    private String status;
    private int progress;
    private int totalTables;
    private int completedTables;
    private String errorMessage;
    private LocalDateTime createdAt;

    public static MigrationStatusDto fromTask(MigrationTask task) {
        MigrationStatusDto dto = new MigrationStatusDto();
        dto.setTaskId(task.getId());
        dto.setStatus(task.getStatus().name());
        dto.setProgress(task.getProgress());
        dto.setTotalTables(task.getTotalTables());
        dto.setCompletedTables(task.getCompletedTables());
        dto.setErrorMessage(task.getErrorMessage());
        dto.setCreatedAt(task.getCreatedAt());
        return dto;
    }
}
