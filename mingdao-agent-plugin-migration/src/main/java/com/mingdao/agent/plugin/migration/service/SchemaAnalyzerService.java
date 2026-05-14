package com.mingdao.agent.plugin.migration.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.mingdao.agent.core.api.endpoint.AppApi;
import com.mingdao.agent.core.api.endpoint.FieldApi;
import com.mingdao.agent.core.api.endpoint.ViewApi;
import com.mingdao.agent.core.api.endpoint.WorksheetApi;
import com.mingdao.agent.core.field.FieldType;
import com.mingdao.agent.core.field.FieldTypeRegistry;
import com.mingdao.agent.plugin.migration.dto.MigrationPlanDto;
import com.mingdao.agent.plugin.migration.dto.MigrationRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 源应用结构分析服务
 */
@Slf4j
@Service
public class SchemaAnalyzerService {

    @Autowired
    private AppApi appApi;

    @Autowired
    private WorksheetApi worksheetApi;

    @Autowired
    private FieldApi fieldApi;

    @Autowired
    private ViewApi viewApi;

    @Autowired
    private FieldTypeRegistry fieldTypeRegistry;

    /**
     * 分析源应用，返回迁移计划
     */
    public MigrationPlanDto analyzeSourceApp(MigrationRequest request) {
        MigrationPlanDto plan = new MigrationPlanDto();
        plan.setSourceAppId(request.getSourceAppId());

        try {
            // 获取应用详情
            JsonNode appDetail = appApi.getApp(request.getSourceAppId());
            if (appDetail.has("data")) {
                plan.setSourceAppName(appDetail.get("data").path("name").asText("未知应用"));
            }

            // 获取应用下的所有工作表
            JsonNode worksheetsResponse = appApi.listWorksheets(request.getSourceAppId());
            JsonNode worksheets = worksheetsResponse.path("data");

            List<MigrationPlanDto.TablePlanDto> tables = new ArrayList<>();
            int totalFields = 0;

            if (worksheets.isArray()) {
                for (JsonNode worksheet : worksheets) {
                    String worksheetId = worksheet.path("worksheetId").asText();
                    String worksheetName = worksheet.path("name").asText();

                    MigrationPlanDto.TablePlanDto tablePlan = new MigrationPlanDto.TablePlanDto();
                    tablePlan.setWorksheetId(worksheetId);
                    tablePlan.setWorksheetName(worksheetName);
                    tablePlan.setSelected(true);

                    // 获取工作表字段
                    List<MigrationPlanDto.FieldPlanDto> fieldPlans = analyzeWorksheetFields(worksheetId);
                    tablePlan.setFields(fieldPlans);
                    tablePlan.setFieldCount(fieldPlans.size());
                    totalFields += fieldPlans.size();

                    tables.add(tablePlan);
                }
            }

            plan.setTables(tables);
            plan.setTotalFields(totalFields);

        } catch (Exception e) {
            log.error("分析源应用结构失败: {}", request.getSourceAppId(), e);
            throw new RuntimeException("分析源应用结构失败: " + e.getMessage(), e);
        }

        return plan;
    }

    /**
     * 分析单个工作表的字段
     */
    private List<MigrationPlanDto.FieldPlanDto> analyzeWorksheetFields(String worksheetId) {
        List<MigrationPlanDto.FieldPlanDto> fieldPlans = new ArrayList<>();

        try {
            JsonNode fieldsResponse = fieldApi.listFields(worksheetId);
            JsonNode fields = fieldsResponse.path("data");

            if (fields.isArray()) {
                for (JsonNode field : fields) {
                    MigrationPlanDto.FieldPlanDto fieldPlan = new MigrationPlanDto.FieldPlanDto();
                    fieldPlan.setFieldId(field.path("fieldId").asText());
                    fieldPlan.setFieldName(field.path("name").asText());
                    fieldPlan.setFieldType(field.path("type").asInt());
                    fieldPlan.setRequired(field.path("required").asBoolean(false));
                    fieldPlan.setPrivate(field.path("isPrivate").asBoolean(false));
                    fieldPlan.setSelected(true);

                    // 获取类型名称
                    String typeName = fieldTypeRegistry.findById(fieldPlan.getFieldType())
                            .map(FieldType::name)
                            .orElse("未知类型");
                    fieldPlan.setTypeName(typeName);

                    // 标注特殊字段类型
                    fieldPlan.setNote(getSpecialFieldNote(fieldPlan.getFieldType()));

                    fieldPlans.add(fieldPlan);
                }
            }
        } catch (Exception e) {
            log.warn("获取工作表字段失败: {}", worksheetId, e);
        }

        return fieldPlans;
    }

    /**
     * 获取特殊字段类型的提示信息
     */
    private String getSpecialFieldNote(int fieldType) {
        return switch (fieldType) {
            case 17 -> "关联表字段 - 迁移后需重建关联关系";
            case 27 -> "子表字段 - 包含嵌套结构";
            case 19 -> "附件字段 - 仅迁移字段定义，不迁移文件";
            case 20 -> "关联汇总 - 依赖关联表，需先确认关联表已迁移";
            case 21 -> "公式字段 - 公式中的字段引用可能需要调整";
            case 22, 23, 24, 25, 26 -> "系统字段 - 由系统自动生成";
            default -> null;
        };
    }
}
