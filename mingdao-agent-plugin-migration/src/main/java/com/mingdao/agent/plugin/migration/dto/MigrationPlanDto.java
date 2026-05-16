package com.mingdao.agent.plugin.migration.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

/**
 * 迁移计划 DTO — 分析源应用后生成的迁移预览
 */
@Data
public class MigrationPlanDto {
    private String sourceAppId;
    private String sourceAppName;
    private List<TablePlanDto> tables;
    private int totalFields;
    private List<ReferencedWorksheetDto> referencedWorksheets; // 被关联但未选中的工作表

    @Data
    public static class TablePlanDto {
        private String worksheetId;
        private String worksheetName;
        private int fieldCount;
        private boolean selected;
        private List<FieldPlanDto> fields;
    }

    @Data
    public static class FieldPlanDto {
        private String fieldId;
        private String fieldName;
        private int fieldType;
        private String typeName;
        private boolean required;
        private boolean isPrivate;
        private boolean selected;
        private String note; // 特殊字段提示（关联、子表、附件、公式等）
    }

    @Data
    @AllArgsConstructor
    public static class ReferencedWorksheetDto {
        private String worksheetId;
        private String worksheetName;
        private List<String> referencedBy; // 哪些工作表引用了此表
        private String reason; // 引用原因说明
    }
}
