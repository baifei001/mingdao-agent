package com.mingdao.agent.core.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.mingdao.agent.common.constant.MingdaoApiConst;
import com.mingdao.agent.common.exception.MingdaoApiException;
import lombok.extern.slf4j.Slf4j;

/**
 * 明道云 API 调用封装 — 支持多实例、多凭证的 API 调用
 */
@Slf4j
public class MingdaoApiCall {

    private final MingdaoApiClient client;

    public MingdaoApiCall(MingdaoApiClient client) {
        this.client = client;
    }

    // ==================== 应用管理 ====================

    public JsonNode listApps() throws MingdaoApiException {
        return client.get(MingdaoApiConst.APP_LIST, null);
    }

    public JsonNode getApp(String appId) throws MingdaoApiException {
        // 明道云V3 API的 /v3/app 端点返回当前AppKey对应的应用信息，不需要appId参数
        return client.get(MingdaoApiConst.APP_INFO, null);
    }

    public JsonNode listWorksheets(String appId) throws MingdaoApiException {
        return client.post(MingdaoApiConst.WORKSHEET_LIST, new java.util.HashMap<>());
    }

    // ==================== 工作表管理 ====================

    public JsonNode getWorksheet(String worksheetId) throws MingdaoApiException {
        return client.get(String.format(MingdaoApiConst.WORKSHEET_DETAIL, worksheetId), null);
    }

    public JsonNode createWorksheet(JsonNode worksheetData) throws MingdaoApiException {
        return client.post(MingdaoApiConst.WORKSHEET_CREATE, worksheetData);
    }

    public JsonNode updateWorksheet(String worksheetId, JsonNode worksheetData) throws MingdaoApiException {
        return client.put(String.format(MingdaoApiConst.WORKSHEET_UPDATE, worksheetId), worksheetData);
    }

    public JsonNode deleteWorksheet(String worksheetId) throws MingdaoApiException {
        return client.delete(String.format(MingdaoApiConst.WORKSHEET_DELETE, worksheetId));
    }

    // ==================== 字段管理 ====================

    public JsonNode listFields(String worksheetId) throws MingdaoApiException {
        return client.get(String.format(MingdaoApiConst.FIELD_LIST, worksheetId), null);
    }

    public JsonNode createField(String worksheetId, JsonNode fieldData) throws MingdaoApiException {
        // 明道云 V3 API 使用 PUT 方法创建字段
        return client.put(String.format(MingdaoApiConst.FIELD_CREATE, worksheetId), fieldData);
    }

    public JsonNode updateField(String worksheetId, String fieldId, JsonNode fieldData) throws MingdaoApiException {
        return client.put(String.format(MingdaoApiConst.FIELD_UPDATE, worksheetId, fieldId), fieldData);
    }

    public JsonNode deleteField(String worksheetId, String fieldId) throws MingdaoApiException {
        return client.delete(String.format(MingdaoApiConst.FIELD_DELETE, worksheetId, fieldId));
    }

    // ==================== 视图管理 ====================

    public JsonNode listViews(String worksheetId) throws MingdaoApiException {
        return client.get(String.format(MingdaoApiConst.VIEW_LIST, worksheetId), null);
    }

    public JsonNode getView(String viewId) throws MingdaoApiException {
        return client.get(String.format(MingdaoApiConst.VIEW_DETAIL, viewId), null);
    }

    // ==================== 记录管理 ====================

    public JsonNode listRecords(String worksheetId) throws MingdaoApiException {
        return client.get(String.format(MingdaoApiConst.RECORD_LIST, worksheetId), null);
    }

    public JsonNode createRecord(String worksheetId, JsonNode recordData) throws MingdaoApiException {
        return client.post(String.format(MingdaoApiConst.RECORD_CREATE, worksheetId), recordData);
    }

    public JsonNode batchCreateRecords(String worksheetId, JsonNode recordsData) throws MingdaoApiException {
        return client.post(String.format(MingdaoApiConst.RECORD_BATCH_CREATE, worksheetId), recordsData);
    }
}
