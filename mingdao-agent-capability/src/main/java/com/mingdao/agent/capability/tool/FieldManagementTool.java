package com.mingdao.agent.capability.tool;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.mingdao.agent.core.api.endpoint.FieldApi;
import com.mingdao.agent.core.spi.McpTool;
import com.mingdao.agent.core.spi.McpToolContext;
import com.mingdao.agent.core.spi.McpToolResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 字段管理 MCP 工具
 */
@Slf4j
@Component
public class FieldManagementTool implements McpTool {

    private final FieldApi fieldApi;
    private final ObjectMapper objectMapper;

    @Autowired
    public FieldManagementTool(FieldApi fieldApi, ObjectMapper objectMapper) {
        this.fieldApi = fieldApi;
        this.objectMapper = objectMapper;
    }

    @Override
    public String getName() {
        return "field_management";
    }

    @Override
    public String getDescription() {
        return "管理字段：获取字段列表、创建字段、更新字段、删除字段";
    }

    @Override
    public JsonNode getInputSchema() {
        ObjectNode schema = objectMapper.createObjectNode();
        schema.put("type", "object");
        ObjectNode props = objectMapper.createObjectNode();

        ObjectNode actionProp = objectMapper.createObjectNode();
        actionProp.put("type", "string");
        actionProp.put("description", "操作类型: list_fields, create_field, update_field, delete_field");
        actionProp.put("enum", objectMapper.createArrayNode()
                .add("list_fields").add("create_field").add("update_field").add("delete_field"));
        props.set("action", actionProp);

        ObjectNode worksheetIdProp = objectMapper.createObjectNode();
        worksheetIdProp.put("type", "string");
        worksheetIdProp.put("description", "工作表 ID");
        props.set("worksheetId", worksheetIdProp);

        ObjectNode fieldIdProp = objectMapper.createObjectNode();
        fieldIdProp.put("type", "string");
        fieldIdProp.put("description", "字段 ID（update_field 和 delete_field 时必填）");
        props.set("fieldId", fieldIdProp);

        ObjectNode dataProp = objectMapper.createObjectNode();
        dataProp.put("type", "object");
        dataProp.put("description", "字段配置数据（create_field 和 update_field 时需要）");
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
            String worksheetId = arguments.get("worksheetId").asText();
            JsonNode result;

            switch (action) {
                case "list_fields" -> result = fieldApi.listFields(worksheetId);
                case "create_field" -> {
                    JsonNode data = arguments.get("data");
                    if (data == null) return McpToolResult.error("缺少 data 参数");
                    result = fieldApi.createField(worksheetId, data);
                }
                case "update_field" -> {
                    String fieldId = arguments.has("fieldId") ? arguments.get("fieldId").asText() : null;
                    JsonNode data = arguments.get("data");
                    if (fieldId == null) return McpToolResult.error("缺少 fieldId 参数");
                    if (data == null) return McpToolResult.error("缺少 data 参数");
                    result = fieldApi.updateField(worksheetId, fieldId, data);
                }
                case "delete_field" -> {
                    String fieldId = arguments.has("fieldId") ? arguments.get("fieldId").asText() : null;
                    if (fieldId == null) return McpToolResult.error("缺少 fieldId 参数");
                    result = fieldApi.deleteField(worksheetId, fieldId);
                }
                default -> {
                    return McpToolResult.error("未知操作: " + action);
                }
            }

            return McpToolResult.success(result);
        } catch (Exception e) {
            log.error("字段管理工具执行失败", e);
            return McpToolResult.error("执行失败: " + e.getMessage());
        }
    }
}
