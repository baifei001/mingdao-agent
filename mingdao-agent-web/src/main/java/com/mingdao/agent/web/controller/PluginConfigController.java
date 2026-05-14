package com.mingdao.agent.web.controller;

import com.mingdao.agent.common.dto.ApiResponse;
import com.mingdao.agent.core.plugin.PluginConfigStore;
import com.mingdao.agent.core.plugin.PluginManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 插件配置 REST 控制器
 */
@RestController
@RequestMapping("/api/v1/plugins")
public class PluginConfigController {

    @Autowired
    private PluginConfigStore configStore;

    /**
     * 获取插件配置
     */
    @GetMapping("/{pluginId}/config")
    public ApiResponse<String> getConfig(@PathVariable String pluginId) {
        return configStore.getConfigData(pluginId)
                .map(ApiResponse::ok)
                .orElse(ApiResponse.ok("{}"));
    }

    /**
     * 保存插件配置
     */
    @PutMapping("/{pluginId}/config")
    public ApiResponse<Void> saveConfig(@PathVariable String pluginId, @RequestBody String configData) {
        configStore.saveConfigData(pluginId, configData);
        return ApiResponse.ok();
    }
}
