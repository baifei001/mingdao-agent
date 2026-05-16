package com.mingdao.agent.common.constant;

/**
 * Mingdao OpenAPI endpoint constants.
 */
public final class MingdaoApiConst {

    private MingdaoApiConst() {}

    public static final String DEFAULT_BASE_URL = "https://api.mingdao.com";

    // 认证头
    public static final String APP_KEY_HEADER = "HAP-Appkey";
    public static final String SIGN_HEADER = "HAP-Sign";

    // App endpoints (V3)
    public static final String APP_LIST = "/v3/app";
    public static final String APP_INFO = "/v3/app";
    public static final String APP_DETAIL = "/v3/app/%s";
    public static final String WORKSHEET_LIST = "/v3/app/worksheets/list";
    public static final String WORKSHEET_DETAIL = "/v3/app/worksheets/%s";
    public static final String WORKSHEET_CREATE = "/v3/app/worksheets";
    public static final String WORKSHEET_UPDATE = "/v3/app/worksheets/%s";
    public static final String WORKSHEET_DELETE = "/v3/app/worksheets/%s";

    // Field endpoints (V3)
    public static final String FIELD_LIST = "/v3/app/worksheets/%s/fields";
    public static final String FIELD_CREATE = "/v3/app/worksheets/%s/fields";
    public static final String FIELD_UPDATE = "/v3/app/worksheets/%s/fields/%s";
    public static final String FIELD_DELETE = "/v3/app/worksheets/%s/fields/%s";

    // View endpoints (V3)
    public static final String VIEW_LIST = "/v3/app/worksheets/%s/views";
    public static final String VIEW_DETAIL = "/v3/app/views/%s";

    // Record endpoints (V3)
    public static final String RECORD_LIST = "/v3/app/worksheets/%s/rows/list";
    public static final String RECORD_DETAIL = "/v3/app/worksheets/%s/rows/%s";
    public static final String RECORD_CREATE = "/v3/app/worksheets/%s/rows";
    public static final String RECORD_BATCH = "/v3/app/worksheets/%s/rows/batch";
    public static final String RECORD_BATCH_CREATE = "/v3/app/worksheets/%s/rows/batch";
}
