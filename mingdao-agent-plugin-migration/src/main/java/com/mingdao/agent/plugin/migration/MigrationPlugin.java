package com.mingdao.agent.plugin.migration;

import com.mingdao.agent.common.constant.ApiPaths;
import com.mingdao.agent.common.dto.ApiResponse;
import com.mingdao.agent.common.enums.ErrorCode;
import com.mingdao.agent.common.exception.BusinessException;
import com.mingdao.agent.core.api.MingdaoApiClientFactory;
import com.mingdao.agent.core.api.MingdaoApiCall;
import com.mingdao.agent.core.credential.Credential;
import com.mingdao.agent.core.credential.CredentialManager;
import com.mingdao.agent.plugin.migration.dto.*;
import com.mingdao.agent.plugin.migration.engine.MigrationEngine;
import com.mingdao.agent.plugin.migration.engine.MigrationProgressTracker;
import com.mingdao.agent.plugin.migration.model.MigrationMode;
import com.mingdao.agent.plugin.migration.model.MigrationTask;
import com.mingdao.agent.plugin.migration.service.FieldMappingService;
import com.mingdao.agent.plugin.migration.service.MigrationService;
import com.mingdao.agent.plugin.migration.service.SchemaAnalyzerService;
import com.mingdao.agent.core.spi.PluginFrontendMetadata;
import com.mingdao.agent.core.spi.McpTool;
import com.mingdao.agent.core.spi.Plugin;
import com.mingdao.agent.core.spi.PluginConfig;
import com.mingdao.agent.core.spi.PluginContext;
import com.mingdao.agent.core.spi.PluginFrontendMetadata;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;
import java.util.Map;

/**
 * 可视化跨应用表结构迁移插件
 *
 * 功能流程:
 * 1. 迁移首页：左侧源应用/表多选 → 右侧目标应用选择 → 下一步
 * 2. 字段映射预览：按表分组展示自动映射，支持手动调整
 * 3. 迁移执行：实时进度条 + 分级日志，支持暂停/终止/回滚
 * 4. 迁移历史：记录列表、详情查看、日志导出
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/migration")
public class MigrationPlugin implements Plugin {

    @Autowired
    private SchemaAnalyzerService schemaAnalyzer;

    @Autowired
    private FieldMappingService fieldMappingService;

    @Autowired
    private MigrationService migrationService;

    @Autowired
    private MigrationEngine migrationEngine;

    @Autowired
    private MigrationProgressTracker progressTracker;

    @Autowired
    private CredentialManager credentialManager;

    @Autowired
    private MingdaoApiClientFactory apiClientFactory;

    @Override
    public String getPluginId() {
        return "migration";
    }

    @Override
    public String getPluginName() {
        return "跨应用表结构迁移";
    }

    @Override
    public String getVersion() {
        return "1.0.0";
    }

    @Override
    public String getDescription() {
        return "可视化跨应用表结构迁移工具，支持38种字段类型、关联关系自动重建、安全模式和覆盖模式";
    }

    @Override
    public String getAuthor() {
        return "Mingdao Agent";
    }

    @Override
    public List<McpTool> getTools() {
        return List.of(); // 迁移插件不暴露 MCP 工具，仅提供 REST API
    }

    @Override
    public PluginConfig getPluginConfig() {
        return PluginConfig.empty();
    }

    @Override
    public PluginFrontendMetadata getFrontendMetadata() {
        return new PluginFrontendMetadata(
                "/migration",
                List.of(
                        new PluginFrontendMetadata.PluginRoute("", "MigrationHome", "迁移工具", false),
                        new PluginFrontendMetadata.PluginRoute("/history", "MigrationHistory", "迁移历史", false)
                ),
                PluginFrontendMetadata.PluginMenuItem.of("表结构迁移", "document-copy", 1)
        );
    }

    // ==================== REST API ====================

    /**
     * 获取当前凭证对应的应用信息
     * 注意：明道云V3 API是应用级别的，每个AppKey对应一个特定应用
     */
    @GetMapping("/app-info")
    public ApiResponse<Map<String, Object>> getAppInfo(@RequestParam("credentialId") String credentialId) {
        Credential credential = credentialManager.findById(credentialId)
                .orElseThrow(() -> new BusinessException(ErrorCode.CREDENTIAL_NOT_FOUND));

        Map<String, String> props = credentialManager.resolveCredential(credentialId);
        MingdaoApiCall apiCall = new MingdaoApiCall(
                apiClientFactory.getOrCreateClient(credentialId, props.get("base_url"), props.get("app_key"), props.get("app_secret")));

        try {
            com.fasterxml.jackson.databind.JsonNode result = apiCall.listApps();
            Map<String, Object> appInfo = new java.util.HashMap<>();
            // 解析应用信息
            if (result.has("data")) {
                com.fasterxml.jackson.databind.JsonNode data = result.get("data");
                appInfo.put("appId", data.has("appId") ? data.get("appId").asText() : "");
                appInfo.put("name", data.has("name") ? data.get("name").asText() : "未知应用");
                appInfo.put("description", data.has("description") ? data.get("description").asText() : "");
            }
            return ApiResponse.ok(appInfo);
        } catch (Exception e) {
            log.error("获取应用信息失败", e);
            throw new BusinessException(ErrorCode.MINGDAO_API_ERROR, "获取应用信息失败: " + e.getMessage());
        }
    }

    /**
     * 获取工作表列表
     */
    @GetMapping("/worksheets")
    public ApiResponse<List<Map<String, Object>>> getWorksheets(@RequestParam("credentialId") String credentialId) {
        Credential credential = credentialManager.findById(credentialId)
                .orElseThrow(() -> new BusinessException(ErrorCode.CREDENTIAL_NOT_FOUND));

        Map<String, String> props = credentialManager.resolveCredential(credentialId);
        MingdaoApiCall apiCall = new MingdaoApiCall(
                apiClientFactory.getOrCreateClient(credentialId, props.get("base_url"), props.get("app_key"), props.get("app_secret")));

        try {
            com.fasterxml.jackson.databind.JsonNode result = apiCall.listWorksheets(credentialId);
            List<Map<String, Object>> worksheets = new java.util.ArrayList<>();
            if (result.has("data") && result.get("data").isArray()) {
                for (com.fasterxml.jackson.databind.JsonNode ws : result.get("data")) {
                    Map<String, Object> wsInfo = new java.util.HashMap<>();
                    wsInfo.put("worksheetId", ws.has("id") ? ws.get("id").asText() : "");
                    wsInfo.put("name", ws.has("name") ? ws.get("name").asText() : "未知工作表");
                    worksheets.add(wsInfo);
                }
            }
            return ApiResponse.ok(worksheets);
        } catch (Exception e) {
            log.error("获取工作表列表失败", e);
            throw new BusinessException(ErrorCode.MINGDAO_API_ERROR, "获取工作表列表失败: " + e.getMessage());
        }
    }

    /**
     * 分析源应用的工作表结构
     */
    @PostMapping("/analyze")
    public ApiResponse<MigrationPlanDto> analyzeSource(@RequestBody MigrationRequest request) {
        log.info("分析源应用结构: appId={}", request.getSourceAppId());
        MigrationPlanDto plan = schemaAnalyzer.analyzeSourceApp(request);
        return ApiResponse.ok(plan);
    }

    /**
     * 获取字段映射建议
     */
    @PostMapping("/field-mapping")
    public ApiResponse<List<TableMappingDto>> getFieldMapping(@RequestBody MigrationRequest request) {
        List<TableMappingDto> mappings = fieldMappingService.generateMappings(request);
        return ApiResponse.ok(mappings);
    }

    /**
     * 执行迁移
     */
    @PostMapping("/execute")
    public ApiResponse<MigrationStatusDto> executeMigration(@RequestBody MigrationExecuteRequest request) {
        MigrationTask task = migrationEngine.startMigration(request);
        return ApiResponse.ok(MigrationStatusDto.fromTask(task));
    }

    /**
     * 获取迁移状态
     */
    @GetMapping("/{taskId}/status")
    public ApiResponse<MigrationStatusDto> getStatus(@PathVariable("taskId") Long taskId) {
        MigrationTask task = migrationEngine.getTask(taskId);
        return ApiResponse.ok(MigrationStatusDto.fromTask(task));
    }

    /**
     * 取消迁移
     */
    @PostMapping("/{taskId}/cancel")
    public ApiResponse<Void> cancelMigration(@PathVariable("taskId") Long taskId) {
        migrationEngine.cancelTask(taskId);
        return ApiResponse.ok();
    }

    /**
     * 迁移进度 SSE 推送
     */
    @GetMapping(value = "/progress/{taskId}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter getProgress(@PathVariable("taskId") Long taskId) {
        return progressTracker.subscribe(taskId);
    }

    /**
     * 迁移历史列表
     */
    @GetMapping("/history")
    public ApiResponse<List<MigrationHistoryDto>> getHistory() {
        List<MigrationHistoryDto> history = migrationService.getHistory();
        return ApiResponse.ok(history);
    }

    /**
     * 迁移历史详情
     */
    @GetMapping("/history/{taskId}")
    public ApiResponse<MigrationHistoryDto> getHistoryDetail(@PathVariable("taskId") Long taskId) {
        MigrationHistoryDto detail = migrationService.getHistoryDetail(taskId);
        return ApiResponse.ok(detail);
    }

    /**
     * 获取迁移日志
     */
    @GetMapping("/history/{taskId}/logs")
    public ApiResponse<List<Map<String, Object>>> getMigrationLogs(@PathVariable("taskId") Long taskId) {
        List<Map<String, Object>> logs = migrationService.getMigrationLogs(taskId);
        return ApiResponse.ok(logs);
    }

    // ==================== 工作表删除 ====================

    /**
     * 删除工作表
     */
    @DeleteMapping("/worksheets/{worksheetId}")
    public ApiResponse<Void> deleteWorksheet(
            @PathVariable("worksheetId") String worksheetId,
            @RequestParam("credentialId") String credentialId) {
        log.info("删除工作表: worksheetId={}", worksheetId);

        Credential credential = credentialManager.findById(credentialId)
                .orElseThrow(() -> new BusinessException(ErrorCode.CREDENTIAL_NOT_FOUND));

        Map<String, String> props = credentialManager.resolveCredential(credentialId);
        MingdaoApiCall apiCall = new MingdaoApiCall(
                apiClientFactory.getOrCreateClient(credentialId, props.get("base_url"), props.get("app_key"), props.get("app_secret")));

        try {
            apiCall.deleteWorksheet(worksheetId);
            return ApiResponse.ok();
        } catch (Exception e) {
            log.error("删除工作表失败: {}", worksheetId, e);
            throw new BusinessException(ErrorCode.MINGDAO_API_ERROR, "删除工作表失败: " + e.getMessage());
        }
    }
}
