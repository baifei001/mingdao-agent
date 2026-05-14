package com.mingdao.agent.capability.tool;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.mingdao.agent.core.api.endpoint.ViewApi;
import com.mingdao.agent.core.spi.McpTool;
import com.mingdao.agent.core.spi.McpToolContext;
import com.mingdao.agent.core.spi.McpToolResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 视图管理 MCP 工具
 */
@Slf4j
@Component
public class ViewManagementTool implements McpTool {

    private final ViewApi viewApi;
    private final ObjectMapper objectMapper;

    @Autowired
    public ViewManagementTool(ViewApi viewApi, ObjectMapper objectMapper) {
        this.viewApi = viewApi;
        this.objectMapper = objectMapper;
    }

    @Override
    public String getName() {
        return "view_management";
    }

    @Override
    public String getDescription() {
        return "管理视图：获取工作表的视图列表、视图详情";
    }

    @Override
    public JsonNode getInputSchema() {
        ObjectNode schema = objectMapper.createObjectNode();
        schema.put("type", "object");
        ObjectNode props = objectMapper.createObjectNode();

        ObjectNode actionProp = objectMapper.createObjectNode();
        actionProp.put("type", "string");
        actionProp.put("description", "操作类型: list_views, get_view");
        actionProp.put("enum", objectMapper.createArrayNode().add("list_views").add("get_view"));
        props.set("action", actionProp);

        ObjectNode worksheetIdProp = objectMapper.createObjectNode();
        worksheetIdProp.put("type", "string");
        worksheetIdProp.put("description", "工作表 ID（list_views 时必填）");
        props.set("worksheetId", worksheetIdProp);

        ObjectNode viewIdProp = objectMapper.createObjectNode();
        viewIdProp.put("type", "string");
        viewIdProp.put("description", "视图 ID（get_view 时必填）");
        props.set("viewId", viewIdProp);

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
                case "list_views" -> {
                    String worksheetId = arguments.has("worksheetId") ? arguments.get("worksheetId").asText() : null;
                    if (worksheetId == null) return McpToolResult.error("缺少 worksheetId 参数");
                    result = viewApi.listViews(worksheetId);
                }
                case "get_view" -> {
                    String viewId = arguments.has("viewId") ? arguments.get("viewId").asText() : null;
                    if (viewId == null) return McpToolResult.error("缺少 viewId 参数");
                    result = viewApi.getView(viewId);
                }
                default -> {
                    return McpToolResult.error("未知操作: " + action);
                }
            }

            return McpToolResult.success(result);
        } catch (Exception e) {
            log.error("视图管理工具执行失败", e);
            return McpToolResult.error("执行失败: " + e.getMessage());
        }
    }
}
