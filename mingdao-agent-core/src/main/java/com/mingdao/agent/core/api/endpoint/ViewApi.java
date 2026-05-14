package com.mingdao.agent.core.api.endpoint;

import com.fasterxml.jackson.databind.JsonNode;
import com.mingdao.agent.common.constant.MingdaoApiConst;
import com.mingdao.agent.common.exception.MingdaoApiException;
import com.mingdao.agent.core.api.MingdaoApiClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 视图管理 API 端点
 */
@Slf4j
@Component
public class ViewApi {

    private final MingdaoApiClient apiClient;

    @Autowired
    public ViewApi(MingdaoApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public JsonNode listViews(String worksheetId) throws MingdaoApiException {
        return apiClient.get(String.format(MingdaoApiConst.VIEW_LIST, worksheetId), null);
    }

    public JsonNode getView(String viewId) throws MingdaoApiException {
        return apiClient.get(String.format(MingdaoApiConst.VIEW_DETAIL, viewId), null);
    }
}
