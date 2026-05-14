package com.mingdao.agent.plugin.migration.engine;

import com.mingdao.agent.plugin.migration.dto.MigrationExecuteRequest;
import com.mingdao.agent.plugin.migration.dto.MigrationStatusDto;
import com.mingdao.agent.plugin.migration.model.MigrationTask;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import java.sql.Statement;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.*;

/**
 * 迁移引擎 — 管理迁移任务的生命周期
 */
@Slf4j
@Component
public class MigrationEngine {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private MigrationProgressTracker progressTracker;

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
     * 异步执行迁移
     */
    private void executeMigrationAsync(MigrationTask task, MigrationExecuteRequest request) {
        try {
            updateTaskStatus(task.getId(), MigrationTask.MigrationStatus.ANALYZING);
            progressTracker.notifyProgress(task.getId(), 0, "开始分析源应用结构...");

            // TODO: 实现完整的迁移逻辑
            // 1. 分析源表结构
            // 2. 在目标应用创建工作表
            // 3. 创建字段
            // 4. 重建关联关系
            // 5. 可选：迁移视图

            progressTracker.notifyProgress(task.getId(), 100, "迁移完成");
            updateTaskStatus(task.getId(), MigrationTask.MigrationStatus.COMPLETED);

        } catch (Exception e) {
            log.error("迁移任务执行失败: {}", task.getId(), e);
            updateTaskStatus(task.getId(), MigrationTask.MigrationStatus.FAILED);
            updateTaskError(task.getId(), e.getMessage());
        } finally {
            runningTasks.remove(task.getId());
        }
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
}
