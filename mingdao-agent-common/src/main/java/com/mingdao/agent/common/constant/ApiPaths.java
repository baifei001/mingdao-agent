package com.mingdao.agent.common.constant;

/**
 * REST API path constants.
 */
public final class ApiPaths {

    private ApiPaths() {}

    public static final String API_PREFIX = "/api/v1";

    // Plugin management
    public static final String PLUGINS = API_PREFIX + "/plugins";
    public static final String PLUGIN_CONFIG = API_PREFIX + "/plugins/{pluginId}/config";
    public static final String PLUGIN_TOGGLE = API_PREFIX + "/plugins/{pluginId}/toggle";

    // Credential management
    public static final String CREDENTIALS = API_PREFIX + "/credentials";
    public static final String CREDENTIAL_BY_ID = API_PREFIX + "/credentials/{id}";

    // Migration
    public static final String MIGRATION_ANALYZE = API_PREFIX + "/migration/analyze";
    public static final String MIGRATION_EXECUTE = API_PREFIX + "/migration/execute";
    public static final String MIGRATION_STATUS = API_PREFIX + "/migration/{taskId}/status";
    public static final String MIGRATION_CANCEL = API_PREFIX + "/migration/{taskId}/cancel";
    public static final String MIGRATION_HISTORY = API_PREFIX + "/migration/history";
    public static final String MIGRATION_PROGRESS = API_PREFIX + "/migration/progress/{taskId}";

    // MCP
    public static final String MCP_ENDPOINT = API_PREFIX + "/mcp";
    public static final String MCP_TOOLS = API_PREFIX + "/mcp/tools";

    // Health
    public static final String HEALTH = API_PREFIX + "/health";
}
