package com.mingdao.agent.plugin.migration.dto;

import com.mingdao.agent.plugin.migration.model.FieldMapping;
import lombok.Data;

import java.util.List;

/**
 * 表级字段映射 DTO
 */
@Data
public class TableMappingDto {
    private String sourceWorksheetId;
    private String sourceWorksheetName;
    private String targetWorksheetName;
    private boolean selected;
    private List<FieldMapping> fieldMappings;
    private boolean hasConflicts;
}
