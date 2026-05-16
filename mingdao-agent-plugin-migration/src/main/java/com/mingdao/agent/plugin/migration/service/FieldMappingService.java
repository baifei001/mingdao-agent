package com.mingdao.agent.plugin.migration.service;

import com.mingdao.agent.core.field.FieldTypeRegistry;
import com.mingdao.agent.plugin.migration.dto.MigrationPlanDto;
import com.mingdao.agent.plugin.migration.dto.MigrationRequest;
import com.mingdao.agent.plugin.migration.dto.TableMappingDto;
import com.mingdao.agent.plugin.migration.model.FieldMapping;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 字段映射服务 — 自动映射源字段到目标字段
 */
@Slf4j
@Service
public class FieldMappingService {

    @Autowired
    private SchemaAnalyzerService schemaAnalyzer;

    @Autowired
    private FieldTypeRegistry fieldTypeRegistry;

    /**
     * 根据迁移请求生成字段映射
     */
    public List<TableMappingDto> generateMappings(MigrationRequest request) {
        MigrationPlanDto plan = schemaAnalyzer.analyzeSourceApp(request);
        List<TableMappingDto> mappings = new ArrayList<>();

        // 构建选中的工作表ID集合（包括用户选择的和引用的）
        Set<String> selectedWorksheetIds = new HashSet<>();
        if (request.getSelectedWorksheets() != null) {
            selectedWorksheetIds.addAll(request.getSelectedWorksheets());
        }

        for (MigrationPlanDto.TablePlanDto table : plan.getTables()) {
            // 如果指定了选中的工作表，只处理选中的
            if (request.getSelectedWorksheets() != null && !request.getSelectedWorksheets().isEmpty()) {
                if (!request.getSelectedWorksheets().contains(table.getWorksheetId())) {
                    continue;
                }
            }

            TableMappingDto tableMapping = new TableMappingDto();
            tableMapping.setSourceWorksheetId(table.getWorksheetId());
            tableMapping.setSourceWorksheetName(table.getWorksheetName());
            tableMapping.setTargetWorksheetName(table.getWorksheetName());
            tableMapping.setSelected(true);

            List<FieldMapping> fieldMappings = new ArrayList<>();
            boolean hasConflicts = false;

            for (MigrationPlanDto.FieldPlanDto field : table.getFields()) {
                // 跳过系统字段
                if (field.isPrivate() || isSystemField(field.getFieldType())) {
                    continue;
                }

                FieldMapping mapping = new FieldMapping(
                        field.getFieldId(),
                        field.getFieldName(),
                        field.getFieldType()
                );
                mapping.setSkipped(false);

                // 检查字段类型兼容性
                if (!fieldTypeRegistry.isCompatible(field.getFieldType(), field.getFieldType())) {
                    mapping.setSkipped(true);
                    mapping.setNote("字段类型不支持创建");
                    hasConflicts = true;
                }

                // 检查关联字段是否指向未选中的工作表
                if (field.getFieldType() == 29 && field.getNote() != null) {
                    // 关联表字段，需要检查目标工作表是否在选中列表中
                    if (field.getNote().contains("关联") && !selectedWorksheetIds.isEmpty()) {
                        mapping.setNote("关联表字段 - 目标表可能未被选中，关联关系可能丢失");
                    }
                }

                fieldMappings.add(mapping);
            }

            tableMapping.setFieldMappings(fieldMappings);
            tableMapping.setHasConflicts(hasConflicts);
            mappings.add(tableMapping);
        }

        return mappings;
    }

    /**
     * 判断是否为系统字段（API不允许创建的字段类型）
     */
    private boolean isSystemField(int fieldType) {
        // 以下类型在 HAP API 中不允许创建：Formula, Concatenate, AutoNumber, Lookup, Rollup, DateFormula, FunctionFormula
        return fieldType == 31 || fieldType == 32 || fieldType == 33 || fieldType == 30
                || fieldType == 37 || fieldType == 38 || fieldType == 53;
    }
}
