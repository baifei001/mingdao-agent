package com.mingdao.agent.web.controller;

import com.mingdao.agent.common.dto.ApiResponse;
import com.mingdao.agent.core.plugin.PluginManager;
import com.mingdao.agent.core.spi.PluginFrontendMetadata;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 插件管理 REST 控制器
 */
@RestController
@RequestMapping("/api/v1/plugins")
public class PluginController {

    @Autowired
    private PluginManager pluginManager;

    /**
     * 获取所有已加载插件列表
     */
    @GetMapping
    public ApiResponse<List<Map<String, Object>>> listPlugins() {
        List<Map<String, Object>> plugins = pluginManager.getAllPlugins().stream()
                .map(loaded -> Map.<String, Object>of(
                        "pluginId", loaded.plugin.getPluginId(),
                        "name", loaded.plugin.getPluginName(),
                        "version", loaded.plugin.getVersion(),
                        "description", loaded.plugin.getDescription(),
                        "author", loaded.plugin.getAuthor(),
                        "status", loaded.status.name(),
                        "toolCount", loaded.plugin.getTools().size()
                ))
                .collect(Collectors.toList());
        return ApiResponse.ok(plugins);
    }

    /**
     * 切换插件启用/禁用状态
     */
    @PutMapping("/{pluginId}/toggle")
    public ApiResponse<Void> togglePlugin(@PathVariable String pluginId) {
        pluginManager.togglePlugin(pluginId);
        return ApiResponse.ok();
    }

    /**
     * 获取插件前端路由元数据
     */
    @GetMapping("/{pluginId}/frontend")
    public ApiResponse<PluginFrontendMetadata> getPluginFrontend(@PathVariable String pluginId) {
        return pluginManager.getPlugin(pluginId)
                .map(loaded -> ApiResponse.ok(loaded.plugin.getFrontendMetadata()))
                .orElse(ApiResponse.error("插件不存在: " + pluginId));
    }
}
