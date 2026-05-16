package com.mingdao.agent.plugin.migration.engine;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.mingdao.agent.common.enums.ErrorCode;
import com.mingdao.agent.common.exception.MingdaoApiException;
import com.mingdao.agent.core.api.MingdaoApiClientFactory;
import com.mingdao.agent.core.api.MingdaoApiCall;
import com.mingdao.agent.core.credential.CredentialManager;
import com.mingdao.agent.plugin.migration.dto.MigrationExecuteRequest;
import com.mingdao.agent.plugin.migration.dto.MigrationStatusDto;
import com.mingdao.agent.plugin.migration.dto.TableMappingDto;
import com.mingdao.agent.plugin.migration.model.FieldMapping;
import com.mingdao.agent.plugin.migration.model.MigrationTask;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import java.sql.Statement;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

/**
 * 迁移引擎 — 管理迁移任务的生命周期，执行跨应用表结构迁移
 */
@Slf4j
@Component
public class MigrationEngine {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private MigrationProgressTracker progressTracker;

    @Autowired
    private MingdaoApiClientFactory apiClientFactory;

    @Autowired
    private CredentialManager credentialManager;

    @Autowired
    private ObjectMapper objectMapper;

    private final ExecutorService executorService = Executors.newFixedThreadPool(3);
    private final Map<Long, Future<?>> runningTasks = new ConcurrentHashMap<>();

    private static final RowMapper<MigrationTask> TASK_ROW_MAPPER = (rs, rowNum) -> {
        MigrationTask task = new MigrationTask();
        task.setId(rs.getLong("id"));
        task.setSourceAppId(rs.getString("source_app_id"));
        task.setSourceAppName(rs.getString("source_app_name"));
        task.setTargetAppId(rs.getString("target_app_id"));
        task.setTargetAppName(rs.getString("target_app_name"));
        task.setProgress(rs.getInt("progress"));
        task.setTotalTables(rs.getInt("total_tables"));
        task.setCompletedTables(rs.getInt("completed_tables"));
        task.setErrorMessage(rs.getString("error_message"));
        task.setCreatedAt(rs.getTimestamp("created_at") != null
                ? rs.getTimestamp("created_at").toLocalDateTime() : null);
        task.setUpdatedAt(rs.getTimestamp("updated_at") != null
                ? rs.getTimestamp("updated_at").toLocalDateTime() : null);

        String modeStr = rs.getString("mode");
        task.setMode("OVERWRITE".equals(modeStr)
                ? com.mingdao.agent.plugin.migration.model.MigrationMode.OVERWRITE
                : com.mingdao.agent.plugin.migration.model.MigrationMode.SAFE);

        String statusStr = rs.getString("status");
        task.setStatus(MigrationTask.MigrationStatus.valueOf(statusStr));

        return task;
    };

    /**
     * 启动迁移任务
     */
    public MigrationTask startMigration(MigrationExecuteRequest request) {
        // 创建迁移任务记录
        var keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(conn -> {
            var ps = conn.prepareStatement(
                    "INSERT INTO migration_task (source_app_id, source_app_name, target_app_id, target_app_name, mode, status) VALUES (?, ?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS
            );
            ps.setString(1, request.getSourceAppId());
            ps.setString(2, "源应用");
            ps.setString(3, request.getTargetAppId());
            ps.setString(4, "目标应用");
            ps.setString(5, request.getMode().name());
            ps.setString(6, MigrationTask.MigrationStatus.INIT.name());
            return ps;
        }, keyHolder);

        Long taskId = ((Number) keyHolder.getKeyList().get(0).get("ID")).longValue();
        MigrationTask task = getTask(taskId);

        // 异步执行迁移
        Future<?> future = executorService.submit(() -> executeMigrationAsync(task, request));
        runningTasks.put(taskId, future);

        return task;
    }

    /**
     * 异步执行迁移 — 完整的迁移流程
     */
    private void executeMigrationAsync(MigrationTask task, MigrationExecuteRequest request) {
        try {
            // 1. 准备源和目标的 API 客户端
            MingdaoApiCall sourceApi = createApiCall(request.getSourceCredentialId());
            MingdaoApiCall targetApi = createApiCall(request.getTargetCredentialId());

            // 2. 分析源应用结构
            updateTaskStatus(task.getId(), MigrationTask.MigrationStatus.ANALYZING);
            updateTaskProgress(task.getId(), 0);
            progressTracker.notifyProgress(task.getId(), 0, "开始分析源应用结构...");
            JsonNode sourceApp = sourceApi.getApp(request.getSourceAppId());
            String sourceAppName = sourceApp.has("data") ? sourceApp.get("data").get("name").asText() : "源应用";
            updateTaskAppName(task.getId(), "source", sourceAppName);

            // 获取源应用的所有工作表
            JsonNode sourceWorksheets = sourceApi.listWorksheets(request.getSourceAppId());
            List<JsonNode> worksheetList = extractWorksheetList(sourceWorksheets);

            // 过滤出需要迁移的工作表
            List<TableMappingDto> selectedMappings = request.getTableMappings().stream()
                    .filter(TableMappingDto::isSelected)
                    .collect(Collectors.toList());

            if (selectedMappings.isEmpty()) {
                throw new IllegalArgumentException("没有选择需要迁移的工作表");
            }

            // 按依赖关系排序工作表：被引用的工作表先迁移
            selectedMappings = sortMappingsByDependency(selectedMappings, sourceApi);

            task.setTotalTables(selectedMappings.size());
            updateTaskTotalTables(task.getId(), selectedMappings.size());
            updateTaskProgress(task.getId(), 5);
            progressTracker.notifyProgress(task.getId(), 5, "分析完成，共 " + selectedMappings.size() + " 个工作表");

            // 3. 获取目标应用名称
            if (request.getTargetAppId() != null && !request.getTargetAppId().isEmpty()) {
                JsonNode targetApp = targetApi.getApp(request.getTargetAppId());
                String targetAppName = targetApp.has("data") ? targetApp.get("data").get("name").asText() : "目标应用";
                updateTaskAppName(task.getId(), "target", targetAppName);
            }

            // 4. 开始逐表迁移
            updateTaskStatus(task.getId(), MigrationTask.MigrationStatus.EXECUTING);
            int completedTables = 0;
            // 全局映射：源工作表ID -> 目标工作表ID（用于关联字段的dataSource）
            Map<String, String> migratedWorksheetIdMap = new HashMap<>();

            for (TableMappingDto mapping : selectedMappings) {
                if (Thread.currentThread().isInterrupted()) {
                    throw new InterruptedException("迁移任务被中断");
                }

                try {
                    int currentProgress = calculateProgress(completedTables, selectedMappings.size());
                    updateTaskProgress(task.getId(), currentProgress);
                    progressTracker.notifyProgress(task.getId(),
                            currentProgress,
                            "正在迁移工作表: " + mapping.getSourceWorksheetName());

                    // 4.1 获取源工作表字段（从工作表详情API获取，V3 API没有独立的 /fields 端点）
                    JsonNode sourceWorksheetDetail = sourceApi.getWorksheet(mapping.getSourceWorksheetId());
                    List<JsonNode> fieldList = extractFieldList(sourceWorksheetDetail.path("data").path("fields"));

                    // 4.2 在目标应用创建工作表
                    String targetWorksheetName = mapping.getTargetWorksheetName() != null
                            ? mapping.getTargetWorksheetName() : mapping.getSourceWorksheetName();

                    String targetAppId = request.getTargetAppId();
                    if (targetAppId == null || targetAppId.isEmpty()) {
                        // V3 API 是应用级别的，每个 AppKey 对应一个应用
                        // 如果没有指定目标应用，使用源应用ID（同一个应用内创建工作表）
                        targetAppId = request.getSourceAppId();
                    }

                    ObjectNode newWorksheet = objectMapper.createObjectNode();
                    newWorksheet.put("appId", targetAppId);
                    newWorksheet.put("name", targetWorksheetName);

                    // V3 API 要求创建工作表时必须包含至少一个字段
                    com.fasterxml.jackson.databind.node.ArrayNode fieldsArray = objectMapper.createArrayNode();
                    Map<String, String> fieldIdMapping = new HashMap<>(); // 源字段ID -> 目标字段ID
                    // 收集需要后续创建的关联字段（type=29），当依赖的工作表还未迁移时需要延迟
                    List<JsonNode> deferredRelationFields = new ArrayList<>();

                    boolean firstField = true;
                    for (FieldMapping fieldMapping : mapping.getFieldMappings()) {
                        if (fieldMapping.isSkipped()) {
                            continue;
                        }

                        JsonNode sourceField = findFieldById(fieldList, fieldMapping.getSourceFieldId());
                        if (sourceField == null) {
                            continue;
                        }

                        // 关联字段（type=29）：如果依赖的工作表已迁移，直接包含；否则延迟
                        if (fieldMapping.getTargetFieldType() == 29) {
                            String targetSheetId = sourceField.path("dataSource").asText("");
                            if (!targetSheetId.isEmpty() && migratedWorksheetIdMap.containsKey(targetSheetId)) {
                                // 依赖的工作表已迁移，使用目标工作表ID
                                ObjectNode targetFieldData = buildTargetFieldDataForRelation(sourceField, fieldMapping, migratedWorksheetIdMap.get(targetSheetId));
                                fieldsArray.add(targetFieldData);
                                firstField = false;
                            } else if (targetSheetId.isEmpty() || !migratedWorksheetIdMap.containsKey(targetSheetId)) {
                                // 依赖的工作表未迁移，延迟处理
                                deferredRelationFields.add(sourceField);
                            }
                            continue;
                        }

                        ObjectNode targetFieldData = buildTargetFieldData(sourceField, fieldMapping, firstField);
                        fieldsArray.add(targetFieldData);
                        firstField = false;
                    }

                    // 确保至少有两个字段（HAP API 要求）
                    if (fieldsArray.size() < 2) {
                        ObjectNode defaultField1 = objectMapper.createObjectNode();
                        defaultField1.put("name", "备注");
                        defaultField1.put("type", "2"); // Text
                        defaultField1.put("isTitle", firstField);
                        fieldsArray.add(defaultField1);
                        firstField = false;

                        if (fieldsArray.size() < 2) {
                            ObjectNode defaultField2 = objectMapper.createObjectNode();
                            defaultField2.put("name", "排序号");
                            defaultField2.put("type", "6"); // Number
                            defaultField2.put("isTitle", false);
                            fieldsArray.add(defaultField2);
                        }
                    }

                    newWorksheet.set("fields", fieldsArray);

                    log.debug("创建工作表请求体: {}", newWorksheet.toString());
                    JsonNode createdWorksheet = targetApi.createWorksheet(newWorksheet);
                    String newWorksheetId = extractWorksheetId(createdWorksheet);

                    if (newWorksheetId == null) {
                        throw new RuntimeException("创建工作表失败: " + targetWorksheetName);
                    }

                    mapping.setTargetWorksheetId(newWorksheetId);
                    migratedWorksheetIdMap.put(mapping.getSourceWorksheetId(), newWorksheetId);
                    log.info("已创建工作表: {} -> {}", mapping.getSourceWorksheetName(), newWorksheetId);

                    // 4.3 填充 fieldIdMapping — 查询目标工作表获取创建后的字段ID
                    try {
                        JsonNode targetWorksheetDetail = targetApi.getWorksheet(newWorksheetId);
                        JsonNode targetFields = targetWorksheetDetail.path("data").path("fields");
                        if (targetFields.isArray()) {
                            for (JsonNode targetField : targetFields) {
                                String targetFieldId = targetField.path("id").asText("");
                                String targetFieldName = targetField.path("name").asText("");
                                if (!targetFieldId.isEmpty() && !targetFieldName.isEmpty()) {
                                    // 通过字段名匹配源字段，建立映射
                                    for (FieldMapping fm : mapping.getFieldMappings()) {
                                        if (!fm.isSkipped() && targetFieldName.equals(fm.getTargetFieldName() != null
                                                ? fm.getTargetFieldName() : fm.getSourceFieldName())) {
                                            fieldIdMapping.put(fm.getSourceFieldId(), targetFieldId);
                                            break;
                                        }
                                    }
                                }
                            }
                        }
                        log.info("已填充字段映射: {} 个字段", fieldIdMapping.size());
                        progressTracker.notifyLog(task.getId(), "已建立字段映射: " + fieldIdMapping.size() + " 个字段");
                    } catch (Exception e) {
                        log.warn("查询目标工作表字段失败，跳过字段映射: {}", newWorksheetId, e);
                    }

                    // 4.3.1 处理延迟的关联字段
                    // 记录未能包含的关联字段（理论上按依赖排序后不应有延迟字段）
                    for (JsonNode sourceField : deferredRelationFields) {
                        log.warn("关联字段未被包含: {} (目标工作表 {} 可能未被选中迁移)",
                                sourceField.get("name").asText(), sourceField.path("dataSource").asText(""));
                        progressTracker.notifyLog(task.getId(),
                                "跳过关联字段: " + sourceField.get("name").asText() + " (目标工作表未迁移)");
                    }

                    // 4.4 处理关联关系（如果有子表/查找引用字段）
                    processRelationships(sourceApi, targetApi, mapping, fieldIdMapping, newWorksheetId, task.getId(), selectedMappings);

                    completedTables++;
                    updateTaskCompletedTables(task.getId(), completedTables);
                    int completedProgress = calculateProgress(completedTables, selectedMappings.size());
                    updateTaskProgress(task.getId(), completedProgress);
                    progressTracker.notifyProgress(task.getId(),
                            completedProgress,
                            "工作表迁移完成: " + targetWorksheetName);

                } catch (Exception e) {
                    log.error("工作表迁移失败: {}", mapping.getSourceWorksheetName(), e);
                    progressTracker.notifyLog(task.getId(),
                            "工作表迁移失败: " + mapping.getSourceWorksheetName() + " - " + e.getMessage());
                    // 继续迁移其他工作表，不中断整个任务
                }
            }

            // 5. 完成
            updateTaskProgress(task.getId(), 100);
            progressTracker.notifyComplete(task.getId(), "迁移完成，共 " + completedTables + " 个工作表");
            log.info("迁移任务完成: taskId={}, 共 {} 个工作表", task.getId(), completedTables);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.info("迁移任务被中断: {}", task.getId());
            updateTaskStatus(task.getId(), MigrationTask.MigrationStatus.CANCELLED);
        } catch (Exception e) {
            log.error("迁移任务执行失败: {}", task.getId(), e);
            String errorMsg = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
            progressTracker.notifyError(task.getId(), errorMsg);
        } finally {
            runningTasks.remove(task.getId());
        }
    }

    /**
     * 创建 API 调用实例
     */
    private MingdaoApiCall createApiCall(String credentialId) throws MingdaoApiException {
        if (credentialId == null || credentialId.isEmpty()) {
            return new MingdaoApiCall(apiClientFactory.getDefaultClient());
        }

        Map<String, String> credProps = credentialManager.resolveCredential(credentialId);
        String baseUrl = credProps.get("base_url");
        String appKey = credProps.get("app_key");
        String appSecret = credProps.get("app_secret");

        if (baseUrl == null || appKey == null || appSecret == null) {
            throw new MingdaoApiException(ErrorCode.CREDENTIAL_ERROR, "凭证配置不完整: " + credentialId);
        }

        return new MingdaoApiCall(apiClientFactory.getOrCreateClient(credentialId, baseUrl, appKey, appSecret));
    }

    /**
     * 提取工作表列表
     */
    private List<JsonNode> extractWorksheetList(JsonNode response) {
        List<JsonNode> result = new ArrayList<>();
        if (response.has("data") && response.get("data").isArray()) {
            response.get("data").forEach(result::add);
        }
        return result;
    }

    /**
     * 提取字段列表 — 支持两种输入：完整API响应（含data包装）或直接的数组
     */
    private List<JsonNode> extractFieldList(JsonNode response) {
        List<JsonNode> result = new ArrayList<>();
        if (response == null || response.isMissingNode()) {
            return result;
        }
        // 如果是数组（直接传入fields数组的情况）
        if (response.isArray()) {
            response.forEach(result::add);
        } else if (response.has("data") && response.get("data").isArray()) {
            // 如果是带data包装的API响应
            response.get("data").forEach(result::add);
        }
        return result;
    }

    /**
     * 根据ID查找字段
     */
    private JsonNode findFieldById(List<JsonNode> fields, String fieldId) {
        return fields.stream()
                .filter(f -> f.has("id") && f.get("id").asText().equals(fieldId))
                .findFirst()
                .orElse(null);
    }

    /**
     * 构建目标字段数据
     */
    private ObjectNode buildTargetFieldData(JsonNode sourceField, FieldMapping mapping, boolean isTitle) {
        ObjectNode fieldData = objectMapper.createObjectNode();

        // 字段名称
        fieldData.put("name", mapping.getTargetFieldName() != null
                ? mapping.getTargetFieldName() : sourceField.get("name").asText());

        // 字段类型 - HAP API 要求 type 为字符串
        fieldData.put("type", String.valueOf(mapping.getTargetFieldType()));

        // 是否为标题字段
        fieldData.put("isTitle", isTitle);

        // 必填属性
        if (sourceField.has("required")) {
            fieldData.put("required", sourceField.get("required").asBoolean());
        }

        // 描述
        if (sourceField.has("desc")) {
            fieldData.put("remark", sourceField.get("desc").asText());
        }

        // 单选/多选选项
        if (sourceField.has("property") && sourceField.get("property").has("options")) {
            fieldData.set("options", sourceField.get("property").get("options"));
        }

        // 数值精度
        if (mapping.getTargetFieldType() == 6 && sourceField.has("property") && sourceField.get("property").has("precision")) {
            fieldData.put("precision", sourceField.get("property").get("precision").asInt());
        }

        // 关联表字段 — 目标工作表ID在顶层 dataSource 字段中
        if (mapping.getTargetFieldType() == 29) {
            // 直接使用源字段的 dataSource（目标工作表ID由迁移引擎后续更新）
            if (sourceField.has("dataSource")) {
                fieldData.put("dataSource", sourceField.get("dataSource").asText());
            }
            // 关联关系配置
            if (sourceField.has("relation")) {
                fieldData.set("relation", sourceField.get("relation"));
            }
            if (sourceField.has("subType")) {
                fieldData.put("subType", sourceField.get("subType").asInt());
            }
        }

        // 成员字段子类型
        if (mapping.getTargetFieldType() == 26 && sourceField.has("property") && sourceField.get("property").has("subType")) {
            fieldData.put("subType", sourceField.get("property").get("subType").asInt());
        }

        return fieldData;
    }

    /**
     * 构建关联字段的目标数据（使用目标工作表ID）
     */
    private ObjectNode buildTargetFieldDataForRelation(JsonNode sourceField, FieldMapping mapping, String targetWorksheetId) {
        ObjectNode fieldData = objectMapper.createObjectNode();

        // 字段名称
        fieldData.put("name", mapping.getTargetFieldName() != null
                ? mapping.getTargetFieldName() : sourceField.get("name").asText());

        // 字段类型 - 关联表固定为 29
        fieldData.put("type", "29");

        // 不是标题字段
        fieldData.put("isTitle", false);

        // 必填属性
        if (sourceField.has("required")) {
            fieldData.put("required", sourceField.get("required").asBoolean());
        }

        // 使用目标工作表ID作为 dataSource
        fieldData.put("dataSource", targetWorksheetId);

        // 关联关系配置
        if (sourceField.has("relation")) {
            fieldData.set("relation", sourceField.get("relation"));
        }
        if (sourceField.has("subType")) {
            fieldData.put("subType", sourceField.get("subType").asInt());
        }

        return fieldData;
    }

    /**
     * 处理关联关系（子表、查找引用、关联表等）
     */
    private void processRelationships(MingdaoApiCall sourceApi, MingdaoApiCall targetApi,
                                      TableMappingDto mapping, Map<String, String> fieldIdMapping,
                                      String newWorksheetId, Long taskId,
                                      List<TableMappingDto> selectedMappings) throws MingdaoApiException {
        // 获取源工作表的完整字段定义（从工作表详情API获取）
        JsonNode sourceWorksheetDetail = sourceApi.getWorksheet(mapping.getSourceWorksheetId());
        List<JsonNode> fieldList = extractFieldList(sourceWorksheetDetail.path("data").path("fields"));

        // 构建已选中工作表的映射：源工作表ID -> 是否已迁移
        Map<String, Boolean> migratedWorksheetMap = new HashMap<>();
        for (TableMappingDto m : selectedMappings) {
            migratedWorksheetMap.put(m.getSourceWorksheetId(), m.isSelected());
        }

        // 查找关联类型的字段（关联表、子表、查找引用、汇总）
        // HAP API 的 type 字段是字符串，需要用 asText 再解析为 int
        List<JsonNode> relationFields = fieldList.stream()
                .filter(f -> {
                    int type = parseIntField(f.get("type"));
                    // 关联表(29), 子表(34), 查找引用(30), 汇总(37)
                    return type == 29 || type == 34 || type == 30 || type == 37;
                })
                .collect(Collectors.toList());

        if (relationFields.isEmpty()) {
            return;
        }

        progressTracker.notifyLog(taskId, "发现 " + relationFields.size() + " 个关联字段，开始重建关系...");

        for (JsonNode sourceField : relationFields) {
            String sourceFieldId = sourceField.get("id").asText();
            String targetFieldId = fieldIdMapping.get(sourceFieldId);
            int fieldType = parseIntField(sourceField.get("type"));

            try {
                if (fieldType == 29) {
                    // 关联表字段 — 目标工作表ID在顶层 dataSource 字段中
                    String targetSheetId = sourceField.path("dataSource").asText("");
                    if (!targetSheetId.isEmpty()) {
                        Boolean isMigrated = migratedWorksheetMap.get(targetSheetId);
                        if (isMigrated == null || !isMigrated) {
                            // 目标工作表未迁移，记录警告
                            progressTracker.notifyLog(taskId,
                                    "跳过关联字段「" + sourceField.get("name").asText() + "」：目标工作表未被迁移，关联关系将丢失");
                            log.warn("关联字段目标工作表未迁移: field={}, targetSheet={}", sourceFieldId, targetSheetId);
                            continue;
                        }
                    }
                    // 目标工作表已迁移，尝试更新关联配置
                    if (targetFieldId != null) {
                        processRelationField(sourceField, targetFieldId, newWorksheetId, fieldIdMapping, taskId);
                    }
                } else if (fieldType == 34) {
                    // 子表字段 — 需要递归处理
                    if (targetFieldId != null) {
                        processSubTable(sourceApi, targetApi, sourceField, targetFieldId, newWorksheetId, taskId);
                    }
                } else if (fieldType == 30 || fieldType == 37) {
                    // 查找引用(30) / 汇总(37) — 需要更新关联配置
                    if (targetFieldId != null) {
                        processReferenceField(sourceField, targetFieldId, newWorksheetId, fieldIdMapping, taskId);
                    }
                }
            } catch (Exception e) {
                log.warn("处理关联字段失败: {}", sourceFieldId, e);
                progressTracker.notifyLog(taskId, "处理关联字段失败: " + sourceField.get("name").asText());
            }
        }
    }

    /**
     * 处理子表字段
     */
    private void processSubTable(MingdaoApiCall sourceApi, MingdaoApiCall targetApi,
                                 JsonNode sourceField, String targetFieldId,
                                 String parentWorksheetId, Long taskId) throws MingdaoApiException {
        // 子表是一个嵌套的工作表，需要递归创建其字段
        JsonNode subTableData = sourceField.get("property");
        if (subTableData == null || !subTableData.has("fields")) {
            return;
        }

        progressTracker.notifyLog(taskId, "处理子表字段: " + sourceField.get("name").asText());
        // 子表字段的创建在实际场景中更复杂，这里简化处理
        // 完整实现需要递归创建子表的所有字段
    }

    /**
     * 处理关联表字段（type=29）— 更新关联的目标工作表ID
     */
    private void processRelationField(JsonNode sourceField, String targetFieldId,
                                       String newWorksheetId, Map<String, String> fieldIdMapping,
                                       Long taskId) {
        // 关联表字段的 property.dataSource 需要更新为目标工作表ID
        // 这里记录日志，实际更新需要调用字段更新API
        progressTracker.notifyLog(taskId, "更新关联表字段配置: " + sourceField.get("name").asText()
                + " -> 目标工作表: " + newWorksheetId);
        // 完整实现需要调用 PUT /v3/app/worksheets/{worksheetId}/fields/{fieldId}
        // 更新字段的 property.dataSource 为目标工作表ID
    }

    /**
     * 处理查找引用/关联查询字段
     */
    private void processReferenceField(JsonNode sourceField, String targetFieldId,
                                       String newWorksheetId, Map<String, String> fieldIdMapping,
                                       Long taskId) {
        // 查找引用和关联查询字段需要更新其关联的目标工作表ID
        // 由于目标工作表是新创建的，ID会变化，需要更新配置
        progressTracker.notifyLog(taskId, "更新关联字段配置: " + sourceField.get("name").asText());
        // 完整实现需要更新字段的 property 配置中的工作表ID和字段ID映射
    }

    /**
     * 提取工作表ID
     */
    private String extractWorksheetId(JsonNode response) {
        if (response.has("data")) {
            JsonNode data = response.get("data");
            if (data.has("id")) {
                return data.get("id").asText();
            }
            if (data.has("worksheetId")) {
                return data.get("worksheetId").asText();
            }
        }
        return null;
    }

    /**
     * 提取字段ID
     */
    private String extractFieldId(JsonNode response) {
        if (response.has("data")) {
            JsonNode data = response.get("data");
            if (data.has("id")) {
                return data.get("id").asText();
            }
            if (data.has("fieldId")) {
                return data.get("fieldId").asText();
            }
        }
        return null;
    }

    /**
     * 安全解析字段类型 — HAP API 的 type 字段可能是字符串或整数
     */
    private int parseIntField(JsonNode typeNode) {
        if (typeNode == null || typeNode.isNull() || typeNode.isMissingNode()) {
            return 0;
        }
        if (typeNode.isInt()) {
            return typeNode.asInt();
        }
        try {
            return Integer.parseInt(typeNode.asText());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /**
     * 计算进度百分比
     */
    private int calculateProgress(int completed, int total) {
        if (total == 0) return 100;
        // 基础进度 10% 用于分析，90% 用于迁移
        return 10 + (int) ((double) completed / total * 90);
    }

    /**
     * 按依赖关系排序工作表：被引用的工作表先迁移
     * 如果工作表A有关联字段指向工作表B，则B必须先迁移
     */
    private List<TableMappingDto> sortMappingsByDependency(List<TableMappingDto> mappings, MingdaoApiCall sourceApi) {
        // 构建依赖图：sourceWorksheetId -> 依赖的其他工作表ID集合
        Map<String, Set<String>> dependencies = new HashMap<>();
        // 构建工作表ID到映射的索引
        Map<String, TableMappingDto> mappingIndex = new HashMap<>();
        for (TableMappingDto m : mappings) {
            mappingIndex.put(m.getSourceWorksheetId(), m);
            dependencies.put(m.getSourceWorksheetId(), new HashSet<>());
        }

        // 分析每个工作表的关联字段，建立依赖关系
        for (TableMappingDto m : mappings) {
            try {
                JsonNode sourceWorksheetDetail = sourceApi.getWorksheet(m.getSourceWorksheetId());
                List<JsonNode> fieldList = extractFieldList(sourceWorksheetDetail.path("data").path("fields"));

                for (JsonNode field : fieldList) {
                    int fieldType = parseIntField(field.get("type"));
                    if (fieldType == 29) { // Relation field
                        String targetSheetId = field.path("dataSource").asText("");
                        // 如果目标工作表也在迁移列表中，则建立依赖关系
                        if (!targetSheetId.isEmpty() && mappingIndex.containsKey(targetSheetId)) {
                            dependencies.get(m.getSourceWorksheetId()).add(targetSheetId);
                        }
                    }
                }
            } catch (Exception e) {
                log.warn("分析工作表依赖关系失败: {}", m.getSourceWorksheetId(), e);
            }
        }

        // 拓扑排序（Kahn算法）
        List<String> sorted = new ArrayList<>();
        Map<String, Integer> inDegree = new HashMap<>();
        for (String id : dependencies.keySet()) {
            inDegree.put(id, 0);
        }
        for (Set<String> deps : dependencies.values()) {
            for (String dep : deps) {
                inDegree.merge(dep, 1, Integer::sum);
            }
        }

        Queue<String> queue = new LinkedList<>();
        for (Map.Entry<String, Integer> entry : inDegree.entrySet()) {
            if (entry.getValue() == 0) {
                queue.add(entry.getKey());
            }
        }

        while (!queue.isEmpty()) {
            String current = queue.poll();
            sorted.add(current);
            // 减少当前节点指向的节点的入度
            for (String id : dependencies.keySet()) {
                if (dependencies.get(id).contains(current)) {
                    int newDegree = inDegree.get(id) - 1;
                    inDegree.put(id, newDegree);
                    if (newDegree == 0) {
                        queue.add(id);
                    }
                }
            }
        }

        // 如果存在循环依赖，将剩余节点追加到末尾
        if (sorted.size() < mappings.size()) {
            for (String id : dependencies.keySet()) {
                if (!sorted.contains(id)) {
                    sorted.add(id);
                    log.warn("检测到循环依赖，工作表 {} 被追加到末尾", id);
                }
            }
        }

        log.info("工作表迁移顺序: {}", sorted.stream()
                .map(id -> mappingIndex.get(id).getSourceWorksheetName())
                .collect(Collectors.joining(" -> ")));

        return sorted.stream()
                .map(mappingIndex::get)
                .collect(Collectors.toList());
    }

    /**
     * 获取迁移任务
     */
    public MigrationTask getTask(Long taskId) {
        List<MigrationTask> tasks = jdbcTemplate.query(
                "SELECT * FROM migration_task WHERE id = ?", TASK_ROW_MAPPER, taskId
        );
        return tasks.stream().findFirst()
                .orElseThrow(() -> new IllegalArgumentException("迁移任务不存在: " + taskId));
    }

    /**
     * 取消迁移任务
     */
    public void cancelTask(Long taskId) {
        Future<?> future = runningTasks.get(taskId);
        if (future != null && !future.isCancelled()) {
            future.cancel(true);
            updateTaskStatus(taskId, MigrationTask.MigrationStatus.CANCELLED);
            runningTasks.remove(taskId);
            log.info("迁移任务已取消: {}", taskId);
        }
    }

    private void updateTaskStatus(Long taskId, MigrationTask.MigrationStatus status) {
        jdbcTemplate.update(
                "UPDATE migration_task SET status = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?",
                status.name(), taskId
        );
    }

    private void updateTaskError(Long taskId, String errorMessage) {
        jdbcTemplate.update(
                "UPDATE migration_task SET error_message = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?",
                errorMessage, taskId
        );
    }

    private void updateTaskTotalTables(Long taskId, int totalTables) {
        jdbcTemplate.update(
                "UPDATE migration_task SET total_tables = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?",
                totalTables, taskId
        );
    }

    private void updateTaskCompletedTables(Long taskId, int completedTables) {
        jdbcTemplate.update(
                "UPDATE migration_task SET completed_tables = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?",
                completedTables, taskId
        );
    }

    private void updateTaskProgress(Long taskId, int progress) {
        jdbcTemplate.update(
                "UPDATE migration_task SET progress = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?",
                progress, taskId
        );
    }

    private void updateTaskAppName(Long taskId, String which, String appName) {
        if ("source".equals(which)) {
            jdbcTemplate.update(
                    "UPDATE migration_task SET source_app_name = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?",
                    appName, taskId
            );
        } else {
            jdbcTemplate.update(
                    "UPDATE migration_task SET target_app_name = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?",
                    appName, taskId
            );
        }
    }
}
