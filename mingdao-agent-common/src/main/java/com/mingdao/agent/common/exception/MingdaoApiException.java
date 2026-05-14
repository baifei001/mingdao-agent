package com.mingdao.agent.common.exception;

import com.mingdao.agent.common.enums.ErrorCode;
import lombok.Getter;

/**
 * Mingdao API call exception.
 */
@Getter
public class MingdaoApiException extends RuntimeException {

    private final ErrorCode errorCode;
    private final int httpStatusCode;
    private final String apiResponse;

    public MingdaoApiException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
        this.httpStatusCode = -1;
        this.apiResponse = null;
    }

    public MingdaoApiException(ErrorCode errorCode, String message, int httpStatusCode, String apiResponse) {
        super(message);
        this.errorCode = errorCode;
        this.httpStatusCode = httpStatusCode;
        this.apiResponse = apiResponse;
    }

    public MingdaoApiException(ErrorCode errorCode, Throwable cause) {
        super(errorCode.getMessage(), cause);
        this.errorCode = errorCode;
        this.httpStatusCode = -1;
        this.apiResponse = null;
    }

    public MingdaoApiException(ErrorCode errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
        this.httpStatusCode = -1;
        this.apiResponse = null;
    }
}
