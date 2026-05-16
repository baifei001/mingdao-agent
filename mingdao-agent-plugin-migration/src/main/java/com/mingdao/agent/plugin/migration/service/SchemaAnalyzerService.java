package com.mingdao.agent.plugin.migration.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.mingdao.agent.core.api.MingdaoApiClientFactory;
import com.mingdao.agent.core.api.MingdaoApiCall;
import com.mingdao.agent.core.credential.CredentialManager;
import com.mingdao.agent.plugin.migration.dto.MigrationPlanDto;
import com.mingdao.agent.plugin.migration.dto.MigrationRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 源应用结构分析服务
 */
@Slf4j
@Service
public class SchemaAnalyzerService {

    @Autowired
    private MingdaoApiClientFactory apiClientFactory;

    @Autowired
    private CredentialManager credentialManager;

    /**
     * 分析源应用，返回迁移计划
     */
    public MigrationPlanDto analyzeSourceApp(MigrationRequest request) {
        MigrationPlanDto plan = new MigrationPlanDto();
        plan.setSourceAppId(request.getSourceAppId());

        try {
            // 根据凭证创建API客户端
            Map<String, String> props = credentialManager.resolveCredential(request.getSourceCredentialId());
            MingdaoApiCall apiCall = new MingdaoApiCall(
                    apiClientFactory.getOrCreateClient(
                            request.getSourceCredentialId(),
                            props.get("base_url"),
                            props.get("app_key"),
                            props.get("app_secret")));

            // 获取应用详情
            JsonNode appDetail = apiCall.getApp(request.getSourceAppId());
            if (appDetail.has("data")) {
                plan.setSourceAppName(appDetail.get("data").path("name").asText("未知应用"));
            }

            // 获取应用下的所有工作表
            JsonNode worksheetsResponse = apiCall.listWorksheets(request.getSourceCredentialId());
            JsonNode worksheets = worksheetsResponse.path("data");

            List<MigrationPlanDto.TablePlanDto> tables = new ArrayList<>();
            int totalFields = 0;
            Map<String, String> worksheetIdToName = new HashMap<>();
            Set<String> selectedWorksheetIds = new HashSet<>();
            // 缓存每个工作表的原始字段节点，避免重复API调用
            Map<String, List<JsonNode>> worksheetFieldsCache = new HashMap<>();
            Map<String, List<MigrationPlanDto.ReferencedWorksheetDto>> referencedWorksheetsMap = new HashMap<>();

            if (worksheets.isArray()) {
                for (JsonNode worksheet : worksheets) {
                    String worksheetId = worksheet.path("id").asText();
                    String worksheetName = worksheet.path("name").asText();
                    worksheetIdToName.put(worksheetId, worksheetName);

                    MigrationPlanDto.TablePlanDto tablePlan = new MigrationPlanDto.TablePlanDto();
                    tablePlan.setWorksheetId(worksheetId);
                    tablePlan.setWorksheetName(worksheetName);
                    tablePlan.setSelected(true);

                    // 获取工作表字段，同时缓存原始字段数据
                    List<MigrationPlanDto.FieldPlanDto> fieldPlans = analyzeWorksheetFields(apiCall, worksheetId, worksheetFieldsCache);
                    tablePlan.setFields(fieldPlans);
                    tablePlan.setFieldCount(fieldPlans.size());
                    totalFields += fieldPlans.size();

                    tables.add(tablePlan);
                }
            }

            // 确定选中的工作表ID集合
            if (request.getSelectedWorksheets() != null && !request.getSelectedWorksheets().isEmpty()) {
                selectedWorksheetIds.addAll(request.getSelectedWorksheets());
            } else {
                selectedWorksheetIds.addAll(worksheetIdToName.keySet());
            }

            // 扫描选中工作表的关联字段，检测跨表引用（包括传递性引用）
            Set<String> processedSheetIds = new HashSet<>();
            Queue<String> sheetsToScan = new LinkedList<>(selectedWorksheetIds);

            while (!sheetsToScan.isEmpty()) {
                String sheetId = sheetsToScan.poll();
                if (!processedSheetIds.add(sheetId)) {
                    continue; // 已处理过，跳过
                }

                MigrationPlanDto.TablePlanDto table = null;
                for (MigrationPlanDto.TablePlanDto t : tables) {
                    if (t.getWorksheetId().equals(sheetId)) {
                        table = t;
                        break;
                    }
                }
                if (table == null) {
                    continue;
                }

                List<JsonNode> rawFields = worksheetFieldsCache.get(table.getWorksheetId());
                if (rawFields == null) {
                    continue;
                }
                for (MigrationPlanDto.FieldPlanDto field : table.getFields()) {
                    if (field.getFieldType() == 29) {
                        for (JsonNode fieldNode : rawFields) {
                            if (field.getFieldId().equals(fieldNode.path("id").asText())) {
                                String targetSheetId = fieldNode.path("dataSource").asText("");

                                log.info("关联字段 {} 目标工作表ID: {}", field.getFieldName(), targetSheetId);

                                if (!targetSheetId.isEmpty() && !selectedWorksheetIds.contains(targetSheetId)
                                        && !processedSheetIds.contains(targetSheetId)) {
                                    String targetSheetName = worksheetIdToName.getOrDefault(targetSheetId, "未知工作表");
                                    List<String> referencedByList = new ArrayList<>();
                                    referencedByList.add(table.getWorksheetName());
                                    referencedWorksheetsMap.computeIfAbsent(targetSheetId, k -> new ArrayList<>())
                                            .add(new MigrationPlanDto.ReferencedWorksheetDto(
                                                    targetSheetId,
                                                    targetSheetName,
                                                    referencedByList,
                                                    "被「" + table.getWorksheetName() + "」的「" + field.getFieldName() + "」字段关联"
                                            ));
                                    // 加入扫描队列，继续检测该工作表的关联
                                    sheetsToScan.add(targetSheetId);
                                }
                                break;
                            }
                        }
                    }
                }
            }

            plan.setTables(tables);
            plan.setTotalFields(totalFields);
            // 展平所有引用工作表列表
            List<MigrationPlanDto.ReferencedWorksheetDto> allReferenced = new ArrayList<>();
            for (List<MigrationPlanDto.ReferencedWorksheetDto> refs : referencedWorksheetsMap.values()) {
                allReferenced.addAll(refs);
            }
            plan.setReferencedWorksheets(allReferenced);

        } catch (Exception e) {
            log.error("分析源应用结构失败: {}", request.getSourceAppId(), e);
            throw new RuntimeException("分析源应用结构失败: " + e.getMessage(), e);
        }

        return plan;
    }

    /**
     * 分析单个工作表的字段
     */
    private List<MigrationPlanDto.FieldPlanDto> analyzeWorksheetFields(MingdaoApiCall apiCall, String worksheetId,
                                                                       Map<String, List<JsonNode>> fieldsCache) {
        List<MigrationPlanDto.FieldPlanDto> fieldPlans = new ArrayList<>();

        try {
            JsonNode worksheetDetail = apiCall.getWorksheet(worksheetId);
            JsonNode fields = worksheetDetail.path("data").path("fields");

            List<JsonNode> rawFields = new ArrayList<>();
            if (fields.isArray()) {
                for (JsonNode field : fields) {
                    rawFields.add(field);
                    String typeName = field.path("type").asText("");
                    int fieldType = convertTypeNameToCode(typeName);

                    MigrationPlanDto.FieldPlanDto fieldPlan = new MigrationPlanDto.FieldPlanDto();
                    fieldPlan.setFieldId(field.path("id").asText());
                    fieldPlan.setFieldName(field.path("name").asText());
                    fieldPlan.setFieldType(fieldType);
                    fieldPlan.setTypeName(typeName);

                    fieldPlan.setRequired(field.path("required").asBoolean(false));
                    String alias = field.path("alias").asText("");
                    boolean isSystemField = alias.startsWith("_") || isSystemFieldId(field.path("id").asText());
                    fieldPlan.setPrivate(isSystemField);
                    fieldPlan.setSelected(!isSystemField);

                    fieldPlan.setNote(getSpecialFieldNote(fieldType));

                    fieldPlans.add(fieldPlan);
                }
            }
            // 缓存原始字段数据
            fieldsCache.put(worksheetId, rawFields);
        } catch (Exception e) {
            log.warn("获取工作表字段失败: {}", worksheetId, e);
        }

        return fieldPlans;
    }

    /**
     * 判断是否为系统字段ID
     */
    private boolean isSystemFieldId(String fieldId) {
        return "rowid".equals(fieldId) || "ownerid".equals(fieldId) || "caid".equals(fieldId)
                || "ctime".equals(fieldId) || "utime".equals(fieldId) || "uaid".equals(fieldId)
                || "wfname".equals(fieldId) || "wfcuaids".equals(fieldId) || "wfcaid".equals(fieldId)
                || "wfctime".equals(fieldId) || "wfrtime".equals(fieldId) || "wfcotime".equals(fieldId)
                || "wfdtime".equals(fieldId) || "wfftime".equals(fieldId) || "wfstatus".equals(fieldId);
    }

    /**
     * 将字段类型名称转换为 HAP API 类型代码
     */
    private int convertTypeNameToCode(String typeName) {
        return switch (typeName) {
            case "Text" -> 2;
            case "PhoneNumber" -> 3;
            case "LandlinePhone" -> 4;
            case "Email" -> 5;
            case "Number" -> 6;
            case "Certificate" -> 7;
            case "Currency" -> 8;
            case "SingleSelect" -> 9;
            case "MultipleSelect" -> 10;
            case "Dropdown" -> 11;
            case "Attachment" -> 14;
            case "Date" -> 15;
            case "DateTime" -> 16;
            case "Region" -> 19;
            case "DynamicLink" -> 21;
            case "Divider" -> 22;
            case "AmountInWords" -> 25;
            case "Collaborator" -> 26;
            case "Department" -> 27;
            case "Rating" -> 28;
            case "Relation" -> 29;
            case "Lookup" -> 30;
            case "Formula" -> 31;
            case "Concatenate" -> 32;
            case "AutoNumber" -> 33;
            case "SubTable" -> 34;
            case "CascadingSelect" -> 35;
            case "Checkbox" -> 36;
            case "Rollup" -> 37;
            case "DateFormula" -> 38;
            case "CodeScan" -> 39;
            case "Location" -> 40;
            case "RichText" -> 41;
            case "Signature" -> 42;
            case "OCR" -> 43;
            case "Role" -> 44;
            case "Embed" -> 45;
            case "Time" -> 46;
            case "Barcode" -> 47;
            case "OrgRole" -> 48;
            case "Button" -> 49;
            case "APIQuery" -> 50;
            case "QueryRecord" -> 51;
            case "Section" -> 52;
            case "FunctionFormula" -> 53;
            case "CustomField" -> 54;
            default -> 0;
        };
    }

    /**
     * 获取特殊字段类型的提示信息
     */
    private String getSpecialFieldNote(int fieldType) {
        return switch (fieldType) {
            case 29 -> "关联表字段 - 迁移后需重建关联关系";
            case 34 -> "子表字段 - 包含嵌套结构";
            case 14 -> "附件字段 - 仅迁移字段定义，不迁移文件";
            case 30 -> "他表字段 - 依赖关联表，需先确认关联表已迁移";
            case 31, 38, 53 -> "公式字段 - 公式中的字段引用可能需要调整";
            case 32, 33 -> "系统字段 - 由系统自动生成";
            default -> null;
        };
    }
}
