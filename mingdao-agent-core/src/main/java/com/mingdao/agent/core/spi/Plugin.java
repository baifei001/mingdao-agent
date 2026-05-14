package com.mingdao.agent.core.spi;

import java.util.List;

/**
 * Core plugin interface. Every plugin must implement this.
 * Plugins are auto-discovered via Spring ApplicationContext at startup.
 */
public interface Plugin {

    /** Unique plugin ID (e.g., "migration") */
    String getPluginId();

    /** Display name */
    String getPluginName();

    /** Semantic version */
    String getVersion();

    /** Plugin description */
    String getDescription();

    /** Author */
    String getAuthor();

    /** Declare MCP tools this plugin provides */
    List<McpTool> getTools();

    /** Plugin configuration schema */
    PluginConfig getPluginConfig();

    /** Lifecycle: called once after plugin is loaded */
    default void onActivate(PluginContext context) {}

    /** Lifecycle: called when plugin is disabled */
    default void onDeactivate() {}

    /** Lifecycle: called on application shutdown */
    default void onShutdown() {}

    /** Declare frontend route/menu metadata (JSON consumed by frontend) */
    default PluginFrontendMetadata getFrontendMetadata() { return null; }
}
