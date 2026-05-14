package com.mingdao.agent.capability.tool;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.mingdao.agent.core.api.endpoint.RecordApi;
import com.mingdao.agent.core.spi.McpTool;
import com.mingdao.agent.core.spi.McpToolContext;
import com.mingdao.agent.core.spi.McpToolResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 记录管理 MCP 工具
 */
@Slf4j
@Component
public class RecordManagementTool implements McpTool {

    private final RecordApi recordApi;
    private final ObjectMapper objectMapper;

    @Autowired
    public RecordManagementTool(RecordApi recordApi, ObjectMapper objectMapper) {
        this.recordApi = recordApi;
        this.objectMapper = objectMapper;
    }

    @Override
    public String getName() {
        return "record_management";
    }

    @Override
    public String getDescription() {
        return "管理记录：获取记录列表、创建记录、批量创建记录";
    }

    @Override
    public JsonNode getInputSchema() {
        ObjectNode schema = objectMapper.createObjectNode();
        schema.put("type", "object");
        ObjectNode props = objectMapper.createObjectNode();

        ObjectNode actionProp = objectMapper.createObjectNode();
        actionProp.put("type", "string");
        actionProp.put("description", "操作类型: list_records, create_record, batch_create");
        actionProp.put("enum", objectMapper.createArrayNode()
                .add("list_records").add("create_record").add("batch_create"));
        props.set("action", actionProp);

        ObjectNode worksheetIdProp = objectMapper.createObjectNode();
        worksheetIdProp.put("type", "string");
        worksheetIdProp.put("description", "工作表 ID");
        props.set("worksheetId", worksheetIdProp);

        ObjectNode dataProp = objectMapper.createObjectNode();
        dataProp.put("type", "object");
        dataProp.put("description", "记录数据");
        props.set("data", dataProp);

        ObjectNode pageSizeProp = objectMapper.createObjectNode();
        pageSizeProp.put("type", "integer");
        pageSizeProp.put("description", "每页条数（list_records 时，默认 20）");
        props.set("pageSize", pageSizeProp);

        ObjectNode pageNumProp = objectMapper.createObjectNode();
        pageNumProp.put("type", "integer");
        pageNumProp.put("description", "页码（list_records 时，默认 1）");
        props.set("pageNum", pageNumProp);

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
                case "list_records" -> {
                    int pageSize = arguments.has("pageSize") ? arguments.get("pageSize").asInt() : 20;
                    int pageNum = arguments.has("pageNum") ? arguments.get("pageNum").asInt() : 1;
                    result = recordApi.listRecords(worksheetId, pageSize, pageNum);
                }
                case "create_record" -> {
                    JsonNode data = arguments.get("data");
                    if (data == null) return McpToolResult.error("缺少 data 参数");
                    result = recordApi.createRecord(worksheetId, data);
                }
                case "batch_create" -> {
                    JsonNode data = arguments.get("data");
                    if (data == null) return McpToolResult.error("缺少 data 参数");
                    result = recordApi.batchCreateRecords(worksheetId, data);
                }
                default -> {
                    return McpToolResult.error("未知操作: " + action);
                }
            }

            return McpToolResult.success(result);
        } catch (Exception e) {
            log.error("记录管理工具执行失败", e);
            return McpToolResult.error("执行失败: " + e.getMessage());
        }
    }
}
