package com.mingdao.agent.plugin.migration.dto;

import com.mingdao.agent.plugin.migration.model.MigrationMode;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 迁移执行请求 DTO
 */
@Data
public class MigrationExecuteRequest {
    private String sourceAppId;
    private String sourceCredentialId;
    private String targetAppId;
    private String targetCredentialId;
    private MigrationMode mode;
    private List<TableMappingDto> tableMappings;
    private boolean migrateViews;
}
