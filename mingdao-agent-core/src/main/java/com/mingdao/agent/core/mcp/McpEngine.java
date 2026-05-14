package com.mingdao.agent.core.mcp;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.mingdao.agent.common.enums.ErrorCode;
import com.mingdao.agent.common.exception.BusinessException;
import com.mingdao.agent.core.spi.McpTool;
import com.mingdao.agent.core.spi.McpToolContext;
import com.mingdao.agent.core.spi.McpToolResult;
import lombok.extern.slf4j.Slf4j;

/**
 * MCP 协议引擎 — 处理 JSON-RPC 请求，路由到对应的 MCP 工具
 */
@Slf4j
public class McpEngine {

    private final java.util.Map<String, McpTool> toolRegistry = new java.util.concurrent.ConcurrentHashMap<>();
    private final ObjectMapper objectMapper;

    public McpEngine(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public void registerTool(McpTool tool) {
        String key = tool.getName();
        toolRegistry.put(key, tool);
        log.debug("注册 MCP 工具: {}", key);
    }

    public void unregisterTool(String toolName) {
        toolRegistry.remove(toolName);
    }

    public java.util.List<McpTool> getRegisteredTools() {
        return new java.util.ArrayList<>(toolRegistry.values());
    }

    /**
     * 处理 MCP JSON-RPC 请求
     */
    public McpMessage handleRequest(McpMessage request, McpToolContext context) {
        try {
            String method = request.getMethod();
            JsonNode params = request.getParams();

            if ("tools/list".equals(method)) {
                return handleToolsList(request);
            } else if ("tools/call".equals(method)) {
                return handleToolsCall(request, params, context);
            } else {
                return McpMessage.error(request.getId(), -32601, "方法不存在: " + method);
            }
        } catch (Exception e) {
            log.error("MCP 请求处理失败", e);
            return McpMessage.error(request.getId(), -32603, "内部错误: " + e.getMessage());
        }
    }

    private McpMessage handleToolsList(McpMessage request) {
        ObjectNode result = objectMapper.createObjectNode();
        var toolsArray = objectMapper.createArrayNode();
        for (McpTool tool : toolRegistry.values()) {
            ObjectNode toolNode = objectMapper.createObjectNode();
            toolNode.put("name", tool.getName());
            toolNode.put("description", tool.getDescription());
            toolNode.set("inputSchema", tool.getInputSchema());
            toolsArray.add(toolNode);
        }
        result.set("tools", toolsArray);
        return McpMessage.result(request.getId(), result);
    }

    private McpMessage handleToolsCall(McpMessage request, JsonNode params, McpToolContext context) {
        String toolName = params.has("name") ? params.get("name").asText() : null;
        JsonNode arguments = params.has("arguments") ? params.get("arguments") : objectMapper.createObjectNode();

        if (toolName == null || toolName.isBlank()) {
            return McpMessage.error(request.getId(), -32602, "缺少工具名称");
        }

        McpTool tool = toolRegistry.get(toolName);
        if (tool == null) {
            return McpMessage.error(request.getId(), -32602, "工具不存在: " + toolName);
        }

        log.info("执行 MCP 工具: {}", toolName);
        McpToolResult result = tool.execute(context, arguments);

        ObjectNode resultNode = objectMapper.createObjectNode();
        resultNode.put("content", result.message());
        if (result.data() != null) {
            resultNode.set("data", result.data());
        }
        resultNode.put("isError", !result.success());
        return McpMessage.result(request.getId(), resultNode);
    }
}
