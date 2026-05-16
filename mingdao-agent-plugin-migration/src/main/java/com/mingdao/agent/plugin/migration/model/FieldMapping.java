package com.mingdao.agent.plugin.migration.model;

/**
 * 字段映射关系
 */
public class FieldMapping {

    private String sourceFieldId;
    private String sourceFieldName;
    private int sourceFieldType;
    private String targetFieldName;
    private int targetFieldType;
    private boolean skipped;
    private String targetFieldId; // 迁移后生成的目标字段ID
    private String note; // 字段映射备注（跳过原因等）

    public FieldMapping() {}

    public FieldMapping(String sourceFieldId, String sourceFieldName, int sourceFieldType) {
        this.sourceFieldId = sourceFieldId;
        this.sourceFieldName = sourceFieldName;
        this.sourceFieldType = sourceFieldType;
        this.targetFieldName = sourceFieldName; // 默认同名
        this.targetFieldType = sourceFieldType; // 默认同类型
    }

    public String getSourceFieldId() { return sourceFieldId; }
    public void setSourceFieldId(String sourceFieldId) { this.sourceFieldId = sourceFieldId; }
    public String getSourceFieldName() { return sourceFieldName; }
    public void setSourceFieldName(String sourceFieldName) { this.sourceFieldName = sourceFieldName; }
    public int getSourceFieldType() { return sourceFieldType; }
    public void setSourceFieldType(int sourceFieldType) { this.sourceFieldType = sourceFieldType; }
    public String getTargetFieldName() { return targetFieldName; }
    public void setTargetFieldName(String targetFieldName) { this.targetFieldName = targetFieldName; }
    public int getTargetFieldType() { return targetFieldType; }
    public void setTargetFieldType(int targetFieldType) { this.targetFieldType = targetFieldType; }
    public boolean isSkipped() { return skipped; }
    public void setSkipped(boolean skipped) { this.skipped = skipped; }
    public String getTargetFieldId() { return targetFieldId; }
    public void setTargetFieldId(String targetFieldId) { this.targetFieldId = targetFieldId; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
}
