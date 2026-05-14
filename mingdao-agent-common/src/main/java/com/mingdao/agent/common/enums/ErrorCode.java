package com.mingdao.agent.common.enums;

import lombok.Getter;

/**
 * Error code definitions.
 */
@Getter
public enum ErrorCode {

    SUCCESS(0, "success"),
    SYSTEM_ERROR(-1, "system error"),
    PARAM_INVALID(1001, "invalid parameter"),
    NOT_FOUND(1002, "resource not found"),
    PLUGIN_NOT_FOUND(2001, "plugin not found"),
    PLUGIN_LOAD_FAILED(2002, "plugin load failed"),
    PLUGIN_CONFIG_ERROR(2003, "plugin config error"),
    MCP_TOOL_NOT_FOUND(3001, "MCP tool not found"),
    MCP_EXECUTION_ERROR(3002, "MCP tool execution error"),
    CREDENTIAL_NOT_FOUND(4001, "credential not found"),
    CREDENTIAL_DECRYPT_FAILED(4002, "credential decryption failed"),
    CREDENTIAL_ERROR(4003, "credential error"),
    MINGDAO_API_ERROR(5001, "Mingdao API call error"),
    MINGDAO_API_AUTH_FAILED(5002, "Mingdao API authentication failed"),
    MINGDAO_API_RATE_LIMIT(5003, "Mingdao API rate limit exceeded"),
    MIGRATION_FAILED(6001, "migration failed"),
    MIGRATION_ROLLBACK_FAILED(6002, "migration rollback failed"),
    MIGRATION_CONFLICT(6003, "migration conflict - table name already exists");

    private final int code;
    private final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }
}
