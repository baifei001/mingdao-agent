package com.mingdao.agent.plugin.migration;

import com.mingdao.agent.common.constant.ApiPaths;
import com.mingdao.agent.common.dto.ApiResponse;
import com.mingdao.agent.common.enums.ErrorCode;
import com.mingdao.agent.common.exception.BusinessException;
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
    public ApiResponse<MigrationStatusDto> getStatus(@PathVariable Long taskId) {
        MigrationTask task = migrationEngine.getTask(taskId);
        return ApiResponse.ok(MigrationStatusDto.fromTask(task));
    }

    /**
     * 取消迁移
     */
    @PostMapping("/{taskId}/cancel")
    public ApiResponse<Void> cancelMigration(@PathVariable Long taskId) {
        migrationEngine.cancelTask(taskId);
        return ApiResponse.ok();
    }

    /**
     * 迁移进度 SSE 推送
     */
    @GetMapping(value = "/progress/{taskId}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter getProgress(@PathVariable Long taskId) {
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
    public ApiResponse<MigrationHistoryDto> getHistoryDetail(@PathVariable Long taskId) {
        MigrationHistoryDto detail = migrationService.getHistoryDetail(taskId);
        return ApiResponse.ok(detail);
    }

    /**
     * 获取迁移日志
     */
    @GetMapping("/history/{taskId}/logs")
    public ApiResponse<List<Map<String, Object>>> getMigrationLogs(@PathVariable Long taskId) {
        List<Map<String, Object>> logs = migrationService.getMigrationLogs(taskId);
        return ApiResponse.ok(logs);
    }
}
