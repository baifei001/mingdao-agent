package com.mingdao.agent.plugin.migration.engine;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 迁移进度追踪器 — 通过 SSE 推送实时进度 + 数据库存储日志
 */
@Slf4j
@Component
public class MigrationProgressTracker {

    private final Map<Long, SseEmitter> emitters = new ConcurrentHashMap<>();

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * 订阅任务进度 — 如果任务已完成，立即发送最终状态
     */
    public SseEmitter subscribe(Long taskId) {
        SseEmitter emitter = new SseEmitter(600_000L); // 10 分钟超时
        emitters.put(taskId, emitter);
        emitter.onCompletion(() -> emitters.remove(taskId));
        emitter.onTimeout(() -> emitters.remove(taskId));
        emitter.onError(e -> emitters.remove(taskId));

        // 检查任务是否已完成，如果已完成则立即发送最终状态
        try {
            Map<String, Object> task = jdbcTemplate.queryForMap(
                    "SELECT status, progress, completed_tables, total_tables, error_message FROM migration_task WHERE id = ?",
                    taskId
            );
            String status = (String) task.get("STATUS");
            if ("COMPLETED".equals(status) || "FAILED".equals(status) || "CANCELLED".equals(status)) {
                Map<String, Object> data = Map.of(
                        "taskId", taskId,
                        "progress", task.get("PROGRESS"),
                        "completedTables", task.get("COMPLETED_TABLES"),
                        "totalTables", task.get("TOTAL_TABLES"),
                        "status", status,
                        "message", "COMPLETED".equals(status) ? "迁移完成" : "迁移" + ("FAILED".equals(status) ? "失败" : "取消"),
                        "timestamp", System.currentTimeMillis()
                );
                emitter.send(SseEmitter.event()
                        .name("complete")
                        .data(data));
                emitter.complete();
            }
        } catch (Exception e) {
            log.warn("检查任务状态失败: taskId={}", taskId, e);
        }

        return emitter;
    }

    /**
     * 推送进度通知
     */
    public void notifyProgress(Long taskId, int progress, String message) {
        // 更新数据库进度
        try {
            jdbcTemplate.update(
                    "UPDATE migration_task SET progress = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?",
                    progress, taskId
            );
        } catch (Exception e) {
            log.warn("更新进度失败: taskId={}", taskId, e);
        }

        SseEmitter emitter = emitters.get(taskId);
        if (emitter != null) {
            try {
                // 从数据库获取最新的completedTables和totalTables
                Map<String, Object> taskInfo = jdbcTemplate.queryForMap(
                        "SELECT completed_tables, total_tables FROM migration_task WHERE id = ?",
                        taskId
                );
                int completedTables = ((Number) taskInfo.get("COMPLETED_TABLES")).intValue();
                int totalTables = ((Number) taskInfo.get("TOTAL_TABLES")).intValue();

                Map<String, Object> data = Map.of(
                        "taskId", taskId,
                        "progress", progress,
                        "completedTables", completedTables,
                        "totalTables", totalTables,
                        "message", message,
                        "timestamp", System.currentTimeMillis()
                );
                emitter.send(SseEmitter.event()
                        .name("progress")
                        .data(data));
            } catch (Exception e) {
                log.warn("推送进度失败: taskId={}", taskId, e);
                emitters.remove(taskId);
            }
        }
    }

    /**
     * 通知任务完成
     */
    public void notifyComplete(Long taskId, String message) {
        // 更新数据库状态
        try {
            jdbcTemplate.update(
                    "UPDATE migration_task SET status = 'COMPLETED', progress = 100, updated_at = CURRENT_TIMESTAMP WHERE id = ?",
                    taskId
            );
        } catch (Exception e) {
            log.warn("更新完成状态失败: taskId={}", taskId, e);
        }

        SseEmitter emitter = emitters.get(taskId);
        if (emitter != null) {
            try {
                Map<String, Object> data = Map.of(
                        "taskId", taskId,
                        "status", "completed",
                        "message", message,
                        "timestamp", System.currentTimeMillis()
                );
                emitter.send(SseEmitter.event().name("complete").data(data));
                emitter.complete();
            } catch (Exception e) {
                log.warn("推送完成通知失败: taskId={}", taskId, e);
            }
            emitters.remove(taskId);
        }
    }

    /**
     * 推送日志通知并存储到数据库
     */
    public void notifyLog(Long taskId, String message) {
        // 存储到数据库
        try {
            jdbcTemplate.update(
                    "INSERT INTO migration_log (task_id, level, message) VALUES (?, 'INFO', ?)",
                    taskId, message
            );
        } catch (Exception e) {
            log.warn("存储日志失败: taskId={}", taskId, e);
        }

        // SSE 推送
        SseEmitter emitter = emitters.get(taskId);
        if (emitter != null) {
            try {
                Map<String, Object> data = Map.of(
                        "taskId", taskId,
                        "type", "log",
                        "message", message,
                        "timestamp", System.currentTimeMillis()
                );
                emitter.send(SseEmitter.event()
                        .name("log")
                        .data(data));
            } catch (Exception e) {
                log.warn("推送日志失败: taskId={}", taskId, e);
                emitters.remove(taskId);
            }
        }
    }

    /**
     * 通知任务失败
     */
    public void notifyError(Long taskId, String message) {
        // 更新数据库状态
        try {
            jdbcTemplate.update(
                    "UPDATE migration_task SET status = 'FAILED', error_message = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?",
                    message, taskId
            );
        } catch (Exception e) {
            log.warn("更新失败状态失败: taskId={}", taskId, e);
        }

        SseEmitter emitter = emitters.get(taskId);
        if (emitter != null) {
            try {
                Map<String, Object> data = Map.of(
                        "taskId", taskId,
                        "status", "failed",
                        "message", message,
                        "timestamp", System.currentTimeMillis()
                );
                emitter.send(SseEmitter.event().name("error").data(data));
                emitter.complete();
            } catch (Exception e) {
                log.warn("推送失败通知: taskId={}", taskId, e);
            }
            emitters.remove(taskId);
        }
    }
}
