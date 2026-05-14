package com.mingdao.agent.core.api.endpoint;

import com.fasterxml.jackson.databind.JsonNode;
import com.mingdao.agent.common.constant.MingdaoApiConst;
import com.mingdao.agent.common.exception.MingdaoApiException;
import com.mingdao.agent.core.api.MingdaoApiClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 记录管理 API 端点
 */
@Slf4j
@Component
public class RecordApi {

    private final MingdaoApiClient apiClient;

    @Autowired
    public RecordApi(MingdaoApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public JsonNode listRecords(String worksheetId, int pageSize, int pageNum) throws MingdaoApiException {
        java.util.Map<String, String> params = new java.util.HashMap<>();
        params.put("pageSize", String.valueOf(pageSize));
        params.put("pageNum", String.valueOf(pageNum));
        return apiClient.get(String.format(MingdaoApiConst.RECORD_LIST, worksheetId), params);
    }

    public JsonNode createRecord(String worksheetId, JsonNode recordData) throws MingdaoApiException {
        return apiClient.post(String.format(MingdaoApiConst.RECORD_CREATE, worksheetId), recordData);
    }

    public JsonNode batchCreateRecords(String worksheetId, JsonNode recordsData) throws MingdaoApiException {
        return apiClient.post(String.format(MingdaoApiConst.RECORD_BATCH_CREATE, worksheetId), recordsData);
    }
}
