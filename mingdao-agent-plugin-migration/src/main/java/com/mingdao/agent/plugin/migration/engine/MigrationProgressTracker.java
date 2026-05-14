package com.mingdao.agent.plugin.migration.engine;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 迁移进度追踪器 — 通过 SSE 推送实时进度
 */
@Slf4j
@Component
public class MigrationProgressTracker {

    private final Map<Long, SseEmitter> emitters = new ConcurrentHashMap<>();

    /**
     * 订阅任务进度
     */
    public SseEmitter subscribe(Long taskId) {
        SseEmitter emitter = new SseEmitter(600_000L); // 10 分钟超时
        emitters.put(taskId, emitter);
        emitter.onCompletion(() -> emitters.remove(taskId));
        emitter.onTimeout(() -> emitters.remove(taskId));
        emitter.onError(e -> emitters.remove(taskId));
        return emitter;
    }

    /**
     * 推送进度通知
     */
    public void notifyProgress(Long taskId, int progress, String message) {
        SseEmitter emitter = emitters.get(taskId);
        if (emitter != null) {
            try {
                Map<String, Object> data = Map.of(
                        "taskId", taskId,
                        "progress", progress,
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
     * 推送日志通知
     */
    public void notifyLog(Long taskId, String message) {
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
