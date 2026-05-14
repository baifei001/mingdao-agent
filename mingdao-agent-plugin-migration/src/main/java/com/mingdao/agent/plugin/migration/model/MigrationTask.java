package com.mingdao.agent.plugin.migration.model;

import java.time.LocalDateTime;

/**
 * 迁移任务实体
 */
public class MigrationTask {

    private Long id;
    private String sourceAppId;
    private String sourceAppName;
    private String targetAppId;
    private String targetAppName;
    private MigrationMode mode;
    private MigrationStatus status;
    private int progress;
    private int totalTables;
    private int completedTables;
    private String errorMessage;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public enum MigrationStatus {
        INIT, ANALYZING, MAPPING, EXECUTING, COMPLETED, FAILED, ROLLED_BACK, CANCELLED
    }

    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getSourceAppId() { return sourceAppId; }
    public void setSourceAppId(String sourceAppId) { this.sourceAppId = sourceAppId; }
    public String getSourceAppName() { return sourceAppName; }
    public void setSourceAppName(String sourceAppName) { this.sourceAppName = sourceAppName; }
    public String getTargetAppId() { return targetAppId; }
    public void setTargetAppId(String targetAppId) { this.targetAppId = targetAppId; }
    public String getTargetAppName() { return targetAppName; }
    public void setTargetAppName(String targetAppName) { this.targetAppName = targetAppName; }
    public MigrationMode getMode() { return mode; }
    public void setMode(MigrationMode mode) { this.mode = mode; }
    public MigrationStatus getStatus() { return status; }
    public void setStatus(MigrationStatus status) { this.status = status; }
    public int getProgress() { return progress; }
    public void setProgress(int progress) { this.progress = progress; }
    public int getTotalTables() { return totalTables; }
    public void setTotalTables(int totalTables) { this.totalTables = totalTables; }
    public int getCompletedTables() { return completedTables; }
    public void setCompletedTables(int completedTables) { this.completedTables = completedTables; }
    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
