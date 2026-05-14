package com.mingdao.agent.core.spi;

import java.util.List;

/**
 * Frontend metadata for a plugin — declares routes and menu items for the Vue frontend.
 */
public record PluginFrontendMetadata(
        String basePath,
        List<PluginRoute> routes,
        PluginMenuItem menuItem
) {

    public record PluginRoute(
            String path,
            String component,
            String name,
            boolean hidden
    ) {}

    public record PluginMenuItem(
            String title,
            String icon,
            int order,
            List<PluginMenuItem> children
    ) {
        public static PluginMenuItem of(String title, String icon, int order) {
            return new PluginMenuItem(title, icon, order, List.of());
        }
    }
}
