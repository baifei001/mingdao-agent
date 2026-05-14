package com.mingdao.agent.core.spi;

import com.fasterxml.jackson.databind.JsonNode;

/**
 * MCP tool interface. Each tool defines its name, description, input schema, and execution logic.
 */
public interface McpTool {

    /** Tool name (unique within its plugin) */
    String getName();

    /** Human-readable description for LLM consumption */
    String getDescription();

    /** JSON Schema describing input parameters */
    JsonNode getInputSchema();

    /** Execute the tool with given arguments */
    McpToolResult execute(McpToolContext context, JsonNode arguments);

    /** Which other tools this tool depends on (optional) */
    default java.util.List<String> getDependencies() {
        return java.util.List.of();
    }
}
