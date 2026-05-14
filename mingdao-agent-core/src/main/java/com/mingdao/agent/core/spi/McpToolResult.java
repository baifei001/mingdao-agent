package com.mingdao.agent.core.spi;

import com.fasterxml.jackson.databind.JsonNode;

/**
 * MCP tool execution result.
 */
public record McpToolResult(boolean success, String message, JsonNode data) {

    public static McpToolResult success(String message, JsonNode data) {
        return new McpToolResult(true, message, data);
    }

    public static McpToolResult success(JsonNode data) {
        return new McpToolResult(true, "success", data);
    }

    public static McpToolResult error(String message) {
        return new McpToolResult(false, message, null);
    }
}
