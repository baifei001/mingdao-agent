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
import java.util.List;
import java.util.Map;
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

        for (MigrationPlanDto.TablePlanDto table : plan.getTables()) {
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
                    hasConflicts = true;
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
     * 判断是否为系统字段
     */
    private boolean isSystemField(int fieldType) {
        return fieldType >= 22 && fieldType <= 26;
    }
}
