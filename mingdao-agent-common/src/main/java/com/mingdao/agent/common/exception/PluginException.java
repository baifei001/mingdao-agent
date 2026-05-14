package com.mingdao.agent.common.exception;

import com.mingdao.agent.common.enums.ErrorCode;
import lombok.Getter;

/**
 * Plugin-specific exception.
 */
@Getter
public class PluginException extends RuntimeException {

    private final ErrorCode errorCode;
    private final String pluginId;

    public PluginException(String pluginId, ErrorCode errorCode, String message) {
        super(message);
        this.pluginId = pluginId;
        this.errorCode = errorCode;
    }

    public PluginException(String pluginId, ErrorCode errorCode, Throwable cause) {
        super(errorCode.getMessage(), cause);
        this.pluginId = pluginId;
        this.errorCode = errorCode;
    }
}
