package com.mingdao.agent.plugin.migration.dto;

import lombok.Data;

import java.util.List;

/**
 * 迁移请求 DTO
 */
@Data
public class MigrationRequest {
    private String sourceAppId;
    private String sourceCredentialId;
    private String targetAppId;
    private String targetCredentialId;
    private String targetAppName;
    private boolean createNewApp;
    private List<String> selectedWorksheets; // 选中的工作表ID列表
}
