package com.mingdao.agent.core.spi;

import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.List;

/**
 * Plugin configuration schema. Describes what config fields a plugin supports.
 */
public record PluginConfig(
        List<ConfigField> fields,
        ObjectNode defaults
) {

    public record ConfigField(
            String key,
            String label,
            ConfigFieldType type,
            String description,
            boolean required,
            List<String> options
    ) {}

    public enum ConfigFieldType {
        TEXT, PASSWORD, NUMBER, BOOLEAN, SELECT, TEXTAREA
    }

    public static PluginConfig empty() {
        return new PluginConfig(List.of(), null);
    }
}
