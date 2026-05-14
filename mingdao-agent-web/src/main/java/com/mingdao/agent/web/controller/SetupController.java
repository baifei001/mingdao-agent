package com.mingdao.agent.web.controller;

import com.mingdao.agent.common.dto.ApiResponse;
import com.mingdao.agent.common.enums.ErrorCode;
import com.mingdao.agent.common.exception.MingdaoApiException;
import com.mingdao.agent.core.api.MingdaoApiClientFactory;
import com.mingdao.agent.core.api.MingdaoApiCall;
import com.mingdao.agent.core.credential.Credential;
import com.mingdao.agent.core.credential.CredentialManager;
import com.mingdao.agent.core.field.FieldTypeRegistry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 系统初始化引导控制器
 */
@RestController
@RequestMapping("/api/v1/setup")
public class SetupController {

    @Autowired
    private CredentialManager credentialManager;

    @Autowired
    private MingdaoApiClientFactory apiClientFactory;

    @Autowired
    private FieldTypeRegistry fieldTypeRegistry;

    /**
     * 检测系统是否已完成初始配置
     */
    @GetMapping("/status")
    public ApiResponse<Map<String, Object>> getStatus() {
        List<Credential> credentials = credentialManager.findByType("mingdao_hap");
        boolean configured = !credentials.isEmpty();
        return ApiResponse.ok(Map.of(
                "configured", configured,
                "credentialCount", credentials.size()
        ));
    }

    /**
     * 保存初始配置（创建凭证）
     */
    @PostMapping("/save")
    public ApiResponse<Credential> saveSetup(@RequestBody Map<String, String> request) {
        String name = request.getOrDefault("name", "默认连接");
        String baseUrl = request.get("baseUrl");
        String appKey = request.get("appKey");
        String appSecret = request.get("appSecret");

        if (baseUrl == null || baseUrl.isBlank()) {
            return ApiResponse.error("实例 URL 不能为空");
        }
        if (appKey == null || appKey.isBlank()) {
            return ApiResponse.error("AppKey 不能为空");
        }
        if (appSecret == null || appSecret.isBlank()) {
            return ApiResponse.error("AppSecret 不能为空");
        }

        // 组装凭证属性 JSON
        String properties = String.format(
                "{\"app_key\":\"%s\",\"app_secret\":\"%s\",\"base_url\":\"%s\"}",
                appKey.replaceAll("\"", "\\\""),
                appSecret.replaceAll("\"", "\\\""),
                baseUrl.replaceAll("\"", "\\\""));

        Credential credential = new Credential();
        credential.setName(name);
        credential.setType("mingdao_hap");
        credential.setProperties(properties);

        Credential saved = credentialManager.save(credential);
        return ApiResponse.ok(saved);
    }

    /**
     * 测试明道云连接
     */
    @PostMapping("/test")
    public ApiResponse<Map<String, Object>> testConnection(@RequestBody Map<String, String> request) {
        String baseUrl = request.get("baseUrl");
        String appKey = request.get("appKey");
        String appSecret = request.get("appSecret");

        if (baseUrl == null || baseUrl.isBlank()) {
            return ApiResponse.error("URL 不能为空");
        }
        if (appKey == null || appKey.isBlank()) {
            return ApiResponse.error("AppKey 不能为空");
        }
        if (appSecret == null || appSecret.isBlank()) {
            return ApiResponse.error("AppSecret 不能为空");
        }

        try {
            // 使用临时客户端测试连接
            MingdaoApiCall testApi = new MingdaoApiCall(
                    apiClientFactory.getOrCreateClient("test", baseUrl, appKey, appSecret));

            // 尝试调用 API
            com.fasterxml.jackson.databind.JsonNode result = testApi.listApps();
            int appCount = result.has("data") && result.get("data").isArray()
                    ? result.get("data").size() : 0;

            // 清理测试客户端缓存
            apiClientFactory.removeClient("test");

            return ApiResponse.ok(Map.of(
                    "success", true,
                    "message", "连接成功",
                    "appCount", appCount,
                    "fieldTypeCount", fieldTypeRegistry.getAll().size()
            ));
        } catch (Exception e) {
            // 清理测试客户端缓存
            apiClientFactory.removeClient("test");
            return ApiResponse.ok(Map.of(
                    "success", false,
                    "message", "连接失败: " + e.getMessage()
            ));
        }
    }
}
