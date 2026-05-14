package com.mingdao.agent.web.handler;

import com.mingdao.agent.common.dto.ApiResponse;
import com.mingdao.agent.common.enums.ErrorCode;
import com.mingdao.agent.common.exception.BusinessException;
import com.mingdao.agent.common.exception.MingdaoApiException;
import com.mingdao.agent.common.exception.PluginException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理器
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<Void> handleBusinessException(BusinessException e) {
        log.warn("业务异常: {}", e.getMessage());
        return ApiResponse.error(e.getErrorCode().getCode(), e.getMessage());
    }

    @ExceptionHandler(PluginException.class)
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<Void> handlePluginException(PluginException e) {
        log.error("插件异常 [{}]: {}", e.getPluginId(), e.getMessage(), e);
        return ApiResponse.error(e.getErrorCode().getCode(), e.getMessage());
    }

    @ExceptionHandler(MingdaoApiException.class)
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<Void> handleMingdaoApiException(MingdaoApiException e) {
        log.error("明道云 API 异常: {}", e.getMessage(), e);
        return ApiResponse.error(e.getErrorCode().getCode(), e.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResponse<Void> handleIllegalArgument(IllegalArgumentException e) {
        log.warn("参数无效: {}", e.getMessage());
        return ApiResponse.error(ErrorCode.PARAM_INVALID.getCode(), e.getMessage());
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ApiResponse<Void> handleException(Exception e) {
        log.error("未预期异常", e);
        return ApiResponse.error(ErrorCode.SYSTEM_ERROR.getCode(), "Internal server error");
    }
}
