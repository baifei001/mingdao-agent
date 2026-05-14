package com.mingdao.agent.core.mcp;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * MCP JSON-RPC 消息模型
 */
public class McpMessage {

    private final String jsonrpc = "2.0";
    private String method;
    private JsonNode params;
    private Object id;
    private JsonNode result;
    private McpError error;

    public McpMessage() {}

    public McpMessage(String method, JsonNode params, Object id) {
        this.method = method;
        this.params = params;
        this.id = id;
    }

    public static McpMessage request(String method, JsonNode params) {
        return new McpMessage(method, params, 1);
    }

    public static McpMessage result(Object id, JsonNode result) {
        McpMessage msg = new McpMessage();
        msg.id = id;
        msg.result = result;
        return msg;
    }

    public static McpMessage error(Object id, int code, String message) {
        McpMessage msg = new McpMessage();
        msg.id = id;
        msg.error = new McpError(code, message);
        return msg;
    }

    public String getMethod() { return method; }
    public void setMethod(String method) { this.method = method; }
    public JsonNode getParams() { return params; }
    public void setParams(JsonNode params) { this.params = params; }
    public Object getId() { return id; }
    public void setId(Object id) { this.id = id; }
    public JsonNode getResult() { return result; }
    public McpError getError() { return error; }

    public String toJson(ObjectMapper mapper) {
        try {
            return mapper.writeValueAsString(this);
        } catch (Exception e) {
            throw new RuntimeException("序列化 MCP 消息失败", e);
        }
    }

    public record McpError(int code, String message) {}
}
