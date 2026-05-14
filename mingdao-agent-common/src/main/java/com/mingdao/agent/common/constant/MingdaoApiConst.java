package com.mingdao.agent.common.constant;

/**
 * Mingdao OpenAPI endpoint constants.
 */
public final class MingdaoApiConst {

    private MingdaoApiConst() {}

    public static final String DEFAULT_BASE_URL = "https://your-instance.mingdaoyun.cn";

    // 认证头
    public static final String APP_KEY_HEADER = "App-Key";
    public static final String TIMESTAMP_HEADER = "Timestamp";
    public static final String SIGN_HEADER = "Sign";

    // App endpoints
    public static final String APP_LIST = "/api/v1/app/list";
    public static final String APP_DETAIL = "/api/v1/app/%s";

    // Worksheet endpoints
    public static final String WORKSHEET_LIST = "/api/v1/app/%s/worksheets";
    public static final String WORKSHEET_DETAIL = "/api/v1/worksheet/%s";
    public static final String WORKSHEET_CREATE = "/api/v1/worksheet";
    public static final String WORKSHEET_DELETE = "/api/v1/worksheet/%s";

    // Field endpoints
    public static final String FIELD_LIST = "/api/v1/worksheet/%s/fields";
    public static final String FIELD_CREATE = "/api/v1/worksheet/%s/field";
    public static final String FIELD_UPDATE = "/api/v1/worksheet/%s/field/%s";
    public static final String FIELD_DELETE = "/api/v1/worksheet/%s/field/%s";

    // View endpoints
    public static final String VIEW_LIST = "/api/v1/worksheet/%s/views";
    public static final String VIEW_DETAIL = "/api/v1/view/%s";

    // Record endpoints
    public static final String RECORD_LIST = "/api/v1/worksheet/%s/records";
    public static final String RECORD_CREATE = "/api/v1/worksheet/%s/record";
    public static final String RECORD_BATCH_CREATE = "/api/v1/worksheet/%s/records";
}
