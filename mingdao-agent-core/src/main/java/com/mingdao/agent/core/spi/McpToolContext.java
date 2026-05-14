package com.mingdao.agent.core.spi;

import com.fasterxml.jackson.databind.JsonNode;

/**
 * MCP tool execution context, providing access to credentials and properties.
 */
public class McpToolContext {

    private final String credentialId;
    private final PluginContext pluginContext;

    public McpToolContext(String credentialId, PluginContext pluginContext) {
        this.credentialId = credentialId;
        this.pluginContext = pluginContext;
    }

    public String getCredentialId() {
        return credentialId;
    }

    public java.util.Map<String, String> resolveCredential() {
        if (credentialId == null || credentialId.isBlank()) {
            return java.util.Map.of();
        }
        return pluginContext.resolveCredential(credentialId);
    }

    public PluginContext getPluginContext() {
        return pluginContext;
    }
}
