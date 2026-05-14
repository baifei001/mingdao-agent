package com.mingdao.agent.core.api.endpoint;

import com.fasterxml.jackson.databind.JsonNode;
import com.mingdao.agent.common.constant.MingdaoApiConst;
import com.mingdao.agent.common.enums.ErrorCode;
import com.mingdao.agent.common.exception.MingdaoApiException;
import com.mingdao.agent.core.api.MingdaoApiClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * 应用管理 API 端点
 */
@Slf4j
@Component
public class AppApi {

    private final MingdaoApiClient apiClient;

    @Autowired
    public AppApi(MingdaoApiClient apiClient) {
        this.apiClient = apiClient;
    }

    /**
     * 获取应用列表
     */
    public JsonNode listApps() throws MingdaoApiException {
        return apiClient.get(MingdaoApiConst.APP_LIST, null);
    }

    /**
     * 获取应用详情
     */
    public JsonNode getApp(String appId) throws MingdaoApiException {
        return apiClient.get(String.format(MingdaoApiConst.APP_DETAIL, appId), null);
    }

    /**
     * 获取应用下的工作表列表
     */
    public JsonNode listWorksheets(String appId) throws MingdaoApiException {
        return apiClient.get(String.format(MingdaoApiConst.WORKSHEET_LIST, appId), null);
    }
}
