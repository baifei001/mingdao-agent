package com.mingdao.agent.plugin.migration.model;

/**
 * 迁移模式枚举
 */
public enum MigrationMode {
    /** 安全模式：仅新增字段，不修改已有数据 */
    SAFE("安全模式"),
    /** 覆盖模式：删除重建同名表，需二次确认 */
    OVERWRITE("覆盖模式");

    private final String displayName;

    MigrationMode(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
