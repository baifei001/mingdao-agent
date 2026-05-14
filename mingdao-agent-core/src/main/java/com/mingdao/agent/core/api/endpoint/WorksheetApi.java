package com.mingdao.agent.core.api.endpoint;

import com.fasterxml.jackson.databind.JsonNode;
import com.mingdao.agent.common.constant.MingdaoApiConst;
import com.mingdao.agent.common.exception.MingdaoApiException;
import com.mingdao.agent.core.api.MingdaoApiClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 工作表管理 API 端点
 */
@Slf4j
@Component
public class WorksheetApi {

    private final MingdaoApiClient apiClient;

    @Autowired
    public WorksheetApi(MingdaoApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public JsonNode getWorksheet(String worksheetId) throws MingdaoApiException {
        return apiClient.get(String.format(MingdaoApiConst.WORKSHEET_DETAIL, worksheetId), null);
    }

    public JsonNode getFields(String worksheetId) throws MingdaoApiException {
        return apiClient.get(String.format(MingdaoApiConst.FIELD_LIST, worksheetId), null);
    }

    public JsonNode createWorksheet(JsonNode worksheetData) throws MingdaoApiException {
        return apiClient.post(MingdaoApiConst.WORKSHEET_CREATE, worksheetData);
    }

    public JsonNode deleteWorksheet(String worksheetId) throws MingdaoApiException {
        return apiClient.delete(String.format(MingdaoApiConst.WORKSHEET_DELETE, worksheetId));
    }

    public JsonNode createField(String worksheetId, JsonNode fieldData) throws MingdaoApiException {
        return apiClient.post(String.format(MingdaoApiConst.FIELD_CREATE, worksheetId), fieldData);
    }

    public JsonNode updateField(String worksheetId, String fieldId, JsonNode fieldData) throws MingdaoApiException {
        return apiClient.put(String.format(MingdaoApiConst.FIELD_UPDATE, worksheetId, fieldId), fieldData);
    }
}
