package com.mingdao.agent.capability.tool;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.mingdao.agent.core.api.endpoint.WorksheetApi;
import com.mingdao.agent.core.spi.McpTool;
import com.mingdao.agent.core.spi.McpToolContext;
import com.mingdao.agent.core.spi.McpToolResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 工作表管理 MCP 工具
 */
@Slf4j
@Component
public class WorksheetManagementTool implements McpTool {

    private final WorksheetApi worksheetApi;
    private final ObjectMapper objectMapper;

    @Autowired
    public WorksheetManagementTool(WorksheetApi worksheetApi, ObjectMapper objectMapper) {
        this.worksheetApi = worksheetApi;
        this.objectMapper = objectMapper;
    }

    @Override
    public String getName() {
        return "worksheet_management";
    }

    @Override
    public String getDescription() {
        return "管理工作表：获取工作表详情、字段列表、创建工作表、删除工作表";
    }

    @Override
    public JsonNode getInputSchema() {
        ObjectNode schema = objectMapper.createObjectNode();
        schema.put("type", "object");
        ObjectNode props = objectMapper.createObjectNode();

        ObjectNode actionProp = objectMapper.createObjectNode();
        actionProp.put("type", "string");
        actionProp.put("description", "操作类型: get_worksheet, get_fields, create_worksheet, delete_worksheet");
        actionProp.put("enum", objectMapper.createArrayNode()
                .add("get_worksheet").add("get_fields").add("create_worksheet").add("delete_worksheet"));
        props.set("action", actionProp);

        ObjectNode worksheetIdProp = objectMapper.createObjectNode();
        worksheetIdProp.put("type", "string");
        worksheetIdProp.put("description", "工作表 ID");
        props.set("worksheetId", worksheetIdProp);

        ObjectNode dataProp = objectMapper.createObjectNode();
        dataProp.put("type", "object");
        dataProp.put("description", "工作表配置数据（create_worksheet 时需要）");
        props.set("data", dataProp);

        schema.set("properties", props);

        ArrayNode required = objectMapper.createArrayNode();
        required.add("action");
        required.add("worksheetId");
        schema.set("required", required);

        return schema;
    }

    @Override
    public McpToolResult execute(McpToolContext context, JsonNode arguments) {
        try {
            String action = arguments.get("action").asText();
            String worksheetId = arguments.has("worksheetId") ? arguments.get("worksheetId").asText() : null;
            JsonNode result;

            switch (action) {
                case "get_worksheet" -> {
                    if (worksheetId == null) return McpToolResult.error("缺少 worksheetId 参数");
                    result = worksheetApi.getWorksheet(worksheetId);
                }
                case "get_fields" -> {
                    if (worksheetId == null) return McpToolResult.error("缺少 worksheetId 参数");
                    result = worksheetApi.getFields(worksheetId);
                }
                case "create_worksheet" -> {
                    JsonNode data = arguments.get("data");
                    if (data == null) return McpToolResult.error("缺少 data 参数");
                    result = worksheetApi.createWorksheet(data);
                }
                case "delete_worksheet" -> {
                    if (worksheetId == null) return McpToolResult.error("缺少 worksheetId 参数");
                    result = worksheetApi.deleteWorksheet(worksheetId);
                }
                default -> {
                    return McpToolResult.error("未知操作: " + action);
                }
            }

            return McpToolResult.success(result);
        } catch (Exception e) {
            log.error("工作表管理工具执行失败", e);
            return McpToolResult.error("执行失败: " + e.getMessage());
        }
    }
}
