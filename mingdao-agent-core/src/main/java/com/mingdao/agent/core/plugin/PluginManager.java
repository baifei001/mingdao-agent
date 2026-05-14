package com.mingdao.agent.core.plugin;

import com.mingdao.agent.common.enums.PluginStatus;
import com.mingdao.agent.core.spi.Plugin;
import com.mingdao.agent.core.spi.PluginContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 插件管理器 — 负责插件的发现、加载、生命周期管理
 */
@Slf4j
@Component
public class PluginManager {

    private final ApplicationContext applicationContext;
    private final PluginConfigStore configStore;
    private final Map<String, LoadedPlugin> loadedPlugins = new ConcurrentHashMap<>();

    @Autowired
    public PluginManager(ApplicationContext applicationContext, PluginConfigStore configStore) {
        this.applicationContext = applicationContext;
        this.configStore = configStore;
    }

    /**
     * 启动时自动扫描并加载所有 Plugin 实现
     */
    @PostConstruct
    public void discoverAndLoadPlugins() {
        Map<String, Plugin> pluginBeans = applicationContext.getBeansOfType(Plugin.class);
        for (Map.Entry<String, Plugin> entry : pluginBeans.entrySet()) {
            String beanName = entry.getKey();
            Plugin plugin = entry.getValue();
            try {
                LoadedPlugin loaded = new LoadedPlugin(plugin, beanName);
                loadedPlugins.put(plugin.getPluginId(), loaded);
                log.info("发现并加载插件: {} ({}) v{}", plugin.getPluginName(), plugin.getPluginId(), plugin.getVersion());
            } catch (Exception e) {
                log.error("插件加载失败: {}", beanName, e);
            }
        }
        log.info("共加载 {} 个插件", loadedPlugins.size());
    }

    /**
     * 激活所有已启用的插件
     */
    public void activateAll(PluginContext context) {
        for (Map.Entry<String, LoadedPlugin> entry : loadedPlugins.entrySet()) {
            String pluginId = entry.getKey();
            LoadedPlugin loaded = entry.getValue();
            boolean enabled = configStore.isEnabled(pluginId);
            if (enabled) {
                try {
                    loaded.plugin.onActivate(context);
                    loaded.status = PluginStatus.ENABLED;
                    log.info("插件已激活: {}", pluginId);
                } catch (Exception e) {
                    loaded.status = PluginStatus.ERROR;
                    log.error("插件激活失败: {}", pluginId, e);
                }
            } else {
                loaded.status = PluginStatus.DISABLED;
            }
        }
    }

    public Optional<LoadedPlugin> getPlugin(String pluginId) {
        return Optional.ofNullable(loadedPlugins.get(pluginId));
    }

    public List<LoadedPlugin> getAllPlugins() {
        return List.copyOf(loadedPlugins.values());
    }

    public void togglePlugin(String pluginId) {
        LoadedPlugin loaded = loadedPlugins.get(pluginId);
        if (loaded == null) {
            throw new IllegalArgumentException("插件不存在: " + pluginId);
        }
        boolean currentlyEnabled = configStore.isEnabled(pluginId);
        configStore.setEnabled(pluginId, !currentlyEnabled);
        loaded.status = !currentlyEnabled ? PluginStatus.ENABLED : PluginStatus.DISABLED;
    }

    /**
     * 已加载插件的包装类
     */
    public static class LoadedPlugin {
        public final Plugin plugin;
        public final String beanName;
        public volatile PluginStatus status = PluginStatus.DISABLED;

        public LoadedPlugin(Plugin plugin, String beanName) {
            this.plugin = plugin;
            this.beanName = beanName;
        }
    }
}
