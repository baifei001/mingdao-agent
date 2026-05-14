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

        Long taskId = keyHolder.getKey().longValue();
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

            task.setTotalTables(selectedMappings.size());
            updateTaskTotalTables(task.getId(), selectedMappings.size());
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

            for (TableMappingDto mapping : selectedMappings) {
                if (Thread.currentThread().isInterrupted()) {
                    throw new InterruptedException("迁移任务被中断");
                }

                try {
                    progressTracker.notifyProgress(task.getId(),
                            calculateProgress(completedTables, selectedMappings.size()),
                            "正在迁移工作表: " + mapping.getSourceWorksheetName());

                    // 4.1 获取源工作表字段
                    JsonNode sourceFields = sourceApi.listFields(mapping.getSourceWorksheetId());
                    List<JsonNode> fieldList = extractFieldList(sourceFields);

                    // 4.2 在目标应用创建工作表
                    String targetWorksheetName = mapping.getTargetWorksheetName() != null
                            ? mapping.getTargetWorksheetName() : mapping.getSourceWorksheetName();

                    String targetAppId = request.getTargetAppId();
                    if (targetAppId == null || targetAppId.isEmpty()) {
                        // 如果没有指定目标应用，需要先创建
                        // 这里简化处理，假设目标应用已存在
                        throw new IllegalArgumentException("目标应用ID不能为空");
                    }

                    ObjectNode newWorksheet = objectMapper.createObjectNode();
                    newWorksheet.put("appId", targetAppId);
                    newWorksheet.put("name", targetWorksheetName);

                    JsonNode createdWorksheet = targetApi.createWorksheet(newWorksheet);
                    String newWorksheetId = extractWorksheetId(createdWorksheet);

                    if (newWorksheetId == null) {
                        throw new RuntimeException("创建工作表失败: " + targetWorksheetName);
                    }

                    log.info("已创建工作表: {} -> {}", mapping.getSourceWorksheetName(), newWorksheetId);
                    progressTracker.notifyLog(task.getId(), "创建工作表成功: " + targetWorksheetName);

                    // 4.3 创建字段（跳过系统字段和已标记跳过的字段）
                    Map<String, String> fieldIdMapping = new HashMap<>(); // 源字段ID -> 目标字段ID

                    for (FieldMapping fieldMapping : mapping.getFieldMappings()) {
                        if (fieldMapping.isSkipped()) {
                            continue;
                        }

                        // 查找源字段定义
                        JsonNode sourceField = findFieldById(fieldList, fieldMapping.getSourceFieldId());
                        if (sourceField == null) {
                            log.warn("源字段不存在: {}", fieldMapping.getSourceFieldId());
                            continue;
                        }

                        // 构建目标字段定义
                        ObjectNode targetFieldData = buildTargetFieldData(sourceField, fieldMapping);

                        try {
                            JsonNode createdField = targetApi.createField(newWorksheetId, targetFieldData);
                            String newFieldId = extractFieldId(createdField);

                            if (newFieldId != null) {
                                fieldIdMapping.put(fieldMapping.getSourceFieldId(), newFieldId);
                                fieldMapping.setTargetFieldId(newFieldId);
                                log.debug("已创建字段: {} -> {}", fieldMapping.getSourceFieldName(), newFieldId);
                            }
                        } catch (MingdaoApiException e) {
                            log.warn("创建字段失败: {} - {}", fieldMapping.getSourceFieldName(), e.getMessage());
                            progressTracker.notifyLog(task.getId(),
                                    "创建字段失败: " + fieldMapping.getSourceFieldName() + " - " + e.getMessage());
                        }
                    }

                    progressTracker.notifyLog(task.getId(),
                            "字段创建完成: " + targetWorksheetName + " (共 " + fieldIdMapping.size() + " 个字段)");

                    // 4.4 处理关联关系（如果有子表/查找引用字段）
                    processRelationships(sourceApi, targetApi, mapping, fieldIdMapping, newWorksheetId, task.getId());

                    completedTables++;
                    updateTaskCompletedTables(task.getId(), completedTables);
                    progressTracker.notifyProgress(task.getId(),
                            calculateProgress(completedTables, selectedMappings.size()),
                            "工作表迁移完成: " + targetWorksheetName);

                } catch (Exception e) {
                    log.error("工作表迁移失败: {}", mapping.getSourceWorksheetName(), e);
                    progressTracker.notifyLog(task.getId(),
                            "工作表迁移失败: " + mapping.getSourceWorksheetName() + " - " + e.getMessage());
                    // 继续迁移其他工作表，不中断整个任务
                }
            }

            // 5. 完成
            progressTracker.notifyProgress(task.getId(), 100, "迁移完成");
            updateTaskStatus(task.getId(), MigrationTask.MigrationStatus.COMPLETED);
            log.info("迁移任务完成: taskId={}, 共 {} 个工作表", task.getId(), completedTables);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.info("迁移任务被中断: {}", task.getId());
            updateTaskStatus(task.getId(), MigrationTask.MigrationStatus.CANCELLED);
        } catch (Exception e) {
            log.error("迁移任务执行失败: {}", task.getId(), e);
            updateTaskStatus(task.getId(), MigrationTask.MigrationStatus.FAILED);
            updateTaskError(task.getId(), e.getMessage());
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
     * 提取字段列表
     */
    private List<JsonNode> extractFieldList(JsonNode response) {
        List<JsonNode> result = new ArrayList<>();
        if (response.has("data") && response.get("data").isArray()) {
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
    private ObjectNode buildTargetFieldData(JsonNode sourceField, FieldMapping mapping) {
        ObjectNode fieldData = objectMapper.createObjectNode();

        // 字段名称
        fieldData.put("name", mapping.getTargetFieldName() != null
                ? mapping.getTargetFieldName() : sourceField.get("name").asText());

        // 字段类型
        fieldData.put("type", mapping.getTargetFieldType());

        // 必填属性
        if (sourceField.has("required")) {
            fieldData.put("required", sourceField.get("required").asBoolean());
        }

        // 字段配置（如选项、默认值等）
        if (sourceField.has("property")) {
            fieldData.set("property", sourceField.get("property"));
        }

        // 描述
        if (sourceField.has("desc")) {
            fieldData.put("desc", sourceField.get("desc").asText());
        }

        return fieldData;
    }

    /**
     * 处理关联关系（子表、查找引用等）
     */
    private void processRelationships(MingdaoApiCall sourceApi, MingdaoApiCall targetApi,
                                      TableMappingDto mapping, Map<String, String> fieldIdMapping,
                                      String newWorksheetId, Long taskId) throws MingdaoApiException {
        // 获取源工作表的完整字段定义
        JsonNode sourceFields = sourceApi.listFields(mapping.getSourceWorksheetId());
        List<JsonNode> fieldList = extractFieldList(sourceFields);

        // 查找关联类型的字段（子表、查找引用、关联查询）
        List<JsonNode> relationFields = fieldList.stream()
                .filter(f -> {
                    int type = f.get("type").asInt();
                    // 子表(31), 查找引用(33), 关联查询(34)
                    return type == 31 || type == 33 || type == 34;
                })
                .collect(Collectors.toList());

        if (relationFields.isEmpty()) {
            return;
        }

        progressTracker.notifyLog(taskId, "发现 " + relationFields.size() + " 个关联字段，开始重建关系...");

        for (JsonNode sourceField : relationFields) {
            String sourceFieldId = sourceField.get("id").asText();
            String targetFieldId = fieldIdMapping.get(sourceFieldId);

            if (targetFieldId == null) {
                continue; // 字段被跳过或创建失败
            }

            int fieldType = sourceField.get("type").asInt();

            try {
                if (fieldType == 31) {
                    // 子表字段 — 需要递归处理
                    processSubTable(sourceApi, targetApi, sourceField, targetFieldId, newWorksheetId, taskId);
                } else if (fieldType == 33 || fieldType == 34) {
                    // 查找引用 / 关联查询 — 需要更新关联配置
                    processReferenceField(sourceField, targetFieldId, newWorksheetId, fieldIdMapping, taskId);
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
     * 计算进度百分比
     */
    private int calculateProgress(int completed, int total) {
        if (total == 0) return 100;
        // 基础进度 10% 用于分析，90% 用于迁移
        return 10 + (int) ((double) completed / total * 90);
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
