package com.mingdao.agent.capability.tool;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.mingdao.agent.core.api.endpoint.AppApi;
import com.mingdao.agent.core.spi.McpTool;
import com.mingdao.agent.core.spi.McpToolContext;
import com.mingdao.agent.core.spi.McpToolResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 应用管理 MCP 工具 — 获取应用列表、应用详情
 */
@Slf4j
@Component
public class AppManagementTool implements McpTool {

    private final AppApi appApi;
    private final ObjectMapper objectMapper;

    @Autowired
    public AppManagementTool(AppApi appApi, ObjectMapper objectMapper) {
        this.appApi = appApi;
        this.objectMapper = objectMapper;
    }

    @Override
    public String getName() {
        return "app_management";
    }

    @Override
    public String getDescription() {
        return "管理明道云应用：获取应用列表、应用详情、应用下的工作表列表";
    }

    @Override
    public JsonNode getInputSchema() {
        ObjectNode schema = objectMapper.createObjectNode();
        schema.put("type", "object");
        ObjectNode props = objectMapper.createObjectNode();

        ObjectNode actionProp = objectMapper.createObjectNode();
        actionProp.put("type", "string");
        actionProp.put("description", "操作类型: list_apps, get_app, list_worksheets");
        actionProp.put("enum", objectMapper.createArrayNode().add("list_apps").add("get_app").add("list_worksheets"));
        props.set("action", actionProp);

        ObjectNode appIdProp = objectMapper.createObjectNode();
        appIdProp.put("type", "string");
        appIdProp.put("description", "应用 ID（get_app 和 list_worksheets 时必填）");
        props.set("appId", appIdProp);

        schema.set("properties", props);

        ArrayNode required = objectMapper.createArrayNode();
        required.add("action");
        schema.set("required", required);

        return schema;
    }

    @Override
    public McpToolResult execute(McpToolContext context, JsonNode arguments) {
        try {
            String action = arguments.get("action").asText();
            JsonNode result;

            switch (action) {
                case "list_apps" -> result = appApi.listApps();
                case "get_app" -> {
                    String appId = arguments.has("appId") ? arguments.get("appId").asText() : null;
                    if (appId == null) return McpToolResult.error("缺少 appId 参数");
                    result = appApi.getApp(appId);
                }
                case "list_worksheets" -> {
                    String appId = arguments.has("appId") ? arguments.get("appId").asText() : null;
                    if (appId == null) return McpToolResult.error("缺少 appId 参数");
                    result = appApi.listWorksheets(appId);
                }
                default -> {
                    return McpToolResult.error("未知操作: " + action);
                }
            }

            return McpToolResult.success(result);
        } catch (Exception e) {
            log.error("应用管理工具执行失败", e);
            return McpToolResult.error("执行失败: " + e.getMessage());
        }
    }
}
